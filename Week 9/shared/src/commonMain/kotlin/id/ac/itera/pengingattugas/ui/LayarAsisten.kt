package id.ac.itera.pengingattugas.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import id.ac.itera.pengingattugas.ai.SaranTerpakai

@Composable
fun LayarAsisten(
    bukaForm: () -> Unit = {},
    vm: AsistenViewModel = viewModel { AsistenViewModel() }
) {
    val state by vm.ui.collectAsState()
    var deskripsi by rememberSaveable { mutableStateOf("") }
    var pesan by rememberSaveable { mutableStateOf<String?>(null) }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Asisten Tugas", style = MaterialTheme.typography.headlineSmall)
        Text(
            "Ceritakan tugas dengan bahasa bebas. AI menyarankan judul, mata kuliah, " +
                "tenggat, dan prioritas. Kamu tetap yang memutuskan."
        )

        OutlinedTextField(
            value = deskripsi,
            onValueChange = {
                deskripsi = it
                pesan = null
            },
            label = { Text("Catatan tugas") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3
        )

        Button(
            onClick = { vm.minta(deskripsi) },
            enabled = deskripsi.isNotBlank() && state != AsistenUiState.Memuat
        ) {
            Text(if (state == AsistenUiState.Memuat) "Meminta saran..." else "Minta saran")
        }

        pesan?.let { Text(it) }

        when (val s = state) {
            AsistenUiState.Kosong -> Unit
            AsistenUiState.Memuat -> CircularProgressIndicator()
            is AsistenUiState.Saran -> KartuSaran(
                saran = s.isi,
                onPakai = {
                    // Saran diteruskan ke form; pengguna masih bisa mengubahnya
                    // dan tetap harus menekan Simpan sendiri.
                    SaranTerpakai.simpan(s.isi)
                    vm.abaikan()
                    bukaForm()
                },
                onAbaikan = { vm.abaikan() }
            )
            is AsistenUiState.Gagal -> Text(s.pesan, color = Color(0xFF8C1515))
        }
    }
}