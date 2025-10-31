package com.example.bazaaro_admin.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.bazaaro_admin.ui.screens.AnalyticsScreen
import com.example.bazaaro_admin.ui.screens.DashboardScreen
import com.example.bazaaro_admin.ui.screens.LoginScreen
import com.example.bazaaro_admin.ui.screens.OrdersScreen
import com.example.bazaaro_admin.ui.screens.ProductsScreen
import com.example.bazaaro_admin.ui.screens.UsersScreen

@Composable
fun AdminNavHost(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = AdminDestinations.LOGIN.route
    ) {
        composable(AdminDestinations.LOGIN.route) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(AdminDestinations.DASHBOARD.route) {
                        popUpTo(AdminDestinations.LOGIN.route) { inclusive = true }
                    }
                }
            )
        }
        
        composable(AdminDestinations.DASHBOARD.route) {
            DashboardScreen(navController)
        }
        
        composable(AdminDestinations.PRODUCTS.route) {
            ProductsScreen()
        }
        
        composable(AdminDestinations.ORDERS.route) {
            OrdersScreen()
        }
        
        composable(AdminDestinations.USERS.route) {
            UsersScreen()
        }
        
        composable(AdminDestinations.ANALYTICS.route) {
            AnalyticsScreen()
        }
    }
}