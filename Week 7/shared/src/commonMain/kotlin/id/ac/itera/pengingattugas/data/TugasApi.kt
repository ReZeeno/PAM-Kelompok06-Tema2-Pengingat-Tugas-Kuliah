package id.ac.itera.pengingattugas.data

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType

/** Satu alamat untuk seluruh aplikasi. Tanpa garis miring di akhir. */
const val BASE_URL = "https://jsonplaceholder.typicode.com"

/** Kontrak jaringan supaya repository offline bisa diuji tanpa internet. */
interface ApiTugas {
    suspend fun semua(): List<TugasDto>
    suspend fun ambil(id: Int): TugasDto
    suspend fun kirim(baru: TugasBaruDto): TugasDto
    suspend fun ubah(id: Int, data: TugasUbahDto): TugasDto
    suspend fun hapus(id: Int)
}

class TugasApi(private val client: HttpClient) : ApiTugas {

    /** GET /todos?_limit=20 */
    override suspend fun semua(): List<TugasDto> =
        client.get("$BASE_URL/todos?_limit=20").body()

    /** GET /todos/{id} */
    override suspend fun ambil(id: Int): TugasDto =
        client.get("$BASE_URL/todos/$id").body()

    /** POST /todos */
    override suspend fun kirim(baru: TugasBaruDto): TugasDto =
        client.post("$BASE_URL/todos") {
            contentType(ContentType.Application.Json)
            setBody(baru)
        }.body()

    /** PUT /todos/{id} */
    override suspend fun ubah(id: Int, data: TugasUbahDto): TugasDto =
        client.put("$BASE_URL/todos/$id") {
            contentType(ContentType.Application.Json)
            setBody(data)
        }.body()

    /** DELETE /todos/{id} */
    override suspend fun hapus(id: Int) {
        client.delete("$BASE_URL/todos/$id")
    }
}
