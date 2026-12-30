package io.github.kafeg.inkpeek.stardict

import java.io.DataOutputStream
import java.io.File
import java.io.RandomAccessFile
import java.nio.ByteBuffer
import java.nio.MappedByteBuffer
import java.nio.channels.FileChannel
import java.security.MessageDigest
import java.text.Normalizer
import java.util.Locale
import java.util.zip.GZIPInputStream

/** One headword hit: the word as written in the dictionary and its article. */
data class Hit(val word: String, val html: String)

fun normKey(s: String): String =
    Normalizer.normalize(s, Normalizer.Form.NFC).replace("­", "").trim().lowercase(Locale.ROOT)

/** The key with Turkish capitals, tried when [normKey]'s finds nothing: "İyi" is iyi and "Işık" ışık (not i̇yi, işık). */
fun turkishKey(s: String): String? = Normalizer.normalize(s, Normalizer.Form.NFC)
    .let { n -> if ('İ' in n || 'I' in n) normKey(n.replace('İ', 'i').replace('I', 'ı')) else null }

/** NFC, no soft hyphen, each run of whitespace one space, trimmed: a phrase as the card shows it and translation gets it. */
fun spaced(s: String): String = Normalizer.normalize(s, Normalizer.Form.NFC).replace("­", "").replace(Regex("\\s+"), " ").trim()

/** Opening quotes and brackets → the closing ones that pair with them. */
private val PAIRS = mapOf('(' to ")", '[' to "]", '{' to "}", '（' to "）", '［' to "］", '«' to "»", '»' to "«", '‹' to "›", '›' to "‹",
    '“' to "”", '„' to "“”", '‚' to "‘’", '‘' to "’", '"' to "\"", '\'' to "'", '「' to "」", '『' to "』", '《' to "》", '〈' to "〉")
private val EDGE_TYPES = setOf(Character.CONNECTOR_PUNCTUATION, Character.DASH_PUNCTUATION, Character.START_PUNCTUATION,
    Character.END_PUNCTUATION, Character.INITIAL_QUOTE_PUNCTUATION, Character.FINAL_QUOTE_PUNCTUATION, Character.OTHER_PUNCTUATION,
    Character.MATH_SYMBOL, Character.CURRENCY_SYMBOL, Character.MODIFIER_SYMBOL, Character.OTHER_SYMBOL).map { it.toInt() }.toSet()
private fun edge(c: Int) = c == ' '.code || c in 9..13 || Character.getType(c) in EDGE_TYPES

/** A word without edge punctuation: a pair around it goes together, a quote or bracket paired inside stays ("(s)he"). */
fun cleanQuery(s: String): String {
    val t = Normalizer.normalize(s, Normalizer.Form.NFC).replace("­", "").replace(Regex("\\s+"), " ")
    var a = 0; var b = t.length
    while (a < b) {
        val first = t.codePointAt(a); val last = t.codePointBefore(b)
        val fl = Character.charCount(first); val ll = Character.charCount(last)
        val inner = if (b - a >= fl + ll) t.substring(a + fl, b - ll) else null
        val closers = if (fl == 1) PAIRS[first.toChar()] else null
        when {
            inner != null && closers != null && ll == 1 && last.toChar() in closers -> { a += fl; b -= ll }
            edge(first) && closers?.any { it in t.substring(a + fl, b) } != true -> a += fl
            edge(last) && (ll != 1 || PAIRS.none { (o, c) -> last.toChar() in c && o in t.substring(a, b - ll) }) -> b -= ll
            else -> break
        }
    }
    return t.substring(a, b)
}

private val PHRASE_START = Regex("^[\\p{P}\\p{S}\\s&&[^¿¡]]+")
private val PHRASE_END = Regex("[\\p{P}\\p{S}\\s&&[^.!?…。！？]]+$")

/** A phrase for the card and the AI: stray quotes, brackets and dashes at the edges go; the sentence end (?!.…) stays. */
fun cleanPhrase(s: String): String = Normalizer.normalize(s, Normalizer.Form.NFC).replace("­", "").replace(Regex("\\s+"), " ").replace(PHRASE_START, "").replace(PHRASE_END, "")

/**
 * A StarDict 3 dictionary: <base>.ifo, .idx[.gz], .dict[.dz], optional .syn.
 * Its own sorted index lives in [workRoot]/<id>/, never in the dictionary folder.
 */
