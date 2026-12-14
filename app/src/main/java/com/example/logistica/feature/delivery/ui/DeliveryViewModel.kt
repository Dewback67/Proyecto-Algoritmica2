package com.example.logistica.feature.delivery.ui

import androidx.lifecycle.ViewModel
import com.example.logistica.feature.delivery.domain.GetDeliveriesUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class DeliveryViewModel(
    private val getDeliveriesUseCase: GetDeliveriesUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(DeliveryState())
    val uiState: StateFlow<DeliveryState> = _uiState.asStateFlow()

    init {
        loadDeliveries()
    }

    fun loadDeliveries() {
        val deliveryList = getDeliveriesUseCase()
        _uiState.update {
            it.copy(
                deliveries = deliveryList,
                totalDeliveries = deliveryList.size
            )
        }
    }
}
