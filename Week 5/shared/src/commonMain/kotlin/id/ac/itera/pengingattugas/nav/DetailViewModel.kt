package id.ac.itera.pengingattugas.nav

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.ac.itera.pengingattugas.data.SumberDaftarTugas
import id.ac.itera.pengingattugas.data.sumberTugasBersama
import id.ac.itera.pengingattugas.model.StatusTugas
import id.ac.itera.pengingattugas.model.berikutnya
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn

/**
 * Detail hanya menerima id, lalu memantau sumber datanya sendiri.
 * Perubahan status dari layar lain ikut terlihat karena sumber yang sama.
 */
class DetailViewModel(
    private val id: Int,
    private val sumber: SumberDaftarTugas = sumberTugasBersama
) : ViewModel() {

    val uiState: StateFlow<DetailUiState> = sumber.pantau(id)
        // Simulasi memuat sebentar supaya tiga keadaan bisa diamati.
        .onStart { delay(400) }
        .map { tugas ->
            DetailUiState(tugas = tugas, sedangMemuat = false)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = DetailUiState()
        )

    fun majukanStatus() {
        val tugas = uiState.value.tugas ?: return
        val status: StatusTugas = tugas.status.berikutnya()
        sumber.ubahStatus(id, status)
    }
}
