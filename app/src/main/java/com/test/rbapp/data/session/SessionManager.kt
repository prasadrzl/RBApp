package com.test.rbapp.data.session

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Holds the mock login session in memory only. The password is never stored,
 * and the session is gone when the process dies.
 */
@Singleton
class SessionManager @Inject constructor() {

    private val _username = MutableStateFlow<String?>(null)
    val username: StateFlow<String?> = _username.asStateFlow()

    val isLoggedIn: Boolean
        get() = _username.value != null

    fun start(username: String) {
        _username.value = username
    }

    fun clear() {
        _username.value = null
    }
}
