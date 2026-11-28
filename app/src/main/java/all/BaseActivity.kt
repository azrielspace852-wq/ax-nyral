@file:Suppress("InvalidPackageDeclaration")

package io.github.aixtin.nyral

import android.app.Activity
import android.content.Context
import android.content.res.Configuration

/**
 * Activity dasar untuk semua layar Nyral.
 * - Menerapkan bahasa yang disimpan pengguna (LanguageManager) sebelum tampilan disusun.
 * - Menerapkan mode tema (Terang / Gelap / Sistem) sebelum tampilan disusun,
 *   sehingga warna window_bg dari values/colors.xml atau values-night/colors.xml
 *   dipilih sesuai preferensi pengguna.
 */
open class BaseActivity : Activity() {
    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LanguageManager.wrap(newBase))
    }

    override fun applyOverrideConfiguration(overrideConfiguration: Configuration?) {
        if (overrideConfiguration != null) {
            val mode = ThemeManager.getThemeMode(this)
            // Hapus bit mode malam yang ada, lalu tetapkan sesuai preferensi
            val baseUiMode = overrideConfiguration.uiMode and Configuration.UI_MODE_NIGHT_MASK.inv()
            overrideConfiguration.uiMode = when (mode) {
                ThemeManager.MODE_LIGHT -> baseUiMode or Configuration.UI_MODE_NIGHT_NO
                ThemeManager.MODE_DARK -> baseUiMode or Configuration.UI_MODE_NIGHT_YES
                else -> baseUiMode or Configuration.UI_MODE_NIGHT_FOLLOW_SYSTEM // MODE_SYSTEM
            }
        }
        super.applyOverrideConfiguration(overrideConfiguration)
    }
}
