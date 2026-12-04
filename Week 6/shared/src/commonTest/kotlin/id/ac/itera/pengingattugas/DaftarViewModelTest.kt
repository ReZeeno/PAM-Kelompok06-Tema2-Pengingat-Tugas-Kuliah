package id.ac.itera.pengingattugas

import id.ac.itera.pengingattugas.data.SumberDaftarTugas
import id.ac.itera.pengingattugas.data.contohDaftarTugas
import id.ac.itera.pengingattugas.model.StatusTugas
import id.ac.itera.pengingattugas.model.Tugas
import id.ac.itera.pengingattugas.ui.DaftarUiState
import id.ac.itera.pengingattugas.ui.DaftarViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class DaftarViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    @BeforeTest fun mulai() { Dispatchers.setMain(dispatcher) }
    @AfterTest fun selesai() { Dispatchers.resetMain() }

    @Test
    fun awalnyaMemuatLaluBerhasil() = runTest(dispatcher) {
        val vm = DaftarViewModel(SumberUji(contohDaftarTugas()))

        assertEquals(DaftarUiState.Memuat, vm.uiState.value)

        advanceUntilIdle()

        val state = assertIs<DaftarUiState.Berhasil>(vm.uiState.value)
        assertEquals(contohDaftarTugas().size, state.daftar.size)
    }

    @Test
    fun gagalMenampilkanPesanYangJelas() = runTest(dispatcher) {
        val vm = DaftarViewModel(SumberUji(emptyList(), gagalDulu = 1))

        advanceUntilIdle()

        val state = assertIs<DaftarUiState.Gagal>(vm.uiState.value)
        assertTrue(state.pesan.isNotBlank())
    }

    @Test
    fun coba_lagi_memuat_ulang_dan_berhasil() = runTest(dispatcher) {
        val sumber = SumberUji(contohDaftarTugas(), gagalDulu = 1)
        val vm = DaftarViewModel(sumber)

        advanceUntilIdle()
        assertIs<DaftarUiState.Gagal>(vm.uiState.value)

        vm.muat()
        advanceUntilIdle()

        assertIs<DaftarUiState.Berhasil>(vm.uiState.value)
        assertEquals(2, sumber.panggilan)
    }

    /**
     * Sumber uji yang bisa gagal beberapa kali, untuk menguji keadaan Gagal
     * dan tombol coba lagi tanpa membutuhkan internet.
     */
    private class SumberUji(
        private val hasil: List<Tugas>,
        private val gagalDulu: Int = 0
    ) : SumberDaftarTugas {

        override val daftar = MutableStateFlow<List<Tugas>>(emptyList())
        var panggilan = 0
            private set

        override suspend fun semua(): List<Tugas> {
            panggilan++
            if (panggilan <= gagalDulu) throw Exception("internet mati")
            daftar.value = hasil
            return hasil
        }

        override suspend fun ambil(id: Int): Tugas =
            hasil.first { it.id == id }

        override fun pantau(id: Int): Flow<Tugas?> =
            daftar.map { list -> list.find { it.id == id } }

        override suspend fun kirim(baru: Tugas): Tugas = baru

        override suspend fun ubahStatus(id: Int, status: StatusTugas): Tugas =
            hasil.first { it.id == id }.copy(status = status)

        override suspend fun hapus(id: Int) = Unit
    }
}
