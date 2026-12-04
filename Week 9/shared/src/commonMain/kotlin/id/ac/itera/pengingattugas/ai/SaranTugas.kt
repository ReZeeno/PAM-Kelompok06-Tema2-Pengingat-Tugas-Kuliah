package id.ac.itera.pengingattugas.ai

import kotlinx.serialization.Serializable

@Serializable
data class SaranTugas(
    val judul: String,
    val mataKuliah: String,
    val tenggat: String,
    val prioritas: String,
    val alasan: String = ""
)