package com.example.shivshambhu.app

import android.content.Context
import androidx.annotation.RawRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import com.google.accompanist.navigation.animation.AnimatedNavHost
import com.google.accompanist.navigation.animation.composable
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.navigation.navArgument
import com.example.shivshambhu.R
import com.example.shivshambhu.presentation.cart.CartScreen
import com.example.shivshambhu.presentation.category.CategoryScreen
import com.example.shivshambhu.presentation.detail.DetailScreen
import com.example.shivshambhu.presentation.favorite.FavoriteScreen
import com.example.shivshambhu.presentation.home.HomeScreen
import com.example.shivshambhu.presentation.personalInformation.PersonalInformationScreen
import com.example.shivshambhu.presentation.auth.LoginScreen
import com.example.shivshambhu.presentation.auth.SignUpScreen
import com.example.shivshambhu.presentation.checkout.CheckoutScreen
import com.example.shivshambhu.presentation.checkout.OrderSuccessScreen
import com.example.shivshambhu.presentation.address.AddressManagementScreen
import com.example.shivshambhu.presentation.address.AddressFormScreen
import com.example.shivshambhu.presentation.address.AddressSelectionScreen
import com.example.shivshambhu.presentation.order.EnhancedOrderScreen
import com.example.shivshambhu.presentation.profile.EnhancedProfileScreen
import com.example.shivshambhu.presentation.search.SearchScreen
 

