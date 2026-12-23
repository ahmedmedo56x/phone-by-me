# Phone by me

A native Android phone application built with Kotlin and Jetpack Compose, inspired by iOS call/contacts design while using real Android platform APIs.

- Package: `com.phoneby.me`
- Min SDK: 24 · Target SDK: 34 · Compile SDK: 36
- Language: Kotlin · UI: Jetpack Compose · Storage: DataStore + Room + Android Contacts/CallLog providers

## Features

- **Calls**: favorites grid, real CallLog history with contact matching, quick redial, segmented filters (All/Missed/Incoming/Outgoing/Unknown), call details, delete/copy/share/block actions, missed-call notifications.
- **Contacts**: real ContactsContract directory, alphabetical grouping and right-edge index, search, add/edit/delete contacts, favorites, photos, multiple phone numbers, emails, organization, address, birthday, notes, contact profile screen.
- **Keypad**: 3×4 circular keypad, T9 contact suggestions, backspace and long-press clear, copy/paste, international numbers, confirmed outgoing calls.
- **Search**: instant local search across contacts, recent calls, and phone numbers; recent searches persisted in Room.
- **Call experience**: Telecom `CallScreeningService` for blocked-number rejection and full-screen incoming presentation, `InCallService` for active-call controls (mute, DTMF keypad, speaker, hold, end call), default dialer role request.
- **Settings**: 9 grouped categories with working, persisted options, Light/Dark/System themes, accent colors, font scale, English/Arabic localization with RTL, blocked numbers manager, permission dashboard, About screen.
- **Responsive**: centered content with maximum width on tablets, portrait and landscape support.

## Build

```bash
./gradlew assembleRelease
```

Output: `app/build/outputs/apk/release/app-release.apk`

## Privacy Policy

Phone by me stores preferences locally using DataStore, recent searches in a local Room database, and blocked numbers in local app storage. Contacts and call history are read from Android's native providers and are never uploaded to any server. No analytics or advertising SDKs are included.

## Terms of Use

This application is provided as-is for personal use. Call blocking, screening, and active call controls depend on Android platform support and on granting the default dialer role and required permissions.

## Open Source Licenses

This project uses AndroidX, Jetpack Compose, Kotlin Coroutines, Room, and DataStore under the Apache License 2.0.

## Releases

Every push to `main` builds the APK via GitHub Actions, deletes previous releases, and publishes a single release `v<VERSION>` containing `phone-by-me-<VERSION>.apk`. The version is stored in `VERSION`; bump with `./scripts/bump-version.sh <version>`.
