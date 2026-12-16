// SPDX-License-Identifier: AGPL-3.0-only
// Copyright (C) 2026 XuZhanXin and MotoDeck contributors
package dev.motodeck.session

import android.content.Context

/**
 * 卡吉瓦分屏码表状态：仪表无触摸，模式在手机端出发前切换，骑行中零操作。
 * 速度/里程来自手机 GPS；转速、油量、胎压仪表未回传，界面显示「—」，不模拟。
 */
object DashboardState {
    /** 0=导航+码表（左 448 + 右 192，640 宽定版），1=全屏导航，2=大字码表。 */
    @Volatile var mode: Int = 0
    /** GPS 速度 km/h；无定位或过期为 null，码表显示「--」。 */
    @Volatile var speedKmh: Int? = null
    @Volatile var speedAtMs: Long = 0L
    /** 本次轨迹里程（米，GPS 估算）。 */
    @Volatile var trackMeters: Double = 0.0
    @Volatile var recording: Boolean = false
    @Volatile var trackPoints: Int = 0

    private const val PREFS = "dashboard"
    fun load(ctx: Context) {
        mode = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getInt("mode", 0).coerceIn(0, 2)
    }
    fun setMode(ctx: Context, m: Int) {
        mode = m.coerceIn(0, 2)
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putInt("mode", mode).apply()
    }
    fun onSpeed(kmh: Float) {
        speedKmh = kmh.toInt().coerceIn(0, 299)
        speedAtMs = System.currentTimeMillis()
    }
    fun freshSpeed(): Int? =
        if (System.currentTimeMillis() - speedAtMs > 5000) null else speedKmh
}
