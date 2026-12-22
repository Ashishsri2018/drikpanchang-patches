# Memory

Running log of session changes and achievements. Keep concise; newest entries on top.

## 2026-12-22

- Scaffolded `drikpanchang-patches` from `quickedit-patches` for Hindu Calendar - Drik Panchang 2.6.7 (`com.drikp.core`, `versionCode 1419267`, XAPK, minSdk 32).
- Reverse-engineered the APKPure XAPK (base `3030c19a15e928f1bf7b5498d4ce0ed5`): unobfuscated app classes, GMA Next-Gen ads (`ads_mobile_sdk`), UMP via `yd5`, Firebase (Crashlytics `hg1`, Analytics stripped of `logEvent`), PairIP protection.
- `Remove ads`: consent gate (`yd5.a`), SDK-init spawner (`DpActivity.E`), banner/native loaders + `xp5.c/d/f`, core native loaders (`p51.d/e`); manifest permission/metadata/`AdActivity` edits.
- `Remove telemetry`: Crashlytics `hg1.b/c` + Analytics `setCurrentScreen` no-ops; install-referrer removed; AppMeasurement/Sessions/data-transport components disabled. `FirebaseInitProvider` kept so FCM keeps working (unlike QuickEdit).
- `Disable PairIP checks`: `SignatureCheck.verifyIntegrity`, `LicenseClient.checkLicense`, `StartupLauncher.launch` — required for the re-signed patched app to start.
- Built `patches-1.0.0.mpp`; smoke-tested with `validate = true` against the base APK: all patches `exception=null`; changed classes all=9, ads=4, telemetry=2, pairip=3 of 9275. Manifest verified (ads/telemetry permissions+metadata gone, 8 components disabled, FirebaseInitProvider/FCM untouched); patched methods spot-checked in jadx.
