package com.test.rbapp.navigation

import kotlinx.serialization.Serializable

// Root graph
@Serializable
data object LoginRoute

@Serializable
data object MainRoute

// Bottom navigation tabs (nested graph inside MainRoute)
@Serializable
data object HomeRoute

@Serializable
data object PaymentsRoute

@Serializable
data object CardsRoute

@Serializable
data object ProfileRoute
