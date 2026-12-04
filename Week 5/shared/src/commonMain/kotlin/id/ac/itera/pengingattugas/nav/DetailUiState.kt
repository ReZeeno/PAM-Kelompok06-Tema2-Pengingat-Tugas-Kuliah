package id.ac.itera.pengingattugas.nav

import id.ac.itera.pengingattugas.model.Tugas

data class DetailUiState(
    val tugas: Tugas? = null,
    val sedangMemuat: Boolean = true
) {
    /** Nilai awal null berarti masih memuat; null setelah selesai berarti tidak ada. */
    val tidakDitemukan: Boolean
        get() = !sedangMemuat && tugas == null
}
