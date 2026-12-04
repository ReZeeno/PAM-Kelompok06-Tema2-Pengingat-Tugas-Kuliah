package id.ac.itera.pengingattugas.platform

import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

@Composable
actual fun TombolIngatkan(
    judul: String,
    tenggat: String,
    pengingat: PengingatNotifikasi,
    onPesan: (String) -> Unit
) {
    Button(onClick = {
        val ok = pengingat.jadwalkan(judul, tenggat)
        onPesan(
            if (ok) "Pengingat dicatat ke log (desktop) untuk \"$judul\"."
            else "Pengingat gagal dijadwalkan."
        )
    }) {
        Text("Ingatkan saya")
    }
}