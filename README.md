# ClearPath

Voice AI assistive companion for blind and visually impaired people.

ClearPath is an Android app that describes surroundings, reads text, translates, and gives walking directions through speech. The camera starts streaming when the app opens, so the assistant can answer visual questions without setup.

## Features

- Live conversation with ClearPath AI.
- Camera streaming for questions about what is ahead.
- Scene descriptions that state what is visible and avoid invented distances.
- Text reading with on-device ML Kit OCR and translation with Gemini.
- Walking directions using GPS, compass, and OpenStreetMap.
- Voice control of settings, voice selection, and the "ClearPath activate" wake phrase.
- Offline OCR and offline text-to-speech.

## AI

All AI calls use Firebase AI Logic.

- **On device:** Gemini Nano, managed by AICore, handles single-turn scene descriptions with `PREFER_ON_DEVICE`. The model is downloaded once from Settings -> On-device AI (about 4 GB, Wi-Fi). After download, scene descriptions work offline.
- **In cloud:** Gemini handles live conversation, tools, and translation, since on-device inference does not support them.
- Network and AI failures are spoken, and saying "retry", "try again", or "reconnect" re-runs the failed action.

On-device inference requires a supported phone: Pixel 10/11, Galaxy S25/S26, OnePlus 13/15, Xiaomi 15/17, and others in [Google's device list](https://developers.google.com/ml-kit/genai#prompt-device). Other phones fall back to cloud Gemini.

## Build

Requires JDK 21 and Android SDK 36. Minimum SDK is 26.

1. Supply `app/google-services.json` for `com.clearpath.assistant`. It is not committed; CI restores it from the `GOOGLE_SERVICES_JSON_BASE64` secret. The Gemini API key is in this file.
2. For signed builds set `KEYSTORE_PATH`, `STORE_PASSWORD`, `KEY_PASSWORD` (alias `clearpath`).
3. Run `./gradlew assembleRelease` (Windows: `.\gradlew.bat assembleRelease`).
4. Install with `adb install -r app/build/outputs/apk/release/app-release.apk`, or download the APK from the **Build Release APK** workflow artifact.

## Demo

1. Open the app; camera sharing and live voice start automatically.
2. Ask what is directly ahead.
3. Ask the app to read a sign.
4. In Settings -> On-device AI, show the model status and demonstrate a scene description in airplane mode on a supported phone.

## Built by

- Adeloye Adetayo ([Spectra010s](https://github.com/Spectra010s))
- Anorak100 ([GitHub](https://github.com/Anorak100))
- dennis123de ([GitHub](https://github.com/dennis123de))

## License

Apache-2.0. See `LICENSE`.
