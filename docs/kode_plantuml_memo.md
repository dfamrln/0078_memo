# Kode PlantUML Memo (v1.2, PIN saja)
Cara pakai: buka https://www.plantuml.com/plantuml/uml, hapus isi editor, paste satu blok kode (dari `@startuml` sampai `@enduml`), lalu klik Submit. Satu blok = satu gambar.

## Use Case Diagram

```plantuml
@startuml
left to right direction
skinparam packageStyle rectangle
actor "User" as U

rectangle "Sistem Memo" {
  usecase "Register dan Login" as UC1
  usecase "Kelola Catatan\n(tambah, lihat, ubah, hapus, cari)" as UC2
  usecase "Kelola Label" as UC3
  usecase "Kelola Item Checklist" as UC4
  usecase "Kelola Pengingat" as UC5
  usecase "Kelola Template Catatan" as UC6
  usecase "Gunakan Template" as UC7
  usecase "Buat dan Ubah PIN" as UC8
  usecase "Buka Catatan Terkunci" as UC9
  usecase "Verifikasi PIN" as UC10
  usecase "Lampiran Foto, Ekspor, dan Impor" as UC11
}

U --> UC1
U --> UC2
U --> UC3
U --> UC4
U --> UC5
U --> UC6
U --> UC8
U --> UC9
U --> UC11

UC7 .> UC2 : <<extend>>
UC9 .> UC10 : <<include>>
@enduml
```

## Activity Diagram: Login dan Refresh Token

```plantuml
@startuml
title Activity Diagram - Login dan Refresh Token
|User|
start
:Buka aplikasi;
|Aplikasi|
:Baca token dari DataStore;
if (Access token masih valid?) then (ya)
  :Masuk ke Beranda;
else (tidak)
  if (Refresh token ada?) then (ya)
    :POST /api/auth/refresh;
    |API|
    :Cek refresh token (hash) di database;
    if (Valid dan belum kedaluwarsa?) then (ya)
      :Terbitkan access token baru;
      |Aplikasi|
      :Simpan token baru;
      :Masuk ke Beranda;
      stop
    else (tidak)
      |Aplikasi|
      :Hapus token lama;
    endif
  else (tidak)
  endif
  |User|
  repeat
    :Isi email dan password;
    |API|
    :POST /api/auth/login;
    :Cek email dan bcrypt password;
  repeat while (Kredensial benar?) is (tidak: tampilkan pesan gagal) not (ya)
  :Kirim access dan refresh token;
  |Aplikasi|
  :Simpan token di DataStore;
  :Masuk ke Beranda;
endif
stop
@enduml
```

## Activity Diagram: Membuat Catatan

```plantuml
@startuml
title Activity Diagram - Membuat Catatan
|User|
start
:Tekan tombol tambah catatan;
if (Pakai template?) then (ya)
  :Pilih template;
  |Aplikasi|
  :Isi judul, isi, dan warna dari template;
else (tidak)
endif
|User|
repeat
  :Isi judul, isi, tipe, warna, label;
  |Aplikasi|
  backward:Tampilkan pesan validasi;
repeat while (Judul terisi dan valid?) is (tidak) not (ya)
:POST /api/catatan + access token;
|API|
:Verifikasi JWT;
:Simpan ke tabel catatan dengan user_id;
if (Ada label atau item checklist?) then (ya)
  :Simpan catatan_label dan checklist_item;
else (tidak)
endif
:Kirim respons 201;
|Aplikasi|
:Perbarui daftar catatan;
|User|
:Melihat catatan baru;
stop
@enduml
```

## Activity Diagram: Membuka Catatan Terkunci (PIN)

```plantuml
@startuml
title Activity Diagram - Membuka Catatan Terkunci
|User|
start
:Pilih catatan bergembok;
|Aplikasi|
:Tampilkan layar input PIN;
|User|
repeat
  :Masukkan PIN;
  |API|
  :POST /api/pin/verify;
  :Cocokkan PIN dengan bcrypt hash;
repeat while (PIN benar?) is (tidak: tampilkan PIN salah) not (ya)
:GET /api/catatan/{id} (isi lengkap);
|Aplikasi|
:Aktifkan FLAG_SECURE;
:Tampilkan isi catatan;
|User|
:Baca atau ubah catatan;
|Aplikasi|
:Aplikasi ke latar belakang;
:Kunci kembali otomatis;
stop
@enduml
```

## ERD

```plantuml
@startuml
hide circle
skinparam linetype ortho

entity users {
  *id : SERIAL <<PK>>
  --
  nama : VARCHAR(100)
  email : VARCHAR(150) <<UK>>
  password_hash : TEXT
  pin_hash : TEXT
  role : VARCHAR(10)
  created_at : TIMESTAMP
}
entity catatan {
  *id : SERIAL <<PK>>
  --
  user_id : INT <<FK>>
  judul : VARCHAR(100)
  isi : TEXT
  tipe : VARCHAR(10)
  warna : VARCHAR(7)
  is_pinned : BOOLEAN
  is_archived : BOOLEAN
  is_locked : BOOLEAN
  lampiran : VARCHAR(255)
  deleted_at : TIMESTAMP
  created_at : TIMESTAMP
  updated_at : TIMESTAMP
}
entity label {
  *id : SERIAL <<PK>>
  --
  user_id : INT <<FK>>
  nama : VARCHAR(30)
  warna : VARCHAR(7)
}
entity catatan_label {
  *catatan_id : INT <<PK, FK>>
  *label_id : INT <<PK, FK>>
  --
}
entity checklist_item {
  *id : SERIAL <<PK>>
  --
  catatan_id : INT <<FK>>
  teks : VARCHAR(200)
  is_checked : BOOLEAN
  urutan : INT
}
entity pengingat {
  *id : SERIAL <<PK>>
  --
  catatan_id : INT <<FK>>
  waktu_pengingat : TIMESTAMPTZ
  keterangan : VARCHAR(100)
  is_active : BOOLEAN
}
entity template_catatan {
  *id : SERIAL <<PK>>
  --
  user_id : INT <<FK>>
  nama_template : VARCHAR(50)
  judul_default : VARCHAR(100)
  isi_default : TEXT
  warna : VARCHAR(7)
}
entity refresh_tokens {
  *id : SERIAL <<PK>>
  --
  user_id : INT <<FK>>
  token_hash : TEXT
  expires_at : TIMESTAMP
}

users ||--o{ catatan
users ||--o{ label
users ||--o{ template_catatan
users ||--o{ refresh_tokens
catatan ||--o{ checklist_item
catatan ||--o{ pengingat
catatan ||--o{ catatan_label
label ||--o{ catatan_label
@enduml
```

## Kamus Data

```plantuml
@startuml
skinparam defaultFontName SansSerif
skinparam NoteBackgroundColor #FFFFFF
skinparam NoteBorderColor #555555
title Kamus Data - Aplikasi Memo

note as T_users
  **Tabel: users**
  |= Field |= Tipe data |= Key |= Null |= Keterangan |
  | id | SERIAL | PK | Tidak | ID unik pengguna |
  | nama | VARCHAR(100) | - | Tidak | Nama lengkap |
  | email | VARCHAR(150) | UK | Tidak | Email login (unik) |
  | password_hash | TEXT | - | Tidak | Hash bcrypt password |
  | pin_hash | TEXT | - | Ya | Hash bcrypt PIN, kosong jika belum dibuat |
  | role | VARCHAR(10) | - | Tidak | Peran pengguna, nilai 'user' |
  | created_at | TIMESTAMP | - | Tidak | Waktu akun dibuat |
end note
note as T_catatan
  **Tabel: catatan**
  |= Field |= Tipe data |= Key |= Null |= Keterangan |
  | id | SERIAL | PK | Tidak | ID unik catatan |
  | user_id | INT | FK | Tidak | Pemilik catatan |
  | judul | VARCHAR(100) | - | Tidak | Judul catatan |
  | isi | TEXT | - | Ya | Isi catatan (teks) |
  | tipe | VARCHAR(10) | - | Tidak | 'teks' atau 'checklist' |
  | warna | VARCHAR(7) | - | Tidak | Kode warna HEX, default #FFFFFF |
  | is_pinned | BOOLEAN | - | Tidak | Disematkan di atas |
  | is_archived | BOOLEAN | - | Tidak | Diarsipkan |
  | is_locked | BOOLEAN | - | Tidak | Dikunci dengan PIN, default FALSE |
  | lampiran | VARCHAR(255) | - | Ya | Nama file lampiran foto |
  | deleted_at | TIMESTAMP | - | Ya | Waktu masuk sampah (soft delete) |
  | created_at | TIMESTAMP | - | Tidak | Waktu dibuat |
  | updated_at | TIMESTAMP | - | Tidak | Waktu terakhir diubah |
end note
T_users -[hidden]down- T_catatan
note as T_label
  **Tabel: label**
  |= Field |= Tipe data |= Key |= Null |= Keterangan |
  | id | SERIAL | PK | Tidak | ID unik label |
  | user_id | INT | FK | Tidak | Pemilik label |
  | nama | VARCHAR(30) | - | Tidak | Nama label (unik per user) |
  | warna | VARCHAR(7) | - | Tidak | Kode warna HEX |
end note
T_catatan -[hidden]down- T_label
note as T_catatan_label
  **Tabel: catatan_label**
  |= Field |= Tipe data |= Key |= Null |= Keterangan |
  | catatan_id | INT | PK, FK | Tidak | ID catatan |
  | label_id | INT | PK, FK | Tidak | ID label |
end note
T_label -[hidden]down- T_catatan_label
note as T_checklist_item
  **Tabel: checklist_item**
  |= Field |= Tipe data |= Key |= Null |= Keterangan |
  | id | SERIAL | PK | Tidak | ID unik item |
  | catatan_id | INT | FK | Tidak | Catatan induk |
  | teks | VARCHAR(200) | - | Tidak | Teks item |
  | is_checked | BOOLEAN | - | Tidak | Status centang, default FALSE |
  | urutan | INT | - | Tidak | Urutan tampil, default 0 |
end note
T_catatan_label -[hidden]down- T_checklist_item
note as T_pengingat
  **Tabel: pengingat**
  |= Field |= Tipe data |= Key |= Null |= Keterangan |
  | id | SERIAL | PK | Tidak | ID unik pengingat |
  | catatan_id | INT | FK | Tidak | Catatan terkait |
  | waktu_pengingat | TIMESTAMPTZ | - | Tidak | Waktu notifikasi |
  | keterangan | VARCHAR(100) | - | Ya | Keterangan pengingat |
  | is_active | BOOLEAN | - | Tidak | Aktif atau tidak, default TRUE |
end note
T_checklist_item -[hidden]down- T_pengingat
note as T_template_catatan
  **Tabel: template_catatan**
  |= Field |= Tipe data |= Key |= Null |= Keterangan |
  | id | SERIAL | PK | Tidak | ID unik template |
  | user_id | INT | FK | Tidak | Pemilik template |
  | nama_template | VARCHAR(50) | - | Tidak | Nama template (unik per user) |
  | judul_default | VARCHAR(100) | - | Ya | Judul bawaan |
  | isi_default | TEXT | - | Ya | Isi bawaan |
  | warna | VARCHAR(7) | - | Tidak | Warna bawaan, default #FFFFFF |
end note
T_pengingat -[hidden]down- T_template_catatan
note as T_refresh_tokens
  **Tabel: refresh_tokens**
  |= Field |= Tipe data |= Key |= Null |= Keterangan |
  | id | SERIAL | PK | Tidak | ID unik token |
  | user_id | INT | FK | Tidak | Pemilik token |
  | token_hash | TEXT | - | Tidak | Hash refresh token |
  | expires_at | TIMESTAMP | - | Tidak | Waktu kedaluwarsa |
end note
T_template_catatan -[hidden]down- T_refresh_tokens
@enduml
```
