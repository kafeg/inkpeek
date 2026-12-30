# Changelog

What changed for people who use InkPeek. The version is `<major>.<minor>.<commits>`: the last number is the commit
count, so every release has its own.

## 0.8 — 2026-10-25
### 0.8.291 — 2026-12-30
- Turkish: language packs Turkish → Russian and Turkish → English (Settings → Languages → Download packs…): a
  dictionary that knows a word's forms ("evler" → ev, "geliyorum" → gelmek), offline translation through English, and
  AI translation by the Hy-MT2 model.
- Turkish words with a capital İ or I at the start of a sentence are found: "İyi" opens iyi, "Ilık" ılık.
### 0.8.283 — 2026-12-10
- A capitalized noun form inside a sentence opens its noun first: "Wegen" shows der Weg, then the word wegen on a second
  line ("Morgen": der Morgen, then morgen).
### 0.8.281 — 2026-12-08
- AI: Gemini models whose thinking cannot be turned off ("Thinking can't be disabled for this model") answer instead of
  showing the error; Gemini's error messages are shown as text. Thanks to barisheracleion-bot.
### 0.8.279 — 2026-12-05
- Word by word: a capitalized word inside a sentence reads as written ("Träumen" → der Traum, not the verb träumen).
- Packs: frequent words read right — "ist" is sein, "einen" a form of ein, "zum" and "vom" lead to zu and von (also
  contractions in Italian, Portuguese, French, Spanish, Dutch). Update the packs in Settings to get it.
### 0.8.275 — 2026-11-10
- Notes: the page arrows (◀ 51–100 of 214 ▶) are also under a long list, not only above it.
### 0.8.273 — 2026-11-04
- Offline translation uses less memory: a big model by about 235 MB, a small one by its file size.
### 0.8.270 — 2026-11-04
- Words joined by a dash with no spaces ("you—resentful", "Haus—Garten") open word by word when no dictionary knows the
  whole; a real entry ("well-known", "E-Mail") still opens as a word, also written with another dash ("well—known"),
  and a dashed word no dictionary knows shows its parts in the word list.
- A phrase's title, offline translation and AI keep it as selected, quotes included ("привет" - сказала она); a word
  loses a pair of quotes or brackets together.

### 0.8.267 — 2026-11-03
- About names LexiPeek, the same dictionary on a computer (Mac, Windows, Linux), with a link.

### 0.8.265 — 2026-11-03
- Notes: the TSV export is gone — Anki (Settings → Sync → Anki) does its job.
- Sync: the hint and Help name sync apps in general (Syncthing, Nextcloud, a NAS's or a cloud's own app), not one
  vendor's steps.
- AI answers saved by LexiPeek open in InkPeek for every kind of answer, and back.

### 0.8.261 — 2026-11-02
- The card opens without a freeze on a slow reader ("…" meanwhile); turning the screen or switching the theme keeps the
  open tab, article and scroll, and AI answers already in are not asked again.
- AI: a closed card stops its requests (also with history off nothing late is saved); an own server is no longer asked
  several times after an error.

### 0.8.255 — 2026-11-01
- Sync: a word removed while the folder could not be written no longer comes back after the app is closed; a word
  saved during a slow folder read is kept; a slow cloud folder no longer freezes the Sync tab. Words from InkPeek and
  LexiPeek now go to the same Anki note in every case (special letters, empty translations).
- AI: a long passage's translation by Claude is no longer cut off; your own AI server on a home network works on Wi-Fi
  without internet; a failed AI translation frees its memory.
- Dictionaries: an article whose last field is a sound shows its text again; a word with separated accents (from some
  PDF and EPUB files) is looked up as one word; phrases look up faster.
- Card: text shared as styled text opens the card; a long selection is not cut inside an emoji; ← returns to the right
  article; removing a note from the card no longer crashes.

### 0.8.239 — 2026-11-01
- Settings: the five sections are icons (their names on a long press), so they fit on any screen. On phones and
  tablets one accent colour marks what is selected; e-readers stay black and white.
- Sync tab: the folder's full path, this device's name and id, and what syncs. Backup export and import moved here.
- Sync: Synology Drive works directly (a sync task) — the hint and Help say how. A word saved while the folder could
  not be written is no longer lost if the app closes before the folder is back.
- Anki: notes doubled by an AnkiWeb sync heal themselves (the oldest note stays, with the audio); AnkiDroid is no
  longer woken when nothing waits.
- The icon and the start screen show the whole page and magnifier — the corners were cut off on phones.

