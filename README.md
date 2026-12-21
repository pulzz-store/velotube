# VeloTube (Android Client — Tanpa Iklan)

Kerangka aplikasi Android **Kotlin + Jetpack Compose** dengan tampilan *dark mode* ala YouTube, menggunakan:
- **NewPipeExtractor (`v0.27.2`)** untuk mengambil feed, pencarian, dan stream video/audio langsung tanpa API key & tanpa akun Google.
- **Media3 ExoPlayer** untuk pemutaran adaptif, pemilihan kualitas, *mini-player*, mode **Audio Latar**, dan **Picture-in-Picture (PiP)**.
- **SponsorBlock API** untuk otomatis melompati segmen sponsor, intro, dan outro.
- **Room Database** untuk menyimpan riwayat tonton & langganan channel secara lokal.
- **GitHub Actions** (`.github/workflows/build-apk.yml`) untuk mem-build `.apk` otomatis di cloud dan merilisnya ke **GitHub Releases**.

## Cara Deploy & Build APK di GitHub

1. Ekstrak file `velotube-android.zip`.
2. Buat repository baru di GitHub (misal `velotube-android`).
3. Upload / push seluruh isi folder ke branch `main`:
   ```bash
   git init
   git add .
   git commit -m "Initial VeloTube project"
   git branch -M main
   git remote add origin https://github.com/USERNAME/velotube-android.git
   git push -u origin main
   ```
4. Buka tab **Actions** di repositori GitHub — workflow **Build & Release VeloTube APK** akan otomatis mulai membuat `VeloTube-debug.apk`.
5. Setelah selesai, unduh APK dari bagian **Artifacts** di run tersebut.

## Cara Merilis APK Bertanda Tangan ke Tab Releases

Jika ingin APK release otomatis muncul di tab **Releases**:
1. Buat keystore lokal:
   ```bash
   keytool -genkey -v -keystore release.keystore -alias velotube -keyalg RSA -keysize 2048 -validity 10000
   ```
2. Convert ke base64 dan simpan di **Settings → Secrets and variables → Actions** dengan nama:
   - `KEYSTORE_BASE64`
   - `KEYSTORE_PASSWORD`
   - `KEY_ALIAS`
   - `KEY_PASSWORD`
3. Push tag versi baru:
   ```bash
   git tag v1.0.0
   git push origin v1.0.0
   ```
GitHub Actions otomatis membangun dan mengunggah APK ke **Releases**.

## Tips Pemeliharaan
Jika suatu saat YouTube mengubah sistemnya dan video gagal dimuat, cukup naikkan versi `NewPipeExtractor` di `app/build.gradle.kts`, lalu push perubahan ke GitHub agar APK baru langsung terbangun.

## Lisensi
Proyek ini menggunakan **GPL-3.0** mengikuti lisensi `NewPipeExtractor`.
