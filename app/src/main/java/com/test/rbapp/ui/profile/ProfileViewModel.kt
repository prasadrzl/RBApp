package com.test.rbapp.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.test.rbapp.domain.LogoutUseCase
import com.test.rbapp.domain.repository.CustomerRepository
import com.test.rbapp.util.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val customerRepository: CustomerRepository,
    private val logoutUseCase: LogoutUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow<ProfileUiState>(ProfileUiState.Loading)
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        loadProfile()
    }

    fun retry() {
        _uiState.value = ProfileUiState.Loading
        loadProfile()
    }

    /**
     * Navigation waits for [onLoggedOut]: leaving the screen first would clear this
     * ViewModel and cancel viewModelScope before the cache is cleared.
     */
    fun logout(onLoggedOut: () -> Unit) {
        viewModelScope.launch {
            logoutUseCase()
            onLoggedOut()
        }
    }

    private fun loadProfile() {
        viewModelScope.launch {
            // Usually served from the repository cache filled by the Home tab.
            _uiState.value = when (val result = customerRepository.getCustomer()) {
                is Result.Success -> ProfileUiState.Success(result.data)
                is Result.Error -> ProfileUiState.Error(result.type)
            }
        }
    }
}
