package com.test.rbapp.data.session

import javax.inject.Inject
import javax.inject.Singleton

/**
 * Holds the mock login session in memory only. The password is never stored,
 * and the session is gone when the process dies.
 */
@Singleton
class SessionManager @Inject constructor() {

    var username: String? = null
        private set

    fun start(username: String) {
        this.username = username
    }

    fun clear() {
        username = null
    }
}