### 0.8.228 — 2026-11-01
- Sync (⚙ → Sync): pick a folder that a sync app keeps on this device — Syncthing-Fork works best, Nextcloud and
  Yandex Disk too; Google Drive, OneDrive, Dropbox or a NAS through Round Sync or RSAF. Saved words and phrases, the
  history and AI answers stay the same on every device without conflicts; LexiPeek on a computer uses the same folder.
- Anki (⚙ → Sync → Anki): saved words and phrases go to AnkiDroid by themselves, into Peek::Words and Peek::Phrases
  (the history too, if you want); each deck is optional and can be another one. Notes mark what is in Anki. A word sent
  from LexiPeek too is one note.
- Help: Sync and Anki — how to set them up.
- Languages you learn: one language, chosen in a list. A text already in your answer language opens in it — no pages to
  turn on the Dictionary tab, one translation, AI about that one version. It works as soon as its pack is installed,
  ticked or not.
- Card: an article and its noun ("die Konjugation") opens as the noun's word card — its header, Dictionary first —
  when the language pack's header starts so; "die Häuser" or "den Tisch" stay phrases.
- Offline translation, Direct (OPUS-MT): a long text no longer turns partly English, and no stray ", " starts a
  sentence — every piece of it now carries the target language, a very long sentence too.

### 0.8.218 — 2026-10-29
- Updates: no more daily check. InkPeek asks GitHub for a new version only when you press Check now (About, or
  ⚙ App → Updates); "Check once a day" is gone.
- Languages you learn (Languages → Translation, under the answer language): tick up to two, and a text already in
  your answer language opens in them — "ru → de, en" under the title; Dictionary: a language per page (◀ ▶, as
  full entries) with the translated words' own grammar and frequency (tap one for its card); Translate: the
  translation into each; AI: about those versions, explained in your language. Each answer language keeps its own list.

### 0.8.214 — 2026-10-29
- Translate and AI: their tabs (Offline · AI, Analysis · Context) stay on top; only the answer scrolls or turns pages.

### 0.8.211 — 2026-10-27
- History can be turned off (Card → Opening → History): what you open is not written anywhere — no history line, no
  count; AI answers and translations of a text you did not save go when its card closes. What is in the history stays
  until you clear it.

### 0.8.209 — 2026-10-27
- Android 15: settings and their screens no longer start under the status bar (or end under the keyboard); the status
  bar's icons are dark in the light theme.
- Notes → TSV first says what the file is for: a list for Anki or a spreadsheet. To move notes to another device, use
  Export and Import; an Import of a file that is not a backup says so.

### 0.8.200 — 2026-10-25
- Settings in a new order, at most three tabs each, every setting with a line saying what it does: Languages (Packs ·
  Translation · Dictionaries), Card (Opening · Article · Look), AI (Connection · Modules), Notes. ⚙ next to the
  version: the app's language, theme, updates, file access. ? Help: a page per topic, each with a way to its settings;
  it can add InkPeek to KOReader's dictionary list.
- The language of the answers is a setting of its own (Languages → Translation): an English app with answers,
  dictionaries and translations in German. By default it follows the app's language.
- AI only when you ask: a phrase opens on what Card → Opening says (the offline translation by default; an AI choice
  there asks on every opening), Offline comes before AI in Translate, and a text without an offline translation opens
  on Dictionary. AI → Modules: Translation, Analysis, Context — a module with nothing ticked has no tab; ✎ edits each
  part's prompt. AI is told the text's language when the packs know it.
- Offline translation Off is a method of its own.
- Lists: a row opens by the › at its end; its text is selected like any other.
- Translation method: downloaded models stay when you switch the method (switching back downloads nothing); the
  list under the methods shows them with their size, ✕ removes one.
- A word in word by word opens as a card of its own: its header, its ☆; ← comes back to the phrase.
- Nothing runs for what is switched off: hidden AI tabs send no requests (Translate by AI asks only for the
  translation), offline translation that is off does not start, an AI model starts only when its tab opens, and
  switched-off dictionaries are not indexed.
- Card → Opening lists only what can open now (Analysis · AI and Context · AI only with their module on, the offline
  translation only with a method and its models); a choice that is gone falls back to the offline translation or the
  dictionary.
- Under an article, a section row shows two lines; › opens the whole list. Section lists and Notes turn pages on
  top, like the dictionaries: ◀ the title and "21–40 of 125" ▶, or a swipe.
- Help rewritten: short items per topic; the selection menu and the card's icons each with its icon; translation
  methods one by one; what goes to the network (AI, downloads, the update check); Notes, its backups and copies; the App
  page. The button says where it goes ("Go to: Card → Opening").