const val DETAIL_SCREEN_ROUTE = "detail"
const val LOGIN_ROUTE = "login"
const val SIGNUP_ROUTE = "signup"
const val CHECKOUT_ROUTE = "checkout"
const val ORDER_SUCCESS_ROUTE = "order-success"
const val SEARCH_ROUTE = "search"
const val ADDRESS_FORM_ROUTE = "address-form"
const val ADDRESS_SELECTION_ROUTE = "address-selection"

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun NavigationHost(navController: NavHostController, modifier: Modifier) {
    AnimatedNavHost(
        navController = navController,
        startDestination = TopLevelDestinations.HOME.route,
        modifier = modifier
    ) {
        val enter = slideInHorizontally(animationSpec = tween(300)) { it } + fadeIn(tween(300))
        val exit = slideOutHorizontally(animationSpec = tween(300)) { -it / 2 } + fadeOut(tween(300))
        val popEnter = slideInHorizontally(animationSpec = tween(250)) { -it / 2 } + fadeIn(tween(250))
        val popExit = slideOutHorizontally(animationSpec = tween(250)) { it } + fadeOut(tween(250))

        composable(
            TopLevelDestinations.HOME.route,
            enterTransition = { enter },
            exitTransition = { exit },
            popEnterTransition = { popEnter },
            popExitTransition = { popExit }
        ) { HomeScreen(navController = navController) }
        composable(
            TopLevelDestinations.CATEGORY.route,
            enterTransition = { enter },
            exitTransition = { exit },
            popEnterTransition = { popEnter },
            popExitTransition = { popExit }
        ) { CategoryScreen(navController = navController) }
        composable(
            route = "category/{categoryName}",
            arguments = listOf(navArgument(name = "categoryName") {
                type = NavType.StringType
            }),
            enterTransition = { enter },
            exitTransition = { exit },
            popEnterTransition = { popEnter },
            popExitTransition = { popExit }
        ) {
            val categoryName = it.arguments?.getString("categoryName") ?: "All"
            CategoryScreen(navController = navController, initialCategory = categoryName)
        }
        composable(TopLevelDestinations.CART.route,
            enterTransition = { enter },
            exitTransition = { exit },
            popEnterTransition = { popEnter },
            popExitTransition = { popExit }
        ) { CartScreen(navController = navController) }
        composable(TopLevelDestinations.PROFILE.route,
            enterTransition = { enter },
            exitTransition = { exit },
            popEnterTransition = { popEnter },
            popExitTransition = { popExit }
        ) { EnhancedProfileScreen(navController = navController) }
        composable(
            route = "$DETAIL_SCREEN_ROUTE/{productId}",
            arguments = listOf(navArgument(name = "productId") {
                type = NavType.IntType
            }),
            enterTransition = { enter },
            exitTransition = { exit },
            popEnterTransition = { popEnter },
            popExitTransition = { popExit }
        ) {
            val productId = it.arguments?.getInt("productId") ?: 0
            DetailScreen(navController = navController, productId = productId)
        }

        composable(route = "personal-information", enterTransition = { enter }, exitTransition = { exit }, popEnterTransition = { popEnter }, popExitTransition = { popExit }) { PersonalInformationScreen(navController = navController) }
        composable(route = "favorite", enterTransition = { enter }, exitTransition = { exit }, popEnterTransition = { popEnter }, popExitTransition = { popExit }) { FavoriteScreen(navController = navController) }
        composable(route = "order", enterTransition = { enter }, exitTransition = { exit }, popEnterTransition = { popEnter }, popExitTransition = { popExit }) { EnhancedOrderScreen(navController = navController) }
        composable(route = "address", enterTransition = { enter }, exitTransition = { exit }, popEnterTransition = { popEnter }, popExitTransition = { popExit }) { AddressManagementScreen(navController = navController) }
        composable(route = SEARCH_ROUTE, enterTransition = { enter }, exitTransition = { exit }, popEnterTransition = { popEnter }, popExitTransition = { popExit }) { SearchScreen(navController = navController) }
        
        // Address management screens
        composable(route = ADDRESS_FORM_ROUTE, enterTransition = { enter }, exitTransition = { exit }, popEnterTransition = { popEnter }, popExitTransition = { popExit }) {
            AddressFormScreen(navController = navController)
        }
        composable(
            route = "$ADDRESS_FORM_ROUTE/{addressId}",
            arguments = listOf(navArgument(name = "addressId") {
                type = NavType.IntType
            }),
            enterTransition = { enter },
            exitTransition = { exit },
            popEnterTransition = { popEnter },
            popExitTransition = { popExit }
        ) {
            val addressId = it.arguments?.getInt("addressId")
            AddressFormScreen(navController = navController, addressId = addressId)
        }
        composable(route = ADDRESS_SELECTION_ROUTE, enterTransition = { enter }, exitTransition = { exit }, popEnterTransition = { popEnter }, popExitTransition = { popExit }) {
            AddressSelectionScreen(navController = navController)
        }
        
        // Auth screens
        composable(route = LOGIN_ROUTE, enterTransition = { enter }, exitTransition = { exit }, popEnterTransition = { popEnter }, popExitTransition = { popExit }) {
            LoginScreen(
                navController = navController,
                onLoginSuccess = {
                    navController.popBackStack()
                }
            )
        }
        composable(route = SIGNUP_ROUTE, enterTransition = { enter }, exitTransition = { exit }, popEnterTransition = { popEnter }, popExitTransition = { popExit }) {
            SignUpScreen(
                navController = navController,
                onSignUpSuccess = {
                    navController.popBackStack()
                }
            )
        }
        
        // Checkout screens
        composable(route = CHECKOUT_ROUTE, enterTransition = { enter }, exitTransition = { exit }, popEnterTransition = { popEnter }, popExitTransition = { popExit }) {
            CheckoutScreen(navController = navController)
        }
        composable(route = ORDER_SUCCESS_ROUTE, enterTransition = { enter }, exitTransition = { exit }, popEnterTransition = { popEnter }, popExitTransition = { popExit }) {
            OrderSuccessScreen(navController = navController)
        }
    }
}

enum class TopLevelDestinations(val route: String, @RawRes val icon: Int) {
    HOME(route = "home", icon = R.raw.ic_home),
    CATEGORY(route = "category", icon = R.raw.ic_category),
    CART(route = "cart", icon = R.raw.ic_cart),
    PROFILE(route = "profile", icon = R.raw.ic_profile);

    fun getTitle(context: Context): String {
        return when (this) {
            HOME -> context.getString(R.string.home)
            CATEGORY -> context.getString(R.string.category)
            CART -> context.getString(R.string.cart)
            PROFILE -> context.getString(R.string.profile)
        }
    }
}
