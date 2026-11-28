package io.github.aixtin.nyral

import android.content.Context
import android.content.res.Configuration

/**
 * 主题管理器：读取/切换当前主题，持久化到 app_prefs（与工程现有偏好一致）。
 * 支持三种模式：浅色(Light)、深色(Dark)、跟随系统(System)。
 * 当前主题全局唯一，切换后各页面从 ThemeManager.current() 取色。
 */
object ThemeManager {
    const val PREFS = "app_prefs"
    const val KEY_THEME_ID = "theme_id"
    const val KEY_THEME_MODE = "theme_mode"

    const val MODE_LIGHT = 0
    const val MODE_DARK = 1
    const val MODE_SYSTEM = 2

    /** 全部可用主题（有序，顺序即设置页展示顺序；首位为默认主题） */
    val themes: List<AppTheme> = listOf(
        DefaultTheme,
        WhiteTheme,
        IconTheme,
        FlatTheme,
        KawaiiTheme,
        KiwiDarkTheme,
        OledTheme
    )

    /** 保存主题模式（0=浅色, 1=深色, 2=跟随系统） */
    fun setThemeMode(ctx: Context, mode: Int) {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putInt(KEY_THEME_MODE, mode)
            .apply()
    }

    /** 读取主题模式（默认跟随系统） */
    fun getThemeMode(ctx: Context): Int {
        return ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getInt(KEY_THEME_MODE, MODE_SYSTEM)
    }

    /** 当前主题：优先尊重 AppearanceActivity 中保存的具体主题 ID；否则按模式选择浅色/深色/跟随系统 */
    fun current(ctx: Context): AppTheme {
        val prefs = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val savedId = prefs.getInt(KEY_THEME_ID, DefaultTheme.id)
        // 若用户在外观页选过非默认主题，优先使用该主题
        if (savedId != DefaultTheme.id) {
            return themes.firstOrNull { it.id == savedId } ?: DefaultTheme
        }
        val mode = getThemeMode(ctx)
        val isNight = when (mode) {
            MODE_DARK -> true
            MODE_LIGHT -> false
            else -> {
                // 跟随系统：读取配置的夜间模式
                val uiMode = ctx.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
                uiMode == Configuration.UI_MODE_NIGHT_YES
            }
        }
        val id = if (isNight) KiwiDarkTheme.id else DefaultTheme.id
        return themes.firstOrNull { it.id == id } ?: DefaultTheme
    }

    /** 切换并持久化主题 ID（兼容旧调用） */
    fun setTheme(ctx: Context, id: Int) {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putInt(KEY_THEME_ID, id)
            .apply()
    }
}
