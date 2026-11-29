# File-dating

An open-source, strictly offline Android storage cleaner with Tinder-style swipe mechanics.

## Privacy Guarantee
- **Zero network access:** `android.permission.INTERNET` and `android.permission.ACCESS_NETWORK_STATE` are explicitly stripped from the merged manifest (`tools:node="remove"`).
- **100% on-device:** All scanning, media previews, video playback, and keep-history tracking happen locally on your device.

## Features
- **Four Categories:**
  - **Photos** (`MediaStore.Images`)
  - **Videos** (`MediaStore.Video` with muted looping preview on the top card)
  - **Files** (Downloads, Documents, and files > 5 MB excluding `Android/`, hidden `.` paths, and media)
  - **Apps** (User-installed apps with real APK + data + cache size and last-used date)
- **Swipe Gestures:**
  - **Swipe Right (Keep):** Hides the item for 14 days (configurable reset at any time).
  - **Swipe Left (Queue for Deletion):** Adds the item to a reviewable deletion queue without immediate deletion.
  - **Swipe Up (Details):** Opens extended metadata (EXIF, full path, package stats, or full video player with sound & scrubbing).
  - **Undo:** Instantly restores the last swiped card.
- **Safe Batch Deletion:**
  - **Photos & Videos** move to the Android system trash (`MediaStore.createTrashRequest`).
  - **Files** show an explicit permanent-deletion warning before removal.
  - **Apps** trigger the standard Android system uninstaller sequentially.

## Tech Stack
- **Language & UI:** Kotlin, Jetpack Compose, Material 3 (Dark theme by default + Dynamic Color)
- **Media:** Coil 3 (`coil-compose`, `coil-video`), AndroidX Media3 (`ExoPlayer`)
- **Architecture:** Single-responsibility modular packages, manual DI (`AppContainer`), lightweight `SQLiteOpenHelper` storage (no KSP/Hilt/Room)
- **Target:** Android 11+ (`minSdk = 30`, `compileSdk = 37`)

## Build
```bash
./gradlew assembleDebug
```
