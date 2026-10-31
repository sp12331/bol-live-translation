# Bol Android app

Native Android app for Bol (Kotlin). The website in `outputs/` is separate and unchanged.
Plan and decisions: see `PROJECT_MEMORY.md` → "Android app direction".

## Get a test build on your phone

1. On the phone, open GitHub → this repo → **Releases** (right side of the repo page).
2. Open the newest **Bol Android test build N** and tap `bol-build-N.apk`.
3. Android asks to allow installing apps from your browser — allow it once, then tap **Install**.
4. If install fails because an older Bol test build is there, uninstall the old Bol first.

Every change pushed to `android/` builds a new APK automatically (GitHub → **Actions** → "Android APK").

## Current build: step 1 of Milestone 1

What it does: one screen (Hindi ↔ Telugu), **Start session** / **Stop**. Starting shows a
"Bol is listening" notification with a **Stop** button that also works from the lock screen.

What it does **not** do yet: listen, translate or speak.

### Step 1 checks

| # | Do this | Pass if |
|---|---------|---------|
| S1 | Install and open Bol | Screen shows "bol.", Hindi ↔ Telugu and a green **Start session** button |
| S2 | Tap Start session, allow microphone and notifications | Button turns red (**Stop**); notification "Bol is listening" appears; green mic dot may show |
| S3 | Lock the screen for 2 minutes, wake it | Notification still there with **Stop** on the lock screen |
| S4 | Tap **Stop** on the notification | Notification disappears; reopen Bol: button is green again |
| S5 | Start, then tap **Stop** in the app | Same as S4 |
| S6 | Deny the microphone permission | Bol explains why it needs the mic; no crash |

Note the phone model and Android version with the results in `PROJECT_MEMORY.md`.

## Code map

| File | What it does |
|------|--------------|
| `app/src/main/java/com/bol/app/MainActivity.kt` | The screen and permission requests |
| `app/src/main/java/com/bol/app/SessionService.kt` | The session: microphone foreground service + notification with Stop |
| `app/src/main/java/com/bol/app/SessionState.kt` | Keeps the screen's button in sync with the session |
| `app/src/main/AndroidManifest.xml` | Permissions and the service declaration |
