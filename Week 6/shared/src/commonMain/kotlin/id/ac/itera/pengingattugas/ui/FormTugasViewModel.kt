package id.ac.itera.pengingattugas.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.ac.itera.pengingattugas.data.SumberDaftarTugas
import id.ac.itera.pengingattugas.data.pesanUntuk
import id.ac.itera.pengingattugas.model.MataKuliah
import id.ac.itera.pengingattugas.model.Tugas
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class FormTugasViewModel(
    private val sumber: SumberDaftarTugas
) : ViewModel() {
    private val _uiState = MutableStateFlow(FormTugasUiState())
    val uiState: StateFlow<FormTugasUiState> = _uiState.asStateFlow()

    fun ubahJudul(teks: String) = _uiState.update { it.copy(judul = teks.take(60)) }
    fun ubahTenggat(teks: String) = _uiState.update { it.copy(tenggat = teks.take(16)) }
    fun ubahCatatan(teks: String) = _uiState.update { it.copy(catatan = teks.take(200)) }
    fun pilihMataKuliah(mk: MataKuliah) = _uiState.update { it.copy(mataKuliah = mk) }

    fun simpan() {
        val s = _uiState.value
        val mk = s.mataKuliah ?: return
        if (!s.bisaSimpan) return

        _uiState.update { it.copy(sedangMenyimpan = true, pesanGagal = null) }
        viewModelScope.launch {
            try {
                val tersimpan = sumber.kirim(
                    Tugas(
                        id = 0, // id asli diberikan sumber/server
                        judul = s.judul.trim(),
                        mataKuliah = mk,
                        tenggat = s.tenggat,
                        catatan = s.catatan.ifBlank { null }
                    )
                )
                _uiState.update {
                    it.copy(
                        sedangMenyimpan = false,
                        tersimpan = true,
                        idTersimpan = tersimpan.id
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // Form tidak dikosongkan; pengguna cukup menekan Simpan lagi.
                _uiState.update {
                    it.copy(sedangMenyimpan = false, pesanGagal = pesanUntuk(e))
                }
            }
        }
    }

    fun selesaiDitangani() {
        _uiState.value = FormTugasUiState()
    }
}
