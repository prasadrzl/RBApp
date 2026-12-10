package com.test.rbapp.navigation

import kotlinx.serialization.Serializable

// Root graph
@Serializable
data object LoginRoute

@Serializable
data object MainRoute

// Bottom navigation tabs (nested graph inside MainRoute)

/** The Home tab is its own graph so Account details stays under the Home tab. */
@Serializable
data object HomeGraph

@Serializable
data object HomeRoute

@Serializable
data class AccountDetailsRoute(val accountId: String) {
    companion object {
        const val ACCOUNT_ID_KEY = "accountId"
    }
}

@Serializable
data object PaymentsRoute

@Serializable
data object CardsRoute

@Serializable
data object ProfileRoute
