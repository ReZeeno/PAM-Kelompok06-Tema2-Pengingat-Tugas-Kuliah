package id.ac.itera.pengingattugas

import id.ac.itera.pengingattugas.data.DrafForm
import id.ac.itera.pengingattugas.data.PenyimpananDraf
import id.ac.itera.pengingattugas.data.SumberDaftarTugasPalsu
import id.ac.itera.pengingattugas.data.pilihanMataKuliah
import id.ac.itera.pengingattugas.ui.FormTugasViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class FormTugasViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    @BeforeTest fun mulai() { Dispatchers.setMain(dispatcher) }
    @AfterTest fun selesai() { Dispatchers.resetMain() }

    private fun isiLengkap(vm: FormTugasViewModel) {
        vm.ubahJudul("Laporan P4")
        vm.pilihMataKuliah(pilihanMataKuliah.first())
        vm.ubahTenggat("2026-11-01 23:59")
    }

    @Test
    fun awalnyaTidakBisaSimpan() {
        val vm = FormTugasViewModel(SumberDaftarTugasPalsu(emptyList()))
        assertFalse(vm.uiState.value.bisaSimpan)
    }

    @Test
    fun tenggatSalahFormatTidakBisaSimpan() {
        val vm = FormTugasViewModel(SumberDaftarTugasPalsu(emptyList()))
        isiLengkap(vm)
        vm.ubahTenggat("1 November")
        assertFalse(vm.uiState.value.bisaSimpan)
    }

    @Test
    fun simpanTidakValidTidakMenambahData() = runTest(dispatcher) {
        val sumber = SumberDaftarTugasPalsu(emptyList())
        val vm = FormTugasViewModel(sumber)
        vm.simpan()
        advanceUntilIdle()
        assertEquals(0, sumber.semua().size)
    }

    @Test
    fun simpanValidMenambahSatuTugas() = runTest(dispatcher) {
        val sumber = SumberDaftarTugasPalsu(emptyList())
        val vm = FormTugasViewModel(sumber)
        isiLengkap(vm)
        vm.simpan()
        vm.simpan()
        advanceUntilIdle()
        assertEquals(1, sumber.semua().size)
        assertTrue(vm.uiState.value.tersimpan)
    }

    @Test
    fun drafLamaDipulihkanSaatFormDibuka() = runTest(dispatcher) {
        val draf = DrafUji(
            DrafForm(
                judul = "Tugas tersimpan",
                kodeMataKuliah = pilihanMataKuliah.first().kode,
                tenggat = "2026-12-01 10:00",
                catatan = "Catatan draf"
            )
        )

        val vm = FormTugasViewModel(SumberDaftarTugasPalsu(emptyList()), draf)
        advanceUntilIdle()

        val state = vm.uiState.value
        assertEquals("Tugas tersimpan", state.judul)
        assertEquals(pilihanMataKuliah.first(), state.mataKuliah)
        assertEquals("2026-12-01 10:00", state.tenggat)
        assertEquals("Catatan draf", state.catatan)
    }

    @Test
    fun perubahanFormTersimpanSetelahDebounce() = runTest(dispatcher) {
        val draf = DrafUji()
        val vm = FormTugasViewModel(SumberDaftarTugasPalsu(emptyList()), draf)
        advanceUntilIdle()

        vm.ubahJudul("Judul baru")
        advanceTimeBy(600)
        runCurrent()

        assertEquals("Judul baru", draf.isi?.judul)
    }

    @Test
    fun drafDihapusSetelahSimpanBerhasil() = runTest(dispatcher) {
        val sumber = SumberDaftarTugasPalsu(emptyList())
        val draf = DrafUji()
        val vm = FormTugasViewModel(sumber, draf)

        isiLengkap(vm)
        advanceUntilIdle()
        assertFalse(draf.dihapus)

        vm.simpan()
        advanceUntilIdle()

        assertTrue(vm.uiState.value.tersimpan)
        assertTrue(draf.dihapus)
        assertNull(draf.isi)
    }

    private class DrafUji(var isi: DrafForm? = null) : PenyimpananDraf {
        var dihapus = false
            private set

        override suspend fun simpan(draf: DrafForm) {
            isi = draf
        }

        override suspend fun ambil(): DrafForm? = isi

        override suspend fun hapus() {
            isi = null
            dihapus = true
        }
    }
}
