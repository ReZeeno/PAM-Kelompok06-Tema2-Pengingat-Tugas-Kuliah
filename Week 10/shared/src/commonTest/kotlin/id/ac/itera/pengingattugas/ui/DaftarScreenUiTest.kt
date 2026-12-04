package id.ac.itera.pengingattugas.ui

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.runComposeUiTest
import id.ac.itera.pengingattugas.data.contohDaftarTugas
import id.ac.itera.pengingattugas.model.belumSelesai
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class DaftarScreenUiTest {

    @Test
    fun daftarMenampilkanTugasDariSumberPalsu() = runComposeUiTest {
        val jumlahAktif = contohDaftarTugas().belumSelesai().size

        setContent {
            LayarDaftar(
                daftar = contohDaftarTugas(),
                onTambah = {},
                onPilih = {}
            )
        }

        onNodeWithText("Pengingat Tugas Kuliah").assertIsDisplayed()
        onNodeWithText("$jumlahAktif tugas aktif").assertIsDisplayed()
    }
}