package id.ac.itera.pengingattugas.nav

import kotlinx.serialization.Serializable

// Lima rute aplikasi kelompok. Tiga rute pertama menjadi tab menu bawah,
// dua sisanya layar turunan yang dibuka dari Beranda.
@Serializable
data object RuteBeranda

@Serializable
data object RuteAsisten

@Serializable
data object RuteTentang

@Serializable
data object RuteProfil

@Serializable
data class RuteDetail(val id: Int)

@Serializable
data object RuteForm
