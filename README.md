# DepthBridge v0.2.1 — Total Launcher ↔ KLWP diagnostic

v0.1 was compiled and tested on a phone: KLWP received 500, but Total Launcher gave no scroll events. v0.2 distinguishes enabled settings, actual service connection, and launcher event delivery. This is not a finished parallax engine.

## Install

Download either ZIP artifact and extract its uniquely named APK. Try the regular `DepthBridge-0.2.1.apk` first. If the installation fails, try `DepthBridge-0.2.1-diagnostic.apk` (separate package `dev.depthbridge.diagnostic`) to isolate a lingering package/signature conflict. Do not change Android security settings. Enable only the service for the installed variant. Both have identical diagnostic features. Debug certificates may differ across runs; use the private signing setup below for future upgrades.

## Test 1 — service and events

1. Open DepthBridge, enable its accessibility service via Android Settings, then return.
2. Verify **Service enabled in settings: true**, **CONNECTED**, a heartbeat incrementing every two seconds, and package `com.ss.launcher2` installed.
3. Reset the event counters, go Home, swipe the Total Launcher canvas, then tap an item and try the app drawer separately.
4. Reopen DepthBridge and compare event breakdown, usable scrollY readings, maxY, deltaY and send counts. A heartbeat with no matching events indicates no qualifying callbacks during the test; a content/click event without scroll events is evidence of partial accessibility exposure. Scroll values may belong to a child view rather than the canvas. Events without the exact launcher package are rejected before recording any event metadata.
5. If the service is not connected, toggle DepthBridge off/on in Accessibility and retry. Counters are session-local and reset on process termination.

Scroll values are sent to KLWP up to 10 times/sec, with a trailing update so a final position isn't accidentally dropped by rate limiting. The manual 500 test is preserved using the Kustom documented protocol, now explicitly addressed to KLWP (`org.kustom.wallpaper`).

## Test 2 — broadcast throughput

- Keep the existing KLWP text formula `$br(depthbridge,scroll)$`. Add a separate text object using `$br(depthbridge,bench)$` and save.
- With the accessibility service connected, select 1, 5, 10, 20 or 30 sends/sec and press Start. Go Home within four seconds.
- Watch the sequential number for 12 seconds. A screen recording can help assess skipped updates, but display cadence is not an acknowledgement of received broadcasts. Return to DepthBridge for actual sender rate and count. No catch-up bursts occur if the sender falls behind.
- This measures sender throughput only; receiver/render latency must be observed separately. Benchmark stops automatically, can be cancelled, and stops on service disconnect.

## Motion tracking and privacy

Android's public [onMotionEvent](https://developer.android.com/reference/android/accessibilityservice/AccessibilityService#onMotionEvent(android.view.MotionEvent)) API (34+) consumes events from requested sources, and touch-exploration-based APIs change input handling. A passive observation setter found in Android 35 source is hidden/test-only, not a supported application API. Neither is used. We do not request touch exploration, window-content access, gesture injection, overlays, key interception, or raw motion sources. No internet permission or disk telemetry. Only selected event types with exact package identity are counted, and numeric scroll fields are read. No text or node content is inspected.

References: [Kustom SEND_VAR](https://docs.kustom.rocks/docs/developers/send_variables_broadcast/), [Total Launcher Play package](https://play.google.com/store/apps/details?id=com.ss.launcher2), [KLWP Play package](https://play.google.com/store/apps/details?id=org.kustom.wallpaper).

Build using GitHub Actions or Android SDK 35, Java 17 and Gradle 8.11.1.

## CI validation and signing

CI checks both APKs with unzip, apksigner, zipalign, aapt and an Android 15 emulator install/launch smoke test. These are not a Samsung-device test. No lower target SDK or special install bypass is used.

Optional stable signing: create a private Android signing keystore offline in your own trusted environment. Keep a secure backup. Store its base64 contents and credentials only as GitHub Actions repository secrets named DEPTHBRIDGE_KEYSTORE_B64, DEPTHBRIDGE_STORE_PASSWORD, DEPTHBRIDGE_KEY_ALIAS and DEPTHBRIDGE_KEY_PASSWORD. Never commit the keystore or credentials. The workflow uses secrets on trusted non-PR runs and deletes the temporary keystore after building. Without secrets, Android uses its normal temporary runner debug key. Installing the first stable-signed build may require removal of the older differently signed app. The two variants have separate package identities and should not both have their accessibility service enabled.
