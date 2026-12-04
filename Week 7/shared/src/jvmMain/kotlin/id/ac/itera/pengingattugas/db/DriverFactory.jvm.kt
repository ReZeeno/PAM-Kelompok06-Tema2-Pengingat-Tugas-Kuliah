package id.ac.itera.pengingattugas.db

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import java.io.File
import java.util.Properties

/**
 * Desktop memakai berkas sungguhan, bukan database di memori, supaya data
 * tetap ada setelah aplikasi ditutup dan bisa dibuka lagi saat offline.
 */
actual class DriverFactory(
    private val folder: File = File(System.getProperty("user.home"), ".pengingat-tugas")
) {
    actual fun buatDriver(): SqlDriver {
        folder.mkdirs()
        val berkas = File(folder, "pengingat.db")
        return JdbcSqliteDriver(
            url = "jdbc:sqlite:${berkas.absolutePath}",
            properties = Properties(),
            schema = PengingatDb.Schema
        )
    }
}
