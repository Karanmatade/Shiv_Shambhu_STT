package com.example.bazaaro_admin.app

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.bazaaro_admin.navigation.AdminDestinations
import com.example.bazaaro_admin.navigation.AdminNavHost
import com.example.bazaaro_admin.ui.components.AdminBottomBar
import com.example.bazaaro_admin.ui.theme.AdminTheme

@Composable
fun AdminApp() {
    AdminTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            val navController = rememberNavController()
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentRoute = navBackStackEntry?.destination?.route
            
            // Show bottom bar only when not on login screen
            val showBottomBar = currentRoute != AdminDestinations.LOGIN.route
            
            Scaffold(
                bottomBar = {
                    if (showBottomBar) {
                        AdminBottomBar(navController = navController)
                    }
                }
            ) { innerPadding ->
                Box(modifier = Modifier.padding(innerPadding)) {
                    AdminNavHost(navController = navController)
                }
            }
        }
    }
}