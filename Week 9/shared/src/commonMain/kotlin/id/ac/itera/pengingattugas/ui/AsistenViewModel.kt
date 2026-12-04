package id.ac.itera.pengingattugas.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.ac.itera.pengingattugas.ai.AsistenLaporan
import id.ac.itera.pengingattugas.ai.asistenBawaan
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AsistenViewModel(
    private val asisten: AsistenLaporan = asistenBawaan()
) : ViewModel() {
    private val _ui = MutableStateFlow<AsistenUiState>(AsistenUiState.Kosong)
    val ui = _ui.asStateFlow()

    fun minta(deskripsi: String) {
        if (_ui.value == AsistenUiState.Memuat) return
        viewModelScope.launch {
            _ui.value = AsistenUiState.Memuat
            _ui.value = asisten.sarankan(deskripsi).fold(
                onSuccess = { AsistenUiState.Saran(it) },
                onFailure = {
                    AsistenUiState.Gagal(
                        "Saran AI belum bisa dibuat. Kamu tetap bisa mengisi form secara manual."
                    )
                }
            )
        }
    }

    fun abaikan() {
        _ui.value = AsistenUiState.Kosong
    }
}