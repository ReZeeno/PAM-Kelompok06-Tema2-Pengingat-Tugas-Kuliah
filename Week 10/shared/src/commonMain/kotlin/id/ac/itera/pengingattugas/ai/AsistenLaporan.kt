package id.ac.itera.pengingattugas.ai

import kotlinx.coroutines.delay

interface AsistenLaporan {
    suspend fun sarankan(isi: String): Result<SaranTugas>
}

class AsistenPalsu : AsistenLaporan {
    override suspend fun sarankan(isi: String): Result<SaranTugas> {
        delay(1000)
        return Result.success(
            SaranTugas(
                judul = "Presentasi PAM",
                mataKuliah = "Pengembangan Aplikasi Mobile",
                tenggat = "minggu depan",
                prioritas = "Sedang",
                alasan = "Saran contoh (data palsu) untuk demo tanpa kunci API."
            )
        )
    }
}

class AsistenGagal : AsistenLaporan {
    override suspend fun sarankan(isi: String): Result<SaranTugas> =
        Result.failure(IllegalStateException("Saran AI gagal (uji coba)"))
}