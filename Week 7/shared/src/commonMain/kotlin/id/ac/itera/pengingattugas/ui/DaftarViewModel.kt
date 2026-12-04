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
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Layar daftar membaca database lewat [SumberDaftarTugas.daftar].
 * Jaringan hanya dipanggil oleh [muat] untuk menyegarkan isi database.
 */
class DaftarViewModel(
    private val sumber: SumberDaftarTugas
) : ViewModel() {

    private val _uiState = MutableStateFlow(DaftarUiState())
    val uiState: StateFlow<DaftarUiState> = _uiState.asStateFlow()

    private var pekerjaan: Job? = null

    init {
        // Setiap perubahan database (dari form, detail, atau segarkan) langsung
        // mengalir ke layar tanpa perlu mengambil ulang dari jaringan.
        viewModelScope.launch {
            sumber.daftar.collect { daftar ->
                _uiState.update {
                    it.copy(
                        daftar = daftar,
                        memuat = if (daftar.isNotEmpty()) false else it.memuat
                    )
                }
            }
        }
        muat()
    }

    /** Dipanggil saat pertama dibuka dan saat tombol "Coba lagi" ditekan. */
    fun muat() {
        pekerjaan?.cancel()
        pekerjaan = viewModelScope.launch {
            _uiState.update { it.copy(memuat = true, pesanOffline = null) }
            try {
                sumber.segarkan()
                _uiState.update { it.copy(memuat = false, pesanOffline = null) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        memuat = false,
                        pesanOffline = if (it.daftar.isEmpty()) pesanUntuk(e)
                        else "Mode offline. Menampilkan data terakhir."
                    )
                }
            }
        }
    }
}
