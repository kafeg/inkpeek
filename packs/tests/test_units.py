"""Unit tests on small inputs: run with `python3 -m unittest discover -s packs/tests`."""
import gzip
import os
import re
import struct
import sys
import tempfile
import unittest
import zlib

sys.path.insert(0, os.path.join(os.path.dirname(__file__), ".."))
from inkpeek_packs import dictionary, grammar, related, stardict  # noqa: E402


class StarDictTest(unittest.TestCase):
    def test_dictzip_chunks_inflate_alone(self):
        data = os.urandom(5000) + b"x" * (stardict.CHUNK * 2 + 17)
        dz = stardict.dictzip(data)
        self.assertEqual(gzip.decompress(dz), data)
        xlen = struct.unpack("<H", dz[10:12])[0]
        ver, chlen, count = struct.unpack("<HHH", dz[16:22])
        sizes = struct.unpack(f"<{count}H", dz[22:22 + 2 * count])
        self.assertEqual((ver, chlen, count), (1, stardict.CHUNK, 3))
        pos = 12 + xlen
        for i, n in enumerate(sizes):  # the way the app reads one chunk
            chunk = zlib.decompressobj(-15).decompress(dz[pos:pos + n])
            self.assertEqual(chunk, data[i * chlen:(i + 1) * chlen])
            pos += n

    def test_write_and_read(self):
        with tempfile.TemporaryDirectory() as d:
            base = os.path.join(d, "t")
            st = stardict.write(base, {"Haus": "дом", "abend": "вечер", "Ärger": "досада"}, [("Häuser", "Haus"), ("x", "nope")])
            self.assertEqual((st["words"], st["forms"]), (3, 1))
            r = stardict.Reader(base)
            self.assertEqual([w for w, _ in r.words], ["abend", "Haus", "Ärger"])  # ASCII case-insensitive, then bytes
            self.assertEqual(r.syn, [("Häuser", 1)])


def rec(word, pos, **kw):
    return dict(word=word, pos=pos, lang_code="de", **kw)


