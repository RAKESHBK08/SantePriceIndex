package com.example.santepriceindex

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.santepriceindex.ui.components.BottomNavBar
import com.example.santepriceindex.ui.screens.*
import com.example.santepriceindex.ui.theme.SantePriceIndexTheme
import com.example.santepriceindex.viewmodel.PriceViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MainApp() }
    }
}

@Composable
fun MainApp() {
    val navController = rememberNavController()
    val vm: PriceViewModel = viewModel()

    // Observe theme preference — recompose when toggled
    val settings by vm.settings.collectAsState()

    SantePriceIndexTheme(isDark = settings.isDarkTheme) {
        Scaffold(
            containerColor = com.example.santepriceindex.ui.theme.appColors.background,
            bottomBar = {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route
                if (currentRoute != "splash") {
                    BottomNavBar(navController)
                }
            }
        ) { innerPadding ->
            NavHost(
                navController    = navController,
                startDestination = "splash",
                modifier         = Modifier.padding(innerPadding).fillMaxSize()
            ) {
                composable("splash") {
                    SplashScreen(onTimeout = {
                        navController.navigate("price_watch") {
                            popUpTo("splash") { inclusive = true }
                        }
                    })
                }
                composable("price_watch")       { PriceWatchScreen(vm) }
                composable("trends")            { TrendsScreen(vm) }
                composable("alerts")            { AlertsScreen(vm) }
                composable("digital_board")     { DigitalPriceBoardScreen(vm) }
                composable("profit_calculator") { ProfitCalculatorScreen(vm) }
                composable("profile_settings")  { ProfileSettingsScreen(vm) }
            }
        }
    }
}
