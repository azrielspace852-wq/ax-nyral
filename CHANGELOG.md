# Changelog — Nyral

All notable changes to the Nyral application are documented in this file.

## [v2.8.31] — 2026-11-04 (unreleased)

### UI/UX & Tema
- Tampilan diperbarui agar lebih rapi, profesional, elegan, nyaman, dan responsif.
- Implementasi dukungan 2 tema: **Dark Mode** dan **Light Mode**, dengan opsi **System** (mengikuti pengaturan perangkat).
- Warna surface, teks, divider, input, dan bubble disesuaikan untuk tema gelap dan terang melalui `values/colors.xml` dan `values-night/colors.xml`.
- Semua elemen UI diverifikasi tidak ada yang rusak atau tidak berfungsi.

### Lokalisasi (Bahasa)
- Implementasi dukungan 3 bahasa: **Indonesia**, **English**, dan **System** (mengikuti pengaturan perangkat).
- `values/strings.xml` diubah menjadi Bahasa Indonesia sebagai default.
- `values-en/strings.xml` berisi terjemahan Inggris lengkap.
- `values-in/strings.xml` (baru) berisi terjemahan Indonesia lengkap.
- Semua Activity (`BaseActivity`, `MainActivity`, `SettingsActivity`, `AppearanceActivity`, `AboutActivity`, dan semua activity pengaturan lainnya) menerapkan bahasa tersimpan melalui `LanguageManager` sebelum tampilan disusun.
- Pengaturan Bahasa ditambahkan di SettingsActivity dengan 3 opsi; perubahan langsung berlaku (recreate).

### Fitur Donasi
- Popup donasi muncul saat pertama kali aplikasi digunakan dan secara berkala setiap 5 hari sekali.
- Sistem donasi sukarela (seikhlasnya), bukan sistem langganan.
- Teks wajib ditampilkan: "Give a generous donation to buy coffee from the developer".
- Tombol donasi mengarahkan ke: https://axion-hub.axn.cc.cd/donate
- Pengguna dapat menutup popup (tidak dipaksa).

### Lisensi & Legalitas
- Lisensi proyek diubah dari **MIT** menjadi **EULA Proprietary** (lihat [LICENSE](LICENSE)).
- Aplikasi tetap sepenuhnya gratis, namun source code tidak akan dipublikasikan lagi (closed-source).
- Halaman Syarat & Ketentuan diperbarui dengan informasi: gratis, closed-source, pembatasan tanggung jawab, privasi, dan URL donasi.

### CI/CD (Build Pipeline)
- Konfigurasi pipeline build menggunakan **GitHub Actions** dengan runner Linux (`.github/workflows/build.yml`).
- Runner: `ubuntu-latest`, JDK 17, Android SDK.
- Langkah: checkout, setup JDK, setup Android SDK, cache Gradle, assembleDebug, Detekt static analysis, unit tests, upload APK artifact.

### Dokumentasi
- `README.md` diperbarui: lisensi EULA, dukungan 3 bahasa, tema Dark/Light/System, fitur donasi.
- `CHANGELOG.md` (baru) dibuat untuk mencatat semua pembaruan.
- `docs/README.md` dan dokumen terkait disesuaikan.