class StarDict(ifoFile: File, workRoot: File) {
    val ifo: File = ifoFile.canonicalFile
    val props: Map<String, String> = ifo.readLines(Charsets.UTF_8).mapNotNull { l ->
        val i = l.indexOf('='); if (i > 0) l.substring(0, i).trim() to l.substring(i + 1).trim() else null
    }.toMap()
    val name: String = props["bookname"] ?: ifo.nameWithoutExtension
    val id: String = sha1(ifo.path.lowercase()).take(16) // shared storage is case-insensitive
    private val base = ifo.path.removeSuffix(".ifo")
    val workDir = File(workRoot, id)
    private val indexFile = File(workDir, "index.ipk")
    private val types = props["sametypesequence"]
    private val offset64 = props["idxoffsetbits"] == "64"
    @Volatile private var map: MappedByteBuffer? = null
    @Volatile private var data: DictData? = null

    private val stampFile = File(workDir, "stamp")
    /** The stamp the index was last found good for; checked again when the files change. */
    @Volatile private var good: String? = null

    /** The dictionary's files as they are now: names, sizes, times (a new edition in place keeps an old .ifo time). */
    private fun stamp() = EXT.map { File(base + it) }
        .filter { it.exists() }.joinToString("\n") { "${it.name} ${it.length()} ${it.lastModified()}" }

    /** The index is there, whole (its header and length), and made from these very files. */
    val ready: Boolean get() {
        val now = stamp()
        if (good == now) return true
        val ok = runCatching { indexFile.exists() && whole() && (if (stampFile.exists()) stampFile.readText() == now else legacy(now)) }.getOrDefault(false)
        // Files changed under an open dictionary (rebuilt by another Library): its old mapping must not be read.
        if (ok) { map = null; data = null; good = now }
        return ok
    }

    /** An index from 0.5.105 or older (no stamp): kept if newer than the .ifo, as then, so an update rebuilds nothing. */
    private fun legacy(now: String) = (indexFile.lastModified() >= ifo.lastModified()).also { if (it) stampFile.writeText(now) }

    private fun whole() = RandomAccessFile(indexFile, "r").use { f -> f.length() >= 8 && f.readInt() == MAGIC && f.length() >= 8 + 4L * f.readInt() }

    /** Builds the index if missing, broken or from other files; once per dictionary in the process. Off the main thread. */
    fun prepare() {
        if (ready) return
        synchronized(BUILDING.computeIfAbsent(id) { Any() }) { build() }
    }

    private fun build() {
        if (ready) return
        workDir.deleteRecursively(); workDir.mkdirs()
        File(workDir, "source").writeText(ifo.path)
        val now = stamp()
        buildIndex()
        stampFile.writeText(now)
        map = null; data = null; good = null
    }

    private fun readMaybeGz(name: String): ByteArray? = File(name).takeIf { it.exists() }?.readBytes()
        ?: File("$name.gz").takeIf { it.exists() }?.let { f -> GZIPInputStream(f.inputStream()).use { it.readBytes() } }
        ?: File("$name.dz").takeIf { it.exists() }?.let { f -> GZIPInputStream(f.inputStream()).use { it.readBytes() } }

