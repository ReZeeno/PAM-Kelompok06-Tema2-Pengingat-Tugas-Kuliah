package id.ac.itera.pengingattugas

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import id.ac.itera.pengingattugas.data.DrafSqlDelight
import id.ac.itera.pengingattugas.data.PenyimpananDraf
import id.ac.itera.pengingattugas.data.SumberDaftarTugas
import id.ac.itera.pengingattugas.data.SumberDaftarTugasOffline
import id.ac.itera.pengingattugas.data.TugasApi
import id.ac.itera.pengingattugas.data.buatClient
import id.ac.itera.pengingattugas.db.DriverFactory
import id.ac.itera.pengingattugas.db.buatDatabase
import id.ac.itera.pengingattugas.nav.LayarDetail
import id.ac.itera.pengingattugas.nav.LayarProfil
import id.ac.itera.pengingattugas.nav.RuteAsisten
import id.ac.itera.pengingattugas.nav.RuteBeranda
import id.ac.itera.pengingattugas.nav.RuteDetail
import id.ac.itera.pengingattugas.nav.RuteForm
import id.ac.itera.pengingattugas.nav.RuteProfil
import id.ac.itera.pengingattugas.nav.RuteTentang
import id.ac.itera.pengingattugas.nav.pindahTab
import id.ac.itera.pengingattugas.platform.PengingatNotifikasi
import id.ac.itera.pengingattugas.ui.DaftarScreen
import id.ac.itera.pengingattugas.ui.LayarAsisten
import id.ac.itera.pengingattugas.ui.DaftarViewModel
import id.ac.itera.pengingattugas.ui.FormTugasScreen

@Composable
fun App(driverFactory: DriverFactory, pengingat: PengingatNotifikasi) = MaterialTheme {
    // Database dibuat sekali untuk seluruh aplikasi. Layar membaca database;
    // jaringan hanya dipakai untuk menyegarkannya.
    val db = remember { buatDatabase(driverFactory) }
    val sumber: SumberDaftarTugas = remember {
        SumberDaftarTugasOffline(TugasApi(buatClient()), db)
    }
    val draf: PenyimpananDraf = remember { DrafSqlDelight(db) }

    AplikasiNavHost(sumber = sumber, draf = draf, pengingat = pengingat)
}

private data class Tab(
    val rute: Any,
    val label: String,
    val ikon: ImageVector
)

private val TAB = listOf(
    Tab(RuteBeranda, "Beranda", Icons.Default.Home),
    Tab(RuteAsisten, "Asisten", Icons.Default.Search),
    Tab(RuteTentang, "Tentang", Icons.Default.Info),
    Tab(RuteProfil, "Profil", Icons.Default.Person)
)

/**
 * Peta navigasi:
 * RuteBeranda -> RuteDetail(id) lewat kartu, -> RuteForm lewat tombol +.
 * RuteBeranda, RuteTentang, dan RuteProfil menjadi tiga tab menu bawah.
 */
@Composable
private fun AplikasiNavHost(
    sumber: SumberDaftarTugas,
    draf: PenyimpananDraf,
    pengingat: PengingatNotifikasi
) {
    val nav = rememberNavController()

    Scaffold(
        bottomBar = {
            NavigationBar {
                val entry by nav.currentBackStackEntryAsState()

                TAB.forEach { tab ->
                    NavigationBarItem(
                        selected = entry?.destination?.hasRoute(tab.rute::class) == true,
                        onClick = { pindahTab(nav, tab.rute) },
                        icon = { Icon(tab.ikon, contentDescription = null) },
                        label = { Text(tab.label) }
                    )
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = nav,
            startDestination = RuteBeranda,
            modifier = Modifier.padding(padding)
        ) {
            composable<RuteBeranda> {
                val vm: DaftarViewModel = viewModel { DaftarViewModel(sumber) }
                DaftarScreen(
                    vm = vm,
                    onTambah = { nav.navigate(RuteForm) },
                    onPilih = { tugas -> nav.navigate(RuteDetail(tugas.id)) }
                )
            }

            composable<RuteDetail> { entry ->
                val rute: RuteDetail = entry.toRoute()
                LayarDetail(
                    id = rute.id,
                    kembali = { nav.popBackStack() },
                    sumber = sumber,
                    pengingat = pengingat
                )
            }

            composable<RuteForm> {
                FormTugasScreen(
                    onSelesai = { idBaru ->
                        // Buang Form dari tumpukan, lalu buka detail tugas baru.
                        nav.navigate(RuteDetail(idBaru)) {
                            popUpTo<RuteBeranda>()
                            launchSingleTop = true
                        }
                    },
                    onBatal = { nav.popBackStack() },
                    sumber = sumber,
                    draf = draf
                )
            }

            composable<RuteAsisten> {
                LayarAsisten(bukaForm = { nav.navigate(RuteForm) })
            }

            composable<RuteTentang> {
                Box(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                    Tentang()
                }
            }

            composable<RuteProfil> { LayarProfil() }
        }
    }
}
