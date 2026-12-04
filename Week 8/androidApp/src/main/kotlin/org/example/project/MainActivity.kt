package org.example.project

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import id.ac.itera.pengingattugas.App
import id.ac.itera.pengingattugas.db.DriverFactory
import id.ac.itera.pengingattugas.platform.PengingatNotifikasiAndroid

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        // Context dibutuhkan AndroidSqliteDriver; database disimpan di folder aplikasi.
        // PengingatNotifikasiAndroid memakai Context yang sama untuk channel + notifikasi.
        setContent {
            App(
                DriverFactory(applicationContext),
                PengingatNotifikasiAndroid(applicationContext)
            )
        }
    }
}

@Preview
@Composable
fun AppAndroidPreview() {
    App(DriverFactory(LocalContext.current), PengingatNotifikasiAndroid(LocalContext.current))
}
