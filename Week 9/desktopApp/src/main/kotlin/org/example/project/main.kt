package org.example.project

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import id.ac.itera.pengingattugas.App
import id.ac.itera.pengingattugas.ai.KonfigurasiAi
import id.ac.itera.pengingattugas.db.DriverFactory
import id.ac.itera.pengingattugas.platform.PengingatNotifikasiDesktop

fun main() = application {
    KonfigurasiAi.kunciGemini = System.getenv("GEMINI_API_KEY") ?: ""
    Window(
        onCloseRequest = ::exitApplication,
        title = "PengingatTugasKuliah",
    ) {
        App(DriverFactory(), PengingatNotifikasiDesktop())
    }
}
