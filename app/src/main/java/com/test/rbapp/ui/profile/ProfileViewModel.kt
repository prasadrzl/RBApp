package com.test.rbapp.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.test.rbapp.domain.LogoutUseCase
import com.test.rbapp.domain.model.Customer
import com.test.rbapp.domain.repository.CustomerRepository
import com.test.rbapp.util.ErrorType
import com.test.rbapp.util.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val customerRepository: CustomerRepository,
    private val logoutUseCase: LogoutUseCase,
) : ViewModel() {

    private data class SessionState(
        val loadError: ErrorType? = null,
        val isLoggingOut: Boolean = false,
        val isLoggedOut: Boolean = false,
    )

    private val sessionState = MutableStateFlow(SessionState())

    // Logout clears the cached customer before navigation happens; keeping the
    // last one avoids flashing the loading spinner on the way out.
    private var lastCustomer: Customer? = null

    val uiState: StateFlow<ProfileUiState> =
        combine(customerRepository.customer, sessionState) { customer, session ->
            if (customer != null) lastCustomer = customer
            val shown = customer ?: lastCustomer.takeIf { session.isLoggingOut || session.isLoggedOut }
            ProfileUiState(
                customer = when {
                    shown != null -> CustomerState.Loaded(shown)
                    session.loadError != null -> CustomerState.Error(session.loadError)
                    else -> CustomerState.Loading
                },
                isLoggingOut = session.isLoggingOut,
                isLoggedOut = session.isLoggedOut,
            )
        }
            // Usually served from the repository cache that Home already filled.
            .onStart { load(forceRefresh = false) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ProfileUiState())

    fun retry() {
        sessionState.update { it.copy(loadError = null) }
        load(forceRefresh = true)
    }

    fun logout() {
        if (sessionState.value.isLoggingOut || sessionState.value.isLoggedOut) return
        sessionState.update { it.copy(isLoggingOut = true) }
        viewModelScope.launch {
            // Waits for the cache to be cleared before the screen is told to
            // navigate, so leaving the screen can't cancel the logout half-way.
            logoutUseCase()
            sessionState.update { it.copy(isLoggingOut = false, isLoggedOut = true) }
        }
    }

    private fun load(forceRefresh: Boolean) {
        viewModelScope.launch {
            val result = customerRepository.getCustomer(forceRefresh)
            if (result is Result.Error) {
                sessionState.update { it.copy(loadError = result.type) }
            }
        }
    }
}
