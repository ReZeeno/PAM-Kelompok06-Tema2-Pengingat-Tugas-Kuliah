package id.ac.itera.pengingattugas.data

import io.ktor.client.HttpClient
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

/**
 * Client dibuat satu kali di tingkat aplikasi, lalu dipakai bersama.
 * Membuat client baru di setiap pemanggilan itu boros koneksi dan thread.
 */
fun buatClient(): HttpClient = HttpClient {
    install(ContentNegotiation) {
        json(Json { ignoreUnknownKeys = true })
    }
    install(HttpTimeout) {
        requestTimeoutMillis = 15_000
    }
    expectSuccess = true
}
