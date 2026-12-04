package id.ac.itera.pengingattugas.data

import id.ac.itera.pengingattugas.model.StatusTugas
import id.ac.itera.pengingattugas.model.Tugas
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

/**
 * Sumber palsu untuk pengujian dan demo tanpa internet.
 * Perilakunya sama dengan sumber jaringan, tetapi data disimpan di memori.
 */
class SumberDaftarTugasPalsu(
    awal: List<Tugas> = contohDaftarTugas()
) : SumberDaftarTugas {

    private val _daftar = MutableStateFlow(awal)
    override val daftar: StateFlow<List<Tugas>> = _daftar.asStateFlow()

    override suspend fun semua(): List<Tugas> = _daftar.value

    override suspend fun ambil(id: Int): Tugas =
        _daftar.value.find { it.id == id }
            ?: throw NoSuchElementException("Tugas $id tidak ditemukan")

    override fun pantau(id: Int): Flow<Tugas?> =
        daftar.map { semua -> semua.find { it.id == id } }

    override suspend fun kirim(baru: Tugas): Tugas {
        val tersimpan = baru.copy(id = idBaru())
        _daftar.update { it + tersimpan }
        return tersimpan
    }

    override suspend fun ubahStatus(id: Int, status: StatusTugas): Tugas {
        val lama = _daftar.value.find { it.id == id }
            ?: throw NoSuchElementException("Tugas $id tidak ditemukan")
        val baru = lama.copy(status = status)
        _daftar.update { semua ->
            semua.map { tugas -> if (tugas.id == id) baru else tugas }
        }
        return baru
    }

    override suspend fun hapus(id: Int) {
        _daftar.update { semua -> semua.filterNot { it.id == id } }
    }

    private fun idBaru(): Int = (_daftar.value.maxOfOrNull { it.id } ?: 0) + 1
}
