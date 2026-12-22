# ETERYNX PRO ULTRA

Android companion app for Free Fire and Free Fire MAX. It provides weapon-oriented starting sensitivity presets, bounded practice-feedback calibration, local saved panels, diagnostics and Android-native device reporting.

## Device detection

The Android layer reports only values available through public Android APIs: manufacturer, brand, model, device code, Android version/API level, display resolution and density, reported display refresh rate, OS-reported total/available RAM, supported ABIs and runtime-available CPU processors. Each value includes a source and a `REPORTED` status. Unsupported values are explicitly `Not Available`: chipset, GPU, touch sampling rate and actual in-game FPS. No missing hardware value is guessed.

A reported display refresh rate is not the same as actual Free Fire FPS. Runtime processor count is not a chipset model. RAM is labelled OS-reported. Some OEMs may restrict or alter what Android APIs report.

## Calibration

ETERYNX uses conservative weapon-specific baseline presets. The native calibration engine makes small, bounded adjustments using practice feedback entered by the player (shots, headshots, overshoots, undershoots, shake and tracking difficulty). Device specs are not used to invent sensitivity multipliers. Sensitivity results require consistent in-game testing and are not guaranteed to produce headshots.

## Limitations

- The app cannot read live gameplay, detect actual hits/headshots, automate aiming, or write sensitivity values into Free Fire.
- Free Fire and Free Fire MAX selection is a saved user-selected profile, not automatic game detection.
- Generic Android APIs do not reliably expose chipset, GPU, touch sampling rate or actual in-game FPS.
- Saved panels and practice history are stored locally in WebView storage.

## Build APK

Push the project to GitHub with `.github/workflows/build-apk.yml` retained. The workflow builds `:app:assembleDebug` and uploads the debug APK as an Actions artifact. For a release APK, configure a signing key securely in CI; do not commit keystore credentials.

## Validation status

The bundled JavaScript syntax and Android XML resources were checked for this update. The previously identified out-of-scope game-profile script was moved inside the app scope, local-storage inputs are validated before use, and WebView navigation is restricted to the exact bundled HTML asset. A Gradle Android build and real-device QA were not run in this workspace because this environment has no Gradle installation or Android SDK. Run the GitHub Actions build and test installation, app launch, native detection, calibration, storage and offline operation on actual supported phones before release.
