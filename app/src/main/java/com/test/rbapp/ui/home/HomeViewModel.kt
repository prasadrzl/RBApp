package com.test.rbapp.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.test.rbapp.domain.GetAccountSummaryUseCase
import com.test.rbapp.domain.repository.CustomerRepository
import com.test.rbapp.ui.home.state.HomeUiState
import com.test.rbapp.util.ErrorType
import com.test.rbapp.util.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    getAccountSummary: GetAccountSummaryUseCase,
    private val customerRepository: CustomerRepository,
) : ViewModel() {

    /** Request status only; the data itself comes from the repository's flow. */
    private data class LoadState(
        val error: ErrorType? = null,
        val isRefreshing: Boolean = false,
        val refreshFailed: Boolean = false,
    )

    private val loadState = MutableStateFlow(LoadState())
    private var loadJob: Job? = null

    val uiState: StateFlow<HomeUiState> =
        combine(getAccountSummary(), loadState) { summary, load ->
            when {
                summary != null -> HomeUiState.Success(
                    customer = summary.customer,
                    accounts = summary.accounts,
                    isRefreshing = load.isRefreshing,
                    refreshFailed = load.refreshFailed,
                )
                load.error != null -> HomeUiState.Error(load.error)
                else -> HomeUiState.Loading
            }
        }
            // Load when the screen starts collecting, not in init. The repository
            // cache makes this free when data is already there (tab switches,
            // coming back from the background).
            .onStart { load(forceRefresh = false) }
            // Keeps the upstream alive for 5 s so a rotation doesn't restart it.
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState.Loading)

    fun retry() {
        loadState.value = LoadState()
        load(forceRefresh = true)
    }

    fun refresh() {
        if (uiState.value !is HomeUiState.Success || loadState.value.isRefreshing) return
        loadState.value = LoadState(isRefreshing = true)
        load(forceRefresh = true)
    }

    private fun load(forceRefresh: Boolean) {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            val result = customerRepository.getCustomer(forceRefresh)
            loadState.value = when (result) {
                is Result.Success -> LoadState()
                // If data is already on screen, uiState keeps showing it and only
                // flags the failed refresh; otherwise it shows the error screen.
                is Result.Error -> LoadState(error = result.type, refreshFailed = loadState.value.isRefreshing)
            }
        }
    }
}
