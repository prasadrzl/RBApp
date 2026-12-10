package com.test.rbapp.domain.repository

interface AuthRepository {
    /** Returns true when the credentials are accepted and a session has started. */
    suspend fun login(username: String, password: String): Boolean

    fun logout()
}
