# Snowshift · Android 0.20
Front-camera controls use Presage SmartSpectra 3.5.0. No credentials, SDK binaries or tester APK included. Gradle resolves the dependency from Maven. Use your own authorized account and check applicable usage limits and terms first.

## Run
Use JDK 17, Gradle 8.14.3, Android SDK platform 36 with Build Tools 35.0.0 and platform-tools. Set ANDROID_HOME and connect a clean ARM64 Android 9+ phone with front camera, network and USB debugging authorized. From this android directory:

    gradle assembleDebug
    adb shell pm path studio.mizzen.snowshift

If a package is already installed, use another device rather than replacing it. Otherwise:

    adb install build/outputs/apk/debug/*-debug.apk

With participant consent, choose Agree & start camera. Enter your own API key in the secure dialog and grant Android camera permission. Never commit keys or package them as assets. Wait for READY. Blink and smile separately and watch the counts, then Drop in. Torch adds a white screen border, not a hardware flash. Exit stops capture; Pause alone does not. Ride with taps is the no-camera option.

## Follow the signal
[MainActivity.kt](src/main/java/studio/mizzen/lantern/MainActivity.kt) observes BLINKING and EXPRESSIONS. A stable open sample arms the next blink, with a 350 ms minimum between emitted blinks. Happiness uses a separate rearm threshold. In [game.html](src/main/assets/game.html), signal() updates counts and forwards events to move(). Counts indicate detection, not necessarily an accepted move: another jump while airborne is ignored. Ramps launch automatically. Tracking loss pauses the run. The browser edition is not proof of SDK use.

## Privacy
The game does not save camera footage or a measurement history. The app keeps the entered key in memory across runs and clears its own token on activity destruction. SDK telemetry is disabled; this does not imply offline operation. Internet access is required. Check [Presage privacy information](https://smartspectra.presagetech.com/docs/telemetry-and-privacy/) for provider processing. Do not record credentials. Use Exit to stop sensing; the app also requests stop on backgrounding or after three minutes.

## Before using camera mode
For adults 18+ only. Snowshift is a game, not a medical device. Do not use it for diagnosis or treatment or reverse engineer Presage technology. The game is provided by its developer, not Presage. To the extent permitted by law it is provided as is, without warranties or liability on the part of Presage. Direct game questions to the developer via this repository. See [Presage terms](https://presagetech.com/legal/terms-of-service) and the [SDK privacy policy](https://presagetech.com/legal/privacy-policy) before connecting. No AI Insights requests are made. Authentication and model delivery may still involve service traffic.
