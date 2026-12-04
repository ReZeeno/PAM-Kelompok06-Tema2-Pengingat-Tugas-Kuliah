package id.ac.itera.pengingattugas.data

import kotlinx.coroutines.flow.Flow

/**
 * Kontrak sumber data yang dipakai ViewModel.
 *
 * Layar dan ViewModel hanya mengenal interface ini. Implementasinya boleh
 * berasal dari memori (SumberDaftarTugasPalsu) atau dari REST API
 * (SumberDaftarTugasJaringan).
 */
interface Sumber<T> {
    suspend fun semua(): List<T>
    suspend fun ambil(id: Int): T
    fun pantau(id: Int): Flow<T?>
    suspend fun kirim(baru: T): T
}
