package id.ac.itera.pengingattugas.data

import id.ac.itera.pengingattugas.model.StatusTugas
import id.ac.itera.pengingattugas.model.Tugas
import io.ktor.client.plugins.ClientRequestException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

/**
 * Implementasi Sumber untuk entitas utama (Tugas) yang memanggil REST API.
 *
 * Daftar disimpan sebagai cache supaya layar daftar dan detail memakai data
 * yang sama. Data tugas baru tetap memakai id sesi lokal karena JSONPlaceholder
 * selalu mengembalikan id 201 untuk setiap POST.
 */
class SumberDaftarTugasJaringan(
    private val api: TugasApi
) : SumberDaftarTugas {

    private val _daftar = MutableStateFlow<List<Tugas>>(emptyList())
    override val daftar: StateFlow<List<Tugas>> = _daftar.asStateFlow()

    override suspend fun semua(): List<Tugas> {
        val hasil = api.semua().map { it.keTugas() }
        _daftar.value = hasil
        return hasil
    }

    override suspend fun segarkan() {
        semua()
    }

    override suspend fun ambil(id: Int): Tugas {
        // Tugas baru hasil POST hanya ada di cache, jadi cache diperiksa dulu.
        _daftar.value.find { it.id == id }?.let { return it }

        val tugas = try {
            api.ambil(id).keTugas()
        } catch (e: ClientRequestException) {
            if (e.response.status.value == 404) {
                throw NoSuchElementException("Tugas $id tidak ditemukan")
            }
            throw e
        }
        _daftar.update { list -> (list + tugas).distinctBy { it.id } }
        return tugas
    }

    override fun pantau(id: Int): Flow<Tugas?> =
        daftar.map { list -> list.find { it.id == id } }

    override suspend fun kirim(baru: Tugas): Tugas {
        // Server memvalidasi POST; id yang dipakai aplikasi adalah id sesi lokal.
        api.kirim(baru.keBaruDto())
        val tersimpan = baru.copy(id = (_daftar.value.maxOfOrNull { it.id } ?: 0) + 1)
        _daftar.update { it + tersimpan }
        return tersimpan
    }

    override suspend fun ubahStatus(id: Int, status: StatusTugas): Tugas {
        val lama = _daftar.value.find { it.id == id } ?: ambil(id)

        // PUT mengirim seluruh isi tugas; tenggat dan catatan tetap dari model
        // aplikasi karena API publik tidak menyimpannya.
        api.ubah(id, lama.keUbahDto(status))

        val baru = lama.copy(status = status)
        _daftar.update { list ->
            list.map { tugas -> if (tugas.id == id) baru else tugas }
        }
        return baru
    }

    override suspend fun hapus(id: Int) {
        api.hapus(id)
        _daftar.update { list -> list.filterNot { it.id == id } }
    }
}
