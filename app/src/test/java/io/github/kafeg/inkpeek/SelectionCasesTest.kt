package io.github.kafeg.inkpeek

import io.github.kafeg.inkpeek.ai.Kind
import io.github.kafeg.inkpeek.stardict.Library
import io.github.kafeg.inkpeek.stardict.normKey
import io.github.kafeg.inkpeek.stardict.readings
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayOutputStream
import java.io.DataOutputStream
import java.io.File
import java.nio.file.Files

/** The shared selection cases in tests/lookup (LexiPeek runs them too): kind, title, query and the words a card shows. */
class SelectionCasesTest {
    /** One own dictionary of [known], each article "<p class="head">word — x</p>"; "form>headword" is a form in .syn. */
    private fun library(known: List<String>): Library {
        val root = Files.createTempDirectory("sel").toFile(); val dir = File(root, "own/d").apply { mkdirs() }
        val (forms, words) = known.partition { '>' in it }
        val sorted = words.sortedBy(::normKey)
        val data = ByteArrayOutputStream(); val i = ByteArrayOutputStream(); val o = DataOutputStream(i)
        sorted.forEach { w ->
            val b = "<p class=\"head\">$w — x</p>".toByteArray()
            o.write(w.toByteArray()); o.write(0); o.writeInt(data.size()); o.writeInt(b.size); data.write(b)
        }
        File(dir, "d.idx").writeBytes(i.toByteArray()); File(dir, "d.dict").writeBytes(data.toByteArray())
        val syn = ByteArrayOutputStream(); DataOutputStream(syn).use { y -> forms.map { it.split('>') }.forEach { (f, h) ->
            y.write(f.toByteArray()); y.write(0); y.writeInt(sorted.indexOf(h)) } }
        if (forms.isNotEmpty()) File(dir, "d.syn").writeBytes(syn.toByteArray())
        File(dir, "d.ifo").writeText("StarDict's dict ifo file\nversion=3.0.0\nbookname=d\nwordcount=${sorted.size}\nsametypesequence=h\n")
        return Library(File(root, "packs").apply { mkdirs() }, listOf(File(root, "own")), File(root, "work"))
            .also { lib -> lib.found().forEach { it.prepare() } }
    }

    /** A word as the cases compare it: case and dashes aside. */
    private fun key(w: String) = normKey(w.replace(Regex("\\p{Pd}"), "-"))

    @Test fun cases() {
        val failures = listOf("selection.tsv", "dashes.tsv").flatMap { f ->
            File("../tests/lookup/$f").readLines().filter { it.isNotBlank() && !it.startsWith("#") }.mapNotNull { line ->
                val (known, text, kind, title, query, words) = line.split('\t').let { Six(it) }
                val lib = library(known.split('|').filter { it.isNotEmpty() })
                val c = Selection.open(text, lib, "ru")
                val shown = if (c.kind == Kind.WORD) lib.lookup(c.query, "ru").flatMap { readings(it.second, c.query).map { h -> h.word } }
                else lib.gloss(c.query, "ru").map { g -> g.word + if (g.head == null) "?" else if (key(g.base) != key(g.word)) "=" + g.base else "" }
                val got = listOf(c.kind.name.lowercase(), c.title, c.query, shown.joinToString("|"))
                if (got == listOf(kind, title, query, words)) null else "$f: $text → $got, expected ${listOf(kind, title, query, words)}"
            }
        }
        assertTrue(failures.joinToString("\n"), failures.isEmpty())
    }

    private class Six(val f: List<String>) {
        operator fun component1() = f[0]; operator fun component2() = f[1]; operator fun component3() = f[2]
        operator fun component4() = f[3]; operator fun component5() = f[4]; operator fun component6() = f.getOrElse(5) { "" }
    }
}
