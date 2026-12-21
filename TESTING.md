# Testing Bol with ChatGPT

**Test link:** https://bol-live-translation-outputs.vercel.app
Open it in **Chrome** (Android phone or laptop). The version number is at the bottom of the page — always note it.

**Three roles**
- 📱 **Phone** runs Bol.
- 🧑 **You** run the test cases below and note what happened.
- 🤖 **ChatGPT** (1) plays "the other person" in Voice mode, (2) judges translation quality, (3) turns your notes into GitHub issues.

---

## Step 1 — Set up ChatGPT

Start a **new ChatGPT chat** and paste this whole block:

```
You are the QA partner for "Bol", an early web prototype for live voice translation between Indian languages (English, Hindi, Telugu, Kannada, Tamil, Bengali). It runs in Chrome: the user speaks, Bol shows what it heard, translates it and reads it aloud. About 0.9 seconds of silence ends a turn. "Conversation mode" flips the two languages after each turn so the other person can reply.

You have 3 jobs.

1) TEST PARTNER. When I say "speak in <language>: <situation>", say ONE short, natural sentence in that language, the way a local person in Bengaluru would say it. Speak clearly at normal speed, then stop and wait. In text, also show the sentence and its English meaning.

2) TRANSLATION JUDGE. When I paste lines in the form
SAID: ... / HEARD: ... / TRANSLATION (<language>): ...
score each from 1 to 5 on (a) RECOGNITION: does HEARD match SAID? and (b) MEANING: is TRANSLATION faithful and natural? Quote the exact wrong words and give the correct version. If you are not sure, say so — don't guess.

3) BUG WRITER. When I describe problems, write ONE GitHub issue per problem, in exactly this format:

### Bug: <short title>
**Version tested** — 
**Device + browser** — 
**Languages** — 
**What I said / did** — 
**What I expected** — 
**What happened** — 
**How often** — every time / sometimes / once
**Severity** — blocker / annoying / minor

For a feature idea instead of a bug, use:

### Idea: <short title>
**Problem** — 
**Who & when** — 
**Idea** — 
**How we'll know it worked** — 
**Size guess** — small / medium / big

Rules: be concrete; never invent results I didn't report; one problem per issue; don't re-report anything in the KNOWN ISSUES list below unless it got worse.

KNOWN ISSUES: (I will paste them next)
```

Then paste the **Known issues** section from the bottom of this file into the same chat.

---

## Step 2 — Run the test cases

Write down for each: ✅ pass / ❌ fail + what happened. Screenshots help a lot.

| # | Test | Steps | Pass if… |
|---|------|-------|----------|
| T1 | One turn | Hindi → English. Start, say one sentence, then stay silent. | Words appear once (no repeats). ~4s after you stop, translation appears and is spoken. Status shows "translated in X s". |
| T2 | Long turn | Say 2–3 sentences with short pauses (under 4s) between them. | All of it is translated **together, once**, after the final 4s pause. |
| T3 | Conversation | Hindi → Bengali, conversation mode ON. You speak, then ChatGPT Voice replies in Bengali (see below). | After your turn, labels flip to Bengali → Hindi. ChatGPT's Bengali is heard and spoken back in Hindi. Then it flips back. |
| T4 | Speed over time | Do 6 turns in a row. Note the "translated in" number each time. | No turn takes over ~3s to translate. Mic is listening again within ~1s after Bol stops speaking. |
| T5 | All languages | For Telugu, Kannada, Tamil, Bengali: pair each with Hindi and with English. | Note the voice line (🔊 found / ⚠ none) and whether speech is recognised correctly. |
| T6 | Stop button | Speak, then press Stop before 4s pass. | Translates immediately; mic turns off. |
| T7 | Clear and ⇄ | Press Clear; then press ⇄. | Clear wipes both boxes. ⇄ swaps the two languages. |
| T8 | Noise | Repeat T1 near traffic, a TV, or other people talking. | Note what breaks. |
| T9 | Typed conversation | Conversation mode ON, Hindi → Bengali. Type a sentence in the ✏️ box and press Translate. Then type a Bengali reply. | Translation appears at once and is spoken. Languages flip after each typed turn. Each finished turn appears under **Earlier** with the right labels (Hindi → Bengali, then Bengali → Hindi). |

**Using ChatGPT as the other person:** open ChatGPT **Voice mode** on a second device (or laptop). Say e.g. *"speak in Bengali: asking an auto driver the fare to Indiranagar"*. Hold the Bol phone near the speaker.

---

## Step 3 — Translation quality set

Say each sentence (Hindi → English, then Hindi → Bengali). Copy what Bol shows and paste into ChatGPT like this.

**Tip:** you can also **type** a sentence in the ✏️ box instead of speaking. That tests translation, voice and conversation mode without speech recognition — useful for exact, repeatable checks. (For typed tests, HEARD = what you typed.)

```
SAID: भैया, इंदिरानगर चलोगे? कितना लोगे?
HEARD: <copy from Bol's left box>
TRANSLATION (English): <copy from Bol's right box>
```

1. भैया, इंदिरानगर चलोगे? कितना लोगे?
2. मीटर से चलो, प्लीज़।
3. यह कितने का है? थोड़ा कम करो।
4. सबसे पास वाला मेट्रो स्टेशन कहाँ है?
5. मुझे कन्नड़ थोड़ी-थोड़ी आती है।
6. मैं कल सुबह दस बजे आऊँगा।
7. पानी का बिल कब तक भरना है?
8. खाना बहुत अच्छा था, धन्यवाद।

Then ask ChatGPT to do the reverse: *"speak in Bengali / Kannada: <same situation>"* and check Bol's Hindi/English output the same way.

---

## Step 4 — Send the feedback

1. Ask ChatGPT: *"Write GitHub issues for all the problems I reported."*
2. On GitHub: repo → **Issues → New issue** → pick **🐛 Bug** or **💡 Idea** → paste one issue → add screenshots → **Create**.
3. Tell Arpan "issues daal diye" — Claude reads the issues and fixes them.

---

## Known issues (as of Prototype 08)

- Translation uses Google Translate's **free, unofficial** web endpoint. It can be rate-limited or stop working; the MyMemory backup is much worse.
- **No real auto language detection.** Conversation mode assumes the two people take turns.
- **Android:** the mic restarts after each phrase (about half a second). Very fast, non-stop speech may drop a word.
- Spoken playback depends on the device's installed voices. Laptops often have no Telugu/Kannada/Tamil/Bengali voice (text still shows).
- **iPhone / Safari not tested.**
- **Not private or offline:** voice audio goes to Google for recognition; text goes to Google Translate.
- Conversation history ("Earlier") lasts only until the page is reloaded or Clear is pressed.
