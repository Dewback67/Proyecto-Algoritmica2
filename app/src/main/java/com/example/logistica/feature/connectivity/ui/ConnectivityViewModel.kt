package com.example.logistica.feature.connectivity.ui

import androidx.lifecycle.ViewModel
import com.example.logistica.feature.connectivity.domain.GetConnectivityStatusUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class ConnectivityViewModel(
    private val getConnectivityStatusUseCase: GetConnectivityStatusUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ConnectivityState())
    val uiState: StateFlow<ConnectivityState> = _uiState.asStateFlow()

    init {
        loadConnectivityStatus()
    }

    fun loadConnectivityStatus() {
        val status = getConnectivityStatusUseCase()
        _uiState.update {
            it.copy(
                statusText = status,
                isConnected = true
            )
        }
    }
}
