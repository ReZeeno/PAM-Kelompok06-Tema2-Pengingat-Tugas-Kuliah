# Pengingat Tugas Kuliah

**Tema 2 | PAM Kelompok 06**

Aplikasi Kotlin Multiplatform dengan Compose Multiplatform yang menargetkan Android dan Desktop (JVM).

Proyek kelompok mata kuliah **IF25-22017 Pengembangan Aplikasi Mobile**, Program Studi Teknik Informatika, Fakultas Teknologi Industri, Institut Teknologi Sumatera (ITERA).
Dosen pengampu: Muhammad Habib Algifari, S.Kom., M.T.I.

## Tema

**Tema 2: Pengingat Tugas Kuliah**

## Anggota Kelompok

Ketua kelompok:Yoga Aditomo

| No | Nama                         | NIM       |
|----|------------------------------|-----------|
| 1  | Yoga Aditomo                 | 124140081 |
| 2  | Guntur Anggoro Rahardianto   | 124140105 |
| 3  | Muhammad Radhitya Hammam     | 124140189 |

## Checkpoint Minggu 10: Testing dan Dependency Injection

Folder **[Week 10](Week%2010/README.md)** melanjutkan Week 9 dengan Koin dan test otomatis.

- `dataModule` dan `uiModule` di `di/ModulAplikasi.kt`; layar memakai `koinViewModel()`.
- `ModulAplikasiTest` memakai modul uji dan `stopKoin()`.
- **38 test lulus** lewat `./gradlew :shared:jvmTest`, termasuk 3 UI test (`runComposeUiTest`).
- Bukti hasil test ada di [Week 10/jvmTest.log](Week%2010/jvmTest.log).
- Draf kebutuhan dan pembagian kerja Sprint 1 ada di [Week 10/SPRINT-1.md](Week%2010/SPRINT-1.md).

## Checkpoint Minggu 9: Integrasi AI dengan Gemini

Folder **[Week 9](Week%209/README.md)** menambahkan tab **Asisten Tugas**: dari catatan bebas, Gemini menyarankan judul, mata kuliah, tenggat, dan prioritas. Saran tampil sebagai kartu yang bisa dipakai atau diabaikan.

## Checkpoint Minggu 8: Fitur Khusus Platform

Folder **[Week 8](Week%208/README.md)** menambahkan notifikasi pengingat lewat interface `PengingatNotifikasi` dengan implementasi Android/desktop dan versi palsu untuk test.

## Checkpoint Minggu 7: Penyimpanan Lokal dan Offline-first

Folder **[Week 7](Week%207/README.md)** melanjutkan Week 6 dengan penyimpanan lokal SQLDelight dan alur offline-first.

- Database lokal (`PengingatDb`) menjadi sumber utama data tugas; jaringan hanya dipakai saat penyegaran.
- Skema `.sq`: `TugasEntity` untuk daftar tugas dan `Draf` untuk draf form (id = 1).
- `DriverFactory` dibuat dengan `expect/actual` untuk Android (`AndroidSqliteDriver`), Desktop/JVM (`JdbcSqliteDriver` berkas), dan iOS (`NativeSqliteDriver`, minimal/tidak diuji).
- Saat mode pesawat/offline, daftar terakhir tetap tampil dari database dan banner offline muncul.
- Draf form disimpan otomatis dengan `debounce(500)` dan dipulihkan setelah aplikasi dibuka ulang.
- README Week 7 memuat tabel lima data proyek (preferensi/database/berkas), penjelasan offline-first, alamat API, dan tangkapan layar mode pesawat serta draf.

## Checkpoint Minggu 6: Networking REST API dengan Ktor

Folder **[Week 6](Week%206/README.md)** berisi aplikasi minggu 5 dengan data tugas diambil dari REST API memakai Ktor.

```text
BASE_URL = https://jsonplaceholder.typicode.com
GET    /todos?_limit=20   -> daftar tugas
GET    /todos/{id}        -> detail tugas
POST   /todos             -> tambah tugas
PUT    /todos/{id}        -> ubah status
DELETE /todos/{id}        -> hapus tugas
```

- DTO `TugasDto` mengikuti JSON server (`id`, `userId`, `title`, `completed`), lalu dipetakan ke model `Tugas`.
- `DaftarUiState` memakai `sealed interface` dengan tiga keadaan: `Memuat`, `Berhasil`, dan `Gagal`.
- Error jaringan diterjemahkan menjadi pesan yang jelas dan disertai tombol **Coba lagi**.
- Layar daftar, detail, dan form tetap memakai ViewModel; sumber data di-inject satu kali dari `App.kt`.
- Alamat API, tabel REST lengkap, catatan keterbatasan mock, dan tangkapan layar keadaan memuat/error ada di [Week 6/README.md](Week%206/README.md).

## Checkpoint Minggu 5: Navigasi Antar Layar

Folder **[Week 5](Week%205/README.md)** berisi aplikasi yang sama dengan minggu 4, sekarang memakai Navigation Compose dengan rute bertipe.

```text
RuteBeranda ──(ketuk kartu)──> RuteDetail(id)
     │
     └──(tombol +)───────────> RuteForm ──(simpan)──> RuteDetail(id baru)

Menu bawah: RuteBeranda | RuteTentang | RuteProfil
```

- Lima rute `@Serializable`: `RuteBeranda`, `RuteTentang`, `RuteProfil`, `RuteDetail(id)`, dan `RuteForm`.
- `DetailViewModel` hanya menerima `id` dan memantau `SumberDaftarTugas.pantau(id)`, sehingga perubahan status langsung terlihat.
- Form memakai `LaunchedEffect(idTersimpan)` lalu `popUpTo<RuteBeranda>()`, jadi tombol Kembali dari detail tidak membuka form yang sudah dikirim.
- Pindah tab memakai `popUpTo(findStartDestination) { saveState = true }`, `launchSingleTop = true`, dan `restoreState = true`.
- Rincian alur uji dan pembagian kerja ada di [Week 5/README.md](Week%205/README.md).
