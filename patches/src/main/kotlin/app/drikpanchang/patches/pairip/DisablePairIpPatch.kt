package app.drikpanchang.patches.pairip

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.drikpanchang.patches.shared.Constants.COMPATIBILITY_DRIKPANCHANG

internal object PairIpSignatureCheckFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/SignatureCheck;",
    name = "verifyIntegrity",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;")
)

internal object PairIpLicenseCheckFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "checkLicense",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;")
)

// StartupLauncher.launch (PairIP VM startup program) is intentionally not
// patched: the asset contains no signature/license references and skipping
// it risks breaking VM initialization (see known-issues.md). VMRunner.invoke
// is likewise left alone: payload programs implement real receiver logic.
@Suppress("unused")
val disablePairIpPatch = patch(
    name = "Disable PairIP checks",
    description = "Disables PairIP signature verification and the Play license check entry point. Required for the re-signed patched app to start; enable it together with the other patches.",
    default = true
) {
    compatibleWith(COMPATIBILITY_DRIKPANCHANG)

    execute {
        PairIpSignatureCheckFingerprint.method.returnEarly()
        PairIpLicenseCheckFingerprint.method.returnEarly()
    }
}
