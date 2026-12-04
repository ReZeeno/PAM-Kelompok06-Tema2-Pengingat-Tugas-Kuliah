package id.ac.itera.pengingattugas.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.ac.itera.pengingattugas.ai.PRIORITAS
import id.ac.itera.pengingattugas.ai.SaranTerpakai
import id.ac.itera.pengingattugas.data.DrafForm
import id.ac.itera.pengingattugas.data.PenyimpananDraf
import id.ac.itera.pengingattugas.data.SumberDaftarTugas
import id.ac.itera.pengingattugas.data.pesanUntuk
import id.ac.itera.pengingattugas.data.pilihanMataKuliah
import id.ac.itera.pengingattugas.model.MataKuliah
import id.ac.itera.pengingattugas.model.Tugas
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Form menyimpan draf ke database setiap kali isinya berubah (ditahan 500 ms
 * supaya tidak menulis di setiap ketikan). Draf dihapus hanya setelah tugas
 * benar-benar berhasil dikirim.
 */
class FormTugasViewModel(
    private val sumber: SumberDaftarTugas,
    private val draf: PenyimpananDraf? = null
) : ViewModel() {
    private val _uiState = MutableStateFlow(FormTugasUiState())
    val uiState: StateFlow<FormTugasUiState> = _uiState.asStateFlow()

    private var pekerjaanDraf: Job? = null

    init {
        // Saran AI yang ditekan "Pakai" mengisi form lebih dulu; kalau tidak ada,
        // baru draf lama dipulihkan.
        val saran = SaranTerpakai.ambil()
        if (saran != null) {
            _uiState.update {
                it.copy(
                    judul = saran.judul.take(60),
                    mataKuliah = pilihanMataKuliah.find { mk ->
                        mk.nama.equals(saran.mataKuliah, ignoreCase = true)
                    },
                    tenggat = saran.tenggat.take(16),
                    prioritas = if (saran.prioritas in PRIORITAS) saran.prioritas else "Sedang"
                )
            }
            draf?.let { simpanDrafOtomatis(it) }
        } else {
            muatDraf()
        }
    }

    fun ubahJudul(teks: String) = _uiState.update { it.copy(judul = teks.take(60)) }
    fun ubahTenggat(teks: String) = _uiState.update { it.copy(tenggat = teks.take(16)) }
    fun ubahCatatan(teks: String) = _uiState.update { it.copy(catatan = teks.take(200)) }
    fun ubahPrioritas(p: String) = _uiState.update { it.copy(prioritas = p) }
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

                // Draf tidak diperlukan lagi setelah data masuk database.
                pekerjaanDraf?.cancel()
                try {
                    draf?.hapus()
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                    // Gagal menghapus draf tidak boleh membatalkan tugas yang sudah tersimpan.
                }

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
                // Draf juga tidak dihapus supaya isinya aman saat offline.
                _uiState.update {
                    it.copy(sedangMenyimpan = false, pesanGagal = pesanUntuk(e))
                }
            }
        }
    }

    fun selesaiDitangani() {
        _uiState.value = FormTugasUiState()
    }

    private fun muatDraf() {
        val penyimpanan = draf ?: return
        viewModelScope.launch {
            val lama = try {
                penyimpanan.ambil()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                null
            }

            if (lama != null) {
                _uiState.update {
                    it.copy(
                        judul = lama.judul,
                        mataKuliah = pilihanMataKuliah.find { mk -> mk.kode == lama.kodeMataKuliah },
                        tenggat = lama.tenggat,
                        catatan = lama.catatan
                    )
                }
            }

            simpanDrafOtomatis(penyimpanan)
        }
    }

    @OptIn(FlowPreview::class)
    private fun simpanDrafOtomatis(penyimpanan: PenyimpananDraf) {
        pekerjaanDraf = viewModelScope.launch {
            _uiState
                .map { state ->
                    DrafForm(
                        judul = state.judul,
                        kodeMataKuliah = state.mataKuliah?.kode,
                        tenggat = state.tenggat,
                        catatan = state.catatan
                    )
                }
                .distinctUntilChanged()
                .debounce(500)
                .collect { isi -> penyimpanan.simpan(isi) }
        }
    }
}
