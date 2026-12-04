package id.ac.itera.pengingattugas.data

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import id.ac.itera.pengingattugas.db.PengingatDb
import id.ac.itera.pengingattugas.model.StatusTugas
import id.ac.itera.pengingattugas.model.Tugas
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Sumber offline-first: database adalah sumber utama untuk layar, sedangkan
 * jaringan hanya dipakai saat [segarkan] dipanggil.
 *
 * Kalau jaringan gagal, isi database tidak disentuh, sehingga daftar terakhir
 * tetap bisa dibaca. Ini yang membuat aplikasi tetap berguna di mode pesawat.
 */
class SumberDaftarTugasOffline(
    private val api: ApiTugas,
    private val db: PengingatDb
) : SumberDaftarTugas {

    private val queries = db.tugasQueries

    override val daftar: Flow<List<Tugas>> =
        queries.semua()
            .asFlow()
            .mapToList(Dispatchers.Default)
            .map { baris -> baris.map { it.keTugas() } }

    override suspend fun segarkan() {
        // Ambil dulu dari server. Kalau langkah ini gagal, database lama aman.
        val hasil = api.semua().map { it.keTugas() }

        // Tulis sekaligus dalam satu transaksi supaya daftar tidak setengah jadi.
        queries.transaction {
            queries.hapusSemua()
            hasil.forEach { simpan(it) }
        }
    }

    override suspend fun semua(): List<Tugas> =
        queries.semua().executeAsList().map { it.keTugas() }

    override suspend fun ambil(id: Int): Tugas =
        queries.byId(id.toLong()).executeAsOneOrNull()?.keTugas()
            ?: throw NoSuchElementException("Tugas $id tidak ditemukan")

    override fun pantau(id: Int): Flow<Tugas?> =
        daftar.map { list -> list.find { it.id == id } }

    override suspend fun kirim(baru: Tugas): Tugas {
        // Server tetap menerima POST, lalu id sesi lokal dibuat dari data tersimpan.
        api.kirim(baru.keBaruDto())
        val idBaru = queries.idMaksimal().executeAsOne().toInt() + 1
        val tersimpan = baru.copy(id = idBaru)
        simpan(tersimpan)
        return tersimpan
    }

    override suspend fun ubahStatus(id: Int, status: StatusTugas): Tugas {
        val lama = ambil(id)
        api.ubah(id, lama.keUbahDto(status))
        val baru = lama.copy(status = status)
        simpan(baru)
        return baru
    }

    override suspend fun hapus(id: Int) {
        api.hapus(id)
        queries.hapus(id.toLong())
    }

    private fun simpan(tugas: Tugas) {
        queries.simpan(
            id = tugas.id.toLong(),
            judul = tugas.judul,
            kode_mk = tugas.mataKuliah.kode,
            nama_mk = tugas.mataKuliah.nama,
            tenggat = tugas.tenggat,
            catatan = tugas.catatan,
            status = tugas.status.keKodeDb(),
            progres = tugas.status.progresDb(),
            waktu_selesai = tugas.status.waktuSelesaiDb()
        )
    }
}
