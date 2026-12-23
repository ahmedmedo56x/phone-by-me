# Phone by me (com.phoneby.me)

An iOS-inspired Android phone app built with Kotlin + Jetpack Compose (Material 3).

## Features (v0.1 foundation)
- Calls screen: header (Edit / Calls / Filter), Favorites grid, Recent Calls list, segmented filter (All/Missed/Incoming/Outgoing/Unknown)
- Contacts screen: search field, alphabetical contact list
- Keypad screen: 3x4 keypad (1-9, *, 0, #), call action, delete/clear
- Search screen: global search across contacts, recent calls, and numbers
- Settings screen: grouped categories (General, Appearance, Calls, Incoming Calls, Contacts, Notifications, Privacy & Permissions, Blocked Contacts, About) with functional toggles and theme switch
- Light/Dark theme support (Appearance > Theme)

## Build
```bash
./gradlew assembleRelease
```
The release APK is signed with the debug keystore for easy installation (sideload).

## Release workflow
Pushing to `main` builds the APK and publishes a GitHub Release `v<version>` with the asset `phone-by-me-<version>.apk`. Each new release replaces previous releases.

## Versioning
Version is stored in `VERSION`. Bump with:
```bash
./scripts/bump-version.sh 0.2
```
