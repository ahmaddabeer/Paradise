package com.example.paradise.presentation.ui_component

import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.paradise.presentation.navigation.Route
import dev.seyfarth.tablericons.TablerIcons
import dev.seyfarth.tablericons.outlined.AddressBook
import dev.seyfarth.tablericons.outlined.Box
import dev.seyfarth.tablericons.outlined.ChartBar
import dev.seyfarth.tablericons.outlined.Coffee
import dev.seyfarth.tablericons.outlined.FileInvoice

data class BottomNavItem(
    val icon: ImageVector,
    val title: String,
    val route: Route,
)

private val bottomNavItems = listOf(
    BottomNavItem(TablerIcons.Outlined.FileInvoice, "Bill", Route.BillingScreen),
    BottomNavItem(TablerIcons.Outlined.Coffee, "Menu", Route.MenuScreen),
    BottomNavItem(TablerIcons.Outlined.Box, "Stock", Route.StockScreen),
    BottomNavItem(TablerIcons.Outlined.AddressBook, "Udhaar", Route.UdhaarScreen),
    BottomNavItem(TablerIcons.Outlined.ChartBar, "Report", Route.ReportScreen),
)

@Composable
fun BottomNavigation(controller: NavController) {
    val backStackEntry by controller.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    NavigationBar {
        bottomNavItems.forEach { item ->
            val selected = currentDestination?.hierarchy?.any { it.hasRoute(item.route::class) } == true

            NavigationBarItem(
                selected = selected,
                onClick = {
                    controller.navigate(item.route) {
                        popUpTo(controller.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                icon = { Icon(imageVector = item.icon, contentDescription = item.title) },
                label = { Text(item.title) },
            )
        }
    }
}