package id.ac.itera.pengingattugas.platform

// Implementasi desktop: tidak ada API notifikasi lintas platform yang seragam,
// jadi pengingat dicatat ke log (bukti fungsi terpanggil).
class PengingatNotifikasiDesktop : PengingatNotifikasi {
    val terjadwal = mutableListOf<String>()

    override fun jadwalkan(judul: String, tenggat: String): Boolean {
        println("[Pengingat] $judul - tenggat $tenggat")
        terjadwal += "$judul @ $tenggat"
        return true
    }
}