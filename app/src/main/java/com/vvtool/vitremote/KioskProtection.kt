package com.vvtool.vitremote

import android.app.Activity
import android.app.admin.DevicePolicyManager
import android.content.Context
import android.os.Build

/** Optional Lock Task integration. It activates only when Android has already
 * authorized this package as Device Owner; ordinary Device Admin is insufficient. */
object KioskProtection {
    data class Result(val ok: Boolean, val message: String)

    fun isDeviceOwner(context: Context): Boolean {
        val dpm = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
        return dpm.isDeviceOwnerApp(context.packageName)
    }

    fun enable(activity: Activity, packagesToAllow: List<String>): Result {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.LOLLIPOP) {
            return Result(false, "Lock Task Mode is not supported on this Android version")
        }
        val dpm = activity.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
        if (!dpm.isDeviceOwnerApp(activity.packageName)) {
            AppPilotPrefs.setKioskProtectionEnabled(activity, false)
            return Result(false, "Android has not authorized vitRemote as Device Owner. Kiosk mode was not enabled.")
        }
        return try {
            val allowed = (listOf(activity.packageName) + packagesToAllow)
                .filter { it.isNotBlank() }.distinct().toTypedArray()
            dpm.setLockTaskPackages(android.content.ComponentName(activity, AdminReceiver::class.java), allowed)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                // Keep Android's power/global-actions menu available for emergency recovery.
                dpm.setLockTaskFeatures(
                    android.content.ComponentName(activity, AdminReceiver::class.java),
                    DevicePolicyManager.LOCK_TASK_FEATURE_GLOBAL_ACTIONS
                )
            }
            AppPilotPrefs.setKioskProtectionEnabled(activity, true)
            activity.startLockTask()
            Result(true, "Kiosk protection requested. Power menu remains available.")
        } catch (e: Exception) {
            AppPilotPrefs.setKioskProtectionEnabled(activity, false)
            Result(false, "Could not enable kiosk mode: ${e.message ?: "Android policy error"}")
        }
    }

    fun emergencyRelease(activity: Activity): Result {
        return try {
            activity.stopLockTask()
            AppPilotPrefs.setKioskProtectionEnabled(activity, false)
            Result(true, "Kiosk protection released")
        } catch (e: Exception) {
            Result(false, "Android did not allow release from this screen: ${e.message ?: "unknown error"}")
        }
    }
}
