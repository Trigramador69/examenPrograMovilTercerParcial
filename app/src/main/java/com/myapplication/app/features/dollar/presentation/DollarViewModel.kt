package com.myapplication.app.features.dollar.presentation

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.myapplication.app.features.dollar.data.datasource.DollarTag
import com.myapplication.app.features.dollar.data.datasource.RealTimeRemoteDataSource
import com.myapplication.app.features.dollar.data.datasource.observeValue
import com.myapplication.app.features.dollar.domain.usecase.FetchDollarOfficialUseCase
import com.myapplication.app.features.dollar.domain.usecase.FetchDollarParallelUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

class DollarViewModel(
    private val fetchDollarUseCase: FetchDollarOfficialUseCase,
    private val fetchDollarParallelUseCase: FetchDollarParallelUseCase,
    private val realtime: RealTimeRemoteDataSource
) : ViewModel() {

    private val _official = MutableStateFlow<String?>(null)
    val official: StateFlow<String?> = _official.asStateFlow()

    private val _parallel = MutableStateFlow<String?>(null)
    val parallel: StateFlow<String?> = _parallel.asStateFlow()

    private val _usdc = MutableStateFlow<String?>(null)
    val usdc: StateFlow<String?> = _usdc.asStateFlow()

    private val _usdt = MutableStateFlow<String?>(null)
    val usdt: StateFlow<String?> = _usdt.asStateFlow()

    init {
        observeSimpleValues()
    }

    private fun observeSimpleValues() {
        viewModelScope.launch(Dispatchers.IO) {
            realtime.observeValue(DollarTag.OFFICIAL)
                .catch { e -> Log.e("DollarViewModel", "Error oficial simple", e) }
                .collect { v -> _official.value = v }
        }
        viewModelScope.launch(Dispatchers.IO) {
            realtime.observeValue(DollarTag.PARALLEL)
                .catch { e -> Log.e("DollarViewModel", "Error paralelo simple", e) }
                .collect { v -> _parallel.value = v }
        }
        viewModelScope.launch(Dispatchers.IO) {
            realtime.observeValue(DollarTag.USDC)
                .catch { e -> Log.e("DollarViewModel", "Error usdc", e) }
                .collect { v -> _usdc.value = v }
        }
        viewModelScope.launch(Dispatchers.IO) {
            realtime.observeValue(DollarTag.USDT)
                .catch { e -> Log.e("DollarViewModel", "Error usdt", e) }
                .collect { v -> _usdt.value = v }
        }
    }
}