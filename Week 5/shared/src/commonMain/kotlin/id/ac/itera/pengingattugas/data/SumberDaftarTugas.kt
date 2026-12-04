package id.ac.itera.pengingattugas.data

import id.ac.itera.pengingattugas.model.StatusTugas
import id.ac.itera.pengingattugas.model.Tugas
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface SumberDaftarTugas {
    val daftar: StateFlow<List<Tugas>>

    /** Detail cukup menerima id, lalu memantau perubahan satu tugas. */
    fun pantau(id: Int): Flow<Tugas?>

    fun tambah(tugas: Tugas)

    /** Dipakai layar detail untuk mengubah status tanpa membuka form. */
    fun ubahStatus(id: Int, status: StatusTugas)

    fun idBerikutnya(): Int
}