    /** Low memory: one "key\u0000<word number>" string per entry, sorted in place, then streamed to disk. */
    private fun buildIndex() {
        val idx = readMaybeGz("$base.idx") ?: error("no .idx")
        var n = 0; var p = 0
        while (p < idx.size) { while (idx[p] != 0.toByte()) p++; p += if (offset64) 13 else 9; n++ }
        val wordAt = IntArray(n); val offs = LongArray(n); val sizes = IntArray(n)
        val b = ByteBuffer.wrap(idx); p = 0
        for (i in 0 until n) {
            wordAt[i] = p; while (idx[p] != 0.toByte()) p++
            b.position(p + 1); offs[i] = if (offset64) b.long else b.int.toLong() and 0xFFFFFFFFL; sizes[i] = b.int; p = b.position()
        }
        fun word(i: Int): String { var e = wordAt[i]; while (idx[e] != 0.toByte()) e++; return String(idx, wordAt[i], e - wordAt[i], Charsets.UTF_8) }
        fun tag(spelled: String, w: Int) = normKey(spelled) + '\u0000' + spelled + '\u0000' + Integer.toHexString(w)
        val syn = readMaybeGz("$base.syn")
        var synN = 0
        if (syn != null) { p = 0; while (p < syn.size) { while (syn[p] != 0.toByte()) p++; p += 5; synN++ } }
        val keys = arrayOfNulls<String>(n + synN); var k = 0
        for (i in 0 until n) keys[k++] = tag(word(i), i)
        if (syn != null) {
            val s = ByteBuffer.wrap(syn); p = 0
            repeat(synN) {
                val start = p; while (syn[p] != 0.toByte()) p++
                val form = String(syn, start, p - start, Charsets.UTF_8); s.position(p + 1); val w = s.int; p = s.position()
                if (w in 0 until n) keys[k++] = tag(form, w)
            }
        }
        val all = keys.copyOf(k).requireNoNulls(); java.util.Arrays.sort(all)
        val blobFile = File(workDir, "blob.tmp"); val pos = IntArray(all.size); var count = 0
        DataOutputStream(blobFile.outputStream().buffered(1 shl 16)).use { o ->
            var prev: String? = null
            for (t in all) {
                if (t == prev) continue; prev = t
                val a = t.indexOf('\u0000'); val b = t.lastIndexOf('\u0000'); val w = Integer.parseInt(t.substring(b + 1), 16)
                val kb = t.substring(0, a).toByteArray(); val wb = word(w).toByteArray(); val sb = t.substring(a + 1, b).takeIf { it != t.substring(0, a) }.orEmpty().toByteArray() // empty: as the key
                pos[count++] = o.size()
                o.writeShort(kb.size); o.write(kb); o.writeShort(wb.size); o.write(wb); o.writeShort(sb.size); o.write(sb)
                o.writeLong(offs[w]); o.writeInt(sizes[w])
            }
        }
        val tmp = File(workDir, "index.tmp")
        DataOutputStream(tmp.outputStream().buffered(1 shl 16)).use { o ->
            o.writeInt(MAGIC); o.writeInt(count); for (i in 0 until count) o.writeInt(pos[i])
            blobFile.inputStream().use { it.copyTo(o) }
        }
        blobFile.delete(); if (!tmp.renameTo(indexFile)) error("cannot write the index")
    }

    private fun mapped(): MappedByteBuffer = map ?: RandomAccessFile(indexFile, "r").use {
        it.channel.map(FileChannel.MapMode.READ_ONLY, 0, it.length())
    }.also { map = it }

    /** A pack's related words, synonyms, expressions, forms, IPA, origin (packs/ writes <id>.rel); other dictionaries have none. */
    val related: Related? by lazy { File("$base.rel").takeIf { it.exists() }?.let { Related(it) } }

    private fun dict(): DictData = data ?: DictData.open(File("$base.dict"), File("$base.dict.dz")).also { data = it }

    /** [ready]: just checked by the caller (a phrase's words do not stat the files again for each lookup). */
    fun lookup(query: String, ready: Boolean = false): List<Hit> {
        if (!ready) prepare()
        var key = normKey(query); if (key.isEmpty()) return emptyList()
        val m = mapped(); val n = m.getInt(4); val blob = 8 + 4 * n
        fun keyAt(i: Int): String { val p = blob + m.getInt(8 + 4 * i); return str(m, p + 2, m.getShort(p).toInt() and 0xFFFF) }
        fun firstOf(k: String): Int {
            var lo = 0; var hi = n - 1; var first = -1
            while (lo <= hi) {
                val mid = (lo + hi) ushr 1; val c = keyAt(mid).compareTo(k)
                if (c < 0) lo = mid + 1 else { if (c == 0) first = mid; hi = mid - 1 }
            }
            return first
        }
        var first = firstOf(key)
        if (first < 0) turkishKey(query)?.let { k -> first = firstOf(k); key = k }
        if (first < 0) return emptyList()
        // All entries for the key (cheap: headwords only), then the best 8 get their articles read.
        // Order: the word as written (same case) > a form spelled as written ("Wegen" is der Weg's, before "wegen") > a
        // capitalised word as its lower-case headword (a sentence's first word: "Verdammt!" is the adjective, not a form of
        // "verdammen") > a form of another word (.syn) > the word in another case ("lag" is a form of "liegen" before the
        // noun "Lag"; "Häuser" leads to "Haus").
        val q = query.trim()
        val lower = q.lowercase().takeIf { it != q }
        class E(val word: String, val spelled: String, val off: Long, val size: Int)
        val all = ArrayList<E>(); var i = first
        while (i < n && keyAt(i) == key) {
            var p = blob + m.getInt(8 + 4 * i)
            val kl = m.getShort(p).toInt() and 0xFFFF; p += 2 + kl
            val wl = m.getShort(p).toInt() and 0xFFFF; val word = str(m, p + 2, wl); p += 2 + wl
            val sl = m.getShort(p).toInt() and 0xFFFF; val spelled = if (sl == 0) key else str(m, p + 2, sl); p += 2 + sl
            all += E(word, spelled, m.getLong(p), m.getInt(p + 8)); i++
        }
        val exact = all.filter { it.spelled == q }.map { it.off }.toSet()
        val best = all.distinctBy { it.off }.sortedBy { e ->
            when { e.word == q -> 0; e.off in exact -> 1; e.word == lower -> 2; !e.word.equals(q, true) -> 3; else -> 4 }
        }.take(8)
        val d = dict()
        return best.map { Hit(it.word, Article.toHtml(d.read(it.off, it.size), types)) }.distinctBy { it.html }
    }

