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

## Checkpoint Minggu 9: Integrasi AI dengan Gemini

Minggu 9 menambahkan fitur AI pada tab **Asisten Tugas**. Dari catatan bebas berbahasa sehari-hari, Gemini menyarankan **judul, mata kuliah, tenggat, dan prioritas** tugas. Saran ditampilkan sebagai kartu yang bisa dipakai atau diabaikan; keputusan tetap di tangan pengguna.

### Empat Bagian Prompt

Prompt disusun oleh kode (`ai/Prompt.kt`), bukan oleh pengguna. Empat bagian (peran, konteks, format, contoh), masukan pengguna di akhir:

```kotlin
const val VERSI_PROMPT = "v1"

fun susunPrompt(deskripsi: String): String = buildString {
    appendLine("Kamu membantu mahasiswa mencatat tugas kuliah dari catatan bebas.")
    appendLine("Mata kuliah yang tersedia: " + MATA_KULIAH.joinToString())
    appendLine("Prioritas hanya boleh salah satu dari: " + PRIORITAS.joinToString())
    appendLine("Prioritas Tinggi bila tenggat dekat (<= 3 hari) atau tugas besar.")
    appendLine("Jawab hanya dengan JSON tanpa penjelasan tambahan.")
    appendLine("Field: judul, mataKuliah, tenggat, prioritas, alasan.")
    appendLine("Contoh: \"presentasi PAM minggu depan\" berarti")
    appendLine("judul Presentasi PAM, mataKuliah Pengembangan Aplikasi Mobile, prioritas Sedang.")
    append("Catatan mahasiswa: $deskripsi")
}
```

Daftar `MATA_KULIAH` diambil dari `pilihanMataKuliah` (form) dan `PRIORITAS = Rendah/Sedang/Tinggi`, agar form, prompt, dan skema memakai daftar yang sama.

### Skema dan Data Class

`ai/Skema.kt`:

```kotlin
@Serializable
data class Skema(
    val type: String,
    val properties: Map<String, Skema>? = null,
    val enum: List<String>? = null,
    val required: List<String>? = null
)

val SKEMA_SARAN = Skema(
    "OBJECT",
    properties = mapOf(
        "judul" to Skema("STRING"),
        "mataKuliah" to Skema("STRING", enum = MATA_KULIAH),
        "tenggat" to Skema("STRING"),
        "prioritas" to Skema("STRING", enum = PRIORITAS),
        "alasan" to Skema("STRING")
    ),
    required = listOf("judul", "mataKuliah", "tenggat", "prioritas")
)
```

`ai/SaranTugas.kt`:

```kotlin
@Serializable
data class SaranTugas(
    val judul: String,
    val mataKuliah: String,
    val tenggat: String,
    val prioritas: String,
    val alasan: String = ""
)
```

`ai/GeminiDto.kt` membungkus permintaan/balasan Gemini (`Part`, `Content`, `Candidate`, `GeminiResponse`, `GenerationConfig`, `GeminiRequest`, `permintaan()`). Jawaban dibaca dua kali: badan HTTP menjadi `GeminiResponse`, lalu teks di dalamnya menjadi `SaranTugas`.

### Satu Interface, Tiga Implementasi

`ai/AsistenLaporan.kt`:

| Implementasi | Kegunaan |
|---|---|
| `AsistenPalsu` | Demo tanpa kunci API (menunggu 1 detik, mengembalikan saran contoh) |
| `AsistenGagal` | Selalu `Result.failure` (uji keadaan Gagal tanpa crash) |
| `AsistenGemini` | Memanggil `:generateContent` sungguhan lewat Ktor |

`AsistenGemini` memakai `buatClient()` (Ktor), `parameter("key", kunci)`, `setBody(permintaan(susunPrompt(isi)))`, lalu `json.decodeFromString<SaranTugas>(teks)`. `CancellationException` dilempar ulang; error lain menjadi `Result.failure`.

Pemilihan implementasi otomatis (`ai/KonfigurasiAi.kt`): bila kunci tersedia, pakai `AsistenGemini`; kalau tidak, `AsistenPalsu`.

### Kunci API Tidak di Kode

- Nilai kunci disimpan di `local.properties` (`GEMINI_API_KEY=isi-kunci-dari-ai-studio`), yang **gitignored**.
- Android: `androidApp/build.gradle.kts` membacanya lalu menyuntikkan `BuildConfig.GEMINI_API_KEY`; `MainActivity` menaruhnya ke `KonfigurasiAi.kunciGemini`.
- Desktop: dibaca dari `System.getenv("GEMINI_API_KEY")`.
- Tidak ada kunci tertulis di source yang di-commit.

### Saran Bisa Dikoreksi

Layar Asisten punya empat keadaan (`AsistenUiState`): **Kosong**, **Memuat**, **Saran**, **Gagal**.

- Kartu saran (`KartuSaran`) berlabel "Saran AI", menampilkan judul, mata kuliah, tenggat, prioritas, dan alasan.
- Tombol **Pakai** menyalin saran (judul, mata kuliah, tenggat, prioritas) ke form tugas lewat penampung sekali pakai (`SaranTerpakai`), lalu membuka form. Pengguna masih bisa mengubah isinya dan **harus menekan Simpan sendiri**; saran tidak tersimpan otomatis.
- Tombol **Abaikan** menutup kartu tanpa mengubah apa pun.
- Saat AI gagal, form manual tetap bisa dipakai.

### Bukti

| Kondisi awal (Kosong) | Saran AI tampil |
|--|--|
| ![Asisten kosong](SSasistenKosong.png) | ![Saran AI](SSasistenSaran.png) |

| "Pakai" menyalin saran ke form | Saat AI gagal |
|--|--|
| ![Saran diterapkan ke form](SSasistenPakaiForm.png) | ![Keadaan gagal](SSasistenGagal.png) |

Tiga tampilan pertama memakai `AsistenPalsu` (tanpa kunci API). Tampilan "gagal" diambil dengan kunci tidak valid untuk menunjukkan penanganan error.

### Alur Uji Manual

1. Buka tab **Asisten**.
2. Tulis catatan bebas, mis. `presentasi PAM minggu depan`.
3. Tekan **Minta saran**.
4. Keadaan **Memuat** muncul, lalu kartu **Saran AI** (atau pesan **Gagal** bila jaringan/kunci bermasalah).
5. Tekan **Abaikan** untuk menutup tanpa mengubah apa pun, atau **Pakai** sebagai bahan isi form.

### Sepuluh Kasus Uji

Kunci jawaban (mata kuliah dan prioritas benar) ditulis lebih dulu, baru dijalankan dengan Gemini asli (`gemini-3.5-flash-lite`). Hasil:

| No | Catatan | Mata kuliah benar | Prioritas benar | Hasil AI (mata kuliah / prioritas) | Cocok |
|----|---------|-------------------|-----------------|-------------------------------------|-------|
| 1 | kuis PAM minggu depan | Pengembangan Aplikasi Mobile | Tinggi | Pengembangan Aplikasi Mobile / Sedang | MK ya, prioritas tidak |
| 2 | tugas Jarkom bab TCP | Jaringan Komputer | Sedang | Jaringan Komputer / Sedang | Ya |
| 3 | revisi proposal metpen | Metodologi Penelitian | Sedang | Metodologi Penelitian / Tinggi | MK ya, prioritas tidak |
| 4 | baca paper AI untuk minggu depan | Inteligensi Buatan | Rendah | Inteligensi Buatan / Sedang | MK ya, prioritas tidak |
| 5 | presentasi kelompok PAM dua hari lagi | Pengembangan Aplikasi Mobile | Tinggi | Pengembangan Aplikasi Mobile / Tinggi | Ya |
| 6 | latihan soal subnetting | Jaringan Komputer | Rendah | Jaringan Komputer / Sedang | MK ya, prioritas tidak |
| 7 | laporan praktikum AI | Inteligensi Buatan | Sedang | Inteligensi Buatan / Tinggi | MK ya, prioritas tidak |
| 8 | bikin slide metpen | Metodologi Penelitian | Sedang | Metodologi Penelitian / Sedang | Ya |
| 9 | ujian tengah semester PAM | Pengembangan Aplikasi Mobile | Tinggi | Pengembangan Aplikasi Mobile / Tinggi | Ya |
| 10 | tugas besar Jarkom besok | Jaringan Komputer | Tinggi | Jaringan Komputer / Tinggi | Ya |

