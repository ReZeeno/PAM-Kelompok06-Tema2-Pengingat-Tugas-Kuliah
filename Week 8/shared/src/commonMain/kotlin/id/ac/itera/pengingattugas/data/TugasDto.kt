package id.ac.itera.pengingattugas.data

import id.ac.itera.pengingattugas.model.MataKuliah
import id.ac.itera.pengingattugas.model.StatusTugas
import id.ac.itera.pengingattugas.model.Tugas
import kotlinx.serialization.Serializable

/**
 * Bentuk data persis seperti yang dikirim https://jsonplaceholder.typicode.com/todos.
 * Kunci JSON: userId, id, title, completed.
 */
@Serializable
data class TugasDto(
    val id: Int,
    val userId: Int = 1,
    val title: String,
    val completed: Boolean = false
)

/** Body untuk POST /todos. */
@Serializable
data class TugasBaruDto(
    val userId: Int,
    val title: String,
    val completed: Boolean = false
)

/** Body untuk PUT /todos/{id}. */
@Serializable
data class TugasUbahDto(
    val userId: Int,
    val title: String,
    val completed: Boolean
)

/**
 * DTO diterjemahkan menjadi model aplikasi. Status teks/boolean dari server
 * tidak bocor ke layar; layar tetap memakai sealed class StatusTugas.
 */
fun TugasDto.keTugas(): Tugas = Tugas(
    id = id,
    judul = title.replaceFirstChar { it.uppercaseChar() },
    mataKuliah = pilihanMataKuliah[id % pilihanMataKuliah.size],
    tenggat = tenggatUntuk(id),
    catatan = null,
    status = when {
        completed -> StatusTugas.Selesai(waktuSelesai = "Selesai di server")
        id % 3 == 0 -> StatusTugas.Dikerjakan(progres = 40)
        else -> StatusTugas.Belum
    }
)

/**
 * API publik ini tidak punya field mata kuliah dan tenggat, jadi keduanya
 * diturunkan secara deterministik supaya tampilan tetap sesuai tema.
 */
private fun tenggatUntuk(id: Int): String {
    val hari = 5 + (id % 20)
    return "2026-12-${hari.toString().padStart(2, '0')} 23:59"
}

fun indeksMataKuliah(mataKuliah: MataKuliah): Int =
    pilihanMataKuliah.indexOfFirst { it.kode == mataKuliah.kode }
        .let { if (it >= 0) it + 1 else 1 }

fun Tugas.keBaruDto(): TugasBaruDto = TugasBaruDto(
    userId = indeksMataKuliah(mataKuliah),
    title = judul,
    completed = status is StatusTugas.Selesai
)

fun Tugas.keUbahDto(statusBaru: StatusTugas = status): TugasUbahDto = TugasUbahDto(
    userId = indeksMataKuliah(mataKuliah),
    title = judul,
    completed = statusBaru is StatusTugas.Selesai
)
