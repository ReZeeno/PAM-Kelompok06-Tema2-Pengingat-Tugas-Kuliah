# Pengingat Tugas Kuliah

**Tema 2 | PAM Kelompok 06**

Aplikasi Kotlin Multiplatform dengan Compose Multiplatform yang menargetkan Android dan Desktop (JVM).

Proyek kelompok mata kuliah **IF25-22017 Pengembangan Aplikasi Mobile**, Program Studi Teknik Informatika, Fakultas Teknologi Industri, Institut Teknologi Sumatra (ITERA).
Dosen pengampu: Muhammad Habib Algifari, S.Kom., M.T.I.

## Anggota Kelompok

Ketua kelompok: Yoga Aditomo

| No | Nama                       | NIM       |
|----|----------------------------|-----------|
| 1  | Yoga Aditomo               | 124140081 |
| 2  | Guntur Anggoro Rahardianto | 124140105 |
| 3  | Muhammad Radhitya Hammam   | 124140189 |

## Checkpoint Minggu 10: Testing dan Dependency Injection

Week 10 melanjutkan Week 9 dengan menambahkan **Koin** dan **test otomatis**.
Semua ViewModel sekarang diambil lewat `koinViewModel()`, dan modul data
diganti modul uji saat test tanpa jaringan dan tanpa kunci API.

### Koin

- `shared/src/commonMain/kotlin/id/ac/itera/pengingattugas/di/ModulAplikasi.kt`
  - `dataModule(driverFactory, pengingat)`: database, API, `SumberDaftarTugasOffline`,
    `DrafSqlDelight`, `AsistenLaporan`, dan `PengingatNotifikasi`.
  - `uiModule`: `DaftarViewModel`, `FormTugasViewModel`, `AsistenViewModel`, dan
    `DetailViewModel` (dengan `parametersOf(id)`).
- `App.kt` membungkus aplikasi dengan `KoinApplication(application = { modules(modulData, uiModule) })`.
- Layar memakai `koinViewModel()`; `LayarDetail` memakai
  `koinViewModel { parametersOf(id) }` dan `koinInject<PengingatNotifikasi>()`.

### Cara menjalankan test

```bash
./gradlew :shared:jvmTest
```

Target `jvm()` menjalankan `commonTest` di JVM, jadi cepat dan tidak butuh emulator.
Bukti hasil test ada di [`jvmTest.log`](jvmTest.log).

### Hasil test

```
TOTAL=38, failures=0
Status: BUILD SUCCESSFUL
```

**3 UI test** memakai `runComposeUiTest`:

| UI test | Yang diperiksa |
|---|---|
| `DaftarScreenUiTest` | Layar daftar menampilkan data dari sumber palsu |
| `FormTugasUiTest` | Tombol Simpan nonaktif sampai judul, mata kuliah, dan tenggat lengkap |
| `LayarAsistenUiTest` | Layar Asisten menampilkan pesan Gagal tanpa crash |

**Unit test** (UiState/ViewModel, fake, modul Koin) — total 38 test bersama 3 UI test:

| Kelas test | Jumlah |
|---|---|
| `DaftarViewModelTest` | 4 |
| `FormTugasViewModelTest` | 7 |
| `AsistenViewModelTest` | 3 |
| `SumberDaftarTugasPalsuTest` | 4 |
| `SumberTugasPalsuTest` | 4 |
| `TugasOlahTest` | 3 |
| `SumberDaftarTugasOfflineTest` (jvmTest) | 6 |
| `ModulAplikasiTest` (Koin) | 2 |
| `SharedCommonTest` + `SharedLogicDesktopTest` | 2 |

### Tabel pola DI

| Definisi | Jenis | Alasan |
|---|---|---|
| `buatDatabase(driverFactory)` | `single` | Satu database untuk seluruh aplikasi |
| `TugasApi(buatClient())` | `single` | Satu `HttpClient` dan satu API |
| `SumberDaftarTugas` | `single` | Semua layar berbagi sumber dan data yang sama |
| `PenyimpananDraf` | `single` | Draf form satu untuk aplikasi |
| `AsistenLaporan` | `single` | `asistenBawaan()` memilih Gemini/palsu sesuai kunci |
| `PengingatNotifikasi` | `single` | Objek platform dari titik masuk |
| ViewModel (`Daftar`, `Form`, `Asisten`, `Detail`) | `viewModel` | Ikut umur layar |

### Screenshot

Tangkapan layar `./gradlew :shared:jvmTest` yang lulus dapat ditambahkan di
folder ini (mis. `SSjvmTestLulus.png`). Sebagai bukti tekstual sementara,
hasil lengkap sudah dicatat di [`jvmTest.log`](jvmTest.log).

### Draf Sprint 1

Draf kebutuhan dan pembagian kerja Sprint 1 ada di [`SPRINT-1.md`](SPRINT-1.md).

## Checkpoint Minggu 9: Integrasi AI dengan Gemini

Minggu 9 menambahkan fitur AI pada tab **Asisten Tugas** dari catatan bebas:
Gemini menyarankan judul, mata kuliah, tenggat, dan prioritas. Saran tampil
sebagai kartu yang bisa dipakai atau diabaikan; keputusan tetap di tangan pengguna.
Detail prompt, skema, dan versi prompt ada di `Week 9/README.md`.

## Checkpoint Minggu 8: Fitur Khusus Platform

Minggu 8 menambahkan notifikasi pengingat lewat interface `PengingatNotifikasi`
dengan implementasi Android/desktop dan versi palsu untuk test.
Detailnya ada di `Week 8/README.md`.

## Checkpoint Minggu 7: Penyimpanan Lokal dan Offline-first

Minggu 7 menambahkan SQLDelight (`PengingatDb`), alur offline-first, dan draf
form otomatis. Detailnya ada di `Week 7/README.md`.

## Checkpoint Minggu 6: Networking REST API dengan Ktor

Minggu 6 mengambil data tugas dari REST API memakai Ktor. Detailnya ada di
`Week 6/README.md`.
