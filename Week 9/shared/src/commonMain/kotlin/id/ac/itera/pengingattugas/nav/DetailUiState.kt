package id.ac.itera.pengingattugas.nav

import id.ac.itera.pengingattugas.model.Tugas

sealed interface DetailUiState {
    data object Memuat : DetailUiState
    data class Berhasil(val tugas: Tugas) : DetailUiState
    data object TidakDitemukan : DetailUiState
    data class Gagal(val pesan: String) : DetailUiState
    data object Dihapus : DetailUiState
}
