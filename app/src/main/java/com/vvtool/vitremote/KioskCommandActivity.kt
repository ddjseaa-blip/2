package com.vvtool.vitremote

import android.app.Activity
import android.app.ActivityManager
import android.os.Bundle

/** Receives an explicit Admin Kiosk ON/OFF request on the device.
 * Full Lock Task behavior is available only when Android already authorizes Device Owner. */
class KioskCommandActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val enabled = intent.getBooleanExtra("enabled", false)
        val targets = listOf(
            AppPilotPrefs.detectionTarget(this),
            AppPilotPrefs.automationTarget(this),
            AppPilotPrefs.remoteTarget(this),
            AppPilotPrefs.physicalBlockTarget(this),
            AppPilotPrefs.formTarget(this)
        )
        val result = if (enabled) KioskProtection.enable(this, targets)
        else KioskProtection.emergencyRelease(this)
        val manager = getSystemService(ACTIVITY_SERVICE) as ActivityManager
        val active = manager.lockTaskModeState == ActivityManager.LOCK_TASK_MODE_LOCKED ||
            manager.lockTaskModeState == ActivityManager.LOCK_TASK_MODE_PINNED
        val status = if (enabled && !active) "Kiosk request returned but Lock Task is not active: ${result.message}" else result.message
        RemoteService.instance?.reportKioskStatus(active, status)
        if (enabled && result.ok) {
            val target = AppPilotPrefs.remoteTarget(this)
            val launch = packageManager.getLaunchIntentForPackage(target)
            if (launch != null) {
                launch.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                startActivity(launch)
            }
        }
        finish()
    }
}
