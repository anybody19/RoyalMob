package com.royal.pokerclub.data.backend

import android.os.Build
import com.royal.pokerclub.BuildConfig

object BackendConfig {
    val baseUrl: String
        get() = if (isEmulator()) BuildConfig.BACKEND_EMULATOR_URL else BuildConfig.BACKEND_DEVICE_URL

    private fun isEmulator(): Boolean =
        Build.FINGERPRINT.startsWith("generic") ||
            Build.FINGERPRINT.contains("sdk") ||
            Build.MODEL.contains("Emulator", ignoreCase = true) ||
            Build.HARDWARE.contains("goldfish") ||
            Build.HARDWARE.contains("ranchu")
}
