package com.test.rbapp.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.test.rbapp.domain.HomeUseCase
import com.test.rbapp.ui.home.state.HomeUiState
import com.test.rbapp.util.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val homeUseCase: HomeUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    init {
        // Loading here (not from the composable) means rotation and tab switches
        // reuse this ViewModel instead of calling the API again.
        loadAccountSummary(forceRefresh = false)
    }

    fun retry() {
        _uiState.value = HomeUiState.Loading
        loadAccountSummary(forceRefresh = true)
    }

    fun refresh() {
        val current = _uiState.value as? HomeUiState.Success ?: return
        if (current.isRefreshing) return
        _uiState.value = current.copy(isRefreshing = true, refreshFailed = false)
        loadAccountSummary(forceRefresh = true)
    }

    private fun loadAccountSummary(forceRefresh: Boolean) {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            val result = homeUseCase(forceRefresh)
            _uiState.value = when (result) {
                is Result.Success -> HomeUiState.Success(
                    customer = result.data.customer,
                    accounts = result.data.accounts,
                )
                is Result.Error -> {
                    val current = _uiState.value
                    if (current is HomeUiState.Success) {
                        // A failed pull-to-refresh keeps the data already on screen.
                        current.copy(isRefreshing = false, refreshFailed = true)
                    } else {
                        HomeUiState.Error(result.type)
                    }
                }
            }
        }
    }
}
