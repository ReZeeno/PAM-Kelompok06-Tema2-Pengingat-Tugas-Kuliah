package id.ac.itera.pengingattugas.nav

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.ac.itera.pengingattugas.data.SumberDaftarTugas
import id.ac.itera.pengingattugas.data.pesanUntuk
import id.ac.itera.pengingattugas.model.berikutnya
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Detail hanya menerima id, lalu mengambil datanya dari Sumber.
 * Sumber bisa berupa jaringan atau palsu; ViewModel tidak tahu bedanya.
 */
class DetailViewModel(
    private val id: Int,
    private val sumber: SumberDaftarTugas
) : ViewModel() {

    private val _uiState = MutableStateFlow<DetailUiState>(DetailUiState.Memuat)
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    init {
        muat()
    }

    fun muat() {
        viewModelScope.launch {
            _uiState.value = DetailUiState.Memuat
            _uiState.value = try {
                DetailUiState.Berhasil(sumber.ambil(id))
            } catch (e: CancellationException) {
                throw e
            } catch (e: NoSuchElementException) {
                DetailUiState.TidakDitemukan
            } catch (e: Exception) {
                DetailUiState.Gagal(pesanUntuk(e))
            }
        }
    }

    fun majukanStatus() {
        val tugas = (_uiState.value as? DetailUiState.Berhasil)?.tugas ?: return
        viewModelScope.launch {
            try {
                val baru = sumber.ubahStatus(id, tugas.status.berikutnya())
                _uiState.value = DetailUiState.Berhasil(baru)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.value = DetailUiState.Gagal(pesanUntuk(e))
            }
        }
    }

    fun hapus() {
        viewModelScope.launch {
            try {
                sumber.hapus(id)
                _uiState.value = DetailUiState.Dihapus
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.value = DetailUiState.Gagal(pesanUntuk(e))
            }
        }
    }
}
