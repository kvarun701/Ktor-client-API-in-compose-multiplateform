package com.ganesh.logintut

import android.os.Build

class AndroidPlatform : Platform {
    override val name: String = if (Build.DEVICE.startsWith("generic") ||
                                    Build.FINGERPRINT.startsWith("generic") ||
                                    Build.MODEL.contains("google_sdk") ||
                                    Build.HARDWARE.contains("goldfish") ||
                                    Build.HARDWARE.contains("ranchu")) {
        "Android Emulator"
    } else {
        "Android Device"
    }
}

actual fun getPlatform(): Platform = AndroidPlatform()