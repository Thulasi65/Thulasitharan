# Thulasi AI Agent — Android App

Level 14. Minimal WebView Android app embedding `app/assets/index.html`.
Package: `com.thulasi.aiagent`, minSdk 21, targetSdk 34.

## Source
- `app/src/com/thulasi/aiagent/MainActivity.java` — WebView, voice bridge (SpeechRecognizer), open-app bridge, reminder bridge
- `app/src/com/thulasi/aiagent/ReminderReceiver.java` — daily reminder notification
- `app/AndroidManifest.xml`
- `app/assets/index.html` — full app UI/logic (also the website version)

## Build notes
Built without Gradle: aapt2 compile/link (manifest + res + assets) → javac against android.jar (API 34) → d8 → classes.dex at APK root → zipalign -f -p 4 → apksigner sign.
Launcher icon: `res/mipmap-xxxhdpi/ic_launcher.png` (black hoodie logo; binary, not in this push — regenerate from logo).

## Signing
Keystore is NOT in this repo. Keep your signing key private and backed up — updates must use the same key to install over the existing app.
