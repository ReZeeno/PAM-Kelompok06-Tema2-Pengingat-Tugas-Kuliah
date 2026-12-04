package id.ac.itera.pengingattugas.ui

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.runComposeUiTest
import id.ac.itera.pengingattugas.ai.AsistenGagal
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class, ExperimentalCoroutinesApi::class)
class LayarAsistenUiTest {

    private val pesanGagal =
        "Saran AI belum bisa dibuat. Kamu tetap bisa mengisi form secara manual."

    @BeforeTest
    fun mulai() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun selesai() = Dispatchers.resetMain()

    @Test
    fun asistenGagalMenampilkanPesanTanpaCrash() = runComposeUiTest {
        val vm = AsistenViewModel(AsistenGagal())

        setContent {
            LayarAsisten(bukaForm = {}, vm = vm)
        }

        onNodeWithText("Catatan tugas").performTextInput("AC netes di GKU 1")
        onNodeWithText("Minta saran").performClick()

        waitUntil(timeoutMillis = 5_000) {
            onAllNodesWithText(pesanGagal).fetchSemanticsNodes().isNotEmpty()
        }
        onNodeWithText(pesanGagal).assertIsDisplayed()
    }
}