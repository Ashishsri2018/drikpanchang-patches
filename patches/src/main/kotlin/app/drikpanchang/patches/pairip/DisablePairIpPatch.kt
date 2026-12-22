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

// Runs the PairIP VM startup program from DpApplication's static initializer.
// VMRunner.invoke itself is left alone: payload programs implement real
// receiver logic (widgets, reminders) in VM bytecode.
internal object PairIpStartupFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/StartupLauncher;",
    name = "launch",
    returnType = "V",
    parameters = listOf()
)

@Suppress("unused")
val disablePairIpPatch = patch(
    name = "Disable PairIP checks",
    description = "Disables PairIP signature verification, Play license checks and the PairIP startup program. Required for the re-signed patched app to start; enable it together with the other patches.",
    default = true
) {
    compatibleWith(COMPATIBILITY_DRIKPANCHANG)

    execute {
        PairIpSignatureCheckFingerprint.method.returnEarly()
        PairIpLicenseCheckFingerprint.method.returnEarly()
        PairIpStartupFingerprint.method.returnEarly()
    }
}
