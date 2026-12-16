package com.example.logistica.feature.connectivity.ui

import com.example.logistica.core.data.ZonesRepositoryImpl
import com.example.logistica.feature.connectivity.domain.AnalyzeConnectivityUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ConnectivityViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val repository = ZonesRepositoryImpl()
    private val analyzeUseCase = AnalyzeConnectivityUseCase()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun testViewModelInitializationDoesNotThrowNpe() {
        val viewModel = ConnectivityViewModel(repository, analyzeUseCase)
        assertNotNull(viewModel.uiState.value)
        assertTrue(viewModel.uiState.value.isAnalyzed)
    }
}
