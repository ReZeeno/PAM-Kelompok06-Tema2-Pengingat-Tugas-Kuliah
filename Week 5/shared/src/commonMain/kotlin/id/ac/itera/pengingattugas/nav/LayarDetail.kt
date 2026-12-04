package id.ac.itera.pengingattugas.nav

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
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import id.ac.itera.pengingattugas.ui.KartuTugas

@Composable
fun LayarDetail(
    id: Int,
    kembali: () -> Unit,
    vm: DetailViewModel = viewModel(key = "detail-$id") { DetailViewModel(id) }
) {
    val state by vm.uiState.collectAsState()
    val tugas = state.tugas

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TextButton(onClick = kembali) {
            Text("< Kembali")
        }

        Text(
            text = "Detail Tugas #$id",
            style = MaterialTheme.typography.headlineSmall
        )

        when {
            // Keadaan 1: permintaan masih berjalan.
            state.sedangMemuat -> {
                CircularProgressIndicator()
                Text("Memuat tugas...")
            }

            // Keadaan 2: id tidak ada di sumber data.
            tugas == null -> {
                Text(
                    text = "Tugas tidak ditemukan",
                    style = MaterialTheme.typography.titleMedium
                )
                Text("Tidak ada tugas dengan id $id di sumber data.")
                Button(onClick = kembali) {
                    Text("Kembali ke daftar")
                }
            }

            // Keadaan 3: data siap ditampilkan.
            else -> {
                KartuTugas(tugas = tugas)

                Text(
                    text = "Mata kuliah: ${tugas.mataKuliah.nama}",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "Tenggat: ${tugas.tenggat}",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "Catatan: ${tugas.catatan ?: "Tidak ada catatan"}",
                    style = MaterialTheme.typography.bodyMedium
                )

                Button(
                    onClick = vm::majukanStatus,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Ubah status")
                }
            }
        }
    }
}
