package id.ac.itera.pengingattugas.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.ac.itera.pengingattugas.data.SumberDaftarTugas
import id.ac.itera.pengingattugas.data.pesanUntuk
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class DaftarViewModel(
    private val sumber: SumberDaftarTugas
) : ViewModel() {

    private val _uiState = MutableStateFlow<DaftarUiState>(DaftarUiState.Memuat)
    val uiState: StateFlow<DaftarUiState> = _uiState.asStateFlow()

    private var pekerjaan: Job? = null

    init {
        // Perubahan dari form/detail (POST, PUT, DELETE) langsung terlihat di daftar.
        viewModelScope.launch {
            sumber.daftar.collect { daftar ->
                if (_uiState.value is DaftarUiState.Berhasil) {
                    _uiState.value = DaftarUiState.Berhasil(daftar)
                }
            }
        }
        muat()
    }

    /** Dipanggil saat pertama dibuka dan saat tombol "Coba lagi" ditekan. */
    fun muat() {
        pekerjaan?.cancel()
        pekerjaan = viewModelScope.launch {
            _uiState.value = DaftarUiState.Memuat
            _uiState.value = try {
                DaftarUiState.Berhasil(sumber.semua())
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                DaftarUiState.Gagal(pesanUntuk(e))
            }
        }
    }
}
