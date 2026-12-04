package id.ac.itera.pengingattugas.nav

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import id.ac.itera.pengingattugas.data.SumberDaftarTugas
import id.ac.itera.pengingattugas.platform.PengingatNotifikasi
import id.ac.itera.pengingattugas.platform.TombolIngatkan
import id.ac.itera.pengingattugas.ui.KartuTugas

@Composable
fun LayarDetail(
    id: Int,
    kembali: () -> Unit,
    sumber: SumberDaftarTugas,
    pengingat: PengingatNotifikasi,
    vm: DetailViewModel = viewModel(key = "detail-$id") { DetailViewModel(id, sumber) }
) {
    val state by vm.uiState.collectAsState()
    var konfirmasiHapus by remember { mutableStateOf(false) }
    var pesanPengingat by remember { mutableStateOf<String?>(null) }

    // Setelah DELETE berhasil, kembali ke daftar. Daftar sudah ikut terbarui
    // karena keduanya memakai cache sumber yang sama.
    LaunchedEffect(state) {
        if (state is DetailUiState.Dihapus) kembali()
    }

    if (konfirmasiHapus) {
        AlertDialog(
            onDismissRequest = { konfirmasiHapus = false },
            title = { Text("Hapus tugas?") },
            text = { Text("Tugas #$id akan dihapus dari server.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        konfirmasiHapus = false
                        vm.hapus()
                    }
                ) {
                    Text("Hapus")
                }
            },
            dismissButton = {
                TextButton(onClick = { konfirmasiHapus = false }) {
                    Text("Batal")
                }
            }
        )
    }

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

        when (val s = state) {
            // Keadaan 1: permintaan masih berjalan.
            DetailUiState.Memuat -> {
                CircularProgressIndicator()
                Text("Memuat tugas...")
            }

            // Keadaan 2: id tidak ada di server.
            DetailUiState.TidakDitemukan -> {
                Text(
                    text = "Tugas tidak ditemukan",
                    style = MaterialTheme.typography.titleMedium
                )
                Text("Tidak ada tugas dengan id $id di server.")
                Button(onClick = kembali) {
                    Text("Kembali ke daftar")
                }
            }

            is DetailUiState.Gagal -> {
                Text(
                    text = "Gagal memuat detail",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(s.pesan)
                Button(onClick = vm::muat) {
                    Text("Coba lagi")
                }
                TextButton(onClick = kembali) {
                    Text("Kembali ke daftar")
                }
            }

            // Keadaan 3: data siap ditampilkan.
            is DetailUiState.Berhasil -> {
                val tugas = s.tugas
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

                TombolIngatkan(
                    judul = tugas.judul,
                    tenggat = tugas.tenggat,
                    pengingat = pengingat,
                    onPesan = { pesanPengingat = it }
                )
                pesanPengingat?.let { teks ->
                    Text(teks, style = MaterialTheme.typography.bodySmall)
                    TextButton(onClick = { pesanPengingat = null }) {
                        Text("Tutup")
                    }
                }

                OutlinedButton(
                    onClick = { konfirmasiHapus = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Hapus tugas")
                }
            }

            DetailUiState.Dihapus -> {
                Text("Tugas dihapus. Kembali ke daftar...")
            }
        }
    }
}
