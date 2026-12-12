# Tombol Volume

Aplikasi Android buatan Riel Labs dengan dua tombol kecil melayang di atas
aplikasi lain: tombol volume dan tombol power. Tanpa iklan dan tanpa izin
internet.

## Fitur

### Tombol volume

- Ketuk sekali untuk memunculkan panel volume bawaan HP.
- Ketuk dua kali untuk membisukan atau mengembalikan suara media
  (dapat dimatikan di pengaturan).

### Tombol power

- Ketuk sekali untuk memunculkan menu daya bawaan HP, sama seperti menahan
  tombol power fisik. Aplikasi tidak mematikan HP secara langsung; pilihan
  terakhir tetap dilakukan pengguna pada menu sistem.
- Ketuk dua kali untuk mengunci layar.

### Pengaturan

- Tampilkan atau sembunyikan tombol volume dan tombol power secara terpisah.
- Pilih warna tombol.
- Atur kepekatan (transparansi) dan ukuran tombol; ukuran minimum 28 dp.
- Kunci posisi tombol agar tidak bergeser.
- Posisi masing-masing tombol diingat.
- Perubahan warna, kepekatan, dan ukuran langsung berlaku untuk kedua tombol.

## Cara pasang

1. Unduh `TombolVolume-v1.1.0.apk` dari halaman **Releases** repo ini.
2. Pasang APK tersebut di HP Android 8.0 atau lebih baru.
3. Buka aplikasi, lalu nyalakan tombol yang ingin dipakai.
4. Izinkan aplikasi tampil di atas aplikasi lain ketika diminta Android.

## Izin dan privasi

- **Tampil di atas aplikasi lain**: diperlukan agar tombol dapat melayang di
  atas aplikasi lain.
- **Layanan aksesibilitas**: hanya diperlukan untuk tombol power, agar
  aplikasi dapat meminta Android menampilkan menu daya bawaan dan mengunci
  layar. Layanan aksesibilitas Tombol Volume tidak membaca isi layar.
- **Notifikasi dan layanan latar**: dipakai agar tombol tetap tampil selama
  diaktifkan.
- Aplikasi tidak meminta izin internet dan tidak menampilkan iklan.

## Merakit dari sumber

Kebutuhan: JDK 17, Gradle 8.7, dan Android SDK 34.

```bash
gradle assembleDebug
```

APK hasil rakit berada di `app/build/outputs/apk/debug/`.
Konfigurasi tanda tangan tetap bersifat opsional dan dibaca dari variabel
lingkungan `KEYSTORE_TETAP`, `KEYSTORE_PASSWORD`, dan `KEY_PASSWORD`; berkas
keystore tidak disertakan di repo ini.

Paket aplikasi: `com.riellabs.tombolvolume`
