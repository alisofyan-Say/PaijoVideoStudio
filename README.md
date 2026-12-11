# Paijo Video Studio — Android project v0.1.0

Aplikasi editor video Android orisinal yang dikembangkan bertahap.

## Fitur yang sudah ada pada fondasi v0.1.0
- Halaman utama Paijo Video Studio.
- Tombol Video Baru.
- Pemilih video dari perangkat melalui Android Storage Access Framework.
- Workspace editor awal.
- Preview dan kontrol pemutaran video menggunakan AndroidX Media3 ExoPlayer.
- Kerangka visual timeline dan pintasan alat.

## Belum diimplementasikan
- Penyimpanan daftar proyek secara persisten.
- Trim, split, multi-clip timeline yang dapat diedit.
- Audio track, teks/subtitle, efek, transisi, keyframe.
- Rendering dan ekspor MP4.
- Fitur AI.

Tombol yang belum berfungsi ditampilkan sebagai placeholder, bukan diklaim sudah bekerja.

## Membuka proyek
1. Ekstrak ZIP.
2. Buka folder `PaijoVideoStudio` melalui Android Studio.
3. Gunakan JDK 17.
4. Izinkan Gradle melakukan sinkronisasi dan mengunduh dependensi.
5. Jalankan pada perangkat Android atau emulator.

## Membuat APK debug
Di Android Studio: **Build > Build Bundle(s) / APK(s) > Build APK(s)**.

Atau dari terminal pada folder proyek (setelah Gradle tersedia):
`gradle assembleDebug`

APK debug biasanya berada di:
`app/build/outputs/apk/debug/app-debug.apk`

## Catatan
Ini adalah source project awal, bukan APK yang sudah dikompilasi dan diuji. Proyek membutuhkan Android Studio/Android SDK dan sinkronisasi Gradle untuk menghasilkan APK.

## Build otomatis melalui GitHub Actions

Workflow sudah disiapkan di `.github/workflows/android-build.yml`.

1. Buat repository GitHub baru bernama `PaijoVideoStudio` (Public atau Private).
2. Unggah seluruh isi folder proyek ini ke root repository, termasuk folder tersembunyi `.github`.
3. Pastikan branch utama bernama `main` atau `master`.
4. Buka tab **Actions** di repository.
5. Pilih workflow **Android APK Build**. Workflow juga berjalan otomatis saat ada push atau pull request.
6. Setelah workflow berhasil, buka hasil run dan unduh artifact `PaijoVideoStudio-debug-apk`.
7. Ekstrak artifact; di dalamnya terdapat `app-debug.apk`.

Build ini menghasilkan APK debug untuk pengujian, bukan APK release bertanda tangan untuk distribusi publik.

## Batasan versi 0.1.0

Build yang berhasil hanya membuktikan proyek dapat dikompilasi. Fitur editing lanjutan belum tersedia pada versi ini. Selalu uji APK di perangkat Android sebelum dipakai.
