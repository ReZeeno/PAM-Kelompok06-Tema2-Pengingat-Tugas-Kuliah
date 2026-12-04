package id.ac.itera.pengingattugas.platform

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

// Implementasi Android: notifikasi lokal lewat NotificationManager.
// Izin POST_NOTIFICATIONS hanya ada sejak Android 13 (TIRAMISU).
class PengingatNotifikasiAndroid(private val context: Context) : PengingatNotifikasi {

    init {
        buatKanal()
    }

    private fun buatKanal() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val kanal = NotificationChannel(
                KANAL_ID,
                "Pengingat tenggat tugas",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply { description = "Pengingat tenggat tugas kuliah" }
            context.getSystemService(NotificationManager::class.java)
                .createNotificationChannel(kanal)
        }
    }

    override fun jadwalkan(judul: String, tenggat: String): Boolean {
        if (!izinDiberikan()) return false
        val notifikasi = NotificationCompat.Builder(context, KANAL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Pengingat tugas")
            .setContentText("$judul - tenggat $tenggat")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()
        return try {
            NotificationManagerCompat.from(context).notify(judul.hashCode(), notifikasi)
            true
        } catch (e: SecurityException) {
            false
        }
    }

    fun izinDiberikan(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
    }

    companion object {
        const val KANAL_ID = "pengingat_tenggat"
    }
}