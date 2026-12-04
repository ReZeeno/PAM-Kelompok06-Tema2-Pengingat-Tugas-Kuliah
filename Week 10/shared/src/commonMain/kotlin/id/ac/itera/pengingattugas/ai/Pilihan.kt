package id.ac.itera.pengingattugas.ai

import id.ac.itera.pengingattugas.data.pilihanMataKuliah

// Daftar pilihan yang dipakai di form, prompt, dan skema; ditulis sekali.
// Diambil dari pilihanMataKuliah agar konsisten dengan form.
val MATA_KULIAH: List<String> = pilihanMataKuliah.map { it.nama }

// Prioritas tugas; nilainya harus sama dengan yang dipakai di UI.
val PRIORITAS: List<String> = listOf("Rendah", "Sedang", "Tinggi")