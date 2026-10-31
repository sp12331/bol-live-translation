# Bol — Project Brief for Claude

Use this document as the working handoff for the Bol project. First read `PROJECT_MEMORY.md` in the repository; it contains the latest decisions and change log. If this brief and the memory disagree, follow the newest dated memory entry. Act as a technical collaborator for the founder. Review the existing project files before proposing or changing code. Keep explanations accessible to a founder who is new to coding.

## Product idea

Bol (working name) is a voice translation product intended to make everyday conversations across languages easier. A person speaks, the product shows what it heard, translates the phrase, and reads the translation aloud. The other person can reply and the user can switch the translation direction.

The initial user problem is the stress of speaking with someone when you do not share a comfortable language. The first intended context is a Hindi speaker in Bengaluru who needs to communicate with local speakers. The first test pair is Hindi to English. The longer-term product could support English, Hindi, Telugu, Kannada, Tamil, and Bengali, followed by other language pairs based on demand and quality.

The product is planned in stages: website prototype, more reliable phrase-by-phrase conversation, mobile app, verified offline processing on the device, and possibly dedicated hardware if user tests show phones are insufficient. The current intention is to use internet services initially and work toward an offline version gradually. Do not call a version offline until it has been verified in airplane mode.

## Current project

The current prototype is a single-page website at `outputs/index.html`. The project notes are in `README.md`. A private GitHub repository exists at `https://github.com/sp12331/bol-live-translation` and contains the demo and README. A collaborator invitation was sent to `arpanghosh057-cloud`; it is awaiting acceptance.

The website currently has language selectors for English, Hindi, Telugu, Kannada, Tamil, and Bengali. It uses browser speech recognition, an online MyMemory translation request, and browser/device text-to-speech. It displays recognized speech and translated text, provides a microphone start/stop control, reads translation aloud, and includes a replay button.

This is an early experiment, not a reliable interpreter. Recognition, voice availability, and behavior depend on the browser and device. Translation quality can be poor, especially for short fragments. The demo sends translation text to a third-party online service and is not private or offline. Avoid entering secrets or sensitive conversation content.

## Known issues from manual use

- Some translations have been inaccurate or mixed with unexpected scripts, including Japanese characters. The prototype now rejects some obviously unrelated scripts, but this is only a basic check and cannot judge meaning.
- Speech playback worked once and then later translations appeared as text only. A queued playback change was added, followed by a direct **Play translation** button and a message for missing Hindi voice support. This still needs real browser/device testing.
- Short speech recognition fragments may not contain enough context to translate well.
- Language-specific recognition and synthesized voice support must be checked in each target browser/device. Do not silently assume a suitable voice exists.

## How to collaborate

1. Inspect `outputs/index.html` and `README.md` first. Explain the current flow and identify what is actually implemented.
2. Review the code for the highest-impact issues. Prioritize reliability, translation ordering, playback queue behavior, stale requests, language support detection, clear user feedback, and privacy disclosure.
3. Suggest improvements with a short explanation of user impact and tradeoffs. Separate verified facts from assumptions.
4. Make small, focused code changes only when asked. Avoid adding paid services, accounts, API keys, server infrastructure, or dependencies without first explaining why they are needed and what they cost or expose.
5. Never put provider secrets in browser JavaScript. Be explicit when audio or text is sent to an online service.
6. Do not claim a language pair works until it has been tested. Describe exact manual test steps in beginner-friendly language.
7. Preserve the intended first milestone: speak a phrase, see recognized text, see the translation, and hear it in a standard device voice. Keep turn-taking as the initial conversation model.
8. Do not build hardware yet. First gather evidence that the phone/web experience solves a real problem.

## What to return to the founder

For each review or coding pass, provide:

- What you inspected or changed
- Why the change matters to a user
- How to try it, step by step, without assuming coding experience
- What remains uncertain or unsupported
- Your next three product or engineering improvement ideas, ranked by impact

When practical, return a patch or changed project files rather than only describing code. Do not claim to have committed, deployed, or tested something unless you actually did so.

## Founder pitch in one paragraph

Bol is an early voice-translation product for people who feel stress when they need to speak across a language barrier. It turns spoken phrases into visible and spoken translations, starting with a simple Hindi-to-English website test. The team will validate phrase-by-phrase conversation first, improve quality and device compatibility next, then move to mobile and test on-device offline processing. Hardware is a later option only if user feedback proves it is needed. The first goal is to make a real conversation feel easier; the long-term goal is to make that help available across more languages, including when the user has no internet connection.
