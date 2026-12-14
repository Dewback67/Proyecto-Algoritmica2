package com.example.logistica.core.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.ui.graphics.vector.ImageVector

sealed class NavigationItem(val route: String, val title: String, val icon: ImageVector) {
    object Connectivity : NavigationItem("connectivity", "Conectividad", Icons.Default.Home)
    object Routing : NavigationItem("routing", "Rutas", Icons.Default.Place)
    object Delivery : NavigationItem("delivery", "Reparto", Icons.Default.ShoppingCart)
}
