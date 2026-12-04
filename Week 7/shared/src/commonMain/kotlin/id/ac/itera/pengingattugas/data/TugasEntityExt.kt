package id.ac.itera.pengingattugas.data

import id.ac.itera.pengingattugas.db.TugasEntity
import id.ac.itera.pengingattugas.model.MataKuliah
import id.ac.itera.pengingattugas.model.StatusTugas
import id.ac.itera.pengingattugas.model.Tugas

/** Baris database diterjemahkan kembali menjadi model yang dipakai layar. */
fun TugasEntity.keTugas(): Tugas = Tugas(
    id = id.toInt(),
    judul = judul,
    mataKuliah = MataKuliah(kode = kode_mk, nama = nama_mk),
    tenggat = tenggat,
    catatan = catatan,
    status = when (status) {
        KODE_DIKERJAKAN -> StatusTugas.Dikerjakan(progres = progres.toInt())
        KODE_SELESAI -> StatusTugas.Selesai(waktuSelesai = waktu_selesai ?: "Selesai")
        else -> StatusTugas.Belum
    }
)

private const val KODE_DIKERJAKAN = "DIKERJAKAN"
private const val KODE_SELESAI = "SELESAI"

fun StatusTugas.keKodeDb(): String = when (this) {
    StatusTugas.Belum -> "BELUM"
    is StatusTugas.Dikerjakan -> KODE_DIKERJAKAN
    is StatusTugas.Selesai -> KODE_SELESAI
}

fun StatusTugas.progresDb(): Long = when (this) {
    is StatusTugas.Dikerjakan -> progres.toLong()
    is StatusTugas.Selesai -> 100L
    StatusTugas.Belum -> 0L
}

fun StatusTugas.waktuSelesaiDb(): String? =
    (this as? StatusTugas.Selesai)?.waktuSelesai
