package id.ac.itera.pengingattugas.ai

// Penampung sekali pakai: menghubungkan tombol "Pakai" di layar Asisten dengan
// form tugas tanpa menyimpan saran otomatis. Diambil (dan langsung dikosongkan)
// saat form dibuka.
object SaranTerpakai {
    private var nilai: SaranTugas? = null

    fun simpan(saran: SaranTugas) {
        nilai = saran
    }

    fun ambil(): SaranTugas? {
        val s = nilai
        nilai = null
        return s
    }
}