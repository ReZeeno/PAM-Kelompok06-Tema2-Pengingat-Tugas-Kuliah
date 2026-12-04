package id.ac.itera.pengingattugas.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import id.ac.itera.pengingattugas.model.Tugas

/**
 * Layar daftar memilih tampilan berdasarkan tiga keadaan:
 * Memuat, Berhasil, atau Gagal. Layar tidak pernah menampilkan daftar kosong
 * tanpa penjelasan saat permintaan masih berjalan atau gagal.
 */
@Composable
fun DaftarScreen(
    vm: DaftarViewModel,
    onTambah: () -> Unit,
    onPilih: (Tugas) -> Unit
) {
    val state by vm.uiState.collectAsState()

    when (val s = state) {
        DaftarUiState.Memuat -> Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CircularProgressIndicator()
                Text("Memuat tugas...")
            }
        }

        is DaftarUiState.Berhasil -> LayarDaftar(
            daftar = s.daftar,
            onTambah = onTambah,
            onPilih = onPilih
        )

        is DaftarUiState.Gagal -> PesanGagal(
            pesan = s.pesan,
            onCobaLagi = vm::muat
        )
    }
}

@Composable
fun PesanGagal(
    pesan: String,
    onCobaLagi: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize().padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Gagal memuat tugas",
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = pesan,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Button(onClick = onCobaLagi) {
                Text("Coba lagi")
            }
        }
    }
}
