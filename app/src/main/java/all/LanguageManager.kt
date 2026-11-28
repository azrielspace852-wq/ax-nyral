@file:Suppress("InvalidPackageDeclaration")

package io.github.aixtin.nyral

import android.content.Context
import android.content.SharedPreferences
import android.os.Build
import java.util.Locale

/**
 * Pengelola bahasa aplikasi: Sistem / Indonesia / English.
 * - System : tidak memaksa Locale, Android memilih nilai resource sesuai pengaturan perangkat
 *   (values-en untuk bahasa Inggris, values-in/values untuk Indonesia).
 * - Indonesia / English : memaksa Locale melalui createConfigurationContext (API 29+)
 *   sehingga seluruh teks berubah segera tanpa memulai ulang aplikasi.
 */
object LanguageManager {
    const val PREFS = "app_prefs"
    const val KEY_LANGUAGE = "app_language"

    const val LANG_SYSTEM = 0
    const val LANG_ID = 1
    const val LANG_EN = 2

    private fun prefs(ctx: Context): SharedPreferences =
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    /** Simpan pilihan bahasa. */
    fun saveLanguage(ctx: Context, lang: Int) {
        prefs(ctx).edit().putInt(KEY_LANGUAGE, lang).apply()
    }

    /** Ambil pilihan bahasa yang tersimpan (default System). */
    fun loadLanguage(ctx: Context): Int =
        prefs(ctx).getInt(KEY_LANGUAGE, LANG_SYSTEM)

    /** Alias untuk loadLanguage (digunakan UI). */
    fun getLanguage(ctx: Context): Int = loadLanguage(ctx)

    /** Alias untuk saveLanguage (digunakan UI). */
    fun setLanguage(ctx: Context, lang: Int) {
        saveLanguage(ctx, lang)
    }

    /**
     * Kembalikan Context yang sudah dipaksa Locale sesuai preferensi.
     * Dipanggil di BaseActivity.attachBaseContext sebelum Activity disusun.
     */
    fun wrap(ctx: Context): Context {
        val lang = loadLanguage(ctx)
        return when (lang) {
            LANG_ID -> forceLocale(ctx, Locale("id", "ID"))
            LANG_EN -> forceLocale(ctx, Locale("en", "US"))
            else -> ctx // System: biarkan Android menentukan sesuai perangkat
        }
    }

    private fun forceLocale(ctx: Context, locale: Locale): Context {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            val config = ctx.resources.configuration
            config.setLocale(locale)
            return ctx.createConfigurationContext(config)
        }
        // Fallback untuk versi lama (tidak terpakai karena minSdk 29)
        val resources = ctx.resources
        val config = resources.configuration
        config.locale = locale
        resources.updateConfiguration(config, resources.displayMetrics)
        return ctx
    }
}
