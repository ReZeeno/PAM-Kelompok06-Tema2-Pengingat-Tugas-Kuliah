package id.ac.itera.pengingattugas.platform

// Implementasi iOS minimal: mencatat pengingat ke log. Versi lengkap memakai
// UNUserNotificationCenter + requestAuthorizationWithOptions (di luar Windows).
class PengingatNotifikasiIos : PengingatNotifikasi {
    val terjadwal = mutableListOf<String>()

    override fun jadwalkan(judul: String, tenggat: String): Boolean {
        println("[Pengingat iOS] $judul - tenggat $tenggat")
        terjadwal += "$judul @ $tenggat"
        return true
    }
}