    private fun str(m: MappedByteBuffer, p: Int, len: Int): String {
        val a = ByteArray(len); for (j in 0 until len) a[j] = m.get(p + j); return String(a, Charsets.UTF_8)
    }

    companion object {
        private const val MAGIC = 0x49504B33 // "IPK3": each key with its spelling in the dictionary
        /** A dictionary's files: <base> and one of these. */
        val EXT = listOf(".ifo", ".idx", ".idx.gz", ".dict", ".dict.dz", ".syn", ".syn.dz")
        private val BUILDING = java.util.concurrent.ConcurrentHashMap<String, Any>()
        fun sha1(s: String) = MessageDigest.getInstance("SHA-1").digest(s.toByteArray()).joinToString("") { "%02x".format(it) }
        /** Every .ifo below [root] (any depth). */
        fun scan(root: File): List<File> =
            if (!root.isDirectory) emptyList() else root.walkTopDown().maxDepth(6).filter { it.isFile && it.name.endsWith(".ifo") }.toList()
    }
}

/** Article bytes from a plain .dict, or from a .dict.dz by dictzip chunks (falls back to inflating it whole). */
abstract class DictData {
    abstract fun read(off: Long, size: Int): ByteArray

    private class Plain(f: File) : DictData() {
        private val raf = RandomAccessFile(f, "r")
        @Synchronized override fun read(off: Long, size: Int) = ByteArray(size).also { raf.seek(off); raf.readFully(it) }
    }

    private class Whole(val bytes: ByteArray) : DictData() {
        override fun read(off: Long, size: Int) = bytes.copyOfRange(off.toInt(), off.toInt() + size)
    }

    /** dictzip: gzip with an "RA" extra field listing compressed chunk sizes; each chunk inflates on its own. */
    private class Dictzip(f: File, val chunkLen: Int, val starts: LongArray) : DictData() {
        private val raf = RandomAccessFile(f, "r")
        @Synchronized override fun read(off: Long, size: Int): ByteArray {
            val out = java.io.ByteArrayOutputStream(size)
            var c = (off / chunkLen).toInt(); val end = off + size
            while (c < starts.size - 1 && c.toLong() * chunkLen < end) {
                val comp = ByteArray((starts[c + 1] - starts[c]).toInt()); raf.seek(starts[c]); raf.readFully(comp)
                val inf = java.util.zip.Inflater(true); inf.setInput(comp)
                val buf = ByteArray(chunkLen); val got = try { inf.inflate(buf) } finally { inf.end() }
                out.write(buf, 0, got); c++
            }
            val all = out.toByteArray(); val from = (off - (off / chunkLen) * chunkLen).toInt()
            return all.copyOfRange(from, from + size)
        }
    }

