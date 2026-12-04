package id.ac.itera.pengingattugas.platform

import androidx.compose.runtime.Composable

// Tombol pengingat disediakan per platform karena izin notifikasi diminta
// lewat API Activity Android, sedangkan desktop/iOS mencetak ke log. Kebutuhan
// ditulis di commonMain; caranya ditulis di actual tiap target.
@Composable
expect fun TombolIngatkan(
    judul: String,
    tenggat: String,
    pengingat: PengingatNotifikasi,
    onPesan: (String) -> Unit
)