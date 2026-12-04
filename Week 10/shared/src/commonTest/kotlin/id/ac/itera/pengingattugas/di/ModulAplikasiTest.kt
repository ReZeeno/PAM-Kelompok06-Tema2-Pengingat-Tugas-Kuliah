package id.ac.itera.pengingattugas.di

import id.ac.itera.pengingattugas.ai.AsistenGagal
import id.ac.itera.pengingattugas.ai.AsistenLaporan
import id.ac.itera.pengingattugas.data.DrafForm
import id.ac.itera.pengingattugas.data.PenyimpananDraf
import id.ac.itera.pengingattugas.data.SumberDaftarTugas
import id.ac.itera.pengingattugas.data.SumberDaftarTugasPalsu
import id.ac.itera.pengingattugas.data.contohDaftarTugas
import id.ac.itera.pengingattugas.platform.PengingatNotifikasi
import id.ac.itera.pengingattugas.platform.PengingatNotifikasiPalsu
import id.ac.itera.pengingattugas.ui.DaftarViewModel
import id.ac.itera.pengingattugas.ui.FormTugasViewModel
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.module
import org.koin.test.KoinTest
import org.koin.test.get
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertNotNull

private class PenyimpananDrafPalsu : PenyimpananDraf {
    private var isi: DrafForm? = null

    override suspend fun simpan(draf: DrafForm) {
        isi = draf
    }

    override suspend fun ambil(): DrafForm? = isi

    override suspend fun hapus() {
        isi = null
    }
}

val modulUji = module {
    single<SumberDaftarTugas> { SumberDaftarTugasPalsu(contohDaftarTugas()) }
    single<PenyimpananDraf> { PenyimpananDrafPalsu() }
    single<AsistenLaporan> { AsistenGagal() }
    single<PengingatNotifikasi> { PengingatNotifikasiPalsu() }
}

class ModulAplikasiTest : KoinTest {

    @BeforeTest
    fun mulai() {
        startKoin {
            modules(uiModule, modulUji)
        }
    }

    @AfterTest
    fun selesai() = stopKoin()

    @Test
    fun daftarViewModelDirakitKoin() {
        val vm = get<DaftarViewModel>()
        assertNotNull(vm)
    }

    @Test
    fun formViewModelDirakitKoin() {
        val vm = get<FormTugasViewModel>()
        assertNotNull(vm)
    }
}