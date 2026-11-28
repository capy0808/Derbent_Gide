# Derbent Guide — Android

Android WebView wrapper for the Derbent Guide HTML app.

## Build APK

GitHub Actions builds a debug APK on every push to `main`. Open **Actions → Build Android APK**, wait for completion, then download the `DerbentGuide-debug-apk` artifact.

Local build requires Java 17, Android SDK and Gradle 8.7: `gradle assembleDebug`.
