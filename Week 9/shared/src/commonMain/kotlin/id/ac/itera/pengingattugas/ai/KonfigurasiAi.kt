package id.ac.itera.pengingattugas.ai

// Kunci API disuntikkan dari titik masuk platform (Android: BuildConfig,
// desktop: variabel lingkungan) supaya tidak tertulis di kode yang di-commit.
object KonfigurasiAi {
    var kunciGemini: String = ""
}

// Nilai contoh yang belum diisi kunci asli.
private const val KUNCI_CONTOH = "isi-kunci-dari-ai-studio"

// Pakai Gemini asli bila kunci tersedia; kalau tidak (kosong atau masih nilai
// contoh), pakai versi palsu supaya demo tetap berjalan tanpa kunci.
fun asistenBawaan(): AsistenLaporan {
    val kunci = KonfigurasiAi.kunciGemini
    return if (kunci.isNotBlank() && kunci != KUNCI_CONTOH) {
        AsistenGemini()
    } else {
        AsistenPalsu()
    }
}