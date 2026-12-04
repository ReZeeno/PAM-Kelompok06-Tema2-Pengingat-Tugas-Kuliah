package id.ac.itera.pengingattugas.data

import id.ac.itera.pengingattugas.db.PengingatDb

/** Isi form yang disimpan sementara supaya tidak hilang saat aplikasi ditutup. */
data class DrafForm(
    val judul: String = "",
    val kodeMataKuliah: String? = null,
    val tenggat: String = "",
    val catatan: String = ""
)

interface PenyimpananDraf {
    suspend fun simpan(draf: DrafForm)
    suspend fun ambil(): DrafForm?
    suspend fun hapus()
}

/**
 * Draf disimpan di tabel `Draf` dengan satu baris (id = 1). Setiap perubahan
 * form menimpa baris yang sama, jadi hanya ada satu draf aktif.
 */
class DrafSqlDelight(db: PengingatDb) : PenyimpananDraf {

    private val queries = db.drafQueries

    override suspend fun simpan(draf: DrafForm) {
        queries.simpanDraf(
            judul = draf.judul,
            kode_mk = draf.kodeMataKuliah,
            tenggat = draf.tenggat,
            catatan = draf.catatan
        )
    }

    override suspend fun ambil(): DrafForm? =
        queries.ambilDraf().executeAsOneOrNull()?.let { baris ->
            DrafForm(
                judul = baris.judul,
                kodeMataKuliah = baris.kode_mk,
                tenggat = baris.tenggat,
                catatan = baris.catatan
            )
        }

    override suspend fun hapus() {
        queries.hapusDraf()
    }
}
