# Languages and packs

*Part of the InkPeek documentation; the overview is in the [README](../README.md).*

## Languages
Settings → Languages → **Packs**: your InkPeek language packs with their label and size — the box says the card uses
it, ✕ removes it (models shared with another pair stay); **Download packs…** lists every pair InkPeek has, a tap
downloads one. Packs come only from this project's [`packs` release](https://github.com/kafeg/inkpeek/releases/tag/packs);
when it has newer files, an update line appears. **Languages → Translation**: the answers' language and the offline
translation method ([offline translation](translation.md)). **Card → Article**: what the card takes from the packs —
words (articles and word by word), grammar (the header), and the rows under a pack's full article: related words,
synonyms, expressions, forms, origin (origin off at first). The text's language is always told by the packs.

Packs now — every pair, what is inside and how much of real text it knows. **Top-5,000 coverage**: take the 5,000 most
frequent words of the language you read (the pair's first language; frequency from a large corpus of subtitles,
[FrequencyWords](https://github.com/hermitdave/FrequencyWords), OpenSubtitles 2018) and count how many of them the
pair's dictionary knows, as a word or as one of its inflected forms. German → Russian at 89% knows 4,450 of the 5,000
most frequent German words. A pair is published when its golden words pass, with a label on the
download page: **full** — 85 % or more and offline translation; **basic** — 60 % or more (Russian → German: the German
Wiktionary has few Russian articles); **experimental** — below, for a language with little open data.

<!-- packs:begin -->
| pair (book → answers) | top-5,000 coverage, label | dictionary | where the articles come from | offline translation (Mozilla model) | download |
|---|---|---|---|---|---|
| Bulgarian → English | **82%** basic | 23,645 words, 137,225 forms | 21,048 from English Wiktionary; 2,597 from WikDict | Bulgarian → English (base-memory 3.0) | 28 MB |
| Czech → English | **85%** basic | 52,768 words, 359,227 forms | 46,545 from English Wiktionary; 6,223 from WikDict | Czech → English (base-memory 3.0) | 30 MB |
| Danish → English | **87%** full | 25,957 words, 111,708 forms | 24,161 from English Wiktionary; 1,796 from WikDict | Danish → English (tiny 3.0) | 18 MB |
| German → English | **93%** full | 126,581 words, 385,073 forms | 89,963 from English Wiktionary; 36,448 from WikDict | German → English (base-memory 3.0) | 40 MB |
| Spanish → English | **93%** full | 110,771 words, 1,040,750 forms | 107,213 from English Wiktionary; 3,558 from WikDict | Spanish → English (base-memory 3.0) | 37 MB |
| Finnish → English | **94%** full | 186,157 words, 18,236,601 forms | 172,977 from English Wiktionary; 13,180 from WikDict | Finnish → English (base-memory 3.0) | 82 MB |
| French → English | **92%** full | 165,906 words, 328,136 forms | 92,440 from English Wiktionary; 73,466 from WikDict | French → English (base-memory 3.0) | 37 MB |
| Hungarian → English | **81%** basic | 36,819 words, 892,988 forms | 36,819 from English Wiktionary | Hungarian → English (base-memory 3.1) | 32 MB |
| Italian → English | **90%** full | 156,547 words, 820,778 forms | 153,843 from English Wiktionary; 2,704 from WikDict | Italian → English (base-memory 3.0) | 37 MB |
| Dutch → English | **90%** full | 86,040 words, 122,770 forms | 66,951 from English Wiktionary; 19,089 from WikDict | Dutch → English (base-memory 3.0) | 34 MB |
| Polish → English | **93%** full | 104,226 words, 851,873 forms | 89,673 from English Wiktionary; 14,553 from WikDict | Polish → English (base-memory 3.0) | 36 MB |
| Portuguese → English | **89%** full | 74,449 words, 343,656 forms | 72,373 from English Wiktionary; 2,076 from WikDict | Portuguese → English (base-memory 3.0) | 32 MB |
| Romanian → English | **70%** basic | 97,749 words, 404,460 forms | 97,749 from English Wiktionary | Romanian → English (tiny 3.0) | 21 MB |
| Russian → English | **92%** full | 76,997 words, 504,085 forms | 56,969 from English Wiktionary; 20,028 from WikDict | Russian → English (base-memory 3.1) | 38 MB |
| Swedish → English | **93%** full | 68,616 words, 304,765 forms | 57,784 from English Wiktionary; 10,832 from WikDict | Swedish → English (tiny 3.0) | 22 MB |
| Turkish → English | **77%** basic | 32,093 words, 1,572,773 forms | 26,428 from English Wiktionary; 5,667 from WikDict | Turkish → English (tiny 3.0) | 23 MB |
| Ukrainian → English | **57%** experimental | 29,006 words, 265,382 forms | 29,006 from English Wiktionary | Ukrainian → English (tiny 3.0) | 19 MB |
| English → German | **94%** full | 72,094 words, 62,475 forms | 67,705 from English Wiktionary's translation tables; 3,913 from German Wiktionary; 476 from WikDict | English → German (base-memory 3.0) | 38 MB |
| Russian → German | **67%** basic | 24,260 words, 136,683 forms | 1,428 from German Wiktionary; 22,832 from WikDict | Russian → English → German (base-memory 3.0, base-memory 3.1) | 57 MB |
| English → Spanish | **96%** full | 68,871 words, 62,451 forms | 62,872 from English Wiktionary's translation tables; 5,384 from Spanish Wiktionary; 615 from WikDict | English → Spanish (base-memory 3.0) | 37 MB |
| English → French | **98%** full | 131,686 words, 84,015 forms | 72,059 from English Wiktionary's translation tables; 59,089 from French Wiktionary; 538 from WikDict | English → French (base-memory 3.0) | 42 MB |
| English → Italian | **94%** full | 61,430 words, 57,321 forms | 51,462 from English Wiktionary's translation tables; 9,460 from Italian Wiktionary; 508 from WikDict | English → Italian (base-memory 3.0) | 38 MB |
| English → Polish | **99%** full | 110,827 words, 83,128 forms | 67,298 from English Wiktionary's translation tables; 43,150 from Polish Wiktionary; 379 from WikDict | English → Polish (base-memory 3.0) | 39 MB |
| English → Portuguese | **93%** full | 57,812 words, 54,807 forms | 52,706 from English Wiktionary's translation tables; 3,977 from Portuguese Wiktionary; 1,129 from WikDict | English → Portuguese (base-memory 3.0) | 37 MB |
| German → Russian | **89%** full | 94,417 words, 322,472 forms | 83,657 from Russian Wiktionary; 10,578 from WikDict | German → English → Russian (base 3.0, base-memory 3.0) | 68 MB |
| English → Russian | **98%** full | 94,790 words, 77,798 forms | 59,260 from English Wiktionary's translation tables; 35,037 from Russian Wiktionary; 493 from WikDict | English → Russian (base 3.0) | 48 MB |
| Spanish → Russian | **87%** full | 22,216 words, 239,537 forms | 15,744 from Russian Wiktionary; 6,472 from WikDict | Spanish → English → Russian (base 3.0, base-memory 3.0) | 61 MB |
| French → Russian | **86%** full | 36,624 words, 110,320 forms | 20,831 from Russian Wiktionary; 15,793 from WikDict | French → English → Russian (base 3.0, base-memory 3.0) | 63 MB |
| Italian → Russian | **76%** basic | 23,032 words, 188,035 forms | 15,825 from Russian Wiktionary; 7,207 from WikDict | Italian → English → Russian (base 3.0, base-memory 3.0) | 62 MB |
| Dutch → Russian | **74%** basic | 20,629 words, 38,346 forms | 11,562 from Russian Wiktionary; 9,067 from WikDict | Dutch → English → Russian (base 3.0, base-memory 3.0) | 62 MB |
| Polish → Russian | **89%** full | 37,843 words, 259,624 forms | 18,843 from Russian Wiktionary; 19,000 from WikDict | Polish → English → Russian (base 3.0, base-memory 3.0) | 62 MB |
| Portuguese → Russian | **75%** basic | 18,037 words, 87,752 forms | 12,840 from Russian Wiktionary; 5,197 from WikDict | Portuguese → English → Russian (base 3.0, base-memory 3.0) | 59 MB |
| Turkish → Russian | **71%** basic | 27,402 words, 1,088,828 forms | 24,747 from Russian Wiktionary; 2,655 from WikDict | Turkish → English → Russian (base 3.0, tiny 3.0) | 52 MB |

<sub>Packs of 2026-12-30; table made by [`packs/report.py`](../packs/report.py). Download: the dictionary, the models of the route (shared between pairs) and language identification (1 MB).</sub>
<!-- packs:end -->

Grammar of the book languages (the first line of every article and the forms that lead to it):

| book language | grammar from | the header shows |
|---|---|---|
| German | German Wiktionary; strong / weak from English Wiktionary | der / die / das, genitive and plural; verbs: 3rd person, Präteritum, Perfekt with *haben* or *sein*, strong or irregular |
| English | English Wiktionary | plural; verbs: past and participle, irregular |
| Russian, Ukrainian | English Wiktionary | gender and plural; irregular verbs |
| French, Spanish, Italian, Portuguese, Dutch, Polish | English Wiktionary | gender (with the article: le / la, el / la, il / la, o / a, de / het), plural; verb forms where Wiktionary's tables have them |
| Czech, Bulgarian, Finnish, Hungarian, Swedish, Danish, Romanian | English Wiktionary | gender where the language has one, plural; the forms of Wiktionary's tables |

In every language each inflected form in Wiktionary's tables leads to its word (the "forms" column above): *Häusern* →
Haus, *went* → go, *домами* → дом, *chevaux* → cheval.

## How the packs are made
InkPeek does not ship third-party dictionaries as they are: the scripts in [`packs/`](../packs/README.md) build every pack
from open data, test it and publish it.

- **The dictionary of a pair** (x → y) is our own: the y-language Wiktionary's articles about x-words (German words in
  the Russian Wiktionary for German → Russian), read from [kaikki.org](https://kaikki.org)'s Wiktextract data; for
  English words also the translation tables of the English Wiktionary; [WikDict](https://www.wikdict.com) only where
  Wiktionary has no article. Every article starts with one line — the word with its grammar, then its main meanings:
  "das Haus (Hauses, мн. Häuser) — дом, здание", "gehen (geht, ging, ist gegangen) сильн. — идти". The card's header,
  the dictionary list and the word-by-word gloss all show this line.
- **The grammar** comes from Wiktionary's inflection tables (the German Wiktionary for German, the English one for the
  other languages):
  - a noun's gender as its article — **der / die / das** in German (le / la, el / la, il / la, o / a, de / het in
    other languages), its genitive and plural;
  - a verb's principal parts — German: 3rd person, Präteritum and Perfekt with *haben* or *sein*; English: past and
    participle — and whether it is strong or irregular;
  - every inflected form leads to its word: *Häusern* → Haus, *ging* → gehen, *went* → go, *домами* → дом. Related
    words (an aspect partner, a derived adjective) have their own entries and are not taken for forms.
  - Only what Wiktionary says, no guessing from endings. A word with more than one gender in
    Wiktionary shows them all (*der / das Zentimeter*).
- **Related words, synonyms, expressions, forms, origin** of the book language's words: its own Wiktionary first
  (de.wiktionary for German), then the English one, kept for the words of the frequency list and sorted by frequency;
  one file next to the dictionary, read by binary search.
- **Offline translation:** [Firefox Translations](https://github.com/mozilla/translations) models by Mozilla, the best
  one for each direction, mirrored in our release and run on the device by the
  [Bergamot](https://github.com/browsermt/bergamot-translator) engine (C++, built into the app); OPUS-MT and Hy-MT2 for
  the other methods ([offline translation](translation.md)).
- **Language identification:** [fastText](https://fasttext.cc) lid.176; when it is unsure (a word or two), the pack
  dictionary that knows more of the words decides.
- **Tests:** golden words for every language and pair (forms, headers, meanings) must pass before a pack is
  published; `scripts/device-test.sh` checks the app itself on a device — headers, meanings, language identification
  and offline translation of real words and sentences.

## Other dictionaries
Settings → Languages → **Other dictionaries**: any StarDict dictionary, the format of KOReader, GoldenDict and
ColorDict. They live in one folder — `InkPeek/dicts` unless you choose another; choose KOReader's
(`koreader/data/dict`) and both apps share the same dictionaries (InkPeek offers the folders of KOReader, ColorDict and
GoldenDict it finds). Downloads and imports go into that folder; each dictionary can be switched off or deleted.

- **Download** from public sources, each of which can be switched off: [WikDict](https://www.wikdict.com) (short
  translations, part of speech and gender — ★ marks the ones into the app's language),
  [Wiktionary by xxyzz](https://github.com/xxyzz/wiktionary_stardict) (full articles) and
  [FreeDict](https://freedict.org). Their licenses are their own.
- **Import**: pick a dictionary's files together (`.ifo`, `.idx` or `.idx.gz`, `.dict` or `.dict.dz`, `.syn` if any)
  or an archive with them: zip, tar, tar.gz, tar.bz2, tar.xz, tar.zst.
- In the card they come after the packs, each line with the dictionary's name and its first meaning; for them the
  header is the selected word itself.
