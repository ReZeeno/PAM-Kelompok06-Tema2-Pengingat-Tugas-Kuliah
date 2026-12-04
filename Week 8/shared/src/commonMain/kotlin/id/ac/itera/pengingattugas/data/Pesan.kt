package id.ac.itera.pengingattugas.data

import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.plugins.ServerResponseException

/**
 * Pengguna tidak perlu membaca nama exception. Terjemahkan setiap kegagalan
 * menjadi kalimat yang memberi tahu apa yang bisa dilakukan.
 */
fun pesanUntuk(e: Throwable): String = when (e) {
    is HttpRequestTimeoutException -> "Server terlalu lama menjawab. Coba lagi."
    is ClientRequestException ->
        if (e.response.status.value == 404) "Tugas tidak ditemukan."
        else "Permintaan ditolak server."
    is ServerResponseException -> "Server sedang bermasalah. Coba lagi nanti."
    else -> "Tidak bisa terhubung. Periksa internet."
}
