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

## Checkpoint Minggu 8: Fitur Khusus Platform - Notifikasi

Minggu 8 menambahkan fitur khusus platform untuk tema **Pengingat Tugas Kuliah**, yaitu **notifikasi lokal pengingat tenggat**. Dari layar detail tugas, pengguna menekan **Ingatkan saya**; aplikasi meminta izin notifikasi bila belum diberikan, lalu menampilkan notifikasi lokal berisi judul dan tenggat tugas.

Fitur ditulis dengan pola **interface di `commonMain` + implementasi per platform**, bukan `expect`/`actual`, karena notifikasi butuh `Context` dan status izin (keadaan) serta harus mudah dipalsukan saat pengujian.

### Pola yang Sama untuk Fitur Ini

| Aspek | Notifikasi (fitur kelompok) |
|---|---|
| Diminta saat | Pengguna menekan tombol **Ingatkan saya** di layar detail |
| Kalau ditolak | Pengingat tidak dijadwalkan; tugas tetap bisa dilihat/diubah/hapus seperti biasa, dan aplikasi menampilkan pesan singkat |
| Di desktop | Pengingat dicatat ke log konsol (tidak ada notifikasi sistem) |
| Di iOS | Dicatat ke log (implementasi minimal, tidak diuji tanpa Mac) |
| Versi palsu untuk pengujian | `PengingatNotifikasiPalsu` menyimpan daftar `terjadwal` dan bisa dibuat "izin ditolak" |

### Interface di `commonMain`

`shared/src/commonMain/kotlin/id/ac/itera/pengingattugas/platform/PengingatNotifikasi.kt`

```kotlin
interface PengingatNotifikasi {
    // Mengembalikan true bila berhasil dijadwalkan,
    // false bila izin notifikasi ditolak.
    fun jadwalkan(judul: String, tenggat: String): Boolean
}
```

Versi palsu untuk unit test:

`shared/src/commonMain/kotlin/id/ac/itera/pengingattugas/platform/PengingatNotifikasiPalsu.kt`

```kotlin
class PengingatNotifikasiPalsu(
    private val izinDiberikan: Boolean = true
) : PengingatNotifikasi {
    val terjadwal: MutableList<String> = mutableListOf()

    override fun jadwalkan(judul: String, tenggat: String): Boolean {
        if (!izinDiberikan) return false
        terjadwal.add("$judul @ $tenggat")
        return true
    }
}
```

### Implementasi per Platform

| Platform | Berkas | Perilaku |
|---|---|---|
| Android | `androidMain/.../platform/PengingatNotifikasiAndroid.kt` | Membuat `NotificationChannel`, memeriksa izin `POST_NOTIFICATIONS` (Android 13+), menampilkan notifikasi lokal lewat `NotificationManagerCompat` |
| Desktop/JVM | `jvmMain/.../platform/PengingatNotifikasiDesktop.kt` | Mencetak `[Pengingat] judul - tenggat ...` ke log |
| iOS | `iosMain/.../platform/PengingatNotifikasiIos.kt` | Mencetak ke log (minimal) |

Tombol dibungkus `expect`/`actual` karena izin notifikasi diminta lewat Activity Result API yang hanya ada di Android:

`commonMain/.../platform/TombolIngatkan.kt`:

```kotlin
@Composable
expect fun TombolIngatkan(
    judul: String,
    tenggat: String,
    pengingat: PengingatNotifikasi,
    onPesan: (String) -> Unit
)
```

- `TombolIngatkan.android.kt`: memakai `rememberLauncherForActivityResult(RequestPermission())`. Jika izin belum ada, dialog izin diminta saat tombol ditekan. Hasil izin menentukan apakah `jadwalkan()` dipanggil.
- `TombolIngatkan.jvm.kt` dan `TombolIngatkan.ios.kt`: langsung memanggil `jadwalkan()` dan melaporkan pesan.

### Izin di Dua Tempat

| Tempat | Isi |
|---|---|
| `androidApp/src/main/AndroidManifest.xml` | `<uses-permission android:name="android.permission.POST_NOTIFICATIONS" />` |
| Saat runtime (Android 13+) | Diminta lewat `ActivityResultContracts.RequestPermission()` saat tombol **Ingatkan saya** ditekan, bukan saat aplikasi pertama dibuka |

iOS memakai `UNUserNotificationCenter` + `requestAuthorizationWithOptions` pada implementasi lengkap (di luar cakupan Windows).

### Jalur Saat Izin Ditolak

- Dialog izin hanya muncul saat pengguna memang meminta pengingat.
- Bila ditolak, `jadwalkan()` mengembalikan `false` dan layar menampilkan pesan:
  "Izin notifikasi ditolak. Tugas tetap bisa dilihat seperti biasa; aktifkan izin lewat Pengaturan bila ingin pengingat muncul."
