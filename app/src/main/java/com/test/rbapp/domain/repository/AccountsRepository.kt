package com.test.rbapp.domain.repository

import com.test.rbapp.domain.model.Account

interface AccountsRepository {
    fun getAccounts(): List<Account>
}
