package com.riellabs.tombolvolume

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.ServiceInfo
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.media.AudioManager
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.provider.Settings
import android.view.Gravity
import android.view.MotionEvent
import android.view.WindowManager
import android.widget.ImageView
import android.widget.Toast
import com.riellabs.tombolvolume.Pengaturan.bisuKetukDua
import com.riellabs.tombolvolume.Pengaturan.kepekatan
import com.riellabs.tombolvolume.Pengaturan.kunciPosisi
import com.riellabs.tombolvolume.Pengaturan.posPowerX
import com.riellabs.tombolvolume.Pengaturan.posPowerY
import com.riellabs.tombolvolume.Pengaturan.posX
import com.riellabs.tombolvolume.Pengaturan.posY
import com.riellabs.tombolvolume.Pengaturan.tampil
import com.riellabs.tombolvolume.Pengaturan.tampilPower
import com.riellabs.tombolvolume.Pengaturan.ukuran
import com.riellabs.tombolvolume.Pengaturan.warna
import kotlin.math.abs

/**
 * Layanan latar yang menampilkan dua tombol melayang di atas aplikasi lain:
 * tombol volume (ketuk sekali panel volume bawaan HP, ketuk dua kali bisu)
 * dan tombol power (ketuk sekali menu daya bawaan HP, ketuk dua kali kunci
 * layar, lewat LayananAkses). Warna, kepekatan, ukuran, dan kunci posisi
 * berlaku untuk keduanya; posisi masing-masing diingat terpisah.
 */
class LayananTombol : Service() {

    private lateinit var wm: WindowManager
    private lateinit var prefs: SharedPreferences
    private lateinit var audio: AudioManager
    private val handler = Handler(Looper.getMainLooper())

    private var tombolVolume: ImageView? = null
    private var paramsVolume: WindowManager.LayoutParams? = null
    private var tombolPower: ImageView? = null
    private var paramsPower: WindowManager.LayoutParams? = null

    // Dipegang sebagai field agar pendengar perubahan tidak dibuang GC
    private val pendengar = SharedPreferences.OnSharedPreferenceChangeListener { _, kunci ->
        when (kunci) {
            "warna", "kepekatan", "ukuran" -> terapkanTampilan()
            "tampil", "tampil_power" -> segarkanTombol()
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        wm = getSystemService(WindowManager::class.java)
        prefs = Pengaturan.prefs(this)
        audio = getSystemService(AudioManager::class.java)
        mulaiForeground()
        prefs.registerOnSharedPreferenceChangeListener(pendengar)
        segarkanTombol()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        // Dipanggil ulang saat saklar berubah / layanan aksesibilitas berubah
        segarkanTombol()
        return START_STICKY
    }

    override fun onDestroy() {
        prefs.unregisterOnSharedPreferenceChangeListener(pendengar)
        tombolVolume?.let { runCatching { wm.removeView(it) } }
        tombolPower?.let { runCatching { wm.removeView(it) } }
        tombolVolume = null
        tombolPower = null
        super.onDestroy()
    }

    private fun mulaiForeground() {
        val kanal = NotificationChannel(
            "tombol_volume", "Tombol Volume", NotificationManager.IMPORTANCE_LOW
        )
        getSystemService(NotificationManager::class.java).createNotificationChannel(kanal)
        val buka = PendingIntent.getActivity(
            this, 0, Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val notif = Notification.Builder(this, "tombol_volume")
            .setSmallIcon(R.drawable.ic_suara)
            .setContentTitle("Tombol Volume aktif")
            .setContentText("Ketuk untuk membuka pengaturan")
            .setContentIntent(buka)
            .setOngoing(true)
            .build()
        if (Build.VERSION.SDK_INT >= 34) {
            startForeground(1, notif, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        } else {
            startForeground(1, notif)
        }
    }

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()

    /** Tampilkan/sembunyikan tiap tombol sesuai saklarnya masing-masing. */
    private fun segarkanTombol() {
        val bolehOverlay = Settings.canDrawOverlays(this)

        if (prefs.tampil && bolehOverlay) {
            if (tombolVolume == null) {
                val (iv, params) = buatTombol(
                    R.drawable.ic_suara, "Tombol volume",
                    prefs.posX, prefs.posY, resources.displayMetrics.heightPixels / 3,
                    simpanPosisi = { x, y -> prefs.posX = x; prefs.posY = y },
                    ketukDuaAktif = { prefs.bisuKetukDua },
                    aksiSekali = { tampilkanPanelBawaan() },
                    aksiDua = { alihBisu() }
                )
                tombolVolume = iv
                paramsVolume = params
                wm.addView(iv, params)
            }
        } else {
            tombolVolume?.let { runCatching { wm.removeView(it) } }
            tombolVolume = null
            paramsVolume = null
        }

        // Tombol power hanya tampil bila layanan aksesibilitas aktif
        if (prefs.tampilPower && bolehOverlay && LayananAkses.contoh != null) {
            if (tombolPower == null) {
                val (iv, params) = buatTombol(
                    R.drawable.ic_power, "Tombol power",
                    prefs.posPowerX, prefs.posPowerY,
                    resources.displayMetrics.heightPixels / 3 + dp(prefs.ukuran) + dp(12),
                    simpanPosisi = { x, y -> prefs.posPowerX = x; prefs.posPowerY = y },
                    ketukDuaAktif = { true },
                    aksiSekali = { menuDaya() },
                    aksiDua = { kunciLayar() }
                )
                tombolPower = iv
                paramsPower = params
                wm.addView(iv, params)
            }
        } else {
            tombolPower?.let { runCatching { wm.removeView(it) } }
            tombolPower = null
            paramsPower = null
        }

        terapkanTampilan()

        // Tidak ada tombol yang perlu dilayani: berhenti sendiri
        if (tombolVolume == null && tombolPower == null && !prefs.tampil) stopSelf()
    }

    private fun buatTombol(
        ikon: Int, deskripsi: String,
        posTersimpanX: Int, posTersimpanY: Int, yAwal: Int,
        simpanPosisi: (Int, Int) -> Unit,
        ketukDuaAktif: () -> Boolean,
        aksiSekali: () -> Unit,
        aksiDua: () -> Unit
    ): Pair<ImageView, WindowManager.LayoutParams> {
        val iv = ImageView(this).apply {
            setImageResource(ikon)
            scaleType = ImageView.ScaleType.CENTER_INSIDE
            contentDescription = deskripsi
        }
        val ukuranPx = dp(prefs.ukuran)
        val metrik = resources.displayMetrics
        val params = WindowManager.LayoutParams(
            ukuranPx, ukuranPx,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = if (posTersimpanX >= 0) posTersimpanX
                else metrik.widthPixels - ukuranPx - dp(16)
            y = if (posTersimpanY >= 0) posTersimpanY else yAwal
        }
        pasangSentuhan(iv, params, simpanPosisi, ketukDuaAktif, aksiSekali, aksiDua)
        return iv to params
    }

    /** Warna, kepekatan, ukuran dari pengaturan langsung berlaku ke kedua tombol. */
    private fun terapkanTampilan() {
        terapkanKe(tombolVolume, paramsVolume)
        terapkanKe(tombolPower, paramsPower)
    }

    private fun terapkanKe(iv: ImageView?, params: WindowManager.LayoutParams?) {
        if (iv == null || params == null) return
        val (_, latar, simbol) = Pengaturan.WARNA[prefs.warna]
        iv.background = GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(latar)
            setStroke(dp(1), Color.argb(40, 0, 0, 0))
        }
        iv.setColorFilter(simbol)
        iv.alpha = prefs.kepekatan / 100f
        val ukuranPx = dp(prefs.ukuran)
        if (params.width != ukuranPx) {
            params.width = ukuranPx
            params.height = ukuranPx
            jepitKeLayar(params)
            runCatching { wm.updateViewLayout(iv, params) }
        }
        val pad = ukuranPx / 4
        iv.setPadding(pad, pad, pad, pad)
    }

    private fun jepitKeLayar(params: WindowManager.LayoutParams) {
        val metrik = resources.displayMetrics
        params.x = params.x.coerceIn(0, (metrik.widthPixels - params.width).coerceAtLeast(0))
        params.y = params.y.coerceIn(0, (metrik.heightPixels - params.height).coerceAtLeast(0))
    }

    private fun pasangSentuhan(
        iv: ImageView, params: WindowManager.LayoutParams,
        simpanPosisi: (Int, Int) -> Unit,
        ketukDuaAktif: () -> Boolean,
        aksiSekali: () -> Unit,
        aksiDua: () -> Unit
    ) {
        var awalX = 0; var awalY = 0
        var sentuhX = 0f; var sentuhY = 0f
        var terseret = false
        var ketukTerakhir = 0L
        val ketukSekali = Runnable { aksiSekali() }

        iv.setOnTouchListener { _, e ->
            when (e.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    awalX = params.x; awalY = params.y
                    sentuhX = e.rawX; sentuhY = e.rawY
                    terseret = false
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = (e.rawX - sentuhX).toInt()
                    val dy = (e.rawY - sentuhY).toInt()
                    if (abs(dx) > dp(6) || abs(dy) > dp(6)) terseret = true
                    if (terseret && !prefs.kunciPosisi) {
                        params.x = awalX + dx
                        params.y = awalY + dy
                        jepitKeLayar(params)
                        runCatching { wm.updateViewLayout(iv, params) }
                    }
                    true
                }
                MotionEvent.ACTION_UP -> {
                    if (terseret) {
                        if (!prefs.kunciPosisi) simpanPosisi(params.x, params.y)
                    } else if (ketukDuaAktif()) {
                        val kini = System.currentTimeMillis()
                        if (kini - ketukTerakhir < 300) {
                            handler.removeCallbacks(ketukSekali)
                            ketukTerakhir = 0
                            aksiDua()
                        } else {
                            ketukTerakhir = kini
                            handler.postDelayed(ketukSekali, 300)
                        }
                    } else {
                        aksiSekali()
                    }
                    true
                }
                else -> false
            }
        }
    }

    private fun alihBisu() {
        audio.adjustStreamVolume(
            AudioManager.STREAM_MUSIC, AudioManager.ADJUST_TOGGLE_MUTE,
            AudioManager.FLAG_SHOW_UI
        )
    }

    /** Ketuk sekali: munculkan panel volume bawaan HP, tanpa mengubah volume. */
    private fun tampilkanPanelBawaan() {
        audio.adjustStreamVolume(
            AudioManager.STREAM_MUSIC,
            AudioManager.ADJUST_SAME,
            AudioManager.FLAG_SHOW_UI
        )
    }

    /** Ketuk sekali tombol power: menu daya bawaan HP lewat layanan aksesibilitas. */
    private fun menuDaya() {
        if (LayananAkses.contoh?.menuDaya() != true) beriTahuAksesMati()
    }

    /** Ketuk dua kali tombol power: kunci layar. */
    private fun kunciLayar() {
        if (LayananAkses.contoh?.kunciLayar() != true) beriTahuAksesMati()
    }

    private fun beriTahuAksesMati() {
        Toast.makeText(
            this,
            "Aktifkan layanan aksesibilitas \"Tombol Volume — tombol power\" di pengaturan HP",
            Toast.LENGTH_LONG
        ).show()
        segarkanTombol()
    }
}
