package id.ac.itera.pengingattugas.db

import android.content.Context
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.android.AndroidSqliteDriver

/** Android menyimpan database di folder privat aplikasi. */
actual class DriverFactory(
    private val context: Context
) {
    actual fun buatDriver(): SqlDriver =
        AndroidSqliteDriver(PengingatDb.Schema, context, "pengingat.db")
}
