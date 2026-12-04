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

## Checkpoint Minggu 5: Navigasi Antar Layar

Minggu 5 menambahkan navigasi bertipe ke aplikasi yang sudah dibuat pada minggu 4. State form dan daftar tetap memakai ViewModel serta sumber data yang sama; yang berubah hanya cara berpindah layar.

### Peta Navigasi

```text
                         +----------------+
                         |  RuteBeranda   |  (tab 1)
                         +----------------+
                            |          |
             ketuk kartu    |          |    tombol +
                            v          v
                  +----------------+  +------------+
                  | RuteDetail(id) |  | RuteForm   |
                  +----------------+  +------------+
                            ^               |
                            |  simpan       |
                            +---------------+
                            (Form dibuang dari back stack,
                             lalu Detail id baru dibuka)

Menu bawah tiga tab:
RuteBeranda  |  RuteTentang  |  RuteProfil
```

Lima rute di `shared/src/commonMain/kotlin/id/ac/itera/pengingattugas/nav/Rute.kt`:

| Rute | Jenis | Isi |
|------|-------|-----|
| `RuteBeranda` | `data object` | Daftar tugas, tombol `+`, dan kartu yang bisa diketuk |
| `RuteDetail(id)` | `data class` | Detail satu tugas berdasarkan `id` |
| `RuteForm` | `data object` | Form tugas baru |
| `RuteTentang` | `data object` | Daftar anggota kelompok |
| `RuteProfil` | `data object` | Profil dan uji `saveState`/`restoreState` |

### Yang Berubah dari Minggu 4

- `App.kt` tidak lagi memakai `if (tampilForm)`. Seluruh layar sekarang berada di dalam `NavHost` dengan `rememberNavController()`.
- Rute memakai `@Serializable` dan `composable<T>()`. Argumen `id` dibaca dengan `backStackEntry.toRoute<RuteDetail>()`, jadi salah tipe langsung ketahuan saat compile.
- `LayarDaftar` menerima `onPilih: (Tugas) -> Unit`; kartu tugas membuka `RuteDetail(tugas.id)`.
- `FormTugasScreen` menerima `onSelesai: (Int) -> Unit`. Setelah `tersimpan`, `LaunchedEffect` memanggil `onSelesai(idTersimpan)`.
- Dari form, `popUpTo<RuteBeranda>()` membuang form dari back stack sebelum membuka detail. Menekan Kembali dari detail langsung kembali ke daftar, bukan ke form yang sudah dikirim.
- `DetailViewModel` memantau `SumberDaftarTugas.pantau(id)`, sehingga perubahan status langsung terlihat di layar detail. Tiga keadaan ditangani: **memuat**, **tidak ditemukan**, dan **data siap**.
- `pindahTab()` di `nav/PindahTab.kt` memakai `popUpTo(findStartDestination) { saveState = true }`, `launchSingleTop = true`, dan `restoreState = true`. Back stack tidak menumpuk saat berpindah tab dan isi tab Profil kembali seperti semula.

### Alur Uji

1. Buka aplikasi: `RuteBeranda` menampilkan daftar tugas.
2. Ketuk tugas id 7: `RuteDetail(7)` tampil. Status bisa diubah dan layar langsung diperbarui.
3. Tekan Kembali: kembali ke daftar tanpa layar ganda.
4. Tekan `+`: `RuteForm` terbuka. Isi judul, mata kuliah, dan tenggat, lalu Simpan.
5. Setelah simpan, detail tugas baru terbuka. Tekan Kembali: langsung ke daftar.
6. Pindah tab Tentang lalu Profil, isi kolom Profil, pindah lagi, lalu kembali: isi kolom masih ada.
7. Buka detail dengan id yang tidak ada (misalnya lewat `nav.navigate(RuteDetail(999))`): layar menampilkan "Tugas tidak ditemukan".

## Pembagian Kerja (Minggu 5)

| Bagian | Dikerjakan oleh |
|--------|--------------|
| `nav/Rute.kt`, `nav/PindahTab.kt`, `App.kt` (NavHost dan menu bawah), README | Yoga Aditomo |
| `SumberDaftarTugas`, `SumberDaftarTugasPalsu`, `DetailViewModel`, `DetailUiState`, `LayarDetail` | Guntur Anggoro Rahardianto |
| `LayarDaftar` (klik kartu), `FormTugasScreen`/`FormTugasViewModel` (id tersimpan), `LayarProfil` | Muhammad Radhitya Hammam |

## Arsitektur (MVVM + Navigation)

| Lapisan | Berkas | Tugasnya |
|---------|--------|----------|
| Navigation | `nav/Rute.kt`, `nav/PindahTab.kt`, `App.kt` | Menentukan tujuan, argumen, dan perilaku back stack |
| View | `LayarDaftar`, `FormTugasScreen`, `LayarDetail`, `LayarProfil`, `Tentang` | Menampilkan state dan meneruskan aksi pengguna |
| ViewModel | `FormTugasViewModel`, `DetailViewModel` | Menyimpan state layar dan memanggil sumber data |
| Model | `Tugas`, `StatusTugas`, `SumberDaftarTugas`, `SumberDaftarTugasPalsu` | Data class dan sumber data palsu berbasis `MutableStateFlow` |

`DetailViewModel` hanya menerima `id`. Ia tidak menerima objek `Tugas` utuh, sehingga detail selalu membaca data terbaru dari sumber yang sama dengan daftar.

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
./gradlew :shared:allTests
```
