package org.example.project

import androidx.compose.ui.window.ComposeUIViewController
import id.ac.itera.pengingattugas.App
import id.ac.itera.pengingattugas.db.DriverFactory
import id.ac.itera.pengingattugas.platform.PengingatNotifikasiIos

fun MainViewController() = ComposeUIViewController {
    App(DriverFactory(), PengingatNotifikasiIos())
}
