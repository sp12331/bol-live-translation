# Bol Android app

Native Android app for Bol (Kotlin). The website in `outputs/` is separate and unchanged.
Plan and decisions: see `PROJECT_MEMORY.md` → "Android app direction".

## Get a test build on your phone

1. On the phone, open GitHub → this repo → **Releases** (right side of the repo page).
2. Open the newest **Bol Android test build N** and tap `bol-build-N.apk`.
3. Android asks to allow installing apps from your browser — allow it once, then tap **Install**.
4. If install fails because an older Bol test build is there, uninstall the old Bol first.

Every change pushed to `android/` builds a new APK automatically (GitHub → **Actions** → "Android APK").

## Current build: step 2 of Milestone 1 — listening

What it does: **Start session** listens for Hindi and shows the words on screen as you speak.
A 4-second pause (or **Next speaker**) ends the turn, saves it under **Earlier**, and Bol
starts listening for Telugu — then back to Hindi. Works with the screen locked.
Notification has **Stop** and **Next speaker**.

What it does **not** do yet: translate or speak (steps 3 and 4).

Step 1 (session start/stop, lock screen, Stop from notification) passed on the founder's phone on 2026-10-31.

### Step 2 checks

| # | Do this | Pass if |
|---|---------|---------|
| L1 | Start session, say a Hindi sentence | Hindi words appear on screen while you speak |
| L2 | Stay silent 4 seconds | The sentence moves under **Earlier** as "Hindi: …"; screen says "Listening for Telugu" |
| L3 | Someone says a Telugu sentence (or ChatGPT voice), then 4 s silence | Telugu text appears, then moves to Earlier; back to Hindi |
| L4 | Say 2 sentences with a short pause between | Both end up in the same turn |
| L5 | Tap **Next speaker** mid-turn | Turn ends at once and the language flips |
| L6 | Lock the screen, speak 2 turns, unlock | Both turns are in Earlier |
| L7 | Turn on airplane mode while running | Message that listening needs internet; Stop still works |

Note anything odd: beeps each time it restarts, words cut off, long delays, wrong language.

## Code map

| File | What it does |
|------|--------------|
| `app/src/main/java/com/bol/app/MainActivity.kt` | The screen and permission requests |
| `app/src/main/java/com/bol/app/SessionService.kt` | The session: microphone foreground service, turns and language flipping, notification |
| `app/src/main/java/com/bol/app/Listener.kt` | Android speech recognizer, one phrase at a time, restarts itself |
| `app/src/main/java/com/bol/app/SessionState.kt` | Keeps the screen's button in sync with the session |
| `app/src/main/AndroidManifest.xml` | Permissions and the service declaration |
