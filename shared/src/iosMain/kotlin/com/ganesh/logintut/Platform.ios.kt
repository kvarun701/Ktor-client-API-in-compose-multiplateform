package com.ganesh.logintut

import platform.Foundation.NSProcessInfo
import platform.UIKit.UIDevice

class IOSPlatform: Platform {
    private val isSimulator = NSProcessInfo.processInfo.environment["SIMULATOR_DEVICE_NAME"] != null
    override val name: String = if (isSimulator) "iOS Simulator" else "iOS Device"
}

actual fun getPlatform(): Platform = IOSPlatform()