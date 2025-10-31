package com.example.shivshambhu.app

import android.os.Bundle
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.WindowInsets
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.shivshambhu.R
import com.example.shivshambhu.app.ui.theme.ShivShambhuTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay


@AndroidEntryPoint
class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ShivShambhuTheme {
                val navController = rememberNavController()
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val showBottomBar = TopLevelDestinations.entries.map { it.route }
                    .contains(navBackStackEntry?.destination?.route)

                var showBrandSplash by remember { mutableStateOf(true) }
                LaunchedEffect(Unit) {
                    // Short brand splash to show full square logo without masking
                    delay(800)
                    showBrandSplash = false
                }
                Scaffold(modifier = Modifier.fillMaxSize(), bottomBar = {
                    AnimatedVisibility(
                        visible = showBottomBar && !showBrandSplash, enter = slideInVertically(
                            initialOffsetY = { it },
                        ) + fadeIn(), exit = slideOutVertically(
                            targetOffsetY = { it },
                        ) + fadeOut()
                    ) {
                        BottomNavigationBar(navController = navController)
                    }
                }) { innerPadding ->
                    if (showBrandSplash) {
                        Image(
                            painter = painterResource(id = R.drawable.app_logo),
                            contentDescription = "Brand logo",
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.White)
                                .windowInsetsPadding(WindowInsets(0, 0, 0, 0)),
                            contentScale = ContentScale.Fit
                        )
                    } else {
                        NavigationHost(
                            navController = navController, modifier = Modifier.padding(innerPadding)
                        )
                    }
                }
            }
        }
    }
}
