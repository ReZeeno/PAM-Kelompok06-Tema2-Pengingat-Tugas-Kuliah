package id.ac.itera.pengingattugas.di

import id.ac.itera.pengingattugas.ai.AsistenLaporan
import id.ac.itera.pengingattugas.ai.asistenBawaan
import id.ac.itera.pengingattugas.data.DrafSqlDelight
import id.ac.itera.pengingattugas.data.PenyimpananDraf
import id.ac.itera.pengingattugas.data.SumberDaftarTugas
import id.ac.itera.pengingattugas.data.SumberDaftarTugasOffline
import id.ac.itera.pengingattugas.data.TugasApi
import id.ac.itera.pengingattugas.data.buatClient
import id.ac.itera.pengingattugas.db.DriverFactory
import id.ac.itera.pengingattugas.db.buatDatabase
import id.ac.itera.pengingattugas.nav.DetailViewModel
import id.ac.itera.pengingattugas.platform.PengingatNotifikasi
import id.ac.itera.pengingattugas.ui.AsistenViewModel
import id.ac.itera.pengingattugas.ui.DaftarViewModel
import id.ac.itera.pengingattugas.ui.FormTugasViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

/**
 * Modul data: database, API, sumber offline, draf, asisten, dan pengingat.
 * Objek khusus platform (DriverFactory dan PengingatNotifikasi) diberikan
 * lewat parameter supaya tidak perlu Koin di androidMain/jvmMain.
 */
fun dataModule(
    driverFactory: DriverFactory,
    pengingat: PengingatNotifikasi
) = module {
    single { buatDatabase(driverFactory) }
    single { TugasApi(buatClient()) }
    single<SumberDaftarTugas> { SumberDaftarTugasOffline(get(), get()) }
    single<PenyimpananDraf> { DrafSqlDelight(get()) }
    single<AsistenLaporan> { asistenBawaan() }
    single<PengingatNotifikasi> { pengingat }
}

/** Modul UI: semua ViewModel dirakit Koin, bukan dibuat layar satu per satu. */
val uiModule = module {
    viewModel { DaftarViewModel(get()) }
    viewModel { FormTugasViewModel(get(), get()) }
    viewModel { AsistenViewModel(get()) }
    viewModel { (id: Int) -> DetailViewModel(id, get()) }
}