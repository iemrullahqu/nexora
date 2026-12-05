package dev.nexora.tuner.xposed

import android.content.Context
import de.robv.android.xposed.IXposedHookLoadPackage
import de.robv.android.xposed.XposedBridge
import de.robv.android.xposed.XposedHelpers
import de.robv.android.xposed.callbacks.XC_LoadPackage

class HookInit : IXposedHookLoadPackage {
    override fun handleLoadPackage(lpparam: XC_LoadPackage.LoadPackageParam) {
        val packageName = lpparam.packageName

        when (packageName) {
            "com.android.settings" -> {
                XposedBridge.log("Nexora: Hooking Settings for VoWiFi UI")
                hookSettings(lpparam)
            }
            "com.android.systemui" -> {
                XposedBridge.log("Nexora: Hooking SystemUI for VoWiFi Icon & Assistant Gesture")
                hookSystemUI(lpparam)
            }
            "com.android.bluetooth" -> {
                XposedBridge.log("Nexora: Hooking Bluetooth for Receiver Mode")
                hookBluetooth(lpparam)
            }
            "android" -> {
                XposedBridge.log("Nexora: Hooking System Framework for Volume Step")
                hookFramework(lpparam)
            }
        }
    }

    private fun hookSettings(lpparam: XC_LoadPackage.LoadPackageParam) {
        try {
            // Hook ZTE Wi-Fi Calling ready flow / property checks
            XposedHelpers.findAndHookMethod(
                "android.os.SystemProperties",
                lpparam.classLoader,
                "getBoolean",
                String::class.java,
                Boolean::class.javaPrimitiveType,
                object : de.robv.android.xposed.XC_MethodHook() {
                    override fun afterHookedMethod(param: MethodHookParam) {
                        val key = param.args[0] as? String
                        if (key == "ro.vendor.feature.zte_feature_need_wfc_for_domestic") {
                            param.result = true
                        }
                    }
                }
            )
        } catch (e: Throwable) {
            XposedBridge.log("Nexora Settings hook error: ${e.message}")
        }
    }

    private fun hookSystemUI(lpparam: XC_LoadPackage.LoadPackageParam) {
        try {
            XposedHelpers.findAndHookMethod(
                "android.os.SystemProperties",
                lpparam.classLoader,
                "get",
                String::class.java,
                String::class.java,
                object : de.robv.android.xposed.XC_MethodHook() {
                    override fun afterHookedMethod(param: MethodHookParam) {
                        val key = param.args[0] as? String
                        if (key == "ro.vendor.mifavor.custom" || key == "ro.mifavor.custom") {
                            param.result = "abroad"
                        } else if (key == "persist.custom.variant.id") {
                            param.result = "GEN_BD"
                        }
                    }
                }
            )
        } catch (e: Throwable) {
            XposedBridge.log("Nexora SystemUI hook error: ${e.message}")
        }
    }

    private fun hookBluetooth(lpparam: XC_LoadPackage.LoadPackageParam) {
        try {
            // Hook A2dpSinkService / A2dpService enabled status if needed
            XposedBridge.log("Nexora Bluetooth hook initialized")
        } catch (e: Throwable) {
            XposedBridge.log("Nexora Bluetooth hook error: ${e.message}")
        }
    }

    private fun hookFramework(lpparam: XC_LoadPackage.LoadPackageParam) {
        try {
            // Hook AudioService for volume steps
            XposedHelpers.findAndHookMethod(
                "com.android.server.audio.AudioService",
                lpparam.classLoader,
                "getDeviceVolumeBehavior",
                Int::class.javaPrimitiveType,
                object : de.robv.android.xposed.XC_MethodHook() {
                    override fun afterHookedMethod(param: MethodHookParam) {
                        // Custom volume step integration point
                    }
                }
            )
        } catch (e: Throwable) {
            XposedBridge.log("Nexora Framework hook error: ${e.message}")
        }
    }
}
