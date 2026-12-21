# Bol — live voice translation for Indian languages

**Bol** is an open-source prototype for helping two people understand one another in a live conversation. Speak in one language, see the translation, and hear it read aloud in the browser demo. The project explores a practical question: can translation feel like a natural back-and-forth conversation instead of repeated copy, translate, and play steps?

<p align="center">
  <a href="https://bol-live-translation-outputs.vercel.app/">▶ Try the live browser demo</a>
  ·
  <a href="https://github.com/sp12331/bol-live-translation/releases">Get the Android test build</a>
</p>

> **Project status:** experimental prototype. The browser demo offers six selectable languages. The Android app is an early Hindi ↔ Telugu prototype: it listens and translates to on-screen text, but does not speak the translation yet.

## What Bol is exploring

- **Conversation-first interaction:** capture a spoken turn, show the original and translated text together, then optionally read the translation aloud.
- **Two-way turn taking:** conversation mode switches language direction after each turn, so the other person can reply without manually reconfiguring both sides.
- **Fast feedback:** avoid translating every partial word as a separate request. The browser waits for a short pause to mark the end of a turn, then translates it. Typed phrases can be translated immediately.
- **An on-device translation path:** the Android prototype uses Google ML Kit for Hindi ↔ Telugu translation after its language models are downloaded.

These are product and engineering goals, not claims of measured latency or production-grade translation quality.

## Try the browser demo

1. Open the [Bol live demo](https://bol-live-translation-outputs.vercel.app/) in a recent version of Chrome.
2. Allow microphone access when prompted.
3. Choose the spoken language and the language to translate into.
4. Select **Start speaking** and talk normally. A pause of about **4 seconds** ends the current turn and triggers translation.
5. Turn on **Conversation mode** to switch language direction after each turn. Use **Read translation aloud** or **Play translation** for speech output.
6. To test a phrase without a microphone, type it in the input box and select **Translate** (or press Enter). Typed input is handled immediately.

The browser app is a static HTML page in [outputs/index.html](outputs/index.html); there is no Bol server to install. Speech recognition support and installed voices vary by browser, operating system, and language.

## How a turn moves through Bol

The browser and Android prototypes share the conversation idea, but use different speech and translation paths:

```mermaid
flowchart TD
  subgraph Web[Browser prototype]
    W1[Microphone or typed phrase] --> W2[Browser speech recognition]
    W2 --> W3[Recognized turn]
    W3 --> W4[Online translation service]
    W4 --> W5[Original and translation on screen]
    W5 --> W6[Optional device text to speech]
  end
  subgraph Android[Android prototype]
    A1[Microphone] --> A2[Android speech recognizer]
    A2 --> A3[Recognized Hindi or Telugu turn]
    A3 --> A4[On-device ML Kit translation]
    A4 --> A5[Translation on screen and turn history]
  end
```

## How Bol differs from Google Translate

Bol is an experiment in the **live conversation workflow**: hands-free turn capture, side-by-side original and translated text, automatic language-direction switching, and optional spoken playback. The Android prototype also explores on-device translation after model download.

The browser demo does **not** replace or avoid Google Translate: it currently uses browser speech recognition (Chrome sends audio to Google) and an online Google Translate web service, with MyMemory as a backup. Android translation uses Google ML Kit on the device. The distinction is the interaction and the Android translation path, not a new translation engine.

## Latency: the goal and current behavior

The goal is to minimize the time between a person finishing a turn and the other person seeing or hearing its translation. The current browser prototype waits for roughly four seconds of silence to decide that a turn is complete, then sends the recognized text to an online translation service. Typed phrases skip the silence wait. Actual response time depends on speech recognition, network conditions, service availability, language pair, and device.

There is no published latency benchmark yet. The four-second pause is an end-of-turn setting, not a measured translation time or a guarantee. The Android prototype also uses a pause to end turns; its on-device translation step avoids a translation network request after the models are ready.

## Can Bol work offline?

| Prototype | Offline behavior |
| --- | --- |
| Browser demo | **No.** Speech recognition and translation use online services. |
| Android translation | **Yes, after setup.** The first session needs internet to download the Hindi and Telugu ML Kit models. Translation can then run without a connection. |
| Android speech recognition | **No in the current build.** Listening uses Android SpeechRecognizer and current testing found that it needs internet. |

To check Android translation offline, install the test APK, start a session once while online so the models can download, then enable airplane mode. Translation should still work, while listening is expected to report that it needs internet. This is an offline **translation** path, not a fully offline voice interpreter.

## Languages and prototype status

| Capability | Browser demo | Android app |
| --- | --- | --- |
| Languages | Hindi, English, Telugu, Kannada, Tamil, Bengali | Hindi ↔ Telugu |
| Speech input | Browser speech recognition; support varies by browser and language | Android SpeechRecognizer; internet required in the current build |
| Translation | Online service; quality and availability vary | Google ML Kit on-device after model download |
| Spoken translation | Device text-to-speech when a suitable voice is available | Not implemented yet |
| Turn taking | About four seconds of silence ends a turn; optional automatic direction switch | About four seconds of silence ends a turn; Hindi/Telugu direction switches |

Language options in the UI do not guarantee equal speech-recognition or translation quality for every language pair. Testing across browsers, devices, accents, and real conversations is ongoing.

## Get the Android test build

1. Open [Releases](https://github.com/sp12331/bol-live-translation/releases) on your Android phone.
2. Open the newest **Bol Android test build** and download its APK asset.
3. Allow your browser to install this test app when Android prompts, then install it.
4. Connect to Wi-Fi or mobile data for the first session so the Hindi and Telugu translation models can download.

The APK is a debug test build, not a Play Store release. Each change under android/ triggers the repository workflow to build another test APK. See the [Android-specific guide](android/README.md) for details.

## Repository map

| Path | Purpose |
| --- | --- |
| [outputs/index.html](outputs/index.html) | Self-contained browser prototype (HTML, CSS, and JavaScript) |
| [android/](android/) | Native Android prototype written in Kotlin |
| [android/README.md](android/README.md) | Android setup, test build, current milestone, and checks |
| [TESTING.md](TESTING.md) | Manual browser prototype test notes |

## Privacy and known limitations

- In the browser demo, Chrome speech recognition sends audio to Google. Recognized text is sent to an online translation service; Google Translate is the primary service and MyMemory is a backup.
- Browser speech synthesis uses voices available on the device. Some language voices may not be installed.
- Android translation runs on-device after the language models download, but current speech recognition requires internet. Do not assume the speech-recognition provider keeps audio only on the device.
- Recognition and translation quality vary by language, pair, accent, device, and service. Short or partial phrases can be especially difficult to translate well.
- This is a learning prototype, not a certified interpreter or a dependable tool for medical, legal, emergency, financial, or other high-stakes conversations.

Please avoid speaking passwords, health information, payment details, or other sensitive information into the browser demo.

## Contributing and feedback

Bug reports and focused feature ideas are welcome through [GitHub Issues](https://github.com/sp12331/bol-live-translation/issues). Include:

- the browser or Android device and operating system;
- the source and target languages;
- what you tried and what you expected;
- what happened, including approximate timing and any error message.

For code changes, open a pull request with a concise summary and the checks you ran. See [TESTING.md](TESTING.md) and [android/README.md](android/README.md) for current manual checks.

---

Built as an evolving prototype for more natural, accessible conversations across Indian languages. Contributions that improve accuracy, accessibility, offline support, and measured end-to-end latency are especially useful.
