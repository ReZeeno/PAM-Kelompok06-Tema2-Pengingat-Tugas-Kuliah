package id.ac.itera.pengingattugas.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.ac.itera.pengingattugas.model.Tugas
import id.ac.itera.pengingattugas.model.belumSelesai
import id.ac.itera.pengingattugas.model.urutkanTenggat

/**
 * Tampilan daftar yang selalu membaca data lokal. Banner di atas daftar
 * menandai bahwa penyegaran dari internet gagal, bukan bahwa data hilang.
 */
@Composable
fun LayarDaftar(
    daftar: List<Tugas>,
    onTambah: () -> Unit,
    onPilih: (Tugas) -> Unit = {},
    pesanOffline: String? = null,
    onCobaLagi: () -> Unit = {}
) {
    var sembunyikanSelesai by remember { mutableStateOf(false) }

    // Olah sebelum tampil: urutkan berdasarkan tenggat, lalu (opsional) saring yang belum selesai
    val tampil = remember(daftar, sembunyikanSelesai) {
        val urut = daftar.urutkanTenggat()
        if (sembunyikanSelesai) urut.belumSelesai() else urut
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = onTambah) {
                Text("+", fontSize = 24.sp)
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(innerPadding)
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                Text("Pengingat Tugas Kuliah", style = MaterialTheme.typography.headlineMedium)
                Text("${daftar.belumSelesai().size} tugas aktif", color = Color.Gray)
            }

            if (pesanOffline != null) {
                BannerOffline(pesan = pesanOffline, onCobaLagi = onCobaLagi)
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Sembunyikan yang selesai", modifier = Modifier.weight(1f))
                Switch(
                    checked = sembunyikanSelesai,
                    onCheckedChange = { sembunyikanSelesai = it }
                )
            }

            if (tampil.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxWidth().weight(1f).padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = when {
                            daftar.isEmpty() && pesanOffline != null ->
                                "Belum ada data tersimpan. Sambungkan internet lalu tekan Coba lagi."
                            daftar.isEmpty() -> "Belum ada tugas. Tekan + untuk menambah."
                            else -> "Tidak ada tugas yang ditampilkan."
                        },
                        color = Color.Gray
                    )
                }
            } else {
                DaftarTugas(
                    semua = tampil,
                    onPilih = onPilih,
                    modifier = Modifier.weight(1f),
                    // bottom 88.dp supaya kartu terakhir tidak tertutup FAB
                    contentPadding = PaddingValues(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 88.dp)
                )
            }
        }
    }
}

@Composable
private fun BannerOffline(
    pesan: String,
    onCobaLagi: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer
        )
    ) {
        Column(modifier = Modifier.padding(start = 12.dp, top = 8.dp, end = 4.dp, bottom = 4.dp)) {
            Text(
                text = "Mode offline",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onErrorContainer
            )
            Text(
                text = pesan,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onErrorContainer
            )
            TextButton(onClick = onCobaLagi) {
                Text("Coba lagi")
            }
        }
    }
}