- Translations of the app reviewed in all eight languages: one term per thing, the settings named as they are on screen.
- Card → Appearance → Turning: by pages — a swipe up or down turns a whole page, starting at a whole line (on some
  readers scrolling redraws the whole screen when it stops); the line over the icons shows the pages, the open one thick.
- Show the English (Languages → Translation, Fast · Mozilla): the English step of a translation through English,
  smaller, under it.
- A copy of the notes, the history and the AI answers is made each day in InkPeek/backup; the last five are kept.
- Under a word's header no longer a word of another book language ("hausen" under "das Haus"): the dictionaries that
  know the word are in the Dictionary tab.
- Holding ✕ in the card opens InkPeek: its search field, the settings.
- Translate has "AI" in its corner when it holds the AI translation.
- One AI icon in the card instead of two: Analysis and Context are its tabs, as Translate holds Offline and AI; with one
  module on, no tabs; with none, no icon.
- A long header (a phrase, a passage) shows its first lines with "…" and is not scrolled inside; a tap opens the whole
  text in its place, the page under it moving down, to select from there; ▲ under it or Back closes it.
- A double tap in the card's header selects a word (an e-ink double tap often arrives as three, and the third took the
  whole header).
- A capitalised word at a sentence's start is first its own word: *Verdammt* → verdammt, *Fertig* → fertig (not the
  verbs verdammen, fertigen).
- Notes are safer: a damaged notes file is put aside (inkpeek.db.corrupt-…), not deleted; notes made before file
  access was allowed are added to the shared file, not left behind; a cut-short pack update keeps the old version.
- Fixed: two offline translations at once (a card and the speed test) could hang; the speed test ran on every visit to
  the settings; a word's look was counted again when the card came back (←, a new theme).
- Fixed: an AI Opening without AI (no network, no key) opens the offline translation; ← from a section of a full
  article keeps ◀ ▶ there, ← to word by word keeps its scroll; ✕ in the card's Notes clears ★ of a word saved as its
  base form; AI → Connection shows the answer language just changed; an AI tab is dimmed only when that tab cannot answer.
- Fixed: the download dialog could stay at Cancel / Hide without saying it was done.

## 0.7 — 2026-10-23
- Word by word names a German verb written apart first: «Ich mache die Tür zu» → *mache … zu: zumachen*. Found by the
  packs' data (the verb's tables write it apart); a particle after its clause's end is not taken.
- ☆ saves a word as its base form: *andere* and *ander* are one note; *das Haus* is the word *Haus*.
- Under the card's header: how common the word is (among the 1,000 / 5,000 / 20,000 most frequent) and how often you
  looked it up, in any of its forms.
- Notes: Export and Import of everything at once (saved words and phrases, the history, AI answers) as one file in
  Download/InkPeek; an import adds what the device does not have. The list's own export is now TSV.
- Lists look alike: a thin line between the dictionaries of a word and between notes.
- German articles are described by their own table: *die* — article der: f. nom./acc., pl. nom./acc. (it showed
  der's masculine meaning before).
- Word by word is ready when its tab opens: a phrase's card works it out from the start.
- Ukrainian → Russian is no longer offered: a pair without English is published only from 60 % of the frequent
  words (it had 43 %); Ukrainian → English stays.

## 0.6 — 2026-10-23
- Offline translation method for all pairs (Languages → InkPeek → Translation method): Mozilla (fast, through English
  between two other languages), OPUS-MT (direct between two languages, no English in the middle) or the Hy-MT2 AI
  model (best quality, needs 6 GB of memory and a newer processor). The app downloads what your pairs need; a method
  this device cannot run is dimmed with the reason; after the download it shows the speed on this device.
- Under a pack's article: related words (anmachen, zumachen…; make up…), synonyms and antonyms, expressions and
  proverbs, forms with pronunciation and the word's origin — each a row, a tap opens the list, frequent words first,
  page by page, a tap on a word looks it up. Which ones: Languages → Article (was Help).
- Word by word: the same list style.
- Settings tabs fit on one line in every language (Languages → Other).
- New book languages: Ukrainian (into English and Russian), Czech, Bulgarian, Finnish, Hungarian, Swedish, Danish
  and Romanian (into English); Italian, Portuguese and Dutch into Russian.
- Dictionary first lines keep a word's main meaning where Wiktionary splits it into sub-senses (Swedish bok — book).
- The packs page labels each pair: full, basic or experimental, with the share of the 5,000 most frequent words its
  dictionary knows.
- AI → Answers (was Help): what Analysis and Context ask for — grammar, words, related words, synonyms, explanation,
  examples, expressions, origin; the explanations below.
- Look up from any text in the card: select a word in an article or an answer, 📖 opens it, ← returns to where the
  card was: its tab, the open article or list, the scroll.
- Export of Notes (words, phrases or the history) as a TSV file for Anki or a spreadsheet, with Share.
- The page behind the card is no longer dimmed (a grey layer on e-ink); Card → Appearance → Dim the page brings it back.

## 0.5 — 2026-10-21
- Copy, share or search the web: hold a line of the dictionary list, word by word, Notes or the history (in the card
  and in settings) — its text is selected, the handles narrow or widen it — or select in a translation, an article,
  an AI answer or a header (double tap: a word, triple tap: the paragraph). A small menu of icons opens over it; a tap
  beside it closes it.
- The version in the settings header, with a link when a newer one is out; About: what InkPeek is, the version,
  "Check now", a daily check you can turn off, GitHub and the license.
- Updates download inside the app with progress and Cancel, then Android's installer opens.
- Downloads of packs and dictionaries: one at a time, in a dialog with progress, Cancel and Hide; leaving the page does
  not stop them.
- A dictionary already in the folder is not added again (downloaded or imported twice); the download page marks the
  ones you have.
- Dictionary order: packs and other dictionaries in one list, in the order you want (Card → Main).
- The dictionary in the card as short lines or as full articles, ◀ ▶ or a swipe between dictionaries (Card → Main).
- Card → Window is now Card → Appearance (size, position, text, font).
- Articles are black and white: a dictionary's own colors (WikDict's green grammar, grey IPA) are removed.
- Rows you can select (dictionary lines, Notes, the history) open on the first tap again, not the second.
- Back and page arrows as icons; "→" drawn in the middle of the line.
- Notes and the history show each entry's line in the app's language when there is one (a saved line keeps its
  language).
