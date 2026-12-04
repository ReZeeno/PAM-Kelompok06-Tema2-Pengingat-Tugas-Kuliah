package id.ac.itera.pengingattugas.nav

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun LayarProfil() {
    // Dua state ini dipakai untuk menguji saveState/restoreState di menu bawah.
    var catatan by rememberSaveable { mutableStateOf("") }
    var penghitung by rememberSaveable { mutableStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Profil", style = MaterialTheme.typography.headlineMedium)
        Text("Nama: Muhammad Radhitya Hammam")
        Text("NIM: 124140189")
        Text("Kelompok: PAM 06 - Tema 2 Pengingat Tugas Kuliah")

        OutlinedTextField(
            value = catatan,
            onValueChange = { catatan = it },
            label = { Text("Tulis sesuatu, lalu pindah tab") },
            modifier = Modifier.fillMaxWidth()
        )
        Button(onClick = { penghitung++ }) {
            Text("Penghitung: $penghitung")
        }
        Text(
            "Isi kolom dan angka di atas kembali saat tab Profil dibuka lagi " +
                "karena pindahTab memakai saveState dan restoreState.",
            style = MaterialTheme.typography.bodySmall
        )
    }
}
