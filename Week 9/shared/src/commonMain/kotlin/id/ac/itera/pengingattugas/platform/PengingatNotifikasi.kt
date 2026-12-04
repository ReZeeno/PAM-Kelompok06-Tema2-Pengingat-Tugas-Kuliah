package id.ac.itera.pengingattugas.platform

// Kebutuhan pengingat tenggat ditulis di commonMain sebagai interface.
// Fitur ini butuh Context/keadaan (status izin notifikasi) dan harus bisa
// dipalsukan saat pengujian, jadi interface lebih tepat daripada expect/actual.
interface PengingatNotifikasi {
    // Tampilkan pengingat untuk satu tugas. Mengembalikan true bila berhasil
    // dijadwalkan, false bila izin notifikasi ditolak.
    fun jadwalkan(judul: String, tenggat: String): Boolean
}