# Pengingat Tugas Kuliah

**Tema 2 | PAM Kelompok 06**

Aplikasi Kotlin Multiplatform dengan Compose Multiplatform yang menargetkan Android dan Desktop (JVM).

Proyek kelompok mata kuliah **IF25-22017 Pengembangan Aplikasi Mobile**, Program Studi Teknik Informatika, Fakultas Teknologi Industri, Institut Teknologi Sumatera (ITERA).
Dosen pengampu: Muhammad Habib Algifari, S.Kom., M.T.I.

## Anggota Kelompok

Ketua kelompok: Yoga Aditomo

| No | Nama                       | NIM       |
|----|----------------------------|-----------|
| 1  | Yoga Aditomo               | 124140081 |
| 2  | Guntur Anggoro Rahardianto | 124140105 |
| 3  | Muhammad Radhitya Hammam   | 124140189 |

## Checkpoint Minggu 7: Penyimpanan Lokal dan Offline-first

Minggu 7 menambahkan penyimpanan lokal dengan SQLDelight. Database lokal menjadi sumber utama data tugas, sedangkan jaringan hanya dipakai untuk menyegarkan data. Saat mode pesawat, daftar tugas terakhir tetap tampil dari database dan draf form tetap tersimpan.

### Lima Data Proyek dan Tempat Penyimpanannya

| No | Data | Tempat penyimpanan | Alasan | Status |
|----|------|--------------------|--------|--------|
| 1 | Daftar tugas: judul, mata kuliah, tenggat, catatan, status | **Database** SQLDelight (`TugasEntity`) | Banyak baris, perlu dibaca ulang, diurutkan, dan diperbarui sebagian | Diimplementasikan Week 7 |
| 2 | Draf form tugas yang belum disimpan | **Database** SQLDelight (`Draf`) | Beberapa field sekaligus dan harus tetap ada setelah aplikasi ditutup | Diimplementasikan Week 7 |
| 3 | Nama dan NIM pengguna di layar Profil | **Preferensi** (key-value) | Nilai kecil, satu identitas pengguna, dibaca utuh | Rencana |
| 4 | Preferensi “Sembunyikan tugas selesai” | **Preferensi** (key-value) | Nilai boolean sederhana untuk pengaturan tampilan | Rencana |
| 5 | Foto bukti tugas | **Berkas**, path-nya disimpan di database | Data biner besar; database cukup menyimpan alamat/path berkas | Rencana Week 8 |

Aturan pemilihan: nilai kecil/satu kunci disimpan di preferensi, data banyak baris yang dicari/diurutkan disimpan di database, dan data besar seperti foto disimpan sebagai berkas dengan path di database.

### Alamat API

```text
BASE_URL = https://jsonplaceholder.typicode.com
```

Endpoint tetap sama seperti Week 6:

| Method | Endpoint | Body | Respons | Dipakai untuk |
|--------|----------|------|---------|---------------|
| `GET` | `/todos?_limit=20` | – | `200` daftar JSON | Menyegarkan daftar ke database |
| `GET` | `/todos/{id}` | – | `200` satu objek | Mengambil detail bila perlu |
| `POST` | `/todos` | `TugasBaruDto` | `201` objek baru | Menyimpan tugas baru |
| `PUT` | `/todos/{id}` | `TugasUbahDto` | `200` objek hasil ubah | Ubah status tugas |
| `DELETE` | `/todos/{id}` | – | `200` | Hapus tugas |

### Skema SQLDelight

Berkas `.sq` berada di `shared/src/commonMain/sqldelight/id/ac/itera/pengingattugas/db/`.

**`Tugas.sq`** menyimpan data utama:

```sql
CREATE TABLE TugasEntity (
    id INTEGER NOT NULL PRIMARY KEY,
    judul TEXT NOT NULL,
    kode_mk TEXT NOT NULL,
    nama_mk TEXT NOT NULL,
    tenggat TEXT NOT NULL,
    catatan TEXT,
    status TEXT NOT NULL,
    progres INTEGER NOT NULL DEFAULT 0,
    waktu_selesai TEXT
);
```

Query utama: `semua`, `byId`, `simpan` (`INSERT OR REPLACE`), `hapus`, `hapusSemua`, `idMaksimal`.

**`Draf.sq`** menyimpan satu draf form aktif:

```sql
CREATE TABLE Draf (
    id INTEGER NOT NULL PRIMARY KEY,
    judul TEXT NOT NULL,
    kode_mk TEXT,
    tenggat TEXT NOT NULL,
    catatan TEXT NOT NULL
);
```

Draf selalu memakai `id = 1` sehingga setiap perubahan menimpa draf lama.

### Driver Database per Platform

`DriverFactory` dibuat dengan pola `expect`/`actual`:

| Platform | Actual driver | Lokasi database |
|----------|---------------|-----------------|
| Android | `AndroidSqliteDriver` | Folder privat aplikasi (`pengingat.db`) |
| Desktop/JVM | `JdbcSqliteDriver` | Berkas `~/.pengingat-tugas/pengingat.db` |
| iOS | `NativeSqliteDriver` | `pengingat.db` (ditulis minimal, tidak diuji di checkpoint ini) |

Database dibuat sekali di `App(driverFactory)` lalu dipakai bersama oleh repository tugas dan penyimpanan draf.

### Alur Offline-first

1. Aplikasi membuat `PengingatDb` dari `DriverFactory`.
2. Layar daftar mengamati `Flow<List<Tugas>>` dari SQLDelight lewat `asFlow().mapToList(...)`.
3. Saat daftar dibuka atau tombol **Coba lagi** ditekan, `DaftarViewModel.muat()` memanggil `sumber.segarkan()`.
4. `SumberDaftarTugasOffline.segarkan()` mengambil data dari API **terlebih dahulu**. Jika berhasil, hasil ditulis ke database dalam satu transaksi: `hapusSemua()` lalu `simpan()` semua baris.
5. Jika jaringan gagal, transaksi database tidak dijalankan sehingga data lama tetap aman. UI menampilkan banner **Mode offline. Menampilkan data terakhir.**
6. Operasi `POST`, `PUT`, dan `DELETE` tetap memanggil API, lalu hasilnya disimpan/diperbarui ke database lokal.

### Draf Form Otomatis

- `FormTugasViewModel` menerima `PenyimpananDraf`.
- Saat form dibuka, draf lama dibaca dari tabel `Draf` dan mengisi field judul, mata kuliah, tenggat, dan catatan.
- Setiap perubahan isi form dipantau dengan `debounce(500)` lalu disimpan ke database.
- Setelah tugas berhasil dikirim, draf dihapus.
- Jika pengiriman gagal/offline, draf **tidak** dihapus agar pengguna bisa mencoba lagi.

### Tangkapan Layar

| Mode pesawat / offline | Draf form kembali setelah dibuka ulang |
|--|--|
| ![Offline](SSoffline.png) | ![Draf](SSdraf.png) |

### Alur Uji Checkpoint

1. Jalankan aplikasi saat internet aktif. Daftar tugas dimuat dari server lalu disimpan ke database lokal.
2. Tutup aplikasi, aktifkan mode pesawat/offline, lalu buka aplikasi lagi.
3. Daftar tugas terakhir tetap tampil dari database dan banner offline muncul.
4. Buka form tambah tugas, isi beberapa field, lalu tutup aplikasi sebelum menyimpan.
5. Buka aplikasi lagi dan masuk ke form tambah tugas: draf sebelumnya otomatis terisi.

### Catatan

- Target yang diuji pada checkpoint ini: **Android dan Desktop (JVM)**. Driver iOS disediakan minimal agar `expect/actual` tetap lengkap, tetapi tidak diuji karena keterbatasan lingkungan.
- JSONPlaceholder adalah mock API; data `POST/PUT/DELETE` tidak persisten di server. Namun data yang sudah berhasil disegarkan/ditulis tetap tersimpan di database lokal aplikasi.
- Judul tugas awal dari JSONPlaceholder adalah data contoh berbahasa Latin/Inggris dari server. Tugas berbahasa Indonesia bisa ditambah lewat tombol `+`.

## Cara Menjalankan

**Android**

```text
./gradlew :androidApp:assembleDebug
```

**Desktop**

```text
./gradlew :desktopApp:run
```

## Menjalankan Test

```text
./gradlew :shared:jvmTest
```

Test mencakup alur daftar offline-first (`DaftarViewModelTest`), penyimpanan/pemulihan draf (`FormTugasViewModelTest`), dan repository SQLDelight offline (`SumberDaftarTugasOfflineTest`).

## Struktur Penting Week 7

```text
Week 7/
├── shared/src/commonMain/sqldelight/id/ac/itera/pengingattugas/db/
│   ├── Tugas.sq
│   └── Draf.sq
├── shared/src/commonMain/kotlin/id/ac/itera/pengingattugas/db/
│   └── DriverFactory.kt
├── shared/src/androidMain/kotlin/id/ac/itera/pengingattugas/db/
│   └── DriverFactory.android.kt
├── shared/src/jvmMain/kotlin/id/ac/itera/pengingattugas/db/
│   └── DriverFactory.jvm.kt
├── shared/src/iosMain/kotlin/id/ac/itera/pengingattugas/db/
│   └── DriverFactory.ios.kt
├── shared/src/commonMain/kotlin/id/ac/itera/pengingattugas/data/
│   ├── SumberDaftarTugasOffline.kt
│   ├── PenyimpananDraf.kt
│   └── TugasEntityExt.kt
└── README.md
```
