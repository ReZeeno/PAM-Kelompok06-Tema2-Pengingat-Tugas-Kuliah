package id.ac.itera.pengingattugas.ui

import id.ac.itera.pengingattugas.ai.SaranTugas

sealed interface AsistenUiState {
    data object Kosong : AsistenUiState
    data object Memuat : AsistenUiState
    data class Saran(val isi: SaranTugas) : AsistenUiState
    data class Gagal(val pesan: String) : AsistenUiState
}