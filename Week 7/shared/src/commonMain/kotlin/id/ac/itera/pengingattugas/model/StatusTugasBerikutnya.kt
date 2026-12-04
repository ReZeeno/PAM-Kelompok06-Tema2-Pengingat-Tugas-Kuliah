package id.ac.itera.pengingattugas.model

/** Status berikutnya untuk tombol "Ubah status" di layar detail. */
fun StatusTugas.berikutnya(): StatusTugas = when (this) {
    StatusTugas.Belum -> StatusTugas.Dikerjakan(progres = 50)
    is StatusTugas.Dikerjakan -> StatusTugas.Selesai(waktuSelesai = "baru saja")
    is StatusTugas.Selesai -> StatusTugas.Belum
}
