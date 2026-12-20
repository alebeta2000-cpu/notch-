package com.nothing.phone3.glyph.model

enum class IslandActivityType {
    IDLE,
    WHATSAPP,
    INSTAGRAM,
    SPOTIFY,
    CALL,
    MUSIC,
    TIMER,
    CHARGING,
    APP_NOTIFICATION
}

data class IslandState(
    val activeType: IslandActivityType = IslandActivityType.IDLE,
    val secondaryType: IslandActivityType? = null,
    val isExpanded: Boolean = false,
    val packageName: String = "",
    val appLabel: String = "",
    val title: String = "",
    val subtitle: String = "",
    val isPlaying: Boolean = false,
    val mediaPositionMs: Long = 0L,
    val mediaDurationMs: Long = 0L,
    val isDeviceLocked: Boolean = false,
    val hideContentOnLockScreen: Boolean = true,
    val allowAllApps: Boolean = true,
    val topMarginDp: Int = 0,
    val verticalOffsetDp: Int = 0,
    val compactHeightDp: Int = 30,
    val maxCompactWidthDp: Int = 148
)
