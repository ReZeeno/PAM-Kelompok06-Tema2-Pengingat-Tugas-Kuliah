# Versi Prompt AI - Pengingat Tugas Kuliah

Prompt disusun oleh kode di `Prompt.kt` (`susunPrompt`). Setiap perubahan versi
dicatat di sini beserta alasannya.

## v1

Empat bagian:

- **Peran:** membantu mahasiswa mencatat tugas kuliah dari catatan bebas.
- **Konteks:** daftar mata kuliah + daftar prioritas (Rendah/Sedang/Tinggi) +
  aturan prioritas Tinggi (tenggat <= 3 hari atau tugas besar).
- **Format:** hanya JSON, field `judul`, `mataKuliah`, `tenggat`, `prioritas`, `alasan`.
- **Contoh:** "presentasi PAM minggu depan" menjadi judul Presentasi PAM,
  mataKuliah Pengembangan Aplikasi Mobile, prioritas Sedang.

Masukan pengguna (catatan mahasiswa) ditaruh paling akhir, setelah aturan.

### Prompt mentah v1

```text
Kamu membantu mahasiswa mencatat tugas kuliah dari catatan bebas.
Mata kuliah yang tersedia: Pengembangan Aplikasi Mobile, Jaringan Komputer, Metodologi Penelitian, Inteligensi Buatan
Prioritas hanya boleh salah satu dari: Rendah, Sedang, Tinggi
Prioritas Tinggi bila tenggat dekat (<= 3 hari) atau tugas besar.
Jawab hanya dengan JSON tanpa penjelasan tambahan.
Field: judul, mataKuliah, tenggat, prioritas, alasan.
Contoh: "presentasi PAM minggu depan" berarti
judul Presentasi PAM, mataKuliah Pengembangan Aplikasi Mobile, prioritas Sedang.
Catatan mahasiswa: <deskripsi>
```

### Hasil evaluasi v1

Dari 10 kasus uji: akurasi mata kuliah 10/10, prioritas 5/10. Prioritas sering
dinilai lebih tinggi dari kunci (aturan "tugas besar" belum tegas).

### Rencana v2

Pertegas definisi "tugas besar" dan beri contoh untuk prioritas Rendah, lalu
jalankan ulang 10 kasus dan catat akurasinya.
