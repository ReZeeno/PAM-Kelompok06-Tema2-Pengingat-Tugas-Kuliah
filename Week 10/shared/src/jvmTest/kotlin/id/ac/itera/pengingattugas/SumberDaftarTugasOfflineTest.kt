package id.ac.itera.pengingattugas

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import id.ac.itera.pengingattugas.data.ApiTugas
import id.ac.itera.pengingattugas.data.DrafForm
import id.ac.itera.pengingattugas.data.DrafSqlDelight
import id.ac.itera.pengingattugas.data.SumberDaftarTugasOffline
import id.ac.itera.pengingattugas.data.TugasBaruDto
import id.ac.itera.pengingattugas.data.TugasDto
import id.ac.itera.pengingattugas.data.TugasUbahDto
import id.ac.itera.pengingattugas.db.PengingatDb
import id.ac.itera.pengingattugas.model.MataKuliah
import id.ac.itera.pengingattugas.model.StatusTugas
import id.ac.itera.pengingattugas.model.Tugas
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Diuji di JVM dengan database SQLite di memori. Logika repository ada di
 * commonMain, jadi hasilnya berlaku sama untuk Android dan Desktop.
 */
class SumberDaftarTugasOfflineTest {

    private fun database(): PengingatDb {
        val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        PengingatDb.Schema.create(driver)
        return PengingatDb(driver)
    }

    private fun contohServer(): List<TugasDto> = listOf(
        TugasDto(id = 1, title = "tugas satu", completed = false),
        TugasDto(id = 2, title = "tugas dua", completed = true)
    )

    private val mk = MataKuliah("IF25-22017", "Pengembangan Aplikasi Mobile")

    private fun tugas(id: Int, judul: String) =
        Tugas(id, judul, mk, "2026-12-01 10:00", null)

    @Test
    fun segarkanMenulisDataServerKeDatabase() = runTest {
        val sumber = SumberDaftarTugasOffline(ApiUji(contohServer()), database())

        sumber.segarkan()

        val tersimpan = sumber.semua()
        assertEquals(2, tersimpan.size)
        assertEquals("Tugas satu", tersimpan.first().judul)
    }

    @Test
    fun segarkanGagalTidakMenghapusDataLama() = runTest {
        val api = ApiUji(contohServer())
        val sumber = SumberDaftarTugasOffline(api, database())
        sumber.segarkan()

        api.gagal = true
        assertFailsWith<IllegalStateException> { sumber.segarkan() }

        assertEquals(2, sumber.semua().size)
    }

    @Test
    fun daftarMembacaIsiDatabase() = runTest {
        val sumber = SumberDaftarTugasOffline(ApiUji(contohServer()), database())
        sumber.segarkan()

        val daftar = sumber.daftar.first()

        assertEquals(listOf(1, 2), daftar.map { it.id })
    }

    @Test
    fun kirimMenambahTugasDenganIdLokalDanMenyimpannya() = runTest {
        val sumber = SumberDaftarTugasOffline(ApiUji(contohServer()), database())
        sumber.segarkan()

        val baru = sumber.kirim(tugas(0, "Tugas baru"))

        assertEquals(3, baru.id)
        assertEquals(3, sumber.semua().size)
        assertEquals("Tugas baru", sumber.ambil(3).judul)
    }

    @Test
    fun ubahStatusIkutTersimpanDiDatabase() = runTest {
        val sumber = SumberDaftarTugasOffline(ApiUji(contohServer()), database())
        sumber.segarkan()

        val hasil = sumber.ubahStatus(1, StatusTugas.Selesai("baru saja"))

        assertTrue(hasil.status is StatusTugas.Selesai)
        assertTrue(sumber.ambil(1).status is StatusTugas.Selesai)
    }

    @Test
    fun drafTersimpanTerbacaDanTerhapus() = runTest {
        val draf = DrafSqlDelight(database())
        val isi = DrafForm(
            judul = "Laporan Praktikum",
            kodeMataKuliah = "IF25-22017",
            tenggat = "2026-12-01 10:00",
            catatan = "Catatan draf"
        )

        draf.simpan(isi)
        assertEquals(isi, draf.ambil())

        draf.hapus()
        assertNull(draf.ambil())
    }

    private class ApiUji(
        private val server: List<TugasDto>,
        var gagal: Boolean = false
    ) : ApiTugas {
        override suspend fun semua(): List<TugasDto> {
            if (gagal) error("offline")
            return server
        }

        override suspend fun ambil(id: Int): TugasDto =
            server.first { it.id == id }

        override suspend fun kirim(baru: TugasBaruDto): TugasDto =
            TugasDto(id = 201, title = baru.title, completed = baru.completed)

        override suspend fun ubah(id: Int, data: TugasUbahDto): TugasDto =
            TugasDto(id = id, title = data.title, completed = data.completed)

        override suspend fun hapus(id: Int) = Unit
    }
}
