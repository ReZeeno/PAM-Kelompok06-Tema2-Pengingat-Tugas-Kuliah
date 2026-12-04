package id.ac.itera.pengingattugas

import id.ac.itera.pengingattugas.data.SumberDaftarTugasPalsu
import id.ac.itera.pengingattugas.model.MataKuliah
import id.ac.itera.pengingattugas.model.StatusTugas
import id.ac.itera.pengingattugas.model.Tugas
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class SumberDaftarTugasPalsuTest {
    private val mk = MataKuliah("IF25-22017", "Pengembangan Aplikasi Mobile")

    private fun tugas(id: Int, judul: String) =
        Tugas(id, judul, mk, "2026-11-01 10:00", null)

    @Test
    fun kirimMenambahTugasDanMemberiIdBerurutan() = runTest {
        val sumber = SumberDaftarTugasPalsu(emptyList())

        val pertama = sumber.kirim(tugas(0, "A"))
        val kedua = sumber.kirim(tugas(0, "B"))

        assertEquals(1, pertama.id)
        assertEquals(2, kedua.id)
        assertEquals(2, sumber.daftar.value.size)
    }

    @Test
    fun ubahStatusMengubahSatuTugasSaja() = runTest {
        val sumber = SumberDaftarTugasPalsu(listOf(tugas(1, "A"), tugas(2, "B")))

        val hasil = sumber.ubahStatus(1, StatusTugas.Selesai("2026-11-01 20:00"))

        assertTrue(hasil.status is StatusTugas.Selesai)
        assertTrue(sumber.daftar.value.first { it.id == 1 }.status is StatusTugas.Selesai)
        assertEquals(StatusTugas.Belum, sumber.daftar.value.first { it.id == 2 }.status)
    }

    @Test
    fun hapusMenghilangkanTugasDariDaftar() = runTest {
        val sumber = SumberDaftarTugasPalsu(listOf(tugas(1, "A"), tugas(2, "B")))

        sumber.hapus(1)

        assertEquals(listOf(2), sumber.daftar.value.map { it.id })
    }

    @Test
    fun ambilIdYangTidakAdaMelemparNoSuchElement() = runTest {
        val sumber = SumberDaftarTugasPalsu(emptyList())

        assertFailsWith<NoSuchElementException> {
            sumber.ambil(99)
        }
    }
}
