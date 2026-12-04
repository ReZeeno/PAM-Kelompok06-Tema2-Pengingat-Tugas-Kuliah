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

## Checkpoint Minggu 6: Networking REST API dengan Ktor

Minggu 6 menambahkan pengambilan data dari REST API memakai Ktor. Layar daftar sekarang punya tiga keadaan: **memuat**, **berhasil**, dan **gagal**. Pesan gagal memakai bahasa yang dimengerti pengguna dan disertai tombol **Coba lagi**.

### Alamat API

```text
BASE_URL = https://jsonplaceholder.typicode.com
```

API ini adalah mock publik tanpa kunci. Endpoint yang dipakai:

| Method | Endpoint | Body | Respons | Dipakai untuk |
|--------|----------|------|---------|---------------|
| `GET` | `/todos?_limit=20` | – | `200` daftar JSON | Mengisi layar daftar |
| `GET` | `/todos/{id}` | – | `200` satu objek | Membuka detail yang belum ada di cache |
| `POST` | `/todos` | `TugasBaruDto` | `201` objek baru | Menyimpan tugas baru dari form |
| `PUT` | `/todos/{id}` | `TugasUbahDto` | `200` objek hasil ubah | Tombol **Ubah status** |
| `DELETE` | `/todos/{id}` | – | `200` | Tombol **Hapus tugas** |

Contoh JSON dari server:

```json
[
  {
    "userId": 1,
    "id": 1,
    "title": "delectus aut autem",
    "completed": false
  }
]
```

### DTO dan Pemetaan ke Model Aplikasi

DTO dibuat persis mengikuti kunci JSON di atas:

```kotlin
@Serializable
data class TugasDto(
    val id: Int,
    val userId: Int = 1,
    val title: String,
    val completed: Boolean = false
)
```

DTO tidak ditampilkan langsung ke layar. `TugasDto.keTugas()` menerjemahkannya menjadi `Tugas` milik aplikasi. Karena API publik ini tidak punya field mata kuliah dan tenggat:

- `mataKuliah` diturunkan dari `id % pilihanMataKuliah.size`.
- `tenggat` diturunkan secara deterministik dari `id`.
- `completed` diubah menjadi `StatusTugas.Selesai` atau `StatusTugas.Belum`.

Pemisahan ini membuat bentuk data server tidak bocor ke layar. Kalau nanti server berganti, cukup fungsi `keTugas()` dan `TugasApi` yang diubah.

### Tiga Keadaan Layar

`DaftarUiState` berupa `sealed interface`:

```kotlin
sealed interface DaftarUiState {
    data object Memuat : DaftarUiState
    data class Berhasil(val daftar: List<Tugas>) : DaftarUiState
    data class Gagal(val pesan: String) : DaftarUiState
}
```

- `DaftarViewModel.muat()` selalu memulai dari `Memuat`, lalu berakhir di `Berhasil` atau `Gagal`.
- Setiap kegagalan diterjemahkan `pesanUntuk()`: timeout, kode 4xx, kode 5xx, atau tidak ada internet.
- `DaftarScreen` menampilkan `CircularProgressIndicator` saat memuat dan `PesanGagal` + tombol **Coba lagi** saat gagal.

### Tangkapan Layar

| Keadaan memuat | Keadaan gagal |
|--|--|
| ![Memuat](SSmemuat.png) | ![Gagal](SSgagal.png) |

| Keadaan berhasil |
|--|
| ![Berhasil](SSberhasil.png) |

### Alur Uji

1. Buka aplikasi: layar daftar menampilkan indikator **Memuat tugas...**.
2. Setelah jawaban server diterima, 20 tugas tampil dan bisa diketuk.
3. Buka detail tugas: data diambil dari cache atau `GET /todos/{id}`.
4. Tekan **Ubah status**: aplikasi memanggil `PUT /todos/{id}`, status di layar langsung berubah.
5. Tekan **Hapus tugas**, lalu konfirmasi: aplikasi memanggil `DELETE /todos/{id}` dan kembali ke daftar.
6. Tekan `+`, isi form, lalu **Simpan**: aplikasi memanggil `POST /todos` dan membuka detail tugas baru.
7. Nyalakan mode pesawat, buka aplikasi lagi: layar menampilkan pesan **Tidak bisa terhubung. Periksa internet.** dan tombol **Coba lagi**.
8. Matikan mode pesawat, tekan **Coba lagi**: daftar kembali tampil.

### Catatan Keterbatasan Mock API

- Judul tugas awal seperti `Delectus aut autem` dan `Ullam nobis libero sapiente ad optio sint` adalah data contoh berbahasa Latin dari JSONPlaceholder, bukan judul bawaan aplikasi. Judul ditampilkan apa adanya dari API.
- Untuk tugas berbahasa Indonesia, tekan `+`, isi form, lalu **Simpan**. Judul yang diketik akan dikirim melalui `POST /todos` dan tampil selama sesi aplikasi.
- JSONPlaceholder tidak menyimpan `POST`, `PUT`, dan `DELETE` secara permanen. Perubahan bertahan selama sesi aplikasi; setelah data dimuat ulang, daftar kembali ke data awal server.
- Setiap `POST` selalu mengembalikan `id = 201`. Aplikasi memberi id sesi lokal agar beberapa tugas baru tidak bentrok.
- Mata kuliah dan tenggat adalah hasil pemetaan di aplikasi, bukan field dari server.

Persistensi data secara lokal akan ditambahkan pada Modul 7 dengan SQLDelight.

## Pembagian Kerja (Minggu 6)

| Bagian | Dikerjakan oleh |
|--------|--------------|
| `TugasDto`, `TugasApi`, `Jaringan.kt`, `Pesan.kt`, README | Yoga Aditomo |
| `Sumber`, `SumberDaftarTugas`, `SumberDaftarTugasJaringan`, `SumberDaftarTugasPalsu`, test sumber | Guntur Anggoro Rahardianto |
| `DaftarUiState`, `DaftarViewModel`, `DaftarScreen`, `PesanGagal`, penyesuaian detail/form, tangkapan layar | Muhammad Radhitya Hammam |

## Arsitektur (MVVM + Repository + Ktor)

| Lapisan | Berkas | Tugasnya |
|---------|--------|----------|
| Network | `data/Jaringan.kt`, `data/TugasApi.kt`, `data/Pesan.kt` | Satu `HttpClient`, pemanggilan endpoint, terjemahan exception |
| Repository | `data/Sumber.kt`, `data/SumberDaftarTugas.kt`, `data/SumberDaftarTugasJaringan.kt`, `data/SumberDaftarTugasPalsu.kt` | Menyembunyikan asal data dari ViewModel |
| DTO | `data/TugasDto.kt` | Bentuk data server dan fungsi `keTugas()` |
| ViewModel | `ui/DaftarViewModel.kt`, `ui/FormTugasViewModel.kt`, `nav/DetailViewModel.kt` | Menyimpan state layar dan memanggil sumber |
| View | `ui/DaftarScreen.kt`, `ui/LayarDaftar.kt`, `ui/FormTugasScreen.kt`, `nav/LayarDetail.kt` | Menampilkan state dan meneruskan aksi pengguna |
| Model | `model/Tugas.kt`, `model/StatusTugas.kt`, `model/MataKuliah.kt` | Data milik aplikasi |

Layar dan ViewModel hanya mengenal `SumberDaftarTugas`. Untuk demo tanpa internet, ganti satu baris di `App.kt`:

```kotlin
val sumber: SumberDaftarTugas = remember {
    SumberDaftarTugasJaringan(TugasApi(buatClient()))
    // SumberDaftarTugasPalsu() untuk demo tanpa internet
}
```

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

Test `DaftarViewModelTest` memeriksa alur `Memuat -> Berhasil`, `Memuat -> Gagal`, dan tombol coba lagi.
