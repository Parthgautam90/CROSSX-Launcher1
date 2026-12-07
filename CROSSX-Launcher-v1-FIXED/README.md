# CROSSX Launcher v1.0 — corrected source

This is the Android Studio project source. It is not a prebuilt APK.

## Build
- Android Studio with JDK 17
- Android Gradle Plugin 8.6.1
- Gradle 8.7 (configured in `gradle/wrapper/gradle-wrapper.properties`)
- Android SDK Platform 35

Open this folder in Android Studio and sync Gradle. If the wrapper distribution download times out, retry on a stable connection or configure Android Studio to use a locally installed Gradle 8.7 distribution.

Build APK: Build > Build Bundle(s) / APK(s) > Build APK(s).
APK output: `app/build/outputs/apk/debug/app-debug.apk`.

Features: dark CROSSX home, live clock/date, first four installed apps, searchable app drawer.
This is a launcher app, not Android SystemUI or a complete ROM. Test as a normal APK before any ROM integration.
