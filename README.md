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

## Headshot engine v2

The app now has a dedicated native headshot sensitivity engine split into separate Java components:

- `HeadshotSensitivityEngine.java` generates the starting headshot profile and performs bounded practice-feedback calibration.
- `WeaponProfileEngine.java` maps named weapons and weapon families (shotgun, SMG, AR, sniper/DMR, pistol) to different baseline profiles.
- `ModeRangeEngine.java` keeps BR, CS and Custom Room profiles separate, each with Shot Range and Long Range variants.

Profiles are stored separately by game version, mode, range and weapon. The app reads Android-reported device signals, including active and maximum supported display refresh rates, but does not treat Android display density as Free Fire DPI. No DPI is changed automatically. The engine cannot read live gameplay, verify headshots or guarantee a result; starting values must be tested in-game and refined using the practice feedback entered by the player.


## Advanced headshot sensitivity engines (v1.4.1)

The Android app includes four separate native Java modules under `app/src/main/java/com/eterynx/app/`:

- `HeadshotSensitivityEngine.java` — generates six sensitivity values and applies bounded practice-feedback calibration.
- `WeaponProfileEngine.java` — maps individual weapons to weapon families and weapon-specific starting profiles.
- `ModeRangeEngine.java` — keeps BR, CS, and Custom Room profiles distinct for Shot Range and Long Range.
- `DeviceCalibrationEngine.java` — applies only a small, explainable starting adjustment from the OS-reported active refresh rate.

`MainActivity.java` exposes the native engine to the bundled local WebView through the `EterynxNative` bridge. The UI stores profiles separately by game version, reported device/display signature, mode, range, and weapon. Keep these Java modules in the Android source tree; do not upload them as a separate loose archive.

**Limits:** Android APIs do not expose Free Fire's live sensitivity, touch movement, headshot results, in-game FPS, chipset/GPU on all devices, or the game's internal aim state. Missing values remain unavailable. The app does not change DPI or game settings, and no preset can guarantee headshots. Apply values manually and use consistent practice feedback to refine them.
