package id.ac.itera.pengingattugas.platform

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat

@Composable
actual fun TombolIngatkan(
    judul: String,
    tenggat: String,
    pengingat: PengingatNotifikasi,
    onPesan: (String) -> Unit
) {
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { diberikan ->
        if (diberikan) {
            val ok = pengingat.jadwalkan(judul, tenggat)
            onPesan(
                if (ok) "Pengingat dijadwalkan untuk \"$judul\"."
                else "Gagal menjadwalkan pengingat."
            )
        } else {
            onPesan(
                "Izin notifikasi ditolak. Tugas tetap bisa dilihat seperti biasa; " +
                    "aktifkan izin lewat Pengaturan bila ingin pengingat muncul."
            )
        }
    }

    Button(onClick = {
        val butuhIzin = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        if (butuhIzin) {
            launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            val ok = pengingat.jadwalkan(judul, tenggat)
            onPesan(
                if (ok) "Pengingat dijadwalkan untuk \"$judul\"."
                else "Izin notifikasi belum diberikan."
            )
        }
    }) {
        Text("Ingatkan saya")
    }
}