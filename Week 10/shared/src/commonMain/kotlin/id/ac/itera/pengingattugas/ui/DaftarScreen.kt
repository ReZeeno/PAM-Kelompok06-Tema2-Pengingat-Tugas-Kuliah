package id.ac.itera.pengingattugas.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import id.ac.itera.pengingattugas.model.Tugas
import org.koin.compose.viewmodel.koinViewModel

/**
 * Layar daftar memakai database sebagai sumber utama. Spinner hanya muncul
 * saat database masih kosong; setelah ada data, daftar langsung tampil dan
 * banner offline dipakai kalau penyegaran dari server gagal.
 */
@Composable
fun DaftarScreen(
    onTambah: () -> Unit,
    onPilih: (Tugas) -> Unit,
    vm: DaftarViewModel = koinViewModel()
) {
    val state by vm.uiState.collectAsState()

    if (state.memuat && state.daftar.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CircularProgressIndicator()
                Text("Menyiapkan data...")
            }
        }
    } else {
        LayarDaftar(
            daftar = state.daftar,
            onTambah = onTambah,
            onPilih = onPilih,
            pesanOffline = state.pesanOffline,
            onCobaLagi = vm::muat
        )
    }
}
