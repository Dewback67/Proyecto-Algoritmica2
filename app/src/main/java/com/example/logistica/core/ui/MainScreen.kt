package com.example.logistica.core.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.logistica.core.navigation.NavigationItem
import com.example.logistica.di.ViewModelFactory
import com.example.logistica.feature.connectivity.ui.ConnectivityScreen
import com.example.logistica.feature.connectivity.ui.ConnectivityViewModel
import com.example.logistica.feature.delivery.ui.DeliveryScreen
import com.example.logistica.feature.delivery.ui.DeliveryViewModel
import com.example.logistica.feature.routing.ui.RoutingScreen
import com.example.logistica.feature.routing.ui.RoutingViewModel

@Composable
fun MainScreen(
    viewModelFactory: ViewModelFactory,
    modifier: Modifier = Modifier
) {
    val items = listOf(
        NavigationItem.Connectivity,
        NavigationItem.Routing,
        NavigationItem.Delivery
    )
    var selectedIndex by remember { mutableIntStateOf(0) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        bottomBar = {
            NavigationBar {
                items.forEachIndexed { index, item ->
                    NavigationBarItem(
                        icon = { Icon(item.icon, contentDescription = item.title) },
                        label = { Text(item.title) },
                        selected = selectedIndex == index,
                        onClick = { selectedIndex = index }
                    )
                }
            }
        }
    ) { innerPadding ->
        val screenModifier = Modifier.padding(innerPadding)
        when (selectedIndex) {
            0 -> {
                val connectivityViewModel: ConnectivityViewModel = viewModel(factory = viewModelFactory)
                ConnectivityScreen(
                    viewModel = connectivityViewModel,
                    modifier = screenModifier
                )
            }
            1 -> {
                val routingViewModel: RoutingViewModel = viewModel(factory = viewModelFactory)
                RoutingScreen(
                    viewModel = routingViewModel,
                    modifier = screenModifier
                )
            }
            2 -> {
                val deliveryViewModel: DeliveryViewModel = viewModel(factory = viewModelFactory)
                DeliveryScreen(
                    viewModel = deliveryViewModel,
                    modifier = screenModifier
                )
            }
        }
    }
}
