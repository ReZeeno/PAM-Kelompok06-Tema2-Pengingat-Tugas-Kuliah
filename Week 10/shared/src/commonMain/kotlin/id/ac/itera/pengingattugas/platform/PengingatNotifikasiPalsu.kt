package id.ac.itera.pengingattugas.platform

// Versi palsu untuk unit test: tidak menjadwalkan notifikasi sungguhan,
// hanya mencatat setiap pengingat agar bisa diperiksa.
class PengingatNotifikasiPalsu(
    // Diatur ke false untuk mensimulasikan izin notifikasi ditolak.
    private val izinDiberikan: Boolean = true
) : PengingatNotifikasi {
    val terjadwal: MutableList<String> = mutableListOf()

    override fun jadwalkan(judul: String, tenggat: String): Boolean {
        if (!izinDiberikan) return false
        terjadwal.add("$judul @ $tenggat")
        return true
    }
}