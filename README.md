# DepthBridge v0.1 — Total Launcher ↔ KLWP diagnostic

An experimental, **unverified on-device** Android app that tests whether Total Launcher produces continuous accessibility scroll events and broadcasts the observed values to Kustom Live Wallpaper (KLWP).

## Build and install

The GitHub Actions workflow compiles a debug APK on every push to `main`; download the `DepthBridge-debug-apk` artifact from the workflow run, unzip it, and install the APK. Alternately open the project in Android Studio with Android SDK 35, JDK 17, and Gradle 8.11.1, then build the debug APK.

## KLWP test

1. Install and launch KLWP and set it as the live wallpaper; use Total Launcher as the home launcher.
2. Create a KLWP text object with formula `$br(depthbridge,scroll)$`.
3. Open DepthBridge, tap **Send test value 500 to KLWP**, and confirm the text changes to `500`. If it doesn't, verify KLWP wallpaper is active and Kustom broadcast access isn't blocked by your Android version.
4. Open Android **Accessibility Settings** and enable **DepthBridge scroll diagnostic** explicitly.
5. Return to Total Launcher and scroll vertically. Open DepthBridge to see whether any events were received and what `scrollY` looks like.

## What this can and cannot establish

- Manual broadcasting is based on [Kustom's documented protocol](https://docs.kustom.rocks/docs/developers/send_variables_broadcast/). The app uses `org.kustom.action.SEND_VAR`, extras `EXT_NAME`, `VAR_NAME`, `VAR_VALUE`, and extension name `depthbridge`.
- The accessibility service listens only for `TYPE_VIEW_SCROLLED` events emitted by Android package `com.ss.launcher2`. It does not inspect screen text or request networking privileges.
- **Critical unknown:** Total Launcher may not emit accessibility scroll events for its free-scrolling home canvas. Even when it does, `scrollY` may represent a child widget's offset or `-1`, not the absolute home-screen position.
- Broadcast updates are throttled to 10/sec, intentionally. Neither KLWP's receiver nor its rendering throughput has been measured. Do not mistake this prototype for 60 FPS synchronization.
- This is a diagnostic prototype, not a finished parallax engine or an importable `.klwp` preset.

## Privacy and troubleshooting

Accessibility access is optional and can be disabled anytime in Android settings. The service is restricted to scroll events attributed to Total Launcher; it cannot retrieve window content (`canRetrieveWindowContent=false`). Data is kept in the app's private preferences for the in-app counters only, and nothing is uploaded. Clearing app storage resets the diagnostics.

If Total Launcher produces no events, the next step is to test explicit Total Launcher gestures/actions or investigate whether an exposed interface or opt-in plugin can provide scroll progress. A rooted hook would be a separate, more invasive research path.
