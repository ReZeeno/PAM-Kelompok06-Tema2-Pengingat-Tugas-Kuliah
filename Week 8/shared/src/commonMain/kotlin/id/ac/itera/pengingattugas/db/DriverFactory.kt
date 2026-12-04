package id.ac.itera.pengingattugas.db

import app.cash.sqldelight.db.SqlDriver

/**
 * Setiap platform membuat driver SQLite sendiri. Database-nya satu:
 * `PengingatDb`, berisi tabel `TugasEntity` dan `Draf`.
 */
expect class DriverFactory {
    fun buatDriver(): SqlDriver
}

fun buatDatabase(factory: DriverFactory): PengingatDb =
    PengingatDb(factory.buatDriver())
