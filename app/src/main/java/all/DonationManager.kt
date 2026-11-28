@file:Suppress("InvalidPackageDeclaration")

package io.github.aixtin.nyral

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.TextView

/**
 * Fitur donasi sukarela (tidak ada langganan).
 * - Tampilkan popup saat pertama kali aplikasi digunakan.
 * - Tampilkan kembali setiap 5 hari sekali setelah prompt terakhir ditutup.
 * - Teks wajib: "Give a generous donation to buy coffee from the developer".
 * - Tombol donasi membuka https://axion-hub.axn.cc.cd/donate.
 */
object DonationManager {
    private const val PREFS = "app_prefs"
    private const val KEY_FIRST_LAUNCH = "donation_first_launch"
    private const val KEY_LAST_PROMPT = "donation_last_prompt"
    private const val KEY_DISMISSED = "donation_dismissed"

    // 5 hari dalam milidetik
    private const val INTERVAL_MS = 5L * 24 * 60 * 60 * 1000

    private fun prefs(ctx: Context) = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    /** Waktu stempel peluncuran pertama (jika belum ada, catat sekarang). */
    fun recordFirstLaunch(ctx: Context) {
        val p = prefs(ctx)
        if (!p.contains(KEY_FIRST_LAUNCH)) {
            p.edit().putLong(KEY_FIRST_LAUNCH, System.currentTimeMillis()).apply()
        }
    }

    /** Apakah harus menampilkan popup donasi sekarang? */
    fun shouldShow(ctx: Context): Boolean {
        val p = prefs(ctx)
        // Jika pengguna pernah menutup dan belum lewat interval, jangan tampilkan
        val dismissed = p.getBoolean(KEY_DISMISSED, false)
        if (dismissed) {
            val lastPrompt = p.getLong(KEY_LAST_PROMPT, 0L)
            if (System.currentTimeMillis() - lastPrompt < INTERVAL_MS) return false
        }
        // Tampilkan jika pertama kali atau sudah lewat interval
        val firstLaunch = p.getLong(KEY_FIRST_LAUNCH, 0L)
        return firstLaunch == 0L || System.currentTimeMillis() - firstLaunch >= INTERVAL_MS
    }

    /** Tandai bahwa popup telah ditampilkan (simpan waktu prompt terakhir). */
    fun markPromptShown(ctx: Context) {
        prefs(ctx).edit().putLong(KEY_LAST_PROMPT, System.currentTimeMillis()).apply()
    }

    /** Tandai bahwa pengguna telah menutup popup (jangan paksa). */
    fun markDismissed(ctx: Context) {
        prefs(ctx).edit().putBoolean(KEY_DISMISSED, true).apply()
    }

    /** Tampilkan popup donasi jika diperlukan. Panggil dari Activity.onCreate. */
    fun checkAndShow(activity: Activity) {
        recordFirstLaunch(activity)
        if (!shouldShow(activity)) return
        markPromptShown(activity)

        val ctx = activity
        val msg = TextView(ctx).apply {
            text = "Give a generous donation to buy coffee from the developer\n\n" +
                "Donasi bersifat sukarela (seikhlasnya), bukan sistem langganan.\n" +
                "Terima kasih telah mendukung Nyral!"
            textSize = 15f
            setPadding(24, 24, 24, 24)
        }

        AlertDialog.Builder(ctx).apply {
            setTitle(getDonateTitle(ctx))
            setView(msg)
            setPositiveButton("Donasi Sekarang") { _, _ ->
                openDonateUrl(ctx)
            }
            setNegativeButton("Nanti") { _, _ ->
                markDismissed(ctx)
            }
            setCancelable(true)
        }.create().show()
    }

    private fun getDonateTitle(ctx: Context): String {
        return ctx.getString(R.string.donate_title)
    }

    private fun openDonateUrl(ctx: Context) {
        val url = "https://axion-hub.axn.cc.cd/donate"
        val intent = Intent(Intent.ACTION_VIEW).apply {
            data = Uri.parse(url)
            addCategory(Intent.CATEGORY_BROWSABLE)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_WHEN_TASK_RESET
        }
        if (intent.resolveActivity(ctx.packageManager) != null) {
            ctx.startActivity(intent)
        }
        markDismissed(ctx)
    }
}