**Akurasi:** mata kuliah **10/10 (100%)**; prioritas **5/10 (50%)**.

Catatan evaluasi: penebakan mata kuliah sudah tepat. Prioritas paling sering ditebak lebih tinggi dari kunci (mis. "revisi proposal" dan "laporan praktikum" dinilai Tinggi). Ini menandakan aturan prioritas di prompt perlu dipertegas (mis. definisi "tugas besar" dan "tenggat dekat"). Perbaikan prompt dicatat sebagai versi berikutnya di `prompt-versions.md`.

## Fitur Aplikasi Sampai Minggu 9

- Daftar tugas offline-first (SQLDelight + jaringan sebagai penyegar).
- Form tambah tugas dengan draf otomatis dan validasi.
- Navigasi `NavHost` dengan tab bawah: Beranda, Asisten, Tentang, Profil.
- Detail tugas: ubah status dan hapus.
- Pengingat tenggat: notifikasi lokal (Android) dan log (desktop/iOS).
- Asisten Tugas: saran terstruktur dari Gemini dengan keluaran JSON sesuai skema.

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

## Struktur Penting Week 9

```text
Week 9/
+-- shared/src/commonMain/kotlin/id/ac/itera/pengingattugas/
|   +-- ai/
|   |   +-- Pilihan.kt          (MATA_KULIAH, PRIORITAS)
|   |   +-- Prompt.kt           (susunPrompt)
|   |   +-- Skema.kt            (Skema + SKEMA_SARAN)
|   |   +-- SaranTugas.kt       (data class hasil AI)
|   |   +-- GeminiDto.kt        (DTO permintaan/balasan)
|   |   +-- AsistenLaporan.kt   (interface + AsistenPalsu + AsistenGagal)
|   |   +-- AsistenGemini.kt    (panggil Gemini)
|   |   +-- KonfigurasiAi.kt    (kunci + pemilihan asisten)
|   +-- ui/
|   |   +-- AsistenUiState.kt
|   |   +-- AsistenViewModel.kt
|   |   +-- KartuSaran.kt
|   |   +-- LayarAsisten.kt
|   +-- nav/Rute.kt             (RuteAsisten)
+-- androidApp/build.gradle.kts (GEMINI_API_KEY via BuildConfig)
+-- README.md
```

## Catatan

- Target yang diuji: **Android dan Desktop (JVM)**.
- Tanpa kunci API, aplikasi otomatis memakai `AsistenPalsu`; isi `GEMINI_API_KEY` di `local.properties` untuk memakai Gemini asli.
- Kolom `prioritas` sudah ada di form (chip Rendah/Sedang/Tinggi) dan terisi dari saran, tetapi belum disimpan ke database (skema `TugasEntity` belum punya kolom prioritas).
- `GEMINI_MODEL = "gemini-3.5-flash-lite"` (dipilih dari daftar model yang tersedia untuk kunci ini; `gemini-2.5-flash` sudah ditolak untuk pengguna baru). Cocokkan lagi di ai.google.dev bila model berubah.
- Jangan kirim data pribadi (NIM, nomor HP, nama orang) ke AI; kirim deskripsi tugas saja.