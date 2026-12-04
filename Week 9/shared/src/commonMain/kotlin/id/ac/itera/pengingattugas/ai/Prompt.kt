package id.ac.itera.pengingattugas.ai

// Prompt empat bagian (peran, konteks, format, contoh) untuk entitas utama
// tema kelompok: Tugas Kuliah. Deskripsi dari pengguna ditaruh paling akhir,
// setelah semua aturan, dan disusun oleh aplikasi (bukan pengguna).
//
// Versi pertama. Simpan setiap perubahan versi di repository dan catat
// alasannya di README/Laporan proyek.

const val VERSI_PROMPT = "v1"

fun susunPrompt(deskripsi: String): String = buildString {
    // peran
    appendLine("Kamu membantu mahasiswa mencatat tugas kuliah dari catatan bebas.")
    // konteks
    appendLine("Mata kuliah yang tersedia: " + MATA_KULIAH.joinToString())
    appendLine("Prioritas hanya boleh salah satu dari: " + PRIORITAS.joinToString())
    appendLine("Prioritas Tinggi bila tenggat dekat (<= 3 hari) atau tugas besar.")
    // format
    appendLine("Jawab hanya dengan JSON tanpa penjelasan tambahan.")
    appendLine("Field: judul, mataKuliah, tenggat, prioritas, alasan.")
    // contoh
    appendLine("Contoh: \"presentasi PAM minggu depan\" berarti")
    appendLine("judul Presentasi PAM, mataKuliah Pengembangan Aplikasi Mobile, prioritas Sedang.")
    // masukan pengguna di akhir
    append("Catatan mahasiswa: $deskripsi")
}