# FINDORA Launcher MVP 0.1

A native Android launcher-style home application built with Kotlin, Jetpack Compose and Material 3.

## Included
- Android HOME/DEFAULT intent filter so Android can offer FINDORA as a Home app.
- Search installed launchable apps by label or package name.
- Launch matching apps.
- Quick settings shortcuts for Wi-Fi, Bluetooth, Display, Battery, Storage and Apps.
- Web search shortcut.
- Dark Material 3 interface.
- GitHub Actions workflow to build a debug APK in the cloud without Android Studio on your phone.

## Build an APK without Android Studio
1. Create a GitHub repository.
2. Upload the contents of this project to the repository root.
3. Open the repository's Actions tab.
4. Run **Build FINDORA APK** (or push to `main`).
5. Open the completed workflow run and download the `findora-launcher-debug-apk` artifact.
6. Extract the artifact ZIP and install `app-debug.apk` on Android.

GitHub account and internet access are required for this cloud-build route. You do not need Android Studio locally.

## Set FINDORA as your Home app
After installing the APK, open Android Settings > Apps > Default apps > Home app (wording differs by manufacturer), then select FINDORA. You can switch back to your previous launcher from the same screen.

## Current scope and limitations
- This is a launcher MVP, not a privileged system app.
- It searches and launches apps visible through Android's launcher activity query.
- Quick setting cards open Android settings screens; they do not toggle protected system settings directly.
- It does not yet include widgets, voice search, file indexing, deep links or advanced natural-language search.
- Some OEM settings screens and default Home app menu labels vary.
- Source project is generated but has not been compiled or tested on a physical device in this environment.
