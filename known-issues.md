# Known Issues & Caveats

Project-specific caveats and Morphe patcher gotchas. Keep all caveats here rather than in `AGENTS.md`.

## Morphe patcher

- `Compatibility.appIconColor` must be `0xRRGGBB` (currently `0x454478`); don't use ARGB/`toInt()`.
- Early return: `returnEarly()` for `V`, `returnEarly(null)` for object returns, `returnEarly(false)` for `Z`.
- `returnEarly` inserts an early return and leaves the original body as dead code; this is expected and passes DEX verification.
- `resourceXml("AndroidManifest.xml")`: materialize `.elements(...).toList()` before removing in a loop; remove permissions/meta-data with `it.remove()`, disable providers/services/receivers with `it.setAttribute("android:enabled", "false")`.
- `PatcherConfig(..., validate = true)` validates fingerprints; the default verifier is a no-op.
- `writeApk(File)` triggers dex/resource compilation; call it after collecting the patch Flow.

## Target APK / fingerprints

- Third-party classes are obfuscated into the default package; fingerprints must use raw smali descriptors (`Lyd5;`, `Lxp5;`, `Lp51;`, `Lhg1;`, `Lud;`), not jadx's `defpackage.*`. App classes (`com.drikp.core.*`) are unobfuscated.
- Do NOT disable `FirebaseInitProvider` or `ComponentDiscoveryService` (the QuickEdit telemetry patch does): `DpApplication.onCreate` calls `FirebaseMessaging.getInstance(fg1.c())` and Remote Config, and `DpActivity` chains `hg1.a().c(...)` without null checks. With an uninitialized `FirebaseApp` the app crashes at startup/navigation. FCM push reminders (`DpFCMService`) also depend on it.
- Do NOT patch `FirebaseAnalytics.getInstance` to return null: SDK-internal callers (`s51.a`, `lr0`) dereference the result immediately (`iget-object ...->a`) and NPE. This build has no `FirebaseAnalytics.logEvent` at all (R8-stripped); analytics upload is cut by disabling the AppMeasurement components instead.
- Remote Config fetch (`wg1`, used in `DpApplication.onCreate` for `dp_update_*` defaults) and Firebase Installations ID are left functional: their APIs return `Task`s chained by callers, so `returnEarly(null)` would NPE, and Installations is required for FCM token fetch. The forced-update check therefore still runs.
- `hg1.a()` (Crashlytics getInstance equivalent) is left intact for the same null-chain reason; only `recordException`/`setCustomKey` are no-oped. Crashlytics may still upload reports from previous crashes on init (its own endpoint, not data-transport).
- Ads: `Lyd5;->a()Z` returning false plus the loader patches covers banner/native/interstitial. The UMP consent *form* plumbing (`h15`/`oe0`/`xq0` inside `DpActivity.onCreate`) is not patched — consent is simply never granted, so no ads load; a first-run privacy prompt may still appear.
- The `com.google.android.gms.ads.APPLICATION_ID` metadata is removed. Evidence it is safe here: UMP (`h15`) only logs a warning when it is missing, and ads-SDK initialization is patched off (`DpActivity.E` + consent gate). If a future SDK build hard-requires it at init, drop that manifest edit.
- PairIP: `Disable PairIP checks` patches `SignatureCheck.verifyIntegrity`, `LicenseClient.checkLicense`, and `StartupLauncher.launch`. `VMRunner.invoke` is deliberately untouched — VM payload programs implement real receiver logic. `StartupLauncher.launch` runs a 395 KB VM startup program (license/signature/anti-tamper logic); if widgets/reminders misbehave on device, removing the `launch` fingerprint is the first thing to try. There is no emulator/device in this environment, so PairIP behavior is DEX-verified only.
- Tested build is the APKPure XAPK 2.6.7 sv=32 (Android 12+) variant (`versionCode 1419267`). An sv=24 variant exists on APKPure; its base code was not separately verified (direct variant URL returned 403). The `Compatibility` target declares `minSdk = 32`.

## Build / environment

- `extensions/proguard-rules.pro` is referenced by `settings.gradle.kts`; keep it even though there is no extension module.
- Java 21 and Android SDK at `/opt/android-sdk` (`local.properties`) are required; offline builds work with `--offline`.
- `kotlinx-coroutines` is runtime-only in the template, so the smoke-test harness needs it added temporarily.
- No Android device/emulator is available; verification is DEX/manifest-based. Test APKs are unsigned and need signing for install.
- Decoded 2.6.7 base APK lives at `/data/tmp/opencode/drikp/` and the jadx extraction under `/data/tmp` can disappear on reset; re-download the XAPK from APKPure if needed (base MD5 `3030c19a15e928f1bf7b5498d4ce0ed5`).