- Semua fitur inti (lihat detail, ubah status, hapus tugas, tambah tugas) **tetap berjalan** tanpa izin notifikasi.
- Setelah dua kali ditolak di Android, dialog tidak muncul lagi; pengguna dapat mengaktifkannya lewat Pengaturan aplikasi.

### Alur Uji Manual

1. Buka aplikasi, pilih satu tugas dari daftar sehingga masuk ke **Detail Tugas**.
2. Tekan **Ingatkan saya**.
3. Android 13+: dialog izin notifikasi muncul. Pilih **Izinkan**; notifikasi "Pengingat tugas" muncul.
4. Ulangi, lalu pilih **Tolak**; aplikasi menampilkan pesan penolakan dan tidak crash. Detail tugas tetap dapat dipakai.
5. Desktop/JVM: tekan **Ingatkan saya**; baris `[Pengingat] ...` muncul di konsol.

### Bukti

**Android (emulator Pixel_10, Android 13+)**

| Layar Detail + tombol | Dialog izin |
|--|--|
| ![Detail tugas dan tombol Ingatkan](SSdetailIngatkan.png) | ![Dialog izin notifikasi](SSdialogIzin.png) |

| Izin diberikan: notifikasi tampil | Izin ditolak: pesan, detail tetap jalan |
|--|--|
| ![Izin diberikan](SSizinDiberikan.png) | ![Izin ditolak](SSizinDitolak.png) |

**Desktop**

![Aplikasi desktop berjalan](SSdesktopApp.png)

Keluaran nyata `PengingatNotifikasiDesktop` (`SSdesktopPengingat.txt`):

```text
[Pengingat] Presentasi PAM - tenggat 2026-12-10 23:59
```

Untuk mereproduksi: `./gradlew :desktopApp:run`, buka Detail Tugas, tekan **Ingatkan saya**; baris `[Pengingat] <judul> - tenggat ...` muncul di konsol.

## Fitur Aplikasi Sampai Minggu 8

- Daftar tugas offline-first: data dari SQLDelight, jaringan hanya menyegarkan (Week 7).
- Form tambah tugas dengan draf otomatis (`debounce(500)`), validasi judul/mata kuliah/tenggat (Week 4-7).
- Navigasi multi-layar dengan `NavHost` dan tiga tab bawah: Beranda, Tentang, Profil (Week 5).
- Detail tugas: memuat, tidak ditemukan, gagal, berhasil; ubah status dan hapus (Week 5-7).
- Pengingat tenggat lewat notifikasi lokal di Android, log di desktop/iOS (Week 8).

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

Test mencakup alur daftar offline-first (`DaftarViewModelTest`), penyimpanan/pemulihan draf (`FormTugasViewModelTest`), repository SQLDelight offline (`SumberDaftarTugasOfflineTest`), dan pemodelan tugas (`TugasOlahTest`).

## Struktur Penting Week 8

```text
Week 8/
+-- shared/src/commonMain/kotlin/id/ac/itera/pengingattugas/
|   +-- platform/
|   |   +-- PengingatNotifikasi.kt        (interface)
|   |   +-- PengingatNotifikasiPalsu.kt   (fake untuk test)
|   |   +-- TombolIngatkan.kt             (expect composable)
|   +-- nav/LayarDetail.kt                (tombol "Ingatkan saya")
|   +-- ...
+-- shared/src/androidMain/kotlin/id/ac/itera/pengingattugas/platform/
|   +-- PengingatNotifikasiAndroid.kt     (channel + izin + notifikasi)
|   +-- TombolIngatkan.android.kt         (dialog izin)
+-- shared/src/jvmMain/kotlin/id/ac/itera/pengingattugas/platform/
|   +-- PengingatNotifikasiDesktop.kt
|   +-- TombolIngatkan.jvm.kt
+-- shared/src/iosMain/kotlin/id/ac/itera/pengingattugas/platform/
|   +-- PengingatNotifikasiIos.kt
|   +-- TombolIngatkan.ios.kt
+-- androidApp/src/main/AndroidManifest.xml (POST_NOTIFICATIONS)
+-- README.md
```

## Catatan

- Target yang diuji pada checkpoint ini: **Android dan Desktop (JVM)**. Implementasi iOS disediakan minimal karena lingkungan pengembangan tidak memiliki Mac.
- Notifikasi adalah notifikasi **lokal** yang dipicu aplikasi saat pengguna menekan tombol, bukan push dari server.
- Izin notifikasi baru diminta saat dibutuhkan, agar alasan permintaannya jelas bagi pengguna.