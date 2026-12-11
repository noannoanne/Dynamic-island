package com.example.dynamicisland

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class IslandNotification(
    val appName: String,
    val title: String,
    val text: String,
    val timestamp: Long = System.currentTimeMillis()
)

enum class IslandMode {
    IDLE,
    BANNER,
    EXPANDED
}

object IslandStateHolder {
    private val _isRunning = MutableStateFlow(false)
    val isRunning: StateFlow<Boolean> = _isRunning.asStateFlow()

    private val _yOffsetPx = MutableStateFlow(12)
    val yOffsetPx: StateFlow<Int> = _yOffsetPx.asStateFlow()

    private val _idleWidthDp = MutableStateFlow(126f)
    val idleWidthDp: StateFlow<Float> = _idleWidthDp.asStateFlow()

    private val _mode = MutableStateFlow(IslandMode.IDLE)
    val mode: StateFlow<IslandMode> = _mode.asStateFlow()

    private val _latestNotification = MutableStateFlow<IslandNotification?>(null)
    val latestNotification: StateFlow<IslandNotification?> = _latestNotification.asStateFlow()

    fun setRunning(running: Boolean) {
        _isRunning.value = running
    }

    fun setYOffsetPx(y: Int) {
        _yOffsetPx.value = y
    }

    fun setIdleWidthDp(width: Float) {
        _idleWidthDp.value = width
    }

    fun setMode(newMode: IslandMode) {
        _mode.value = newMode
    }

    fun postNotification(appName: String, title: String, text: String) {
        _latestNotification.value = IslandNotification(appName, title, text)
        _mode.value = IslandMode.BANNER
    }

    fun clearNotification() {
        _latestNotification.value = null
        _mode.value = IslandMode.IDLE
    }
}
