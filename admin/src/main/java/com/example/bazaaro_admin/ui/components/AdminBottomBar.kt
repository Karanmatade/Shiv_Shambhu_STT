package com.example.bazaaro_admin.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.QueryStats
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.bazaaro_admin.navigation.AdminDestinations

@Composable
fun AdminBottomBar(navController: NavController) {
    val items = listOf(
        AdminDestinations.DASHBOARD,
        AdminDestinations.PRODUCTS,
        AdminDestinations.ORDERS,
        AdminDestinations.USERS,
        AdminDestinations.ANALYTICS
    )
    
    NavigationBar {
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = navBackStackEntry?.destination?.route
        
        items.forEach { destination ->
            NavigationBarItem(
                icon = {
                    Icon(
                        imageVector = getIconForDestination(destination),
                        contentDescription = null
                    )
                },
                label = { Text(getTitleForDestination(destination)) },
                selected = currentRoute == destination.route,
                onClick = {
                    navController.navigate(destination.route) {
                        // Pop up to the start destination of the graph to
                        // avoid building up a large stack of destinations
                        // on the back stack as users select items
                        popUpTo(navController.graph.startDestinationId) {
                            saveState = true
                        }
                        // Avoid multiple copies of the same destination when
                        // reselecting the same item
                        launchSingleTop = true
                        // Restore state when reselecting a previously selected item
                        restoreState = true
                    }
                }
            )
        }
    }
}

@Composable
fun getIconForDestination(destination: AdminDestinations): androidx.compose.ui.graphics.vector.ImageVector {
    return when (destination) {
        AdminDestinations.DASHBOARD -> Icons.Default.Dashboard
        AdminDestinations.PRODUCTS -> Icons.Default.Inventory
        AdminDestinations.ORDERS -> Icons.Default.List
        AdminDestinations.USERS -> Icons.Default.People
        AdminDestinations.ANALYTICS -> Icons.Default.QueryStats
        AdminDestinations.LOGIN -> Icons.Default.Dashboard // Should not be used
    }
}

fun getTitleForDestination(destination: AdminDestinations): String {
    return when (destination) {
        AdminDestinations.DASHBOARD -> "Dashboard"
        AdminDestinations.PRODUCTS -> "Products"
        AdminDestinations.ORDERS -> "Orders"
        AdminDestinations.USERS -> "Users"
        AdminDestinations.ANALYTICS -> "Analytics"
        AdminDestinations.LOGIN -> "Login" // Should not be used
    }
}