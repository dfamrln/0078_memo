# Memo — Aplikasi Catatan Pribadi dengan Kunci PIN dan Biometrik

## Perkenalan Aplikasi

**Memo** adalah aplikasi catatan pribadi berbasis Android yang dibangun menggunakan **Kotlin**, **Jetpack Compose (Material Design 3)**, **Navigation Compose**, dan basis data **PostgreSQL (Supabase)** dengan backend **Node.js & Express.js**. Aplikasi ini dirancang untuk membantu pengguna mencatat teks maupun daftar tugas (*checklist*), menyimpan template catatan, mengelompokkan catatan dengan label, mengatur pengingat waktu, serta mengamankan catatan pribadi menggunakan kunci **PIN dan biometrik**.

* **Repositori Aplikasi Android:** `0078_Memo`
* **Repositori REST API Backend:** `0078_API_memo`

---

## Status Fitur (Mengacu pada SRS v1.1)

| Fitur | Keterangan | Status |
| :--- | :--- | :--- |
| **Autentikasi** | Register, login, JWT (access & refresh token), logout | Sedang dikerjakan |
| **Manajemen Catatan** | CRUDS catatan teks/checklist, pin, arsip, sampah, cari | Sedang dikerjakan |
| **Manajemen Label** | CRUDS label (*many-to-many*) & filter catatan | Belum |
| **Manajemen Checklist** | CRUDS item checklist di dalam catatan | Belum |
| **Manajemen Pengingat** | CRUDS pengingat berwaktu & notifikasi lokal | Belum |
| **Template Catatan** | CRUDS template catatan & pakai saat buat catatan | Belum |
| **Kunci Catatan** | Verifikasi PIN, `BiometricPrompt`, auto-lock & `FLAG_SECURE` | Belum |
| **Penyimpanan File Lokal** | Lampiran foto (maks. 5 MB), ekspor & impor `.txt`/`.md` | Belum |

---

## Progress Mingguan (Weekly Progress)

### Minggu 1 – 2 (12 November 2026 – 25 November 2026) *(Gabungan Minggu 1 & 2)*
* **Inisiasi Proyek & Navigasi:** Setup repositori `0078_Memo`, konfigurasi `.gitignore`, inisialisasi proyek Android Jetpack Compose, serta pembuatan rute navigasi aplikasi (`Screen.kt`).
* **Perancangan Basis Data PostgreSQL:** Penyusunan skema awal basis data PostgreSQL (`database/schema.sql`) untuk peran User.
* **Antarmuka Autentikasi (`LoginScreen` & `RegisterScreen`):** Pembuatan halaman masuk dan pendaftaran akun lengkap dengan validasi input berbahasa Indonesia sesuai spesifikasi SRS.
* **Antarmuka Beranda Catatan (`CatatanListScreen`):** Pembuatan tampilan daftar catatan utama dengan fitur pencarian, penanda catatan tersemat (*pin*), dan indikator catatan terkunci.

### Minggu 3 (26 November 2026 – 2 Desember 2026)
* **Pembaruan Skema Basis Data (8 Tabel & Supabase):** Penyesuaian `database/schema.sql` mengikuti SRS v1.1 (penambahan tabel `template_catatan`, penghapusan peran Admin, aktivasi RLS, serta penerapan skema di Supabase PostgreSQL).
* **Inisialisasi Backend REST API (`0078_API_memo`):** Setup proyek Express.js, konfigurasi koneksi database Supabase (`pg`), dan pengujian endpoint `/api/health`.
