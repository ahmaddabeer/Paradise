package com.example.paradise.presentation.navigation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.paradise.feature.auth.presentation.ForgotPasswordScreen
import com.example.paradise.feature.auth.presentation.LoginScreen
import com.example.paradise.feature.auth.presentation.SignUpScreen
import com.example.paradise.presentation.screen.BillingScreen
import com.example.paradise.presentation.screen.ExpenseScreen
import com.example.paradise.presentation.screen.MenuScreen
import com.example.paradise.presentation.screen.ReportScreen
import com.example.paradise.presentation.screen.StockScreen
import com.example.paradise.presentation.screen.UdhaarScreen
import com.example.paradise.presentation.ui_component.BottomNavigation
import com.example.paradise.presentation.ui_component.OfflineBanner
import com.example.paradise.presentation.viewmodel.ConnectionViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

private val bottomBarRoutes = listOf(
    Route.BillingScreen, Route.MenuScreen, Route.StockScreen,
    Route.UdhaarScreen, Route.ReportScreen,
)

@Composable
fun Controller() {
    val controller = rememberNavController()
    val backStackEntry by controller.currentBackStackEntryAsState()
    val destination = backStackEntry?.destination

    val connection: ConnectionViewModel = hiltViewModel()
    val online by connection.online.collectAsState()

    val showBottomBar = bottomBarRoutes.any { route ->
        destination?.hierarchy?.any { it.hasRoute(route::class) } == true
    }
    val startRoute: Route =
        if (Firebase.auth.currentUser != null) Route.BillingScreen else Route.LoginScreen

    Scaffold(bottomBar = { if (showBottomBar) BottomNavigation(controller) }) { padding ->
        Column(Modifier.padding(padding)) {
            OfflineBanner(visible = !online)

            NavHost(
                navController = controller,
                startDestination = startRoute,
                modifier = Modifier.weight(1f),
            ) {
                composable<Route.LoginScreen> {
                    LoginScreen(
                        onLoggedIn = { controller.navigate(Route.BillingScreen) { popUpTo(0) { inclusive = true } } },
                        onSignUp = { controller.navigate(Route.SignUpScreen) },
                        onForgot = { controller.navigate(Route.ForgotPasswordScreen) },
                    )
                }
                composable<Route.SignUpScreen> {
                    SignUpScreen(
                        onSignedUp = { controller.navigate(Route.BillingScreen) { popUpTo(0) { inclusive = true } } },
                        onBackToLogin = { controller.popBackStack() },
                    )
                }
                composable<Route.ForgotPasswordScreen> {
                    ForgotPasswordScreen(onBackToLogin = { controller.popBackStack() })
                }

                composable<Route.BillingScreen> { BillingScreen() }
                composable<Route.MenuScreen> { MenuScreen() }
                composable<Route.StockScreen> { StockScreen() }
                composable<Route.UdhaarScreen> { UdhaarScreen() }
                composable<Route.ReportScreen> {
                    ReportScreen(
                        onAddExpense = { controller.navigate(Route.ExpenseScreen) },
                        onLogout = {
                            Firebase.auth.signOut()
                            controller.navigate(Route.LoginScreen) { popUpTo(0) { inclusive = true } }
                        },
                    )
                }
                composable<Route.ExpenseScreen> {
                    ExpenseScreen(onBack = { controller.popBackStack() })
                }
            }
        }
    }
}