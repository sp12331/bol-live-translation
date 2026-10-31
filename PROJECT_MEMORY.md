# Bol Project Memory

Read this file before making project decisions or changing code. It records the latest agreed direction and current state. Add dated entries when the founder shares a new decision, requirement, test result, or important change. Keep older decisions in the log unless they have been explicitly superseded; mark superseded items clearly.

## Current direction

- Product name: **Bol** (working name).
- Goal: help people communicate across language barriers through spoken, visible translations.
- Core use case: one person installs Bol; when the founder's Telugu-speaking girlfriend talks, Bol should help him understand her in Hindi through his earbuds in near-real time, then let him reply in Hindi with Telugu speech heard by her. The other person should not need to install an app. Prioritize a dedicated listening mode and natural back-and-forth, not only manual phrase translation.
- Initial problem context: a Hindi speaker in Bengaluru feels anxious speaking with people who prefer another language.
- First experiment: a website where a person speaks a phrase, sees speech recognition text and its translation, and hears the translation in a standard device voice.
- Initial test pair: Hindi → English.
- Language options being explored: English, Hindi, Telugu, Kannada, Tamil, Bengali.
- Conversation model for early versions: turn-by-turn phrases, not simultaneous overlapping conversation.
- Longer-term path: improve web experience → mobile app → verified on-device offline processing → optional hardware only if users show a need.
- The founder is new to coding and prefers simple, beginner-friendly explanations.
- The founder plans to use Claude for coding reinforcement and Codex for review and product improvement ideas. Claude and Codex do not communicate directly; the founder carries results between them.

## Android app direction (agreed 2026-10-31)

- Next product phase: a native Android app MVP. Plan: https://claude.ai/artifact/MzeKdYAtu4bgpSegaaEnbv (private Claude doc).
- Android app lives in a new `android/` folder of this repo, written in Kotlin. The website in `outputs/` stays live and unchanged as the demo and testing tool.
- Target conversation: only one person needs Bol installed; the phone's built-in mic hears both people; the user's language (Hindi) plays in Bluetooth earbuds; the other person's language (Telugu) plays from the phone loudspeaker; conversation mode flips after each turn; the session is started from the app screen, keeps running with the screen locked as a microphone foreground service, and is stopped from the app or the notification.

## Current project status

- Private GitHub repo: https://github.com/sp12331/bol-live-translation
- Website prototype: `outputs/index.html`
- Project brief for Claude: `outputs/CLAUDE_PROJECT_BRIEF.md`
- Local README: `README.md`
- Current demo uses browser speech recognition, MyMemory online translation, and browser/device speech synthesis.
- Collaborator invite to `arpanghosh057-cloud` was sent and was awaiting acceptance at last check.
- Current hosted test link: https://bol-live-translation-outputs.vercel.app
- Current hosted version: Prototype 08 (type-to-translate box).
- Current hosted demo uses browser speech recognition, Google Translate's free endpoint with MyMemory backup, and browser/device speech synthesis.
- The demo is deployed at the test link above.

## Important limitations and known problems

- The prototype is online-dependent; it is not private or offline. Translation text is sent to a third-party service. Speech recognition behavior can also depend on the browser/device.
- Recognition, translation quality, and speech voice availability vary by language and device. Do not claim support is reliable without testing.
- Some translations were inaccurate and one result included unrelated writing systems. The page has a basic unexpected-script check, but that cannot verify meaning.
- Spoken translation playback and conversation-mode behavior still need device/browser testing.
- Very short recognition fragments can translate poorly because they lack context.
- The prototype is an experiment, not a dependable interpreter for important conversations.

## Working agreement for future changes

- When the founder tells Codex about a new project decision, requirement, tested behavior, bug, or meaningful code change, update this file in the GitHub repo and keep a local mirror where available.
- Claude should read this file before changing code, then read the relevant source files.
- Record dates for new log entries. Separate confirmed test results from assumptions and ideas.
- Never store secrets, credentials, or sensitive conversation examples here.
- Be explicit about online processing, privacy, and limitations. Never place provider keys in browser code.
- Keep the first milestone focused: speak a phrase → see recognized text → see translation → hear the translation.
- Do not start hardware work until the software experience has evidence of user value.

## Change log

### 2026-10-31
- Codex reviewed the GitHub release "Bol Android test build 5" (814 KB; app version 0.2, step 2) and its source. GitHub has published the APK. Step 2 now starts Android SpeechRecognizer, displays partial/final Hindi or Telugu text, ends a turn after 4 seconds or Next speaker, and flips the expected language. The README explicitly says it still does not translate or speak; this build is a listening/transcription milestone, not the full translator. Static code review found that partial text is displayed in `Snapshot.current` but `finishTurn()` saves only finalized `turnText`; tapping Next speaker before recognition finalizes may discard the visible phrase. Filed GitHub issue #3; this needs phone reproduction. Closed issue #2 because the current step 2 source starts the listener, resolving the step 1 notification mismatch. The L1–L7 phone checks were not run in this environment (no Android runtime/device available).
- Codex checked GitHub Release "Bol Android test build 1" and confirmed the 803 KB APK asset is published. Static review of the APK source and `android/README.md` confirms this is Android step 1 only: screen, permission prompts, session foreground service, and notification Stop action; it does not capture audio, recognize speech, translate, or speak. The notification currently says “Bol is listening” although no audio capture is implemented; consider clarifying that text for this skeleton build. No Android device/emulator or `adb` was available in this environment, so manual checks S1–S6 (install, permissions, lock screen, notification Stop, in-app Stop, denial handling) were not run. APK build/release availability is verified; installed runtime behavior is not yet verified. Opened GitHub issue #2 for the misleading notification label: https://github.com/sp12331/bol-live-translation/issues/2.
- Founder clarified the core user problem: understand a Telugu-speaking girlfriend in Hindi through earbuds as she talks, then reply in Hindi with Telugu speech delivered for her to hear. The other person should not need Bol installed. This implies a dedicated listen mode and deliberate speaker/earbud audio routing in the Android MVP.
- Founder confirmed that the recommended live phone test with Hindi ↔ Telugu conversation and earbuds was also completed and worked very well. Treat this as founder-reported success on the tested setup; broader device/user reliability is not yet established. Next product phase: define and prototype the Android app flow, including user-started background session and reliable Bluetooth audio routing.
- Founder manually confirmed that the Prototype 08 typed T9 conversation test worked as expected. This is a user-reported result; the remaining next validation is live speech and Bluetooth earbud audio on a phone, since the desktop typed test did not verify microphone capture or physical audio routing.
- T9 typed conversation test run on hosted Prototype 08 in desktop Chrome without microphone input, using the Hindi → Bengali pair and conversation mode ON. Typed `भैया, इंदिरानगर चलोगे? कितना लोगे?`; Bol displayed Bengali translation `ভাই, ইন্দিরানগর যাবেন? কত নেবেন?`, reported Bengali voice “Piya” speaking in 0.2s, flipped selectors to Bengali → Hindi, cleared the current boxes, and placed the turn in Earlier with Hindi → Bengali labels.
- Typed Bengali reply `হ্যাঁ ভাই, যাব। তিনশো টাকা লাগবে।`; Bol displayed Hindi translation `हाँ भाई, मैं चलूँगा। इसकी कीमत तीन सौ रुपये होगी.` in Earlier with Bengali → Hindi labels, then flipped selectors back to Hindi → Bengali. Pressing Play translation reported “Speaking in Hindi” (0.8s), matching the last translated turn. The UI reported an available Hindi voice “Lekha”.
- T9 passed for typed translation, voice status/replay, direction flipping, and Earlier labels in this desktop browser check. Limitation: the automation verified the page's playback status, not audible output through physical speakers or earbuds; no microphone recognition was tested.
- Reproduced the core issue #1 scenario in Prototype 08: after each direction flip, previous text is in Earlier with its original pair labels and current boxes are clear; Play replay reports the language of the last translation. Closed GitHub issue #1 as completed after this check: https://github.com/sp12331/bol-live-translation/issues/1.
- Text-only benchmark requested by founder: Prototype 07 has no text-entry field, so typed input cannot exercise Bol's speech-recognition or integrated translation path. I used Google Translate's text interface separately for the same fare question in Hindi → Bengali and Bengali → Hindi. Both results preserved the basic direction/fare meaning; the reverse Hindi phrasing was less polite/informal compared with the Bengali source. This is an external text benchmark only, not an end-to-end Bol test.
- Prototype 07 desktop Chrome check: version label and Earlier conversation list are visible; old turns retain their own direction labels while the current turn has separate blank boxes. Hindi → Bengali showed Bengali voice “Piya”; starting the mic showed listening in Hindi; recognition produced an uncontrolled phrase and Bengali translation, and automatic playback plus replay both reported speaking in Bengali. This was not a controlled phrase test, so Hindi → Bengali translation accuracy and automatic conversation-mode flipping remain unverified.
- Prototype 07 manual direction switch to Bengali → Hindi updated the language labels and reported Hindi voice “Lekha”; mic listening started in Bengali. No controlled phrase was spoken for this direction.
- At the time of the Prototype 07 check, the stale-label/replay mismatch appeared fixed but auto-flip was still unverified, so issue #1 remained open. **Superseded by the 2026-10-31 Prototype 08 T9 typed conversation check** recorded above; issue #1 was closed after the controlled typed auto-flip and replay scenario passed.
- Agreed to use a website first and start with Hindi-to-English for testing.
- Agreed to begin with an online prototype and gradually work toward offline processing.
- Expanded language exploration to English, Hindi, Telugu, Kannada, Tamil, and Bengali.
- Added phrase-level voice playback, a replay control, and basic handling for missing speech voices and obviously unrelated scripts. These changes have not been fully tested across browsers/devices.
- Created the private GitHub repository and sent a collaborator invitation to `arpanghosh057-cloud`.
- Created this shared memory file so Claude can read the current direction and context.
- Founder supplied a Prototype 06 QA checklist covering one-turn translation, longer turns, conversation mode, repeated turns, language coverage, stop, clear/swap, noise, and translation quality. Full phone testing is still outstanding.
- Codex browser check on desktop Chrome: hosted Prototype 06 loaded; English and Hindi device voices were reported available; mic listening state activated; Clear erased the displayed text; swapping languages changed the selectors. This did not verify recognition against a controlled spoken test phrase or judge translation quality.
- Follow-up desktop Chrome checks: Hindi → Bengali showed Bengali speech voice “Piya” and entered listening; Bengali → Hindi showed Hindi speech voice “Lekha” and entered listening. During the Bengali → Hindi check, the page recognized an uncontrolled Bengali phrase and displayed a Hindi translation; Chrome showed audio playing. This was not a controlled phrase test, so recognition and translation quality remain unverified for both directions.
- Filed a GitHub bug for the observed conversation-mode stale-result problem: https://github.com/sp12331/bol-live-translation/issues/1.
- Observed a likely conversation-mode UI bug: after the translation direction flipped, the prior turn's text remained visible under the newly selected target-language label. Pressing replay reported speaking in English while the interface showed Hindi as the target. This is consistent with stale prior-turn content/target after auto-swap, but needs reproduction with a controlled phrase before considering the recognition/translation result itself validated.
- Claude (Prototype 07): fixed the conversation-mode stale-turn bug reported above. When languages flip, the finished turn now moves into an "Earlier" list labelled with its own languages, and both boxes clear for the next speaker. Play always replays the last translation in that translation's language. Clear also wipes the list. Verified only in simulated tests (41 passing); still needs a real phone test.
- Claude (Prototype 06, for the record): translation now uses Google Translate's free unofficial web endpoint (no key) with MyMemory as backup; a turn ends after 4 seconds of silence; "Conversation mode" (on by default) flips languages after each spoken turn. Added TESTING.md (ChatGPT-assisted test kit) and Idea/Bug issue templates.
- Claude (Prototype 08): added a type-to-translate box (requested after the QA note that Bol had no text input). A typed sentence is one complete turn: translated immediately (no 4s pause), spoken, and in conversation mode the languages flip and the turn moves to "Earlier" — even with the mic off. This lets testers verify translation, playback and the issue #1 auto-flip with exact, repeatable phrases. Simulated tests: 51 passing; needs a real-device check.
- DECISION (founder agreed, 2026-10-31): build a native Android app in `android/` in this repo; the website stays unchanged.
- DECISION: Android Milestone 1 uses Android SpeechRecognizer (listening), Google ML Kit on-device translation (translating) and Android TextToSpeech (speaking). The website's unofficial Google Translate web endpoint will not be used in the app. Founder accepts that ML Kit translation may be rougher than the website's; Milestone 2 compares it with a cloud translator.
- DECISION: audio design for Milestone 1: phone's built-in mic for both people; Hindi translation to Bluetooth earbuds; Telugu translation to the phone loudspeaker; both to the loudspeaker when no earbuds. Whether a phone allows loudspeaker output while earbuds are connected is the main open risk, tested in check A3.
- DECISION: test builds are installed by downloading an APK built by GitHub Actions (no Play Store yet).
- DECISION: Milestone 1 acceptance checks are A1–A10 in the plan doc (install/models, notification, Telugu to speaker, Hindi to earbuds, five turns, screen locked, Stop from lock screen, earbuds disconnected, airplane mode, 15-minute locked session).
- Open: test phone brand, model and Android version — founder to provide.
- Claude (Android step 1, in progress): empty Android app with the session screen and a microphone foreground-service notification with Stop, plus the GitHub APK build. No listening, translation or speech yet.
- Android step 1 result (founder-reported, 2026-10-31): test build 1 installed and opened on the founder's Android phone; Start session turned the button to Stop and showed the "Bol is listening" notification; the notification stayed with the screen locked; Stop from the notification ended the session. Phone brand/model/Android version still not recorded.
- Claude (Android step 2, built): listening added. Android SpeechRecognizer, one phrase at a time with self-restart; live text on screen; a 4-second pause or "Next speaker" ends a turn and flips Hindi ↔ Telugu; Earlier list; Next speaker also on the notification. Added a <queries> entry so Android 11+ can find the recognition service. Test builds are now signed with a shared TEST-ONLY key (android/debug.keystore) so later builds install as updates; build 1 must be uninstalled once. GitHub Actions run #5 = "Bol Android test build 5" (runs 2–4 were intermediate commits of the same change). Not yet tested on a phone; checks L1–L7 in android/README.md. No translation or speech yet.
- Android step 2 result (founder-reported, 2026-10-31): listening works on the founder's phone (founder said all three checks happen: live text, turn ends after the pause, language flips). Not every L1–L7 check was reported separately.
- Claude (Android step 3, built): translation added. Each finished turn is translated on the phone with ML Kit (Hindi ↔ Telugu); models download once on first Start (Wi-Fi or mobile data), then should work offline. Screen shows "Last turn in <language>" and the Earlier list shows text + translation. Added INTERNET permission. GitHub Actions run #9 = "Bol Android test build 9" (runs 6–8 were intermediate commits of the same change); installs as an update over build 5. Not yet tested on a phone; checks T1–T5 in android/README.md. ML Kit quality vs the website not yet compared. No speech output yet (step 4).