    companion object {
        fun open(plain: File, dz: File): DictData {
            if (plain.exists()) return Plain(plain)
            return runCatching { dictzip(dz) }.getOrNull()
                ?: Whole(GZIPInputStream(dz.inputStream().buffered()).use { it.readBytes() })
        }

        private fun dictzip(f: File): DictData? {
            RandomAccessFile(f, "r").use { r ->
                val h = ByteArray(10); r.readFully(h)
                if (h[0] != 0x1f.toByte() || h[1] != 0x8b.toByte() || (h[3].toInt() and 4) == 0) return null
                val flags = h[3].toInt()
                val xlen = r.readUnsignedByte() or (r.readUnsignedByte() shl 8)
                val extra = ByteArray(xlen); r.readFully(extra)
                val e = ByteBuffer.wrap(extra).order(java.nio.ByteOrder.LITTLE_ENDIAN)
                var chunkLen = 0; var sizes: IntArray? = null
                while (e.remaining() >= 4) {
                    val si1 = e.get().toInt().toChar(); val si2 = e.get().toInt().toChar(); val len = e.short.toInt() and 0xFFFF
                    val sub = e.position()
                    if (si1 == 'R' && si2 == 'A') {
                        e.short; chunkLen = e.short.toInt() and 0xFFFF; val cnt = e.short.toInt() and 0xFFFF
                        sizes = IntArray(cnt) { e.short.toInt() and 0xFFFF }
                    }
                    e.position(sub + len)
                }
                if (sizes == null || chunkLen == 0) return null
                if (flags and 8 != 0) while (r.readByte() != 0.toByte()) {}
                if (flags and 16 != 0) while (r.readByte() != 0.toByte()) {}
                if (flags and 2 != 0) r.skipBytes(2)
                val starts = LongArray(sizes.size + 1); starts[0] = r.filePointer
                for (i in sizes.indices) starts[i + 1] = starts[i] + sizes[i]
                return Dictzip(f, chunkLen, starts)
            }
        }
    }
}

/** StarDict article data -> simple HTML for a TextView. */
object Article {
    fun toHtml(data: ByteArray, types: String?): String {
        val out = StringBuilder(); var p = 0
        fun field(t: Char, last: Boolean): ByteArray {
            // The last field of a sametypesequence has neither its "\0" nor, binary, its size.
            if (last) return data.copyOfRange(p, data.size).also { p = data.size }
            if (t.isUpperCase()) { // binary: 32-bit size first
                val s = ByteBuffer.wrap(data, p, 4).int; p += 4; return data.copyOfRange(p, p + s).also { p += s }
            }
            var e = p; while (e < data.size && data[e] != 0.toByte()) e++
            return data.copyOfRange(p, e).also { p = e + 1 }
        }
        fun add(t: Char, bytes: ByteArray) {
            val s = String(bytes, Charsets.UTF_8)
            when (t) {
                'h', 'g' -> out.append(s)
                'x' -> out.append(xdxf(s))
                'm', 'l', 't', 'y' -> out.append(escape(s).replace("\n", "<br>"))
                else -> return
            }
            out.append("<br>")
        }
        if (types != null) types.forEachIndexed { i, t -> if (p < data.size) add(t, field(t, i == types.length - 1)) }
        else while (p < data.size) { val t = data[p++].toInt().toChar(); add(t, field(t, false)) }
        return tidy(out.toString().removeSuffix("<br>"))
    }

    /** Calmer HTML for a small card: headings become bold lines, links plain text, images and styles go. */
    fun tidy(h: String) = h.replace(Regex("(?is)<(script|style)[^>]*>.*?</\\1>"), "")
        .replace(Regex("(?i)<h[1-6][^>]*>"), "<br><b>").replace(Regex("(?i)</h[1-6]>"), "</b><br>")
        .replace(Regex("(?i)</?a\\b[^>]*>"), "").replace(Regex("(?i)<img[^>]*>"), "")
        .replace(Regex("(?i)(<br\\s*/?>\\s*){3,}"), "<br><br>").removePrefix("<br>")

    fun escape(s: String) = s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")

    private fun xdxf(s: String) = s.replace("<k>", "<b>").replace("</k>", "</b><br>")
        .replace("<ex>", "<i>").replace("</ex>", "</i>").replace("<abr>", "<i>").replace("</abr>", "</i>")
        .replace("<kref>", "<u>").replace("</kref>", "</u>").replace(Regex("</?(c|co|dtrn|ar|def|gr|tr)[^>]*>"), "")
        .replace("\n", "<br>")
}
