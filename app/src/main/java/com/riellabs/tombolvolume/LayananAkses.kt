package com.riellabs.tombolvolume

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.os.Build
import android.provider.Settings
import android.view.accessibility.AccessibilityEvent
import com.riellabs.tombolvolume.Pengaturan.tampilPower

/**
 * Layanan aksesibilitas seminimal mungkin: hanya untuk dua aksi global
 * tombol power — memunculkan menu daya bawaan HP dan mengunci layar.
 * Tidak memantau isi layar/jendela (canRetrieveWindowContent false di XML).
 */
class LayananAkses : AccessibilityService() {

    override fun onServiceConnected() {
        super.onServiceConnected()
        contoh = this
        // Saklar power sudah menyala sebelum layanan aktif: tampilkan tombolnya
        if (Pengaturan.prefs(this).tampilPower) segarkanLayananTombol()
    }

    override fun onUnbind(intent: Intent?): Boolean {
        if (contoh === this) contoh = null
        segarkanLayananTombol()
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        if (contoh === this) contoh = null
        super.onDestroy()
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) = Unit

    override fun onInterrupt() = Unit

    /** Menu daya bawaan HP, sama seperti menahan tombol power fisik. */
    fun menuDaya(): Boolean = performGlobalAction(GLOBAL_ACTION_POWER_DIALOG)

    /** Kunci layar (tersedia sejak Android 9). */
    fun kunciLayar(): Boolean =
        Build.VERSION.SDK_INT >= 28 && performGlobalAction(GLOBAL_ACTION_LOCK_SCREEN)

    private fun segarkanLayananTombol() {
        // shortcut: mulai FGS dari latar bisa ditolak Android 12+ di sebagian HP;
        // bila gagal, tombol muncul saat pengguna membuka layar pengaturan.
        runCatching { startForegroundService(Intent(this, LayananTombol::class.java)) }
    }

    companion object {
        /** Contoh layanan yang sedang terhubung, null bila belum diaktifkan. */
        @Volatile
        var contoh: LayananAkses? = null
            private set

        /** Pengguna sudah mengaktifkan layanan ini di pengaturan aksesibilitas? */
        fun sudahAktif(ctx: android.content.Context): Boolean {
            val daftar = Settings.Secure.getString(
                ctx.contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
            ) ?: return false
            return daftar.split(':').any { it.contains(ctx.packageName) }
        }
    }
}
