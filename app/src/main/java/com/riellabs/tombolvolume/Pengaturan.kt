package com.riellabs.tombolvolume

import android.content.Context
import android.content.SharedPreferences
import android.graphics.Color

/** Satu-satunya tempat pengaturan disimpan; dipakai Activity dan Service. */
object Pengaturan {
    // Pilihan warna tombol: nama, warna latar, warna simbol
    val WARNA = listOf(
        Triple("Merah pena", Color.parseColor("#BC3B2A"), Color.WHITE),
        Triple("Tinta", Color.parseColor("#1F2430"), Color.parseColor("#F6F1E7")),
        Triple("Biru", Color.parseColor("#2A5DBC"), Color.WHITE),
        Triple("Hijau", Color.parseColor("#2E7D4F"), Color.WHITE),
        Triple("Emas", Color.parseColor("#C9A227"), Color.parseColor("#1F2430")),
        Triple("Kertas", Color.parseColor("#F6F1E7"), Color.parseColor("#1F2430"))
    )

    fun prefs(ctx: Context): SharedPreferences =
        ctx.getSharedPreferences("pengaturan", Context.MODE_PRIVATE)

    var SharedPreferences.tampil: Boolean
        get() = getBoolean("tampil", false)
        set(v) = edit().putBoolean("tampil", v).apply()

    var SharedPreferences.warna: Int
        get() = getInt("warna", 0).coerceIn(0, WARNA.lastIndex)
        set(v) = edit().putInt("warna", v).apply()

    /** Kepekatan tombol dalam persen, 30..100 */
    var SharedPreferences.kepekatan: Int
        get() = getInt("kepekatan", 100).coerceIn(30, 100)
        set(v) = edit().putInt("kepekatan", v).apply()

    /** Ukuran tombol dalam dp, 28..80 */
    var SharedPreferences.ukuran: Int
        get() = getInt("ukuran", 56).coerceIn(28, 80)
        set(v) = edit().putInt("ukuran", v).apply()

    var SharedPreferences.bisuKetukDua: Boolean
        get() = getBoolean("bisu_ketuk_dua", true)
        set(v) = edit().putBoolean("bisu_ketuk_dua", v).apply()

    var SharedPreferences.kunciPosisi: Boolean
        get() = getBoolean("kunci_posisi", false)
        set(v) = edit().putBoolean("kunci_posisi", v).apply()

    var SharedPreferences.posX: Int
        get() = getInt("pos_x", -1)
        set(v) = edit().putInt("pos_x", v).apply()

    var SharedPreferences.posY: Int
        get() = getInt("pos_y", -1)
        set(v) = edit().putInt("pos_y", v).apply()

    /** Tombol power melayang tampil atau tidak (saklar terpisah dari tombol volume) */
    var SharedPreferences.tampilPower: Boolean
        get() = getBoolean("tampil_power", false)
        set(v) = edit().putBoolean("tampil_power", v).apply()

    var SharedPreferences.posPowerX: Int
        get() = getInt("pos_power_x", -1)
        set(v) = edit().putInt("pos_power_x", v).apply()

    var SharedPreferences.posPowerY: Int
        get() = getInt("pos_power_y", -1)
        set(v) = edit().putInt("pos_power_y", v).apply()
}
