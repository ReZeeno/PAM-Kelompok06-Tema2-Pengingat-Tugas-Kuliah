package id.ac.itera.pengingattugas.data

import id.ac.itera.pengingattugas.model.StatusTugas
import id.ac.itera.pengingattugas.model.Tugas
import kotlinx.coroutines.flow.Flow

interface SumberDaftarTugas : Sumber<Tugas> {
    /**
     * Aliran data dari penyimpanan lokal. Layar daftar membaca aliran ini,
     * sehingga data yang sudah tersimpan tetap tampil saat offline.
     */
    val daftar: Flow<List<Tugas>>

    /** Ambil data terbaru dari server, lalu tulis ke database dalam transaksi. */
    suspend fun segarkan()

    /** PUT /todos/{id} lalu perbarui database. */
    suspend fun ubahStatus(id: Int, status: StatusTugas): Tugas

    /** DELETE /todos/{id} lalu hapus dari database. */
    suspend fun hapus(id: Int)
}
