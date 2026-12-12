package com.riellabs.tombolvolume

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.SeekBar
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import com.riellabs.tombolvolume.Pengaturan.bisuKetukDua
import com.riellabs.tombolvolume.Pengaturan.kepekatan
import com.riellabs.tombolvolume.Pengaturan.kunciPosisi
import com.riellabs.tombolvolume.Pengaturan.tampil
import com.riellabs.tombolvolume.Pengaturan.tampilPower
import com.riellabs.tombolvolume.Pengaturan.ukuran
import com.riellabs.tombolvolume.Pengaturan.warna

/**
 * Layar pengaturan. Tampang mengikuti merek Riel Labs:
 * kertas #F6F1E7, tinta #1F2430, aksen merah pena #BC3B2A,
 * baris polos berpisah garis rambut, tanpa kartu bertumpuk.
 */
class MainActivity : Activity() {

    private lateinit var prefs: SharedPreferences
    private lateinit var saklarTampil: Switch
    private lateinit var catatanPower: TextView
    private var sudahMintaOverlayPower = false
    private val lingkaranWarna = mutableListOf<View>()

    private val tinta = Color.parseColor("#1F2430")
    private val tintaSamar = Color.argb(165, 31, 36, 48)
    private val merah = Color.parseColor("#BC3B2A")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = Pengaturan.prefs(this)
        setContentView(bangunLayar())
    }

    override fun onResume() {
        super.onResume()
        segarkanCatatanPower()
        // Pulang dari layar izin overlay / aksesibilitas: nyalakan bila sudah boleh
        if ((prefs.tampil || prefs.tampilPower) && Settings.canDrawOverlays(this)) {
            mulaiLayanan()
        } else if (prefs.tampil && !Settings.canDrawOverlays(this)) {
            prefs.tampil = false
            saklarTampil.isChecked = false
        }
        // Tombol power menyala dan aksesibilitas aktif, tapi izin overlay belum ada
        if (prefs.tampilPower && LayananAkses.sudahAktif(this) &&
            !Settings.canDrawOverlays(this) && !sudahMintaOverlayPower
        ) {
            sudahMintaOverlayPower = true
            mintaIzinLaluMulai()
        }
    }

    private fun segarkanCatatanPower() {
        if (!::catatanPower.isInitialized) return
        catatanPower.text = if (LayananAkses.sudahAktif(this)) {
            "Layanan aksesibilitas aktif."
        } else {
            "Perlu mengaktifkan layanan aksesibilitas " +
                "\"Tombol Volume — tombol power\" di pengaturan HP."
        }
    }

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()

    private fun bangunLayar(): View {
        val akar = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(24), dp(36), dp(24), dp(24))
        }
        akar.addView(TextView(this).apply {
            text = "Tombol Volume"
            textSize = 30f
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            setTextColor(tinta)
        })
        akar.addView(TextView(this).apply {
            text = "Tombol volume dan tombol power yang melayang di atas aplikasi lain. " +
                "Ketuk untuk memunculkan panel bawaan HP, seret untuk memindahkannya."
            textSize = 15f
            setTextColor(tintaSamar)
            setPadding(0, dp(8), 0, dp(20))
        })

        saklarTampil = saklar(
            akar, "Tampilkan tombol volume",
            "Ketuk untuk panel volume bawaan HP", prefs.tampil
        ) { nyala ->
            prefs.tampil = nyala
            if (nyala) mintaIzinLaluMulai()
            else if (prefs.tampilPower) mulaiLayanan() else hentikanLayanan()
        }

        pemisah(akar)
        saklar(
            akar, "Tampilkan tombol power",
            "Ketuk untuk menu daya HP, ketuk dua kali untuk kunci layar",
            prefs.tampilPower
        ) { nyala ->
            prefs.tampilPower = nyala
            when {
                !nyala ->
                    if (prefs.tampil) mulaiLayanan() else hentikanLayanan()
                !LayananAkses.sudahAktif(this) -> {
                    Toast.makeText(
                        this,
                        "Aktifkan layanan \"Tombol Volume — tombol power\" " +
                            "di pengaturan aksesibilitas",
                        Toast.LENGTH_LONG
                    ).show()
                    startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                }
                else -> mintaIzinLaluMulai()
            }
        }
        catatanPower = TextView(this).apply {
            textSize = 13.5f
            setTextColor(tintaSamar)
            setPadding(0, 0, 0, dp(14))
        }
        akar.addView(catatanPower)
        segarkanCatatanPower()

        pemisah(akar)
        label(akar, "Warna tombol")
        akar.addView(barisWarna())
        pemisah(akar)
        geseran(akar, "Kepekatan tombol", prefs.kepekatan, 30, 100, "%") { prefs.kepekatan = it }
        pemisah(akar)
        geseran(akar, "Ukuran tombol", prefs.ukuran, 28, 80, " dp") { prefs.ukuran = it }
        pemisah(akar)
        saklar(
            akar, "Bisu dengan ketuk dua kali",
            "Ketuk tombol dua kali untuk membisukan volume media", prefs.bisuKetukDua
        ) { prefs.bisuKetukDua = it }
        pemisah(akar)
        saklar(
            akar, "Kunci posisi tombol",
            "Tombol tidak bisa diseret", prefs.kunciPosisi
        ) { prefs.kunciPosisi = it }

        akar.addView(TextView(this).apply {
            text = "Riel Labs · versi 1.1.0"
            textSize = 13f
            setTextColor(tintaSamar)
            setPadding(0, dp(28), 0, 0)
        })

        return ScrollView(this).apply { addView(akar) }
    }

    private fun label(induk: LinearLayout, teks: String) {
        induk.addView(TextView(this).apply {
            text = teks
            textSize = 16f
            setTextColor(tinta)
            setPadding(0, dp(16), 0, dp(10))
        })
    }

    private fun pemisah(induk: LinearLayout) {
        induk.addView(View(this).apply {
            setBackgroundColor(Color.argb(28, 31, 36, 48))
        }, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(1)))
    }

    private fun saklar(
        induk: LinearLayout, judul: String, keterangan: String,
        awal: Boolean, saatBerubah: (Boolean) -> Unit
    ): Switch {
        val baris = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(14), 0, dp(14))
        }
        val teks = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        teks.addView(TextView(this).apply {
            text = judul; textSize = 16f; setTextColor(tinta)
        })
        teks.addView(TextView(this).apply {
            text = keterangan; textSize = 13.5f; setTextColor(tintaSamar)
        })
        baris.addView(teks, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        val sw = Switch(this).apply {
            isChecked = awal
            setOnCheckedChangeListener { _, nyala -> saatBerubah(nyala) }
        }
        baris.addView(sw)
        induk.addView(baris)
        return sw
    }

    private fun barisWarna(): View {
        val baris = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, 0, 0, dp(16))
        }
        Pengaturan.WARNA.forEachIndexed { i, (nama, latar, _) ->
            val lingkaran = View(this).apply {
                contentDescription = nama
                setOnClickListener {
                    prefs.warna = i
                    segarkanLingkaran()
                }
            }
            lingkaranWarna.add(lingkaran)
            val lp = LinearLayout.LayoutParams(dp(40), dp(40)).apply {
                marginEnd = dp(14)
            }
            baris.addView(lingkaran, lp)
        }
        segarkanLingkaran()
        return baris
    }

    private fun segarkanLingkaran() {
        lingkaranWarna.forEachIndexed { i, v ->
            val latar = Pengaturan.WARNA[i].second
            v.background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(latar)
                if (i == prefs.warna) setStroke(dp(3), merah)
                else setStroke(dp(1), Color.argb(40, 31, 36, 48))
            }
        }
    }

    private fun geseran(
        induk: LinearLayout, judul: String, awal: Int,
        min: Int, maks: Int, satuan: String, saatBerubah: (Int) -> Unit
    ) {
        label(induk, judul)
        val baris = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, 0, 0, dp(12))
        }
        val nilai = TextView(this).apply {
            text = "$awal$satuan"
            textSize = 14f
            setTextColor(tintaSamar)
            minWidth = dp(64)
            gravity = Gravity.END
        }
        val seek = SeekBar(this).apply {
            max = maks - min
            progress = awal - min
            progressTintList = android.content.res.ColorStateList.valueOf(merah)
            thumbTintList = android.content.res.ColorStateList.valueOf(merah)
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(sb: SeekBar, p: Int, dariPengguna: Boolean) {
                    val v = p + min
                    nilai.text = "$v$satuan"
                    if (dariPengguna) saatBerubah(v)
                }
                override fun onStartTrackingTouch(sb: SeekBar) = Unit
                override fun onStopTrackingTouch(sb: SeekBar) = Unit
            })
        }
        baris.addView(seek, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        baris.addView(nilai)
        induk.addView(baris)
    }

    private fun mintaIzinLaluMulai() {
        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1)
        }
        if (!Settings.canDrawOverlays(this)) {
            Toast.makeText(
                this,
                "Izinkan \"tampil di atas aplikasi lain\" untuk Tombol Volume",
                Toast.LENGTH_LONG
            ).show()
            startActivity(
                Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:$packageName")
                )
            )
        } else {
            mulaiLayanan()
        }
    }

    private fun mulaiLayanan() {
        startForegroundService(Intent(this, LayananTombol::class.java))
    }

    private fun hentikanLayanan() {
        stopService(Intent(this, LayananTombol::class.java))
    }
}
