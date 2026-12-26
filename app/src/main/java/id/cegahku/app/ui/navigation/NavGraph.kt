package id.cegahku.app.ui.navigation

import id.cegahku.app.ui.check.CheckScreen
import id.cegahku.app.ui.recommendation.HistoryScreen
import id.cegahku.app.ui.recommendation.RecommendationScreen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import id.cegahku.app.ui.components.CegahKuBottomBar
import id.cegahku.app.ui.consultation.ChatScreen
import id.cegahku.app.ui.consultation.ConsultationScreen
import id.cegahku.app.ui.growth.GrowthScreen
import id.cegahku.app.ui.home.HomeScreen
import id.cegahku.app.ui.profile.ProfileScreen
import id.cegahku.app.ui.sos.SosScreen
import id.cegahku.app.ui.theme.AppBackground

object Routes {
    const val HOME = "home"
    const val GROWTH = "growth"
    const val CONSULT = "consultation"
    const val PROFILE = "profile"
    const val SOS = "sos"
    const val CHAT = "chat/{id}"
    const val CHECK = "check"
    const val HISTORY = "history"
    const val REC = "rec/{id}"
    fun rec(id: String) = "rec/$id"
    fun chat(id: String) = "chat/$id"
}

private val tabRoutes = setOf(Routes.HOME, Routes.GROWTH, Routes.CONSULT, Routes.PROFILE)

@Composable
fun CegahKuNavGraph() {
    val nav = rememberNavController()
    val entry by nav.currentBackStackEntryAsState()
    val route = entry?.destination?.route

    Box(Modifier.fillMaxSize().background(AppBackground)) {
        NavHost(navController = nav, startDestination = Routes.HOME, modifier = Modifier.fillMaxSize()) {
            composable(Routes.HOME) {
                HomeScreen(
                    onOpenGrowth = { nav.navigateTab(Routes.GROWTH) },
                    onOpenConsultations = { nav.navigateTab(Routes.CONSULT) },
                    onOpenChat = { nav.navigate(Routes.chat(it)) },
                    onSos = { nav.navigate(Routes.SOS) },
                    onStartCheck = { nav.navigate(Routes.CHECK) },
                    onOpenHistory = { nav.navigate(Routes.HISTORY) },
                    onOpenMother = { nav.navigateTab(Routes.PROFILE) },
                )
            }
            composable(Routes.GROWTH) { GrowthScreen(onConsult = { nav.navigate(Routes.CHECK) }) }
            composable(Routes.CONSULT) {
                ConsultationScreen(onOpenChat = { nav.navigate(Routes.chat(it)) }, onStartCheck = { nav.navigate(Routes.CHECK) })
            }
            composable(Routes.CHECK) {
                CheckScreen(
                    onBack = { nav.popBackStack() },
                    onSubmitted = { id -> nav.navigate(Routes.chat(id)) { popUpTo(Routes.CHECK) { inclusive = true } } },
                )
            }
            composable(Routes.HISTORY) {
                HistoryScreen(onBack = { nav.popBackStack() }, onOpen = { nav.navigate(Routes.rec(it)) })
            }
            composable(Routes.REC, arguments = listOf(navArgument("id") { type = NavType.StringType })) { e ->
                RecommendationScreen(
                    consultationId = e.arguments?.getString("id").orEmpty(),
                    onBack = { nav.popBackStack() },
                    onOpenChat = { nav.navigate(Routes.chat(it)) },
                )
            }
            composable(Routes.PROFILE) { ProfileScreen() }
            composable(Routes.CHAT, arguments = listOf(navArgument("id") { type = NavType.StringType })) { e ->
                ChatScreen(consultationId = e.arguments?.getString("id").orEmpty(), onBack = { nav.popBackStack() })
            }
            composable(Routes.SOS) { SosScreen(onBack = { nav.popBackStack() }) }
        }
        if (route in tabRoutes) {
            CegahKuBottomBar(
                current = route,
                onSelect = { nav.navigateTab(it) },
                onSos = { nav.navigate(Routes.SOS) },
                modifier = Modifier.align(Alignment.BottomCenter),
            )
        }
    }
}

private fun NavHostController.navigateTab(route: String) = navigate(route) {
    popUpTo(graph.findStartDestination().id) { saveState = true }
    launchSingleTop = true
    restoreState = true
}
