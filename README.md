# Bol — low-latency voice translation for live conversations

**Bol** is an open-source web prototype for two people speaking different Indian languages. Speak a turn, see the recognized words and translation, and let the browser read the translation aloud. The current web demo opens with **Bengali → Hindi** and can switch direction for a reply.

<p align="center">
  <a href="https://bol-live-translation-outputs.vercel.app/">▶ Try Bol in Chrome</a>
  ·
  <a href="https://github.com/sp12331/bol-live-translation">View source on GitHub</a>
</p>

> **Current focus:** the browser experience. Android work is deferred while the web turn-taking and language experience are improved. This is an experimental prototype, not a production interpreter. Recognition quality, voice availability, service response, and latency vary by device, language, accent, and network.

## Try the web app

1. Open the [live demo](https://bol-live-translation-outputs.vercel.app/) in an up-to-date Chrome browser and allow microphone access.
2. The default pair is Bengali → Hindi. Choose another source and target language from the selectors if needed.
3. Press **Start speaking** and speak a natural phrase. Bol waits about **0.9 seconds of silence** before sending the recognized turn for translation. Keep speaking to add words before the pause.
4. With **Read translation aloud** enabled, Bol speaks the result using a voice installed on your device. **Conversation mode** is on by default: after the spoken translation finishes, Bol flips the languages so the other person can reply.
5. You can type a complete sentence and press Enter or **Translate** to try a pair without the microphone. Typed phrases skip the silence wait.

For a conversation partner to hear the translated speech, route playback through the phone speaker or a speaker both people can hear. Ordinary earbuds send audio privately to their wearer, so the other person will not hear that output. Use **Stop** to commit the current spoken turn immediately. Use **Clear** to reset the conversation.

## Web workflow

```mermaid
flowchart LR
  A[Speak Bengali or selected language] --> B[Chrome speech recognition]
  B --> C[Recognized words shown on screen]
  C --> D{About 0.9 s silence?}
  D -->|No, keep talking| B
  D -->|Yes, turn ends| E[Online translation request]
  E --> F[Translation shown beside original]
  F --> G[Optional device text-to-speech]
  G --> H[Conversation mode flips languages]
  H --> I[Other person replies]
```

Bol pauses microphone capture while speaking the translated audio, then resumes listening. This avoids feeding its own voice back into recognition, but makes the current experience **turn-based** rather than simultaneous full-duplex interpreting. You can disable conversation mode and switch directions manually.

## What makes the workflow different

Bol focuses on a hands-free conversation loop: show source and translation together, speak the result, then switch directions for the next speaker. That interaction is the project’s current experiment; it is not a new translation model and it does not outperform Google Translate by a measured benchmark. The web prototype currently relies on Chrome’s speech recognition and Google’s online translation web service, with MyMemory as a fallback. Translation quality and service availability are outside Bol’s control.

## Latency and offline use

The web app uses a **900 ms silence timer** to decide when to submit a turn. This is a configurable end-of-turn pause (`window.BOL_TURN_PAUSE_MS` before the page script loads), not an end-to-end latency guarantee. The full wait also includes Chrome finalizing recognition, network and translation service response, and text-to-speech startup/playback. Typed input bypasses the silence timer. Real-time responsiveness needs to be measured across devices, networks, language pairs, and speaking styles; there is no published benchmark yet.

**The current web app does not work fully offline.** Chrome speech recognition may send audio to Google, and recognized text is sent to the online translation service; MyMemory is a backup. Text-to-speech uses voices installed on the device and may work locally, but it does not make recognition or translation offline. Do not use the demo for sensitive or high-stakes conversations.

## Supported choices and current limits

The selectors offer Bengali, Hindi, English, Telugu, Kannada, and Tamil. These UI options do not guarantee that Chrome supports recognition for every locale or that the device has a matching speech voice. Bol checks for an installed target-language voice and reports when playback will be text-only. Speech recognition runs in Chrome; other browsers may not provide the required Web Speech API.

The translation endpoint used here is an unofficial Google Translate web endpoint. It can be rate-limited or changed without notice. MyMemory is a fallback, not a service-level guarantee. Short fragments, names, accents, and noisy rooms can reduce accuracy. Review the on-screen translation before relying on it.

## Roadmap

1. **Make web turns dependable:** test Bengali ↔ Hindi with varied accents and devices; fix recognition restarts, turn boundaries, translation errors, and voice selection based on reproducible reports.
2. **Measure responsiveness:** record recognition-finalization, translation, and speech-start timing separately, then tune the silence pause without cutting off natural speech.
3. **Improve streaming:** explore showing partial recognized text and safely translating completed clauses so users can get earlier feedback without fragmenting meaning.
4. **Explore offline models:** evaluate compact speech recognition and translation models that can run locally, including quantization and language-pair quality, device memory, battery use, and latency. Offline Bengali speech-to-speech is a future research goal, not a current capability.
5. **Explore a mobile companion:** after the web flow is stable, investigate a phone app that can connect to a lightweight local translation engine and route speech to shared audio or compatible earbuds. Earbud-sized compute and battery constraints need research; no earbud integration is implemented yet.
6. **Revisit Android:** resume the separate Android prototype after the web priorities above.

## Project files

| Path | Purpose |
| --- | --- |
| [outputs/index.html](outputs/index.html) | Self-contained browser app (HTML, CSS, and JavaScript) |
| [TESTING.md](TESTING.md) | Manual test notes for the web prototype |
| [android/](android/) | Deferred experimental Android prototype |

To run the static app locally, serve the `outputs/` directory with any static file server and open it in Chrome. No Bol backend or API key is currently required.

## Privacy and feedback

Chrome speech recognition and the online translation services process conversation data outside this page. Avoid passwords, health details, payment data, or other sensitive information. See the [GitHub issues](https://github.com/sp12331/bol-live-translation/issues) to report a problem. Include the browser/device, source and target languages, steps, approximate timing, and any visible error.

---

Built as an evolving experiment in accessible, natural conversation across languages. Contributions that make web speech turns more accurate, responsive, understandable, and privacy-conscious are welcome.
