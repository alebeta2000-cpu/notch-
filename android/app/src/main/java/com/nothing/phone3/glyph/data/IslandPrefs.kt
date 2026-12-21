package com.nothing.phone3.glyph.data

import android.content.Context
import android.content.SharedPreferences
import com.nothing.phone3.glyph.model.IslandSettings

/**
 * Guarda de forma persistente los ajustes visuales, barra predeterminada, gestos,
 * filtros por app y funciones Android avanzadas únicamente en el dispositivo (sin red).
 */
class IslandPrefs(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences("nothing_notch_prefs", Context.MODE_PRIVATE)

    fun load(): IslandSettings = IslandSettings(
        verticalOffsetDp = prefs.getInt("verticalOffsetDp", 0),
        horizontalOffsetDp = prefs.getInt("horizontalOffsetDp", 0),
        idleWidthDp = prefs.getInt("idleWidthDp", 38),
        compactWidthDp = prefs.getInt("compactWidthDp", 158),
        compactHeightDp = prefs.getInt("compactHeightDp", 30),
        cameraGapDp = prefs.getInt("cameraGapDp", 34),
        expandedCornerDp = prefs.getInt("expandedCornerDp", 26),
        autoHideSeconds = prefs.getInt("autoHideSeconds", 6),
        showBorder = prefs.getBoolean("showBorder", true),
        showCoverArt = prefs.getBoolean("showCoverArt", true),
        bouncyAnimation = prefs.getBoolean("bouncyAnimation", true),
        enableEdgeLed = prefs.getBoolean("enableEdgeLed", true),
        enableMaterialYou = prefs.getBoolean("enableMaterialYou", false),
        enableDefaultNotifBar = prefs.getBoolean("enableDefaultNotifBar", true),
        defaultBarShowBattery = prefs.getBoolean("defaultBarShowBattery", false),
        defaultBarShowBluetooth = prefs.getBoolean("defaultBarShowBluetooth", false),
        enableQuickReply = prefs.getBoolean("enableQuickReply", true),
        enablePopupWindow = prefs.getBoolean("enablePopupWindow", true),
        enableClipboardShelf = prefs.getBoolean("enableClipboardShelf", true),
        enableGamingHud = prefs.getBoolean("enableGamingHud", true),
        showAppLaunchAnim = prefs.getBoolean("showAppLaunchAnim", true),
        monochromeFocus = prefs.getBoolean("monochromeFocus", false),
        enableContextualChips = prefs.getBoolean("enableContextualChips", true),
        enableAirWaveGesture = prefs.getBoolean("enableAirWaveGesture", false),
        doubleTapAction = prefs.getString("doubleTapAction", "torch") ?: "torch",
        swipeLeftAction = prefs.getString("swipeLeftAction", "hide") ?: "hide",
        allowSpotify = prefs.getBoolean("allowSpotify", true),
        allowYouTube = prefs.getBoolean("allowYouTube", true),
        allowTikTok = prefs.getBoolean("allowTikTok", true),
        allowWhatsApp = prefs.getBoolean("allowWhatsApp", true),
        allowTelegram = prefs.getBoolean("allowTelegram", true),
        allowMessenger = prefs.getBoolean("allowMessenger", true),
        allowInstagram = prefs.getBoolean("allowInstagram", true),
        allowCalls = prefs.getBoolean("allowCalls", true),
        allowNavigation = prefs.getBoolean("allowNavigation", true),
        allowDelivery = prefs.getBoolean("allowDelivery", true),
        allowWorkout = prefs.getBoolean("allowWorkout", true),
        allowSports = prefs.getBoolean("allowSports", true),
        allowAI = prefs.getBoolean("allowAI", true),
        allowWeather = prefs.getBoolean("allowWeather", true),
        allowSystemAlerts = prefs.getBoolean("allowSystemAlerts", true),
        allowPrivacyDots = prefs.getBoolean("allowPrivacyDots", true),
        allowSplitIsland = prefs.getBoolean("allowSplitIsland", true),
        allowGestures = prefs.getBoolean("allowGestures", true),
        touchSafeMode = if (!prefs.getBoolean("v13_camera_migrated", false)) {
            prefs.edit().putBoolean("v13_camera_migrated", true).putBoolean("touchSafeMode", false).apply()
            false
        } else {
            prefs.getBoolean("touchSafeMode", false)
        },
        hideInFullscreenVideo = prefs.getBoolean("hideInFullscreenVideo", true),
        showQuickToolsInIdle = prefs.getBoolean("showQuickToolsInIdle", false),
        preferredAI = prefs.getString("preferredAI", "auto") ?: "auto",
        allowOtherApps = prefs.getBoolean("allowOtherApps", true),
        hideContentOnLockScreen = prefs.getBoolean("hideContentOnLockScreen", false),
        weatherReminderMinutes = prefs.getInt("weatherReminderMinutes", 15),
        showJellyBounceOnIdleTap = prefs.getBoolean("showJellyBounceOnIdleTap", true),
        torchIntensityLevel = prefs.getInt("torchIntensityLevel", 1),
        shortTapOpensApp = prefs.getBoolean("shortTapOpensApp", true)
    )

    fun save(settings: IslandSettings) {
        prefs.edit()
            .putInt("verticalOffsetDp", settings.verticalOffsetDp)
            .putInt("horizontalOffsetDp", settings.horizontalOffsetDp)
            .putInt("idleWidthDp", settings.idleWidthDp)
            .putInt("compactWidthDp", settings.compactWidthDp)
            .putInt("compactHeightDp", settings.compactHeightDp)
            .putInt("cameraGapDp", settings.cameraGapDp)
            .putInt("expandedCornerDp", settings.expandedCornerDp)
            .putInt("autoHideSeconds", settings.autoHideSeconds)
            .putBoolean("showBorder", settings.showBorder)
            .putBoolean("showCoverArt", settings.showCoverArt)
            .putBoolean("bouncyAnimation", settings.bouncyAnimation)
            .putBoolean("enableEdgeLed", settings.enableEdgeLed)
            .putBoolean("enableMaterialYou", settings.enableMaterialYou)
            .putBoolean("enableDefaultNotifBar", settings.enableDefaultNotifBar)
            .putBoolean("defaultBarShowBattery", settings.defaultBarShowBattery)
            .putBoolean("defaultBarShowBluetooth", settings.defaultBarShowBluetooth)
            .putBoolean("enableQuickReply", settings.enableQuickReply)
            .putBoolean("enablePopupWindow", settings.enablePopupWindow)
            .putBoolean("enableClipboardShelf", settings.enableClipboardShelf)
            .putBoolean("enableGamingHud", settings.enableGamingHud)
            .putBoolean("showAppLaunchAnim", settings.showAppLaunchAnim)
            .putBoolean("monochromeFocus", settings.monochromeFocus)
            .putBoolean("enableContextualChips", settings.enableContextualChips)
            .putBoolean("enableAirWaveGesture", settings.enableAirWaveGesture)
            .putString("doubleTapAction", settings.doubleTapAction)
            .putString("swipeLeftAction", settings.swipeLeftAction)
            .putBoolean("allowSpotify", settings.allowSpotify)
            .putBoolean("allowYouTube", settings.allowYouTube)
            .putBoolean("allowTikTok", settings.allowTikTok)
            .putBoolean("allowWhatsApp", settings.allowWhatsApp)
            .putBoolean("allowTelegram", settings.allowTelegram)
            .putBoolean("allowMessenger", settings.allowMessenger)
            .putBoolean("allowInstagram", settings.allowInstagram)
            .putBoolean("allowCalls", settings.allowCalls)
            .putBoolean("allowNavigation", settings.allowNavigation)
            .putBoolean("allowDelivery", settings.allowDelivery)
            .putBoolean("allowWorkout", settings.allowWorkout)
            .putBoolean("allowSports", settings.allowSports)
            .putBoolean("allowAI", settings.allowAI)
            .putBoolean("allowWeather", settings.allowWeather)
            .putBoolean("allowSystemAlerts", settings.allowSystemAlerts)
            .putBoolean("allowPrivacyDots", settings.allowPrivacyDots)
            .putBoolean("allowSplitIsland", settings.allowSplitIsland)
            .putBoolean("allowGestures", settings.allowGestures)
            .putBoolean("touchSafeMode", settings.touchSafeMode)
            .putBoolean("v13_camera_migrated", true)
            .putBoolean("hideInFullscreenVideo", settings.hideInFullscreenVideo)
            .putBoolean("showQuickToolsInIdle", settings.showQuickToolsInIdle)
            .putString("preferredAI", settings.preferredAI)
            .putBoolean("allowOtherApps", settings.allowOtherApps)
            .putBoolean("hideContentOnLockScreen", settings.hideContentOnLockScreen)
            .putInt("weatherReminderMinutes", settings.weatherReminderMinutes)
            .putBoolean("showJellyBounceOnIdleTap", settings.showJellyBounceOnIdleTap)
            .putInt("torchIntensityLevel", settings.torchIntensityLevel)
            .putBoolean("shortTapOpensApp", settings.shortTapOpensApp)
            .apply()
    }

    fun reset(): IslandSettings {
        val defaults = IslandSettings()
        save(defaults)
        return defaults
    }
}
