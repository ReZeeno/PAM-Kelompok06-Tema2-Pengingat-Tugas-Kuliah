package id.ac.itera.pengingattugas.data

import id.ac.itera.pengingattugas.model.StatusTugas
import id.ac.itera.pengingattugas.model.Tugas
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

class SumberDaftarTugasPalsu(
    awal: List<Tugas> = contohDaftarTugas()
) : SumberDaftarTugas {

    private val _daftar = MutableStateFlow(awal)
    override val daftar: StateFlow<List<Tugas>> = _daftar.asStateFlow()

    override fun pantau(id: Int): Flow<Tugas?> =
        daftar.map { semua -> semua.find { it.id == id } }

    override fun tambah(tugas: Tugas) {
        _daftar.update { it + tugas }
    }

    override fun ubahStatus(id: Int, status: StatusTugas) {
        _daftar.update { semua ->
            semua.map { tugas ->
                if (tugas.id == id) tugas.copy(status = status) else tugas
            }
        }
    }

    override fun idBerikutnya(): Int = (_daftar.value.maxOfOrNull { it.id } ?: 0) + 1
}

val sumberTugasBersama: SumberDaftarTugas = SumberDaftarTugasPalsu()
