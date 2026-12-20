package com.nothing.phone3.glyph.data

import android.content.Context
import android.content.SharedPreferences
import com.nothing.phone3.glyph.model.IslandSettings

/**
 * Guarda de forma persistente los ajustes visuales, gestos y filtros de apps del notch
 * únicamente en el dispositivo (SharedPreferences local, sin red).
 */
class IslandPrefs(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences("nothing_notch_prefs", Context.MODE_PRIVATE)

    fun load(): IslandSettings = IslandSettings(
        verticalOffsetDp = prefs.getInt("verticalOffsetDp", 0),
        horizontalOffsetDp = prefs.getInt("horizontalOffsetDp", 0),
        idleWidthDp = prefs.getInt("idleWidthDp", 38),
        compactWidthDp = prefs.getInt("compactWidthDp", 156),
        compactHeightDp = prefs.getInt("compactHeightDp", 30),
        cameraGapDp = prefs.getInt("cameraGapDp", 34),
        expandedCornerDp = prefs.getInt("expandedCornerDp", 26),
        autoHideSeconds = prefs.getInt("autoHideSeconds", 6),
        showBorder = prefs.getBoolean("showBorder", true),
        showCoverArt = prefs.getBoolean("showCoverArt", true),
        bouncyAnimation = prefs.getBoolean("bouncyAnimation", true),
        allowSpotify = prefs.getBoolean("allowSpotify", true),
        allowYouTube = prefs.getBoolean("allowYouTube", true),
        allowWhatsApp = prefs.getBoolean("allowWhatsApp", true),
        allowInstagram = prefs.getBoolean("allowInstagram", true),
        allowCalls = prefs.getBoolean("allowCalls", true),
        allowNavigation = prefs.getBoolean("allowNavigation", true),
        allowSports = prefs.getBoolean("allowSports", true),
        allowSystemAlerts = prefs.getBoolean("allowSystemAlerts", true),
        allowPrivacyDots = prefs.getBoolean("allowPrivacyDots", true),
        allowSplitIsland = prefs.getBoolean("allowSplitIsland", true),
        allowGestures = prefs.getBoolean("allowGestures", true),
        touchSafeMode = prefs.getBoolean("touchSafeMode", true),
        allowOtherApps = prefs.getBoolean("allowOtherApps", true),
        hideContentOnLockScreen = prefs.getBoolean("hideContentOnLockScreen", true)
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
            .putBoolean("allowSpotify", settings.allowSpotify)
            .putBoolean("allowYouTube", settings.allowYouTube)
            .putBoolean("allowWhatsApp", settings.allowWhatsApp)
            .putBoolean("allowInstagram", settings.allowInstagram)
            .putBoolean("allowCalls", settings.allowCalls)
            .putBoolean("allowNavigation", settings.allowNavigation)
            .putBoolean("allowSports", settings.allowSports)
            .putBoolean("allowSystemAlerts", settings.allowSystemAlerts)
            .putBoolean("allowPrivacyDots", settings.allowPrivacyDots)
            .putBoolean("allowSplitIsland", settings.allowSplitIsland)
            .putBoolean("allowGestures", settings.allowGestures)
            .putBoolean("touchSafeMode", settings.touchSafeMode)
            .putBoolean("allowOtherApps", settings.allowOtherApps)
            .putBoolean("hideContentOnLockScreen", settings.hideContentOnLockScreen)
            .apply()
    }

    fun reset(): IslandSettings {
        val defaults = IslandSettings()
        save(defaults)
        return defaults
    }
}
