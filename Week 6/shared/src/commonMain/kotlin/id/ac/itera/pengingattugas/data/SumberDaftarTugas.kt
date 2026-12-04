package id.ac.itera.pengingattugas.data

import id.ac.itera.pengingattugas.model.StatusTugas
import id.ac.itera.pengingattugas.model.Tugas
import kotlinx.coroutines.flow.StateFlow

interface SumberDaftarTugas : Sumber<Tugas> {
    /** Cache daftar supaya daftar dan detail tetap sinkron dalam satu sesi. */
    val daftar: StateFlow<List<Tugas>>

    /** PUT /todos/{id} */
    suspend fun ubahStatus(id: Int, status: StatusTugas): Tugas

    /** DELETE /todos/{id} */
    suspend fun hapus(id: Int)
}
