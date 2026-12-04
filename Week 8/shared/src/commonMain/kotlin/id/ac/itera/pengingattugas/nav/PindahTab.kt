package id.ac.itera.pengingattugas.nav

import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination

/**
 * Pindah tab tanpa menumpuk back stack.
 *
 * popUpTo + saveState membuang layar di atas Beranda sambil menyimpan isi tab,
 * launchSingleTop mencegah tab yang sama didaftarkan dua kali, dan restoreState
 * mengembalikan isi tab saat dibuka lagi.
 */
fun pindahTab(nav: NavController, rute: Any) {
    nav.navigate(rute) {
        popUpTo(nav.graph.findStartDestination().id) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}