- Triple tap on the card's header selects it with the menu; a tap beside a selection in the card closes it.
- A dictionary replaced in its folder by a new edition (or an index cut short) gets a new index; two screens never
  build one at the same time.
- Language packs: a cancelled or failed download leaves nothing behind; a pair left half-way by an older version is
  not shown as installed and can be finished.
- Translate by AI failing (network, key) shows the word-by-word gloss under a phrase and asks again next time.
- An update confirmed while InkPeek was in the background opens the installer when settings open.
- The card's font (Card → Appearance → Font): a page with a sample, Android's fonts that have your letters, and your
  own .ttf / .otf from `fonts/`, `koreader/fonts` or a file; bold and italic files of the family are used with it.
- Dialogs and messages follow the theme too (Boox drew Android's own white).
- Dark theme for the whole app, settings too (Card → Main → Theme).
- Notes in the card: 50 per page, like in settings.
- Card → Icons: which icons the card shows on top, what each one does below.
- Settings sections in the order of setting up: Languages, Card, AI, Notes.
- "→" in AI answers and offline translations drawn in the middle of the line; dimmed buttons (the first page's ◀)
  easier to see.

## 0.4 — 2026-10-21
- Other dictionaries: any StarDict dictionary (KOReader's format) — download from WikDict, Wiktionary (xxyzz) or
  FreeDict, import files or archives, or use one folder for all of them (KOReader's works as it is).
- The card's look: height by content (a small card), width, position (top, centre, bottom, or where the reader asks —
  FBReader and Librera send it), text size, light / dark / as the system.
- What the card takes from the language packs: words, grammar, offline translation — each on or off.
- AI is optional: "Off" first in its list; a fresh install starts without AI. Prompts can be edited.
- Translate shows only what can work: Offline with a pack, AI with a provider; and names the pack you need.
- Settings in one style, three tabs per section with Help; Notes (formerly My words) 50 per page; every delete asks.
- Librera tested; safer deletes (only a dictionary's own files).

## 0.3 — 2026-10-21
- Language packs from InkPeek's own release: a dictionary built from Wiktionary, grammar (gender, plural, verb forms)
  and Mozilla's offline translation, run on the device; 20 language pairs.
- Offline translation of phrases and passages, word by word for every sentence.
- The card: a header with the word's grammar, an icon bar, Analysis and Context by AI.
- Saved words and phrases, the history, answers kept for offline reading.
- The app in 8 languages: English, Русский, Deutsch, Français, Español, Italiano, Português, Polski.

## 0.2 — 2026-10-11
- AI tabs (Claude, OpenAI, OpenRouter, any OpenAI-compatible server) with answers in your language.
- Offline word-by-word gloss from local dictionaries; clear errors when there is no network or key.
- Signed release APKs; setup for FBReader and KOReader.

## 0.1 — 2026-10-11
- The pop-up card over the page: StarDict dictionaries with their own index, import and a catalog; AI actions.
