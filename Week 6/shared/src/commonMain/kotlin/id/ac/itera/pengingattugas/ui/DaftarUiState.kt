package id.ac.itera.pengingattugas.ui

import id.ac.itera.pengingattugas.model.Tugas

/**
 * Tiga keadaan layar daftar. Sealed interface membuat keadaan mustahil
 * seperti "memuat sekaligus gagal" tidak bisa ditulis.
 */
sealed interface DaftarUiState {
    data object Memuat : DaftarUiState
    data class Berhasil(val daftar: List<Tugas>) : DaftarUiState
    data class Gagal(val pesan: String) : DaftarUiState
}