class GrammarTest(unittest.TestCase):
    def test_dewiktionary_noun_and_verb(self):
        g = grammar.Grammar("de")
        grammar.from_dewiktionary([
            rec("Haus", "noun", tags=["neuter"], forms=[
                {"form": "Häuser", "tags": ["nominative", "plural"]}, {"form": "Hauses", "tags": ["genitive", "singular"]},
                {"form": "Häusern", "tags": ["dative", "plural"]}]),
            rec("gehen", "verb", forms=[
                {"form": "geht", "tags": ["present"], "pronouns": ["er"]}, {"form": "ging", "tags": ["past"]},
                {"form": "gegangen", "tags": ["participle-2", "perfect"]}, {"form": "sein", "tags": ["auxiliary", "perfect"]},
                {"form": "ich ging", "tags": ["past"], "source": "Flexion:gehen"}]),
            rec("ging", "verb", tags=["form-of"], senses=[{"form_of": [{"word": "gehen"}]}]),
        ], g)
        self.assertEqual(g.lemmas[("Haus", "noun")].line(), "pos=noun\tg=n\tgen=Hauses\tpl=Häuser")
        self.assertEqual(g.forms["Häusern"], ["Haus"])
        self.assertEqual(g.forms["ging"], ["gehen"])
        head, tail = dictionary.header("gehen", g.lemmas[("gehen", "verb")], "de", "ru")
        self.assertEqual(tail, "geht, ging, ist gegangen")
        self.assertEqual(dictionary.header("Haus", g.lemmas[("Haus", "noun")], "de", "ru"), ("das Haus", "Hauses, мн. Häuser"))

    def test_enwiktionary_irregular_and_overrides(self):
        g = grammar.Grammar("en")
        en = lambda w, p, **kw: dict(word=w, pos=p, lang_code="en", **kw)
        grammar.from_enwiktionary([
            en("go", "verb", categories=["English irregular verbs"], senses=[{"glosses": ["to move"]}],
               forms=[{"form": "went", "tags": ["past"]}, {"form": "gone", "tags": ["participle", "past"]}]),
            en("went", "verb", senses=[{"form_of": [{"word": "go"}]}, {"form_of": [{"word": "wend"}]}]),
            en("walk", "verb", senses=[{"glosses": ["to step"]}], forms=[{"form": "walked", "tags": ["past"]}]),
        ], g, irregular_category="English irregular verbs")
        self.assertEqual(g.lemmas[("go", "verb")].cls, "irregular")
        self.assertEqual(g.lemmas[("walk", "verb")].cls, "")       # no guessing from -ed
        self.assertEqual(g.forms["went"][0], "go")                 # the lemma whose own table lists it, first
        with tempfile.NamedTemporaryFile("w", suffix=".tsv", delete=False, encoding="utf-8") as f:
            f.write("went\t-wend\n")
        grammar.overrides(f.name, g)
        os.unlink(f.name)
        self.assertEqual(g.forms["went"], ["go"])

    def test_related_words_are_not_forms(self):
        g = grammar.Grammar("ru")
        ru = lambda w, p, forms: dict(word=w, pos=p, lang_code="ru", senses=[{"glosses": ["x"]}], forms=forms)
        grammar.from_enwiktionary([
            ru("ребёнок", "noun", [{"form": "дете́й", "tags": ["genitive", "plural"]}, {"form": "де́тский", "tags": ["adjective", "relational"]}]),
            ru("знать", "verb", [{"form": "узна́ть", "tags": ["perfective"]}, {"form": "зна́ю", "tags": ["first-person", "present", "singular"]}]),
        ], g)
        self.assertEqual(g.forms["детей"], ["ребёнок"])
        self.assertEqual(g.forms["знаю"], ["знать"])
        self.assertNotIn("детский", g.forms)
        self.assertNotIn("узнать", g.forms)


class DictionaryTest(unittest.TestCase):
    def test_first_line(self):
        g = grammar.Grammar("de")
        g.lemma("Haus", "noun").gender.add("n"); g.lemmas[("Haus", "noun")].plural.append("Häuser")
        g.form("Häusern", "Haus")
        arts, syn, st = dictionary.build("de", "ru", [rec("Haus", "noun", senses=[
            {"glosses": ["дом, здание"], "examples": [{"text": "Das Haus ist alt."}]}, {"glosses": ["семья (род)"]}])], g)
        self.assertIn('<p class="head"><b>das Haus</b> (мн. Häuser) — дом, здание, семья</p>', arts["Haus"])
        self.assertEqual(dictionary._short(["das Haus (abode)", "das Haus (building)", "das Haus, die Kammer (chamber (of parliament))", "gehen) x"]),
                         "das Haus, die Kammer, gehen x")
        self.assertIn(("Häusern", "Haus"), syn)


class TablesTest(unittest.TestCase):
    def test_translation_tables(self):
        r = dict(word="house", pos="noun", lang_code="en", translations=[
            {"lang_code": "de", "word": "Haus", "sense": "human abode", "tags": ["neuter"]},
            {"lang_code": "de", "word": "Huus", "sense": "human abode", "tags": ["Alemannic-German", "neuter"]},
            {"lang_code": "ru", "word": "дом", "sense": "human abode", "tags": ["masculine"]},
            {"lang_code": "de", "word": "Kammer", "sense": "chamber", "tags": ["feminine"]}])
        self.assertEqual(dictionary.translations([r], "de"), {"house": [("noun", [("das Haus (human abode)", []), ("die Kammer (chamber)", [])])]})
        self.assertEqual(dictionary.translations([r], "ru")["house"][0][1][0][0], "дом (human abode)")


if __name__ == "__main__":
    unittest.main()


class RelatedTest(unittest.TestCase):
    """Related words, synonyms, expressions: from both editions, frequent first, only words a reader meets."""
    def test_dewiktionary_article_cell_is_not_a_form(self):
        g = grammar.Grammar("de")
        grammar.from_dewiktionary([{"word": "zweite Lautverschiebung", "pos": "phrase", "forms": [
            {"form": "keine -", "tags": ["nominative", "plural"]}, {"form": "keine", "tags": ["accusative", "plural"]}]}], g)
        self.assertNotIn("keine", g.forms)

    def test_nested_sense_keeps_its_parent(self):
        r = {"word": "bok", "senses": [{"glosses": ["book:", "collection of sheets of paper"]}, {"glosses": ["book:", "a work of literature"]},
                                        {"glosses": ["beech"]}]}
        ss = dictionary.senses(r)
        self.assertEqual(ss[0][0], "book — collection of sheets of paper")
        self.assertEqual(dictionary._short([g for g, _ in ss]), "book, beech")

    def test_separable_verbs(self):
        native = [{"word": "zumachen", "pos": "verb", "forms": [{"form": "mache zu", "tags": ["present", "singular"]},
                                                                 {"form": "machte zu", "tags": ["past"]}]},
                  {"word": "machen", "pos": "verb", "forms": [{"form": "würde machen", "tags": ["subjunctive-ii"]}]},
                  {"word": "zusammenkrümmen", "pos": "verb", "forms": [{"form": "krümme mich zusammen", "tags": ["present"]}]},
                  {"word": "krümmen", "pos": "verb"},
                  {"word": "wiederholen", "pos": "verb", "forms": [{"form": "ich wiederhole", "tags": ["present"]}]},
                  {"word": "durchfahren", "pos": "verb", "forms": [{"form": "durchfahre", "tags": ["present"]}]},
                  {"word": "fahren", "pos": "verb"}]
        data = {}
        related.collect(native, data)
        lines = {l.split("\t")[0]: l.split("\t") for l in related.lines(data, {"machen": 0})}
        self.assertEqual("zu", lines["zumachen"][9])            # kept although not in the frequency list
        self.assertEqual("zusammen", lines["zusammenkrümmen"][9])
        self.assertEqual("1", lines["machen"][8]) if "machen" in lines else None
        self.assertNotIn("wiederholen", lines)                  # "ich wiederhole": a pronoun, not a particle
        self.assertNotIn("durchfahren", lines)                  # inseparable: one word in its table

    def test_determiner_forms_are_described_by_their_table(self):
        g = grammar.Grammar("de")
        grammar.from_dewiktionary([{"word": "der", "pos": "det", "forms": [
            {"form": "die", "tags": ["nominative", "singular", "feminine"]}, {"form": "die", "tags": ["accusative", "singular", "feminine"]},
            {"form": "die", "tags": ["nominative", "plural"]}, {"form": "die", "tags": ["accusative", "plural"]},
            {"form": "das", "tags": ["nominative", "singular", "neuter"]}, {"form": "das", "tags": ["accusative", "singular", "neuter"]},
            {"form": "dem", "tags": ["dative", "singular", "masculine"]}, {"form": "dem", "tags": ["dative", "singular", "neuter"]}]}], g)
        ru = [{"word": "der", "pos": "article", "senses": [{"glosses": ["определённый артикль мужского рода номинатива"]}]},
              {"word": "das", "pos": "pron", "senses": [{"glosses": ["это"]}]}]
        arts, _, _ = dictionary.build("de", "ru", ru, g)
        first = lambda w: re.sub(r"<[^>]+>", "", re.search(r'<p class="head">(.*?)</p>', arts[w]).group(1))  # noqa: E731
        self.assertEqual("die — артикль der: ж. им./вин., мн. им./вин.", first("die"))   # not der's masculine line
        self.assertEqual("das — артикль der: ср. им./вин.", first("das"))               # first, before the pronoun
        self.assertIn("это", arts["das"])
        self.assertEqual("dem — артикль der: м. дат., ср. дат.", first("dem"))
        self.assertTrue(first("der").startswith("der — определённый артикль"))          # its own article stays

    def test_determiner_table_of_a_form_record(self):
        # de.wiktionary files "ein" and "einen" as forms, each with ein's whole table: "einen" is described as ein's form.
        table = [{"form": "ein", "tags": ["nominative", "singular", "masculine"]}, {"form": "einen", "tags": ["accusative", "singular", "masculine"]},
                 {"form": "einem", "tags": ["dative", "singular", "masculine"]}, {"form": "einem", "tags": ["dative", "singular", "neuter"]},
                 {"form": "’nen", "tags": ["abbreviation"]}]
        g = grammar.Grammar("de")
        grammar.from_dewiktionary([rec("ein", "det", tags=["form-of"], forms=table), rec("einen", "det", tags=["form-of"], forms=table),
                                   rec("einen", "verb", forms=[{"form": "eint", "tags": ["present"]}])], g)
        self.assertEqual(["ein"], g.forms["einen"])
        self.assertNotIn("’nen", g.forms)
        ru = [rec("einen", "verb", senses=[{"glosses": ["объединять"]}]), rec("ein", "num", senses=[{"glosses": ["один"]}])]
        arts, _, _ = dictionary.build("de", "ru", ru, g)
        first = lambda w: re.sub(r"<[^>]+>", "", re.search(r'<p class="head">(.*?)</p>', arts[w]).group(1))  # noqa: E731
        self.assertEqual("einen — ein: м. вин.", first("einen"))     # the article's form first, the verb after it
        self.assertIn("объединять", arts["einen"])
        self.assertEqual("ein — один", first("ein"))                 # the lemma keeps its own article

    def test_possessive_forms_are_described_by_en_determiner_table(self):
        # de.wiktionary files "sein" (his) as a pronoun; en.wiktionary as a determiner with its table: "seinem" is its form.
        table = [{"form": "sein", "tags": ["masculine", "nominative", "singular"]}, {"form": "seine", "tags": ["feminine", "nominative", "singular"]},
                 {"form": "seinem", "tags": ["dative", "masculine", "singular"]}, {"form": "seinem", "tags": ["dative", "neuter", "singular"]},
                 {"form": "ihr", "tags": ["feminine"]}, {"form": "no-table-tags", "tags": ["table-tags"]}]
        g = grammar.Grammar("de")
        grammar.from_dewiktionary([rec("sein", "verb", forms=[{"form": "ist", "tags": ["present"]}])], g)
        grammar.from_enwiktionary([rec("sein", "det", forms=table, senses=[{"glosses": ["his"]}])], g, fill=True)
        self.assertEqual(["sein"], g.forms["seinem"])
        self.assertNotIn("ihr", g.forms)                              # a row with no case is not a form
        en = [rec("sein", "verb", senses=[{"glosses": ["to be"]}]), rec("sein", "det", senses=[{"glosses": ["his"]}, {"glosses": ["its"]}])]
        arts, _, _ = dictionary.build("de", "en", en, g)
        first = lambda w: re.sub(r"<[^>]+>", "", re.search(r'<p class="head">(.*?)</p>', arts[w]).group(1))  # noqa: E731
        self.assertEqual("seinem — sein (his): m. dat., n. dat.", first("seinem"))   # not the verb's line
        self.assertTrue(first("sein").startswith("sein — to be"))                  # the lemma keeps its own order

    def test_contraction_stands_for_its_first_word(self):
        g = grammar.Grammar("de")
        grammar.from_enwiktionary([rec("zum", "contraction", senses=[{"glosses": ["contraction of zu + dem"], "tags": ["contraction", "alt-of"],
                                                                     "alt_of": [{"word": "zu", "extra": "+ dem"}]}]),
                                   rec("vorm", "contraction", senses=[{"tags": ["contraction"], "alt_of": [{"word": "vor and dem"}]}]),
                                   rec("Colour", "noun", senses=[{"tags": ["alt-of"], "alt_of": [{"word": "Color"}]}])], g, fill=True)
        self.assertEqual({"zum": ["zu"], "vorm": ["vor"]}, dict(g.forms))   # a spelling variant is not a contraction

    def test_letters_and_affixes_are_not_words(self):
        with tempfile.TemporaryDirectory() as d:
            base = os.path.join(d, "w")
            mark = lambda m: f'<div><font class="grammar" color="green">{m}</font></div>'  # noqa: E731
            stardict.write(base, {"ist": mark("suffix") + "Wortbildungselement<div>ист</div>", "ab": mark("prefix") + "x<div>от</div>",
                                  "Haus": mark("noun, neutral") + "Gebäude<div>дом</div>"})
            self.assertEqual({"Haus": ("noun, neutral", ["дом"])}, dictionary.wikdict_articles(base))
        recs = [dict(word="в", pos="character", senses=[{"glosses": ["The third letter of the Bulgarian alphabet"]}]),
                dict(word="в", pos="prep", senses=[{"glosses": ["in, at"]}]), dict(word="eines", pos="suffix", senses=[{"glosses": ["x"]}])]
        arts, _, _ = dictionary.build("bg", "en", recs, grammar.Grammar("bg"))
        self.assertEqual(["в"], list(arts))
        self.assertNotIn("letter", arts["в"])

    def test_coverage(self):
        import tempfile
        with tempfile.NamedTemporaryFile("w", suffix=".txt", delete=False, encoding="utf-8") as f:
            f.write("the 9\n, 8\nhouse 7\n123 6\ngo 5\n")
        self.assertEqual(related.coverage({"the", "go"}, f.name, n=3), 66.7)

    def test_collect_and_order(self):
        native = [{"word": "machen", "derived": [{"word": "zumachen"}, {"word": "aufmachen"}, {"word": "Machenschaft"}],
                   "expressions": [{"word": "das macht nichts"}], "synonyms": [{"word": "tun"}], "antonyms": [{"word": "unterlassen"}],
                   "sounds": [{"ipa": "[ˈmaxn̩]"}], "etymology_texts": ["althochdeutsch mahhōn"],
                   "forms": [{"form": "macht", "tags": ["present"]}, {"form": "weak", "tags": ["table-tags"]}]},
                  {"word": "Rarität", "derived": [{"word": "x"}]}]
        en = [{"word": "machen", "derived": [{"word": "aufmachen"}, {"word": "Kleider machen Leute"}],
               "senses": [{"synonyms": [{"word": "herstellen"}]}]}]
        data = {}
        related.collect(native, data); related.collect(en, data)
        ranks = {"machen": 1, "aufmachen": 5, "zumachen": 9, "tun": 2, "kleider": 300, "leute": 40, "das": 0, "macht": 3, "nichts": 4}
        lines = related.lines(data, ranks)
        self.assertEqual(1, len(lines))  # "Rarität" is not a word a reader meets
        word, rel, syn, ant, expr, ipa, ety, forms, rank, sep = lines[0].split("\t")
        self.assertEqual(("2", ""), (rank, sep))  # the list's second word; not separable
        self.assertEqual("machen", word)
        self.assertEqual(["aufmachen", "zumachen", "Machenschaft"], rel.split("|"))  # frequent first, unknown last
        self.assertEqual(["tun", "herstellen"], syn.split("|"))
        self.assertEqual("unterlassen", ant)
        self.assertEqual(["das macht nichts", "Kleider machen Leute"], expr.split("|"))
        self.assertEqual("[ˈmaxn̩]", ipa)
        self.assertEqual("althochdeutsch mahhōn", ety)
        self.assertEqual("macht:present", forms)
