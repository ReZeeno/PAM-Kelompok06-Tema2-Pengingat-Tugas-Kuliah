package id.ac.itera.pengingattugas.db

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.native.NativeSqliteDriver

/**
 * iOS ditulis minimal agar `expect` tetap lengkap. Checkpoint yang diuji
 * hanya Android dan Desktop, jadi driver ini belum dijalankan di perangkat iOS.
 */
actual class DriverFactory {
    actual fun buatDriver(): SqlDriver =
        NativeSqliteDriver(PengingatDb.Schema, "pengingat.db")
}
