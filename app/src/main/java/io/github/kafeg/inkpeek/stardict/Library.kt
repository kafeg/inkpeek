package io.github.kafeg.inkpeek.stardict

import java.io.File
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors

/**
 * The language packs' dictionaries under [packRoot] (dict-<x>-<y> folders), then the user's own under [ownRoots] (imported,
 * downloaded, folders like KOReader's); the card uses those [use] lets in (a pack: its pair is ticked; own: switched on).
 * Indexes are built by one background thread, one dictionary at a time; [status] tells the UI what is going on.
 */
class Library(private val packRoot: File, private val ownRoots: List<File>, private val workRoot: File,
              private val use: (StarDict, Boolean) -> Boolean = { _, _ -> true }, private val order: () -> List<String> = { emptyList() }) {
    private val roots = listOf(packRoot) + ownRoots
    private val packPath = packRoot.canonicalPath + File.separator
    private var cache: Map<String, StarDict> = emptyMap()
    /** id -> "indexing" | "error: …"; absent = ready or not yet looked at. One for the process, like the builder. */
    val status get() = STATUS

    // A new library (a new folder, a download) tries the failed ones again.
    init { STATUS.entries.removeIf { it.value.startsWith("error") } }

    /** The dictionaries in use, in the person's order (Card → Article); the others after them, the packs first, by name. */
    fun all(): List<StarDict> = found().filter { use(it, isPack(it)) }

    /** Every dictionary on disk, in use or not. */
    @Synchronized fun found(): List<StarDict> {
        val found = roots.flatMap { StarDict.scan(it) }.mapNotNull { runCatching { it.canonicalFile }.getOrNull() }.distinctBy { it.path }
        val byPath = cache.values.associateBy { it.ifo.path }
        // One unreadable .ifo (being rewritten by another app) is skipped, not the whole library.
        cache = found.mapNotNull { byPath[it.path] ?: runCatching { StarDict(it, workRoot) }.getOrNull() }.associateBy { it.id }
        // Drop the index of a dictionary that is gone from disk: its own folder is there and its file is not (a folder on
        // a card not mounted now keeps its indexes).
        val there = roots.filter { it.isDirectory }.mapNotNull { runCatching { it.canonicalPath + File.separator }.getOrNull() }
        workRoot.listFiles()?.filter { it.name !in cache }?.forEach { dir ->
            val src = File(dir, "source").takeIf { it.exists() }?.readText()
            if (src == null || (there.any { src.startsWith(it) } && !File(src).exists())) dir.deleteRecursively()
        }
        val rank = order().withIndex().associate { it.value to it.index }
        return cache.values.sortedWith(compareBy({ rank[it.id] ?: Int.MAX_VALUE }, { !isPack(it) }, { it.name }))
    }

    fun isPack(d: StarDict) = d.ifo.path.startsWith(packPath)

    /** Queues index building for the dictionaries in use and the packs (they tell the text's language): a switched-off
     *  dictionary is indexed when it is switched on. */
    fun prepareAll() = cache.values.filter { !it.ready && (isPack(it) || use(it, false)) }.forEach { prepareAsync(it) }

    fun prepareAsync(d: StarDict) {
        // A failed index is not retried on every lookup: the error stays in [status] until the app restarts.
        if (d.ready || STATUS[d.id]?.startsWith("error") == true || !QUEUED.add(d.id)) return
        STATUS[d.id] = "indexing"
        WORKER.execute {
            runCatching { d.prepare() }.fold({ STATUS.remove(d.id) }, { STATUS[d.id] = "error: ${it.message ?: it.javaClass.simpleName}" })
            QUEUED.remove(d.id)
        }
    }

    val busy: Boolean get() = QUEUED.isNotEmpty()

    /**
     * Hits per ready dictionary: the packs into [answer] (the app's language) and the own ones; the other packs only when
     * none of those knows the word (an Italian book with no Italian → Russian pack). Unready ones are queued and listed
     * in [notReady].
     */
    fun lookup(query: String, answer: String, notReady: MutableList<StarDict>? = null, among: List<StarDict> = all()): List<Pair<StarDict, List<Hit>>> {
        val q = cleanQuery(query)
        val dicts = among.filter { d ->
            d.ready.also { if (!it) { prepareAsync(d); if (status[d.id]?.startsWith("error") != true) notReady?.add(d) } }
        }
        val hits = dicts.associateWith { d -> runCatching { d.lookup(q, ready = true) }.getOrDefault(emptyList()) }
        // A dictionary that knows the form (Häuser) names the base form (Haus): look that up in the others too.
        val bases = hits.values.flatten().map { it.word }.filter { !it.equals(q, true) }.distinct().take(3)
        return dicts.mapNotNull { d ->
            // The base form named by another dictionary, as written: "go" (from "went") is not German "Go".
            val own = hits.getValue(d).ifEmpty { bases.flatMap { b -> runCatching { d.lookup(b, ready = true) }.getOrDefault(emptyList()).filter { it.word == b } } }
            own.takeIf { it.isNotEmpty() }?.let { d to it }
        }.let { all -> all.filter { (d, _) -> !isPack(d) || d.answer == answer }.ifEmpty { all } }
    }

    /**
     * The word's header from the packs, one per book language (de→ru and de→en describe the same German word), the
     * answer language's first: "das Haus (Hauses, мн. Häuser)". [among]: the packs to ask, in use or not.
     */
    fun heads(query: String, answer: String, among: List<StarDict> = all()): List<Head> =
        lookup(query, answer, among = among.filter(::isPack)).distinctBy { (d, _) -> d.book }
        .mapNotNull { (d, hits) -> hits.firstNotNullOfOrNull { h -> headLine(h.html)?.let { Head(h.word, it, d.book.orEmpty()) } } }

    /** "die Konjugation": an article and its noun — the pack's header of the second word starts with both → its headword; else null. */
    fun articleNoun(text: String, answer: String, among: List<StarDict> = all()): String? {
        val w = text.trim().split(Regex("\\s+")).map(::cleanQuery)
        if (w.size != 2 || w.any { it.isEmpty() }) return null
        return heads(w[1], answer, among).firstOrNull()?.takeIf { it.header.startsWith("${w[0]} ${w[1]}", ignoreCase = true) }?.word
    }

    /**
     * A word with a dash or hyphen between letters that no dictionary knows ("you—resentful", "well—known"): the
     * headword with its dashes as another kind ("well-known") or as spaces ("half asleep"), else "" (open it word by
     * word); null when the word is known, has no such dash, or a dictionary is still being indexed (a card keeps its kind).
     */
    fun dashed(word: String, answer: String, among: List<StarDict> = all()): String? {
        if (!DASH.containsMatchIn(word)) return null
        val notReady = ArrayList<StarDict>()
        if (lookup(word, answer, notReady, among).isNotEmpty() || notReady.isNotEmpty()) return null
        return (variants(word) + DASH.replace(word, " ")).firstOrNull { lookup(it, answer, among = among).isNotEmpty() } ?: ""
    }

    /** [word] with every run of dashes between letters as "-", then "–", then "—" (not [word] itself). */
    private fun variants(word: String) = listOf("-", "–", "—").map { DASH.replace(word, it) }.filter { it != word }.distinct()

    /** A word's rank in the frequency list of [book] (its language) from the packs (1: the most frequent), 0 when unknown. */
    fun rank(word: String, book: String): Int = all().filter { isPack(it) && it.ready && it.book == book }
        .firstNotNullOfOrNull { d -> runCatching { d.related?.of(word)?.rank }.getOrNull()?.takeIf { it > 0 } } ?: 0

    /**
     * Separable verbs written apart in [text] ("mache … zu" → zumachen) by the packs' data, each with its header line
     * from the pack into [answer] where there is one.
     */
    fun separable(text: String, answer: String): List<Pair<Separable.Find, Head?>> {
        val packs = all().filter { isPack(it) && it.ready && it.related != null }
        if (packs.isEmpty()) return emptyList()
        val finds = Separable.find(text,
            { f -> packs.flatMap { d -> runCatching { d.lookup(f) }.getOrDefault(emptyList()).map { it.word } }.distinct() },
            { v -> packs.firstNotNullOfOrNull { d -> runCatching { d.related?.of(v)?.sep }.getOrNull()?.takeIf { it.isNotEmpty() } } })
        return finds.map { f -> f to heads(f.verb, answer, packs).firstOrNull() }
    }

    /**
     * Word-by-word help for a phrase or passage: each distinct word with its base form's first line. Only
     * dictionaries that know most of the text count (so an English dictionary does not explain German "aus" as "AU");
     * among them a pack into [answer] wins, then the one that knows more words of this text; an own dictionary gives its
     * first meaning. A word spelled as in the text comes first: "Träumen" inside a sentence is "Traum", not "träumen".
     */
    fun gloss(text: String, answer: String, limit: Int = 60, dicts: List<StarDict> = all()): List<Gloss> { // once: every lookup would scan the folders again
        val all = WORD.findAll(text).toList()
        // A sentence's first word is capitalized by spelling, not by meaning: "Er" is "er", "Der" is "der".
        val starts = all.filter { m -> text.substring(0, m.range.first).trimEnd().let { it.isEmpty() || it.last() in ".!?…:" } }.map { it.value }.toSet()
        fun look(w: String) = (if (w in starts && w != w.lowercase()) lookup(w.lowercase(), answer, among = dicts).filter { (_, h) -> h.first().word == w.lowercase() } else emptyList())
            .ifEmpty { lookup(w, answer, among = dicts) }
        // A dashed word no dictionary knows: its dash variants ("well—known" → well-known), else its parts (half, asleep).
        val found = LinkedHashMap<String, List<Pair<StarDict, List<Hit>>>>()
        fun add(w: String, r: () -> List<Pair<StarDict, List<Hit>>>) { if (found.size < limit && found.keys.none { it.equals(w, true) }) found[w] = r() }
        for (w in all.map { it.value }) {
            if (found.size >= limit) break
            if (found.keys.any { it.equals(w, true) }) continue
            val r = look(w).ifEmpty { variants(w).firstNotNullOfOrNull { v -> look(v).ifEmpty { null } } ?: emptyList() }
            if (r.isEmpty() && DASH.containsMatchIn(w)) w.split(DASH).forEach { p -> add(p) { look(p) } } else add(w) { r }
        }
        val words = found.keys.toList()
        val known = found.values.flatMap { r -> r.map { it.first.id } }.groupingBy { it }.eachCount()
        val top = known.values.maxOrNull() ?: 0
        return words.map { w ->
            found.getValue(w).filter { (d, _) -> (known[d.id] ?: 0) * 2 >= top }
                .mapNotNull { (d, hits) -> head(hits.first())?.let { d to it } }
                .filter { it.second.meaning.isNotBlank() }
                .sortedWith(compareBy({ it.first.answer != answer }, { -(known[it.first.id] ?: 0) }))
                .firstOrNull()?.let { (_, h) -> Gloss(w, h) } ?: Gloss(w, null)
        }
    }
}

private val STATUS = ConcurrentHashMap<String, String>()
private val QUEUED: MutableSet<String> = ConcurrentHashMap.newKeySet()
/** One index builder for the process: a library made again (a new folder, a download) does not add a thread. */
private val WORKER = Executors.newSingleThreadExecutor { r -> Thread(r, "inkpeek-index").apply { isDaemon = true } }

/** A pack dictionary's languages from its folder dict-<x>-<y>: the book's and the answers'; null for other dictionaries. */
val StarDict.book: String? get() = PACK_DIR.matchEntire(ifo.parentFile?.name.orEmpty())?.groupValues?.get(1)
val StarDict.answer: String? get() = PACK_DIR.matchEntire(ifo.parentFile?.name.orEmpty())?.groupValues?.get(2)
private val PACK_DIR = Regex("dict-([a-z]{2,3})-([a-z]{2,3})")
/** A word of a text: letters and apostrophes, dashes (Pd) only between letters ("well-known", "you—resentful"). */
private val WORD = Regex("\\p{L}[\\p{L}'’]*(?:\\p{Pd}+\\p{L}[\\p{L}'’]*)*")
/** Dashes and hyphens (Unicode's Pd) between letters. */
private val DASH = Regex("(?<=\\p{L})\\p{Pd}+(?=\\p{L})")

/** An article's first line: a pack's own, else "word — its first meaning" (other dictionaries). */
fun head(h: Hit): Head? = headLine(h.html)?.let { Head(h.word, it) }
    ?: runCatching { shortMeaning(h.html, h.word) }.getOrDefault("").takeIf { it.isNotBlank() }?.let { Head(h.word, "${h.word} — $it") }

/** A card's lines from one dictionary's [hits] of [word]: the first, then a capitalised word's lower-case headword
 *  ("Wegen": der Weg, then wegen; at a sentence's start either can be meant). */
fun readings(hits: List<Hit>, word: String): List<Hit> =
    (listOf(hits.first()) + hits.filter { word != word.lowercase() && it.word == word.lowercase() }).distinct()

/** One line of an offline word-by-word gloss: the [word] of the text and its base form's first line, if any. */
data class Gloss(val word: String, val head: Head?) {
    val base: String get() = head?.word ?: word
    val meaning: String get() = head?.meaning.orEmpty()
}

/** A pack article's first line: [word] is the headword, [line] "das Haus (Hauses, мн. Häuser) — дом, здание". */
data class Head(val word: String, val line: String, val book: String = "") {
    val header: String get() = line.substringBefore(" — ").trim()
    val meaning: String get() = line.substringAfter(" — ", "").trim()
}

/** A pack article's first line as text: "das Haus (Hauses, мн. Häuser) — дом, здание". */
fun headLine(html: String): String? = Regex("""<p class="head">(.*?)</p>""").find(html)?.groupValues?.get(1)
    ?.replace(Regex("<[^>]+>"), "")?.replace("&lt;", "<")?.replace("&gt;", ">")?.replace("&quot;", "\"")?.replace("&#x27;", "'")
    ?.replace("&amp;", "&")?.trim()
