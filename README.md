# Memo — Aplikasi Catatan Pribadi dengan Kunci PIN

## Perkenalan Aplikasi

**Memo** adalah aplikasi catatan pribadi berbasis Android yang dibangun menggunakan **Kotlin**, **Jetpack Compose (Material Design 3)**, **Navigation Compose**, dan arsitektur **MVVM**, dengan backend **Node.js & Express.js** dan basis data **PostgreSQL (Supabase)**. Aplikasi ini membantu pengguna mencatat teks maupun daftar tugas (*checklist*), menyimpan template catatan, mengelompokkan catatan dengan label, mengatur pengingat waktu, serta mengamankan catatan pribadi dengan kunci **PIN**.

Seluruh fitur mengacu pada dokumen **SRS Memo v1.2** (`docs/SRS_Memo_v1.2.docx`).

* **Repositori Aplikasi Android (ini):** [`0078_memo`](https://github.com/dfamrln/0078_memo)
* **Repositori REST API Backend:** [`0078_API_memo`](https://github.com/dfamrln/0078_API_memo)

---

## Cara Menjalankan

1. Jalankan backend dari repo `0078_API_memo` (lihat README di repo tersebut).
2. Buka project ini di Android Studio, tunggu Gradle sync selesai.
3. Alamat API diatur di `repositori/ContainerApp.kt` (`baseUrl`). Untuk HP asli isi dengan IP laptop (cek `ipconfig`, HP dan laptop di jaringan/hotspot yang sama); untuk emulator pakai `http://10.0.2.2:3000/`.
4. Jalankan aplikasi di emulator atau HP (Android 8.0 / API 26 ke atas).

---

## Status Fitur (Mengacu pada SRS v1.2)

| No | Fitur (Bab SRS) | Keterangan | Status |
| :--- | :--- | :--- | :--- |
| 3.1 | **Autentikasi** | Register, login, JWT (access & refresh token), logout, sesi tersimpan | Selesai (API & Android) |
| 3.2 | **Otorisasi** | Satu peran User, akses berdasarkan login dan kepemilikan data | Selesai (API), navigasi terlindungi (Android) |
| 3.3 | **Manajemen Catatan** | CRUDS catatan teks/checklist, pin, arsip, sampah, cari | Selesai (API & Android), kecuali kunci dan lampiran yang menyusul di fitur 3.8 dan 3.9 |
| 3.4 | **Manajemen Label** | CRUDS label (*many-to-many*) & filter catatan | Selesai (API & Android) |
| 3.5 | **Manajemen Item Checklist** | CRUDS item checklist di dalam catatan | Selesai (API & Android) |
| 3.6 | **Manajemen Pengingat** | CRUDS pengingat berwaktu & notifikasi lokal | Belum |
| 3.7 | **Manajemen Template Catatan** | CRUDS template & pakai saat membuat catatan | Belum |
| 3.8 | **Kunci Catatan (PIN)** | PIN, kunci otomatis, `FLAG_SECURE`, reset PIN | Selesai (API & Android); notifikasi dan ekspor catatan terkunci mengikuti fitur 3.6 dan 3.9 |
| 3.9 | **Penyimpanan File Lokal** | Lampiran foto (maks. 5 MB), ekspor & impor `.txt`/`.md` | Belum |

---

## Struktur Project

```
app/src/main/java/com/example/memo/
├── MainActivity.kt          # memanggil MemoApp()
├── PetaNavigasi.kt          # NavHost (Navigation Compose) + perpindahan saat login/logout
├── apiservice/              # ServiceApiMemo (Retrofit), AuthInterceptor, TokenAuthenticator
├── local/                   # TokenManager (DataStore, bukan Room), SesiBuka (token buka catatan, hanya di memori)
├── modeldata/               # DataAuth, DataCatatan, DataLabel, ResponseApi
├── repositori/              # ContainerApp (AplikasiMemo), RepositoryAuth, RepositoryCatatan, RepositoryLabel, RepositoryPin, PesanError
├── route/                   # DestinasiNavigasi, DestinasiLogin, DestinasiRegister, DestinasiHome, DestinasiEntry, DestinasiDetail, DestinasiEdit, DestinasiLabel, DestinasiKeamanan
├── view/                    # HalamanLogin, HalamanRegister, HalamanHome, HalamanEntry, HalamanDetail, HalamanEdit, HalamanLabel, HalamanKeamanan, BagianChecklist, DialogPin, LayarAman, MemoTopAppBar, FormatData
├── viewmodel/               # SesiViewModel, LoginViewModel, RegisterViewModel, HomeViewModel, EntryViewModel, DetailViewModel, EditViewModel, LabelViewModel, KeamananViewModel, PenyediaViewModel
└── ui/theme/
database/schema.sql          # skema PostgreSQL (Supabase)
docs/                        # SRS v1.2 dan kode PlantUML diagram
```

Arsitektur MVVM sesuai SRS: **View (Compose) → ViewModel (StateFlow) → Repository → REST API**.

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

### Minggu 4 – 5 (3 Desember 2026 – 16 Desember 2026) *(Gabungan Minggu 4 & 5)*
* **Revisi SRS ke v1.2:** biometrik dihapus (kunci catatan hanya dengan PIN), diagram dibuat ulang dengan PlantUML (use case, activity, ERD, kamus data), proyek dibagi menjadi dua repositori. Dokumen dan kode diagram disimpan di folder `docs/`.
* **Konfigurasi Android:** `minSdk` diturunkan ke 26 sesuai SRS (Android 8.0), penambahan Retrofit, OkHttp, DataStore, dan ViewModel Compose, serta izin `INTERNET`.
* **Lapisan data (MVVM):** `ApiService`, DTO, `TokenManager` (DataStore), interceptor `Authorization: Bearer`, dan refresh token otomatis saat access token kedaluwarsa (REQ-AUTH-6, REQ-AUTH-7).
* **Autentikasi terhubung ke API:** `AuthViewModel` untuk login, register (validasi dan pesan error per isian dari server), logout, dan pengecekan sesi saat aplikasi dibuka (REQ-AUTH-1 s.d. 9, REQ-OTO-2).
* **Daftar catatan dari API:** `CatatanViewModel` dengan pencarian ke server, catatan tersemat di atas, warna, label, ikon pin/gembok/pengingat/lampiran, keadaan kosong, serta pesan error dan tombol coba lagi (REQ-CAT-3, REQ-CAT-8, REQ-CAT-9, REQ-LOCK-4).
* **Form, detail, dan status catatan:** halaman tambah dan ubah catatan (judul, isi, tipe teks/checklist, pilihan warna tetap, label, item checklist awal) dengan validasi di bawah isian; halaman detail (isi, checklist, label, pengingat, waktu dibuat/diubah); aksi sematkan, arsipkan, pindah ke Sampah, pulihkan, dan hapus permanen dengan dialog konfirmasi; pilihan Catatan/Arsip/Sampah dan filter label di Home (REQ-CAT-1 s.d. 9).
* **Penataan ulang struktur folder:** mengikuti pola praktikum (apiservice, local, modeldata, repositori, route, view, viewmodel, `PetaNavigasi`, `PenyediaViewModel`, `SesiViewModel`) tanpa mengubah fitur.
* **Backend (`0078_API_memo`):** endpoint autentikasi, CRUDS catatan, dan CRUDS label selesai dan sudah diuji.

### Minggu 6 (17 Desember 2026 – 23 Desember 2026)
* **Database dipindah ke Supabase region Singapore:** project baru `memo-singapore` (ap-southeast-1) untuk mengurangi waktu tunggu dibanding region Seoul; skema dijalankan ulang dari `database/schema.sql`.
* **Perbaikan build dan konfigurasi:** salah ketik warna di `Color.kt`, `navigation-compose` dipindah ke version catalog, BOM Compose ganda dihapus, alamat API dipindah dari Gradle ke `ContainerApp.kt`.
* **Halaman Kelola Label:** daftar label beserta jumlah catatan, pencarian label, tambah dan ubah label (nama dan pilihan warna tetap) dengan validasi di bawah isian, hapus label dengan dialog konfirmasi, serta mengetuk label untuk menampilkan catatan berlabel tersebut di Home (REQ-LBL-1 s.d. 7).
* **Item checklist di halaman detail:** centang item (tampil tercoret dan langsung tersimpan), tambah item di bagian bawah, ubah teks, pindahkan urutan ke atas/bawah, hapus dengan konfirmasi, cari item, serta ringkasan "x dari y selesai" di detail dan daftar catatan (REQ-CHK-1 s.d. 6).
* **Kunci catatan dengan PIN:** halaman Pengaturan Keamanan untuk membuat PIN (4–6 digit, konfirmasi dua kali), mengubah PIN dengan PIN lama, dan reset PIN dengan password akun; kunci catatan dari menu detail atau saat membuat catatan; dialog PIN saat membuka catatan terkunci dengan verifikasi di server; buka kunci permanen dengan PIN; kunci kembali otomatis saat aplikasi ke background, layar mati, atau logout; `FLAG_SECURE` pada halaman yang menampilkan isi catatan terkunci (REQ-LOCK-1 s.d. 10).
* **Perbaikan kunci catatan:** PIN selalu diminta setiap kali catatan terkunci dibuka dari daftar; token buka hanya berlaku untuk satu catatan dan dibuang saat halaman detail ditutup atau saat catatan dikunci (REQ-LOCK-5).
