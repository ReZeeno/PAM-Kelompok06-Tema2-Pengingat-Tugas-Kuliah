package id.ac.itera.pengingattugas.ui

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.runComposeUiTest
import id.ac.itera.pengingattugas.data.SumberDaftarTugasPalsu
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class, ExperimentalCoroutinesApi::class)
class FormTugasUiTest {

    @BeforeTest
    fun mulai() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun selesai() = Dispatchers.resetMain()

    @Test
    fun simpanAktifSetelahFormLengkap() = runComposeUiTest {
        val vm = FormTugasViewModel(SumberDaftarTugasPalsu(emptyList()))

        setContent {
            FormTugasScreen(onSelesai = {}, onBatal = {}, vm = vm)
        }

        onNodeWithText("Simpan").assertIsNotEnabled()
        onNodeWithText("Judul").performTextInput("Laporan PAM")
        onNodeWithText("Pengembangan Aplikasi Mobile").performClick()
        onNodeWithText("Tenggat (yyyy-MM-dd HH:mm)").performTextInput("2026-11-01 23:59")

        onNodeWithText("Simpan").assertIsEnabled()
    }
}