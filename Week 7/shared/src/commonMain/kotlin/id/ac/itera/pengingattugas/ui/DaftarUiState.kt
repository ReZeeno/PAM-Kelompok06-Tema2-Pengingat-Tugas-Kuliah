package id.ac.itera.pengingattugas.ui

import id.ac.itera.pengingattugas.model.Tugas

/**
 * Keadaan layar daftar setelah data dipindahkan ke database.
 *
 * Daftar tidak lagi punya keadaan "gagal" yang menggantikan isi layar.
 * Kalau penyegaran dari internet gagal, daftar lama tetap tampil dan
 * [pesanOffline] dipakai sebagai banner di atasnya.
 */
data class DaftarUiState(
    val daftar: List<Tugas> = emptyList(),
    val memuat: Boolean = true,
    val pesanOffline: String? = null
)
