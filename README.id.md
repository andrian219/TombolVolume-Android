<p align="center"><a href="README.md">English</a> | <a href="README.id.md">Bahasa Indonesia</a></p>

<p align="center">
  <img src="docs/logo.png" alt="Logo Tombol Volume" width="140">
</p>

# Tombol Volume

<p align="center">
  <a href="LICENSE"><img src="https://img.shields.io/badge/Lisensi-GPL--3.0-blue.svg" alt="Lisensi GPL-3.0"></a>
  <a href="https://github.com/andrian219/TombolVolume-Android/releases/latest"><img src="https://img.shields.io/github/v/release/andrian219/TombolVolume-Android?label=Versi&amp;color=informational" alt="Versi terbaru"></a>
  <a href="https://github.com/andrian219/TombolVolume-Android/releases"><img src="https://img.shields.io/github/downloads/andrian219/TombolVolume-Android/total?label=Unduhan" alt="Unduhan"></a>
</p>

<p align="center">
  <a href="https://github.com/andrian219/TombolVolume-Android/releases/latest"><img src="https://img.shields.io/badge/Unduh_APK-Terbaru-1DB954?style=for-the-badge&amp;logo=android&amp;logoColor=white" alt="Unduh APK terbaru" height="40"></a>
</p>

Tombol Volume adalah aplikasi Android buatan Riel Labs dengan dua tombol kecil yang melayang di atas aplikasi lain, yaitu tombol volume dan tombol daya. Aplikasi ini tidak menampilkan iklan dan tidak memerlukan izin internet.

## Tampilan Aplikasi

<p align="center">
  <img src="docs/tampilan-pengaturan.jpg" alt="Pengaturan Tombol Volume" width="720">
</p>

<p align="center">
  <em>Pengaturan: warna, kepekatan, dan ukuran tombol.</em>
</p>

## Fitur

### Tombol Volume

- Ketuk satu kali untuk menampilkan panel volume bawaan perangkat.
- Ketuk dua kali untuk membisukan atau mengembalikan suara media (dapat dinonaktifkan di pengaturan).

### Tombol Daya

- Ketuk satu kali untuk menampilkan menu daya bawaan perangkat, sama seperti menahan tombol daya fisik. Aplikasi tidak mematikan perangkat secara langsung; pilihan terakhir tetap dilakukan oleh pengguna pada menu sistem.
- Ketuk dua kali untuk mengunci layar.

### Pengaturan

- Menampilkan atau menyembunyikan tombol volume dan tombol daya secara terpisah.
- Memilih warna tombol.
- Mengatur kepekatan (transparansi) dan ukuran tombol; ukuran minimum 28 dp.
- Mengunci posisi tombol agar tidak bergeser.
- Posisi masing-masing tombol diingat oleh aplikasi.
- Perubahan warna, kepekatan, dan ukuran langsung berlaku untuk kedua tombol.

## Cara Pemasangan

1. Unduh `TombolVolume-v1.1.0.apk` dari halaman **Releases** repositori ini.
2. Pasang berkas APK tersebut pada perangkat Android 8.0 atau lebih baru.
3. Buka aplikasi, kemudian aktifkan tombol yang ingin digunakan.
4. Izinkan aplikasi tampil di atas aplikasi lain ketika diminta oleh Android.

## Izin dan Privasi

- **Tampil di atas aplikasi lain**: diperlukan agar tombol dapat melayang di atas aplikasi lain.
- **Layanan aksesibilitas**: hanya diperlukan untuk tombol daya, agar aplikasi dapat meminta Android menampilkan menu daya bawaan dan mengunci layar. Layanan aksesibilitas Tombol Volume tidak membaca isi layar.
- **Notifikasi dan layanan latar**: digunakan agar tombol tetap tampil selama diaktifkan.
- Aplikasi tidak meminta izin internet dan tidak menampilkan iklan.

## Merakit dari Sumber

Kebutuhan: JDK 17, Gradle 8.7, dan Android SDK 34.

```bash
gradle assembleDebug
```

Berkas APK hasil rakitan berada di `app/build/outputs/apk/debug/`. Konfigurasi tanda tangan tetap bersifat opsional dan dibaca dari variabel lingkungan `KEYSTORE_TETAP`, `KEYSTORE_PASSWORD`, dan `KEY_PASSWORD`; berkas keystore tidak disertakan di repositori ini.

Paket aplikasi: `com.riellabs.tombolvolume`

## Lisensi

Proyek ini dilisensikan di bawah Lisensi GPL-3.0. Lihat berkas [LICENSE](LICENSE) untuk keterangan lengkap.

## Dukung

<p align="center"><a href="https://trakteer.id/riel283"><img src="https://img.shields.io/badge/Dukung_di-Trakteer-BF1E2E?style=for-the-badge" alt="Dukung di Trakteer" height="40"></a></p>
