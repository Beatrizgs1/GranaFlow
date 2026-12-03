package br.edu.unasp.granaflow.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import br.edu.unasp.granaflow.core.Session
import br.edu.unasp.granaflow.presentation.auth.LoginScreen
import br.edu.unasp.granaflow.presentation.components.GranaBottomBar
import br.edu.unasp.granaflow.presentation.goals.GoalsScreen
import br.edu.unasp.granaflow.presentation.home.HomeScreen
import br.edu.unasp.granaflow.presentation.movements.MovementsScreen
import br.edu.unasp.granaflow.presentation.profile.ProfileScreen
import br.edu.unasp.granaflow.ui.theme.GranaTheme

object Routes {
    const val LOGIN = "login"
    const val FLUXO = "fluxo"
    const val MOVIMENTOS = "movimentos"
    const val METAS = "metas"
    const val PERFIL = "perfil"
    val main = listOf(FLUXO, MOVIMENTOS, METAS, PERFIL)
}

@Composable
fun GranaNavHost(session: Session) {
    val navController = rememberNavController()
    val userId by session.userId.collectAsStateWithLifecycle()
    val startDestination = remember { if (session.userId.value != null) Routes.FLUXO else Routes.LOGIN }
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val goToTab: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(Routes.FLUXO) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    LaunchedEffect(userId) {
        val route = navController.currentDestination?.route ?: return@LaunchedEffect
        if (userId == null && route != Routes.LOGIN) {
            navController.navigate(Routes.LOGIN) {
                popUpTo(navController.graph.id) { inclusive = true }
            }
        } else if (userId != null && route == Routes.LOGIN) {
            navController.navigate(Routes.FLUXO) {
                popUpTo(navController.graph.id) { inclusive = true }
            }
        }
    }

    Scaffold(
        containerColor = GranaTheme.colors.background,
        bottomBar = {
            if (currentRoute in Routes.main) {
                GranaBottomBar(currentRoute, goToTab)
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(padding)
        ) {
            composable(Routes.LOGIN) { LoginScreen() }
            composable(Routes.FLUXO) {
                HomeScreen(
                    onOpenMovements = { goToTab(Routes.MOVIMENTOS) },
                    onOpenProfile = { goToTab(Routes.PERFIL) }
                )
            }
            composable(Routes.MOVIMENTOS) { MovementsScreen() }
            composable(Routes.METAS) { GoalsScreen() }
            composable(Routes.PERFIL) { ProfileScreen() }
        }
    }
}
