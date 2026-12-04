package org.example.project

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import id.ac.itera.pengingattugas.App
import id.ac.itera.pengingattugas.db.DriverFactory
import id.ac.itera.pengingattugas.platform.PengingatNotifikasiDesktop

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "PengingatTugasKuliah",
    ) {
        App(DriverFactory(), PengingatNotifikasiDesktop())
    }
}
