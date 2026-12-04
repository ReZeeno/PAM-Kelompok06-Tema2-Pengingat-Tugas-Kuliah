# Draf Sprint 1 — Pengingat Tugas Kuliah

Dokumen ini disiapkan untuk Pertemuan 11 (Sprint 1: perencanaan, arsitektur, dan CI).
Isinya draf kebutuhan dan pembagian kerja, bukan kode.

## 1. Tujuan Sprint 1

- Merapikan arsitektur aplikasi yang sudah berjalan sejak Week 6–10.
- Memastikan setiap fitur lama tetap benar dengan test otomatis sebelum menambah fitur baru.
- Menyiapkan alur kerja CI sederhana: setiap push menjalankan `./gradlew :shared:jvmTest`.

## 2. Kebutuhan Fungsional

| No | Kebutuhan | Sumber | Status awal |
|---|---|---|---|
| F1 | Menampilkan daftar tugas dari database lokal | Week 6–7 | Sudah ada |
| F2 | Menambah, mengubah status, dan menghapus tugas | Week 6–7 | Sudah ada |
| F3 | Mode offline menampilkan data terakhir + banner | Week 7 | Sudah ada |
| F4 | Draf form tersimpan otomatis | Week 7 | Sudah ada |
| F5 | Notifikasi pengingat tenggat | Week 8 | Sudah ada (Android/desktop) |
| F6 | Saran AI: judul, mata kuliah, tenggat, prioritas | Week 9 | Sudah ada |
| F7 | Saran AI bisa dipakai/diabaikan dan tetap bisa diubah | Week 9 | Sudah ada |
| F8 | Semua ViewModel dirakit dengan Koin | Week 10 | Sudah ada |
| F9 | Unit test + UI test lulus di desktop | Week 10 | Sudah ada |

## 3. Kebutuhan Non-Fungsional

- Kode bersama di `commonMain`; kode platform hanya di `androidMain`, `jvmMain`, dan `iosMain`.
- Tidak ada kunci API di repository; kunci dibaca dari `local.properties`/environment.
- Test cepat: `:shared:jvmTest` selesai tanpa emulator.
- Setiap push diharapkan menjalankan test yang sama.

## 4. Arsitektur Singkat

```text
Titik masuk platform (androidApp/desktopApp/shared iosMain)
        |
        v
App.kt  -> KoinApplication(dataModule, uiModule)
        |
        +--> DaftarScreen   -> DaftarViewModel   -> SumberDaftarTugas
        +--> LayarDetail    -> DetailViewModel   -> SumberDaftarTugas
        +--> FormTugasScreen-> FormTugasViewModel-> SumberDaftarTugas + PenyimpananDraf
        +--> LayarAsisten   -> AsistenViewModel  -> AsistenLaporan
        +--> LayarProfil / Tentang
```

- `SumberDaftarTugas` punya implementasi offline (database + jaringan) dan palsu (test).
- `AsistenLaporan` punya implementasi Gemini dan palsu/gagal (test).
- `PengingatNotifikasi` punya implementasi platform dan palsu (test).

## 5. Pembagian Kerja

| Anggota | Fokus Sprint 1 |
|---|---|
| Yoga Aditomo (124140081) | Koin `dataModule`/`uiModule`, wiring `App.kt`, dan `ModulAplikasiTest` |
| Guntur Anggoro Rahardianto (124140105) | Unit test ViewModel dan fake sumber; memastikan test lama tetap lulus |
| Muhammad Radhitya Hammam (124140189) | UI test `runComposeUiTest`, README + `jvmTest.log`, dan CI `:shared:jvmTest` |

## 6. Definition of Done Sprint 1

- [ ] `./gradlew :shared:jvmTest` lulus tanpa jaringan dan tanpa kunci API.
- [ ] Minimal 10 unit test untuk UiState/ViewModel dan 3 UI test.
- [ ] Semua ViewModel diambil lewat `koinViewModel()`.
- [ ] README Week 10 memuat perintah test dan bukti hasil.
- [ ] Tidak ada kunci API di kode atau riwayat commit.
