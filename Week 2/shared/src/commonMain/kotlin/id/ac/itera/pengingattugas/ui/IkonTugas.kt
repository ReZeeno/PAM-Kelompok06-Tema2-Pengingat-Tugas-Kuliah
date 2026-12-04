package id.ac.itera.pengingattugas.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

@Composable
fun IkonTugas() {
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        Icon(Icons.Default.Add, contentDescription = "Tambah tugas baru")
        Icon(Icons.Default.DateRange, contentDescription = "Lihat tenggat tugas")
        Icon(Icons.Default.Check, contentDescription = "Tandai tugas selesai")
    }
}
