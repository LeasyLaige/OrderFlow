package com.suarez.orderflow

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.suarez.orderflow.ui.screens.MyOrdersScreen
import com.suarez.orderflow.ui.screens.PlaceOrderScreen
import com.suarez.orderflow.ui.theme.OrderFlowTheme
import com.suarez.orderflow.viewmodel.OrderViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            OrderFlowTheme {
                OrderFlowApp()
            }
        }
    }
}

@Composable
fun OrderFlowApp() {
    val navController = rememberNavController()
    val orderViewModel: OrderViewModel = viewModel()

    NavHost(navController = navController, startDestination = "place_order") {
        composable("place_order") {
            PlaceOrderScreen(
                viewModel = orderViewModel,
                onNavigateToOrders = { navController.navigate("my_orders") }
            )
        }
        composable("my_orders") {
            MyOrdersScreen(
                viewModel = orderViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}