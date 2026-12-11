package com.vvtool.vitremote

import android.content.Context

/**
 * Each AppPilot feature has its own package selection. These values are stored
 * locally on this device and are not shared between the three features.
 */
object AppPilotPrefs {
    private const val FILE = "apppilot_settings"
    private const val DETECT = "detect_target_package"
    private const val AUTOMATION = "automation_target_package"
    private const val REMOTE = "remote_target_package"
    private const val PHYSICAL_BLOCK = "physical_block_target_package"
    private const val FORM_TARGET = "form_target_package"
    private const val FEATURE_PREFIX = "feature_enabled_"
    private const val PHYSICAL_BLOCK_ENABLED = "physical_block_enabled"
    private const val PHYSICAL_BLOCK_RECOVERY = "physical_block_recovery_override"
    private const val WEBSITE_PREFIX = "website_override_"
    private const val KIOSK_ENABLED = "kiosk_protection_enabled"

    fun detectionTarget(context: Context): String = get(context, DETECT)
    fun automationTarget(context: Context): String = get(context, AUTOMATION)
    fun remoteTarget(context: Context): String = get(context, REMOTE)
    fun physicalBlockTarget(context: Context): String = get(context, PHYSICAL_BLOCK)
    fun formTarget(context: Context): String = get(context, FORM_TARGET)
    fun featureEnabled(context: Context, feature: Int, defaultValue: Boolean = true): Boolean = context.getSharedPreferences(FILE, Context.MODE_PRIVATE).getBoolean(FEATURE_PREFIX + feature, defaultValue)
    fun setFeatureEnabled(context: Context, feature: Int, enabled: Boolean) { context.getSharedPreferences(FILE, Context.MODE_PRIVATE).edit().putBoolean(FEATURE_PREFIX + feature, enabled).apply() }
    fun kioskProtectionEnabled(context: Context): Boolean = context.getSharedPreferences(FILE, Context.MODE_PRIVATE).getBoolean(KIOSK_ENABLED, false)
    fun setKioskProtectionEnabled(context: Context, enabled: Boolean) { context.getSharedPreferences(FILE, Context.MODE_PRIVATE).edit().putBoolean(KIOSK_ENABLED, enabled).apply() }
    fun physicalBlockEnabled(context: Context): Boolean = context.getSharedPreferences(FILE, Context.MODE_PRIVATE).getBoolean(PHYSICAL_BLOCK_ENABLED, false)
    fun physicalBlockRecoveryOverride(context: Context): Boolean = context.getSharedPreferences(FILE, Context.MODE_PRIVATE).getBoolean(PHYSICAL_BLOCK_RECOVERY, false)
    fun websiteOverride(context: Context, packageName: String): String = context.getSharedPreferences(FILE, Context.MODE_PRIVATE).getString(WEBSITE_PREFIX + packageName, "") ?: ""
    fun setWebsiteOverride(context: Context, packageName: String, url: String) { context.getSharedPreferences(FILE, Context.MODE_PRIVATE).edit().putString(WEBSITE_PREFIX + packageName, url).apply() }
    fun clearWebsiteOverride(context: Context, packageName: String) { context.getSharedPreferences(FILE, Context.MODE_PRIVATE).edit().remove(WEBSITE_PREFIX + packageName).apply() }

    fun setDetectionTarget(context: Context, value: String) = put(context, DETECT, value)
    fun setAutomationTarget(context: Context, value: String) = put(context, AUTOMATION, value)
    fun setRemoteTarget(context: Context, value: String) = put(context, REMOTE, value)
    fun setPhysicalBlockTarget(context: Context, value: String) = put(context, PHYSICAL_BLOCK, value)
    fun setFormTarget(context: Context, value: String) = put(context, FORM_TARGET, value)
    fun setPhysicalBlockEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE).edit()
            .putBoolean(PHYSICAL_BLOCK_ENABLED, enabled)
            .putBoolean(PHYSICAL_BLOCK_RECOVERY, false)
            .apply()
    }
    fun setPhysicalBlockRecoveryOff(context: Context) {
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE).edit()
            .putBoolean(PHYSICAL_BLOCK_ENABLED, false)
            .putBoolean(PHYSICAL_BLOCK_RECOVERY, true)
            .apply()
    }
    fun clearPhysicalBlockRecoveryOverride(context: Context) {
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE).edit().putBoolean(PHYSICAL_BLOCK_RECOVERY, false).apply()
    }

    // Backward-compatible alias for older callers.
    fun target(context: Context): String = detectionTarget(context)
    fun setTarget(context: Context, value: String) = setDetectionTarget(context, value)

    private fun get(context: Context, key: String): String =
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE).getString(key, "") ?: ""

    private fun put(context: Context, key: String, value: String) {
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE).edit().putString(key, value).apply()
    }
}
