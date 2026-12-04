package id.ac.itera.pengingattugas.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.ac.itera.pengingattugas.ai.SaranTugas

@Composable
fun KartuSaran(
    saran: SaranTugas,
    onPakai: () -> Unit,
    onAbaikan: () -> Unit
) {
    Card {
        Column(
            Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text("Saran AI", fontWeight = FontWeight.Bold)
            Text("Judul: ${saran.judul}")
            Text("Mata kuliah: ${saran.mataKuliah}")
            Text("Tenggat: ${saran.tenggat}")
            Text("Prioritas: ${saran.prioritas}")
            if (saran.alasan.isNotBlank()) {
                Text(saran.alasan, fontSize = 12.sp, color = Color.Gray)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = onAbaikan) { Text("Abaikan") }
                Button(onClick = onPakai) { Text("Pakai") }
            }
        }
    }
}