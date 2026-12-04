package org.example.project

import androidx.compose.ui.window.ComposeUIViewController
import id.ac.itera.pengingattugas.App
import id.ac.itera.pengingattugas.db.DriverFactory

fun MainViewController() = ComposeUIViewController { App(DriverFactory()) }
