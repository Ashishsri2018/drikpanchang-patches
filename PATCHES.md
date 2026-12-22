# Patches

> Generated from `patches-list.json` — **v1.0.0-dev.1** (`dev`) · **3 patches** across **1 app** · back to [README](README.md)

---

## Hindu Calendar - Drik Panchang (com.drikp.core)

**Supported versions:** `2.6.7`

| Patch | Details |
|---|---|
| **Disable PairIP checks** | Disables PairIP signature verification, Play license checks and the PairIP startup program. Required for the re-signed patched app to start; enable it together with the other patches. |
| **Remove ads** | Disables the ads SDK initialization, UMP consent gating and banner, native and interstitial ads; removes ad permissions and the ads APPLICATION_ID metadata. |
| **Remove telemetry** | Disables Firebase Crashlytics reporting, Analytics screen reporting and the measurement, sessions and data-transport upload components; removes the install-referrer permission. Firebase initialization is kept so FCM push reminders keep working. |

---
