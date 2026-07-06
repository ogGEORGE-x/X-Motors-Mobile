package com.george.carsx.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.george.carsx.ui.theme.screens.Cars.AddScreen
import com.george.carsx.ui.theme.screens.Cars.UpdateScreen
import com.george.carsx.ui.theme.screens.Cars.ViewScreen
import com.george.carsx.ui.theme.screens.Checkout.CheckoutScreen
import com.george.carsx.ui.theme.screens.Dashscreen.DashScreen
import com.george.carsx.ui.theme.screens.Favourite.FavouriteScreen
import com.george.carsx.ui.theme.screens.History.HistoryScreen
import com.george.carsx.ui.theme.screens.Homescreen.HomeScreen
import com.george.carsx.ui.theme.screens.Loginscreen.Loginscreen
import com.george.carsx.ui.theme.screens.Signupscreen.SignupScreen
import com.george.carsx.ui.theme.screens.Profile.ProfileScreen
import com.george.carsx.ui.theme.screens.Profile.EditProfileScreen
import com.george.carsx.ui.theme.screens.Chat.ChatScreen
import com.george.carsx.ui.theme.screens.Settings.SettingsScreen
import com.george.carsx.ui.theme.screens.Seller.SellerRegistrationScreen
import com.george.carsx.ui.theme.screens.Splashscreen.SplashScreen

@Composable
fun AppNavHost(modifier: Modifier = Modifier,
               navcontroller: NavHostController = rememberNavController(),
               startDestination: String = ROUTE_SPLASH) {
    NavHost(navController = navcontroller,
            startDestination = startDestination) {
        composable(ROUTE_SPLASH) {
            SplashScreen(navController = navcontroller)
        }
        composable(ROUTE_HOME) {
            HomeScreen(navController = navcontroller)
        }
        composable(ROUTE_LOGIN) {
            Loginscreen(navController = navcontroller)
        }
        composable(ROUTE_SIGNUP) {
            SignupScreen(navController = navcontroller)
        }
        composable(ROUTE_DASH) {
            DashScreen(navController = navcontroller)
        }
        composable(ROUTE_ADD_CAR) {
            AddScreen(navController = navcontroller)
        }
        composable(ROUTE_UPDATE_CAR + "/{id}", arguments = listOf(
            navArgument("id") { type = NavType.StringType }
        )) { backStackEntry ->
            val id = backStackEntry.arguments?.getString("id") ?: ""
            UpdateScreen(navController = navcontroller, id = id)
        }
        composable(ROUTE_VIEW_CAR + "/{id}", arguments = listOf(
            navArgument("id") { type = NavType.StringType }
        )) { backStackEntry ->
            val id = backStackEntry.arguments?.getString("id") ?: ""
            ViewScreen(navController = navcontroller, id = id)
        }
        composable(ROUTE_PROFILE) {
            ProfileScreen(navController = navcontroller)
        }
        composable(ROUTE_FAVOURITE) {
            FavouriteScreen(navController = navcontroller)
        }
        composable(ROUTE_CHECKOUT + "/{id}", arguments = listOf(
            navArgument("id") { type = NavType.StringType }
        )) { backStackEntry ->
            val id = backStackEntry.arguments?.getString("id") ?: ""
            CheckoutScreen(navController = navcontroller, carId = id)
        }
        composable(ROUTE_HISTORY) {
            HistoryScreen(navController = navcontroller)
        }
        composable(ROUTE_EDIT_PROFILE) {
            EditProfileScreen(navController = navcontroller)
        }
        composable(ROUTE_SETTINGS) {
            SettingsScreen(navController = navcontroller)
        }
        composable(ROUTE_SELLER_REGISTRATION) {
            SellerRegistrationScreen(navController = navcontroller)
        }
        composable(ROUTE_CHAT + "/{sellerId}/{carId}", arguments = listOf(
            navArgument("sellerId") { type = NavType.StringType },
            navArgument("carId") { type = NavType.StringType }
        )) { backStackEntry ->
            val sellerId = backStackEntry.arguments?.getString("sellerId") ?: ""
            val carId = backStackEntry.arguments?.getString("carId") ?: ""
            ChatScreen(navController = navcontroller, sellerId = sellerId, carId = carId)
        }
    }
}
