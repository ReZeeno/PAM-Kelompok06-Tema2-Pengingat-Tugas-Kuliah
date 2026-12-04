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
