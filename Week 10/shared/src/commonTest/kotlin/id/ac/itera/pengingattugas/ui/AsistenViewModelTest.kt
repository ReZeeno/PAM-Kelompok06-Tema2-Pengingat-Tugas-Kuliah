package id.ac.itera.pengingattugas.ui

import id.ac.itera.pengingattugas.ai.AsistenGagal
import id.ac.itera.pengingattugas.ai.AsistenPalsu
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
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

@OptIn(ExperimentalCoroutinesApi::class)
class AsistenViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    @BeforeTest
    fun mulai() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun selesai() = Dispatchers.resetMain()

    @Test
    fun awalnyaKosong() {
        val vm = AsistenViewModel(AsistenPalsu())
        assertEquals(AsistenUiState.Kosong, vm.ui.value)
    }

    @Test
    fun asistenBerhasilMenampilkanSaran() = runTest(dispatcher) {
        val vm = AsistenViewModel(AsistenPalsu())
        vm.minta("presentasi PAM minggu depan")
        advanceUntilIdle()
        assertIs<AsistenUiState.Saran>(vm.ui.value)
    }

    @Test
    fun asistenGagalMenampilkanPesan() = runTest(dispatcher) {
        val vm = AsistenViewModel(AsistenGagal())
        vm.minta("presentasi PAM minggu depan")
        advanceUntilIdle()
        assertIs<AsistenUiState.Gagal>(vm.ui.value)
    }
}