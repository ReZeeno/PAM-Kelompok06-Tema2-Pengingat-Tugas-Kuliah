package id.ac.itera.pengingattugas.ai

import kotlinx.serialization.Serializable

@Serializable
data class Skema(
    val type: String,
    val properties: Map<String, Skema>? = null,
    val enum: List<String>? = null,
    val required: List<String>? = null
)

val SKEMA_SARAN = Skema(
    "OBJECT",
    properties = mapOf(
        "judul" to Skema("STRING"),
        "mataKuliah" to Skema("STRING", enum = MATA_KULIAH),
        "tenggat" to Skema("STRING"),
        "prioritas" to Skema("STRING", enum = PRIORITAS),
        "alasan" to Skema("STRING")
    ),
    required = listOf("judul", "mataKuliah", "tenggat", "prioritas")
)