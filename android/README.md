# Bol Android app

Native Android app for Bol (Kotlin). The website in `outputs/` is separate and unchanged.
Plan and decisions: see `PROJECT_MEMORY.md` → "Android app direction".

## Get a test build on your phone

1. On the phone, open GitHub → this repo → **Releases** (right side of the repo page).
2. Open the newest **Bol Android test build N** and tap `bol-build-N.apk`.
3. Android asks to allow installing apps from your browser — allow it once, then tap **Install**.
4. If install fails because an older Bol test build is there, uninstall the old Bol first.

Every change pushed to `android/` builds a new APK automatically (GitHub → **Actions** → "Android APK").

## Current build: step 3 of Milestone 1 — listening + translation

What it does: listens (Hindi, then Telugu, flipping after each turn) and, when a turn ends,
shows its translation in a green box and under **Earlier**. Translation runs on the phone
with Google ML Kit; the first session downloads the Hindi and Telugu models (needs internet once).

What it does **not** do yet: speak the translation (step 4: Telugu on the speaker, Hindi in earbuds).

Steps 1 and 2 passed on the founder's phone on 2026-10-31.

### Step 3 checks

| # | Do this | Pass if |
|---|---------|---------|
| T1 | First Start session, on Wi-Fi or mobile data | "Preparing Hindi and Telugu translation…" shows, then disappears |
| T2 | Say a Hindi sentence, wait 4 s | Green box shows the Telugu translation within ~2 s; Earlier shows Hindi → Telugu |
| T3 | Telugu reply, wait 4 s | Green box shows the Hindi translation |
| T4 | Airplane mode after models downloaded | Translation still works; listening says it needs internet (expected) |
| T5 | Compare with the website on the same sentences | Note where ML Kit is clearly worse |

## Code map

| File | What it does |
|------|--------------|
| `app/src/main/java/com/bol/app/MainActivity.kt` | The screen and permission requests |
| `app/src/main/java/com/bol/app/SessionService.kt` | The session: microphone foreground service, turns and language flipping, notification |
| `app/src/main/java/com/bol/app/Translator.kt` | On-device translation with ML Kit; one class so a cloud translator can replace it |
| `app/src/main/java/com/bol/app/Listener.kt` | Android speech recognizer, one phrase at a time, restarts itself |
| `app/src/main/java/com/bol/app/SessionState.kt` | Keeps the screen's button in sync with the session |
| `app/src/main/AndroidManifest.xml` | Permissions and the service declaration |
