# Floating Apps Studio

A native Android multitasking launcher starter built with Kotlin and Jetpack Compose.

## Included
- Lists launcher-visible apps installed on the device.
- Launches selected apps using Android's standard app-launch mechanism.
- Requests the Android **Display over other apps** permission.
- Opens custom floating Notes and Calculator-style mini windows.
- Supports multiple overlay windows and dragging them by their title bars.
- GitHub Actions workflow builds a debug APK automatically.

## Android platform limitation
This app does not embed arbitrary third-party apps inside its own floating windows. Android does not provide a general public API for that. Installed apps launch normally. Some Android devices offer system-level freeform windows, depending on Android version, manufacturer, and device settings. The custom mini-app windows are drawn by this app.

## Build from GitHub on a phone
1. Open the repository's **Actions** tab.
2. Open the latest **Build Android APK** run.
3. Wait for the build to finish successfully.
4. In **Artifacts**, download the artifact named FloatingAppsStudio-debug-apk.
5. Extract the downloaded ZIP and install app-debug.apk on your Android device.
6. If Android asks, allow your browser or file manager to install this APK. Only install builds you trust.

The workflow uses JDK 17, Gradle 8.9, Android SDK 35, and builds the debug APK.

## Local build
Open the project in Android Studio, use JDK 17, let Gradle sync, then run the app on an Android device. Minimum supported Android API: 26.

## Planned improvements
- Real calculator expression evaluation and saved notes.
- Resize handles, minimize/restore dock, opacity and snap layouts.
- A foreground-service notification and improved lifecycle handling.
- App icons and launch shortcuts.
- Device testing across Android versions and manufacturers.
