package id.ac.itera.pengingattugas

import id.ac.itera.pengingattugas.data.SumberDaftarTugas
import id.ac.itera.pengingattugas.data.contohDaftarTugas
import id.ac.itera.pengingattugas.model.StatusTugas
import id.ac.itera.pengingattugas.model.Tugas
import id.ac.itera.pengingattugas.ui.DaftarViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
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
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class DaftarViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    @BeforeTest fun mulai() { Dispatchers.setMain(dispatcher) }
    @AfterTest fun selesai() { Dispatchers.resetMain() }

    @Test
    fun dataLokalLangsungTampilSetelahPenyegaranBerhasil() = runTest(dispatcher) {
        val vm = DaftarViewModel(SumberUji(contohDaftarTugas()))

        assertEquals(true, vm.uiState.value.memuat)

        advanceUntilIdle()

        val state = vm.uiState.value
        assertFalse(state.memuat)
        assertEquals(contohDaftarTugas().size, state.daftar.size)
        assertNull(state.pesanOffline)
    }

    @Test
    fun gagalTanpaDataLamaMenampilkanPesanOffline() = runTest(dispatcher) {
        val vm = DaftarViewModel(SumberUji(emptyList(), gagalDulu = 1))

        advanceUntilIdle()

        val state = vm.uiState.value
        assertFalse(state.memuat)
        assertTrue(state.daftar.isEmpty())
        assertNotNull(state.pesanOffline)
    }

    @Test
    fun gagalSaatAdaDataLamaTetapMenampilkanDaftarDanBanner() = runTest(dispatcher) {
        val vm = DaftarViewModel(
            SumberUji(
                hasil = contohDaftarTugas(),
                gagalDulu = 1,
                awalLokal = contohDaftarTugas()
            )
        )

        advanceUntilIdle()

        val state = vm.uiState.value
        assertFalse(state.memuat)
        assertEquals(contohDaftarTugas().size, state.daftar.size)
        assertEquals("Mode offline. Menampilkan data terakhir.", state.pesanOffline)
    }

    @Test
    fun coba_lagi_memuat_ulang_dan_berhasil() = runTest(dispatcher) {
        val sumber = SumberUji(contohDaftarTugas(), gagalDulu = 1)
        val vm = DaftarViewModel(sumber)

        advanceUntilIdle()
        assertTrue(vm.uiState.value.daftar.isEmpty())

        vm.muat()
        advanceUntilIdle()

        val state = vm.uiState.value
        assertFalse(state.memuat)
        assertEquals(contohDaftarTugas().size, state.daftar.size)
        assertNull(state.pesanOffline)
        assertEquals(2, sumber.panggilan)
    }

    /**
     * Sumber uji yang bisa gagal beberapa kali, untuk menguji banner offline
     * dan tombol coba lagi tanpa membutuhkan internet.
     */
    private class SumberUji(
        private val hasil: List<Tugas>,
        private val gagalDulu: Int = 0,
        awalLokal: List<Tugas> = emptyList()
    ) : SumberDaftarTugas {

        private val _daftar = MutableStateFlow(awalLokal)
        override val daftar: Flow<List<Tugas>> = _daftar.asStateFlow()

        var panggilan = 0
            private set

        override suspend fun segarkan() {
            panggilan++
            if (panggilan <= gagalDulu) throw Exception("internet mati")
            _daftar.value = hasil
        }

        override suspend fun semua(): List<Tugas> = _daftar.value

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
