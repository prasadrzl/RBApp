package com.test.rbapp.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import com.test.rbapp.ui.accountdetails.AccountDetailsScreen
import com.test.rbapp.ui.cards.CardsScreen
import com.test.rbapp.ui.home.HomeScreen
import com.test.rbapp.ui.payments.PaymentsScreen
import com.test.rbapp.ui.profile.ProfileScreen

@Composable
fun MainScreen(onLogout: () -> Unit) {
    val tabNavController = rememberNavController()
    val currentEntry by tabNavController.currentBackStackEntryAsState()
    val showBottomBar = currentEntry?.destination?.hasRoute(AccountDetailsRoute::class) != true

    Scaffold(bottomBar = {
        AnimatedVisibility(visible = showBottomBar, enter = slideInVertically { it }, exit = slideOutVertically {it}) { }
        BottomBar(tabNavController)
    })
    { innerPadding ->
        NavHost(
            navController = tabNavController,
            startDestination = HomeGraph,
            modifier = Modifier.padding(innerPadding),
            enterTransition = NavTransitions.enter,
            exitTransition = NavTransitions.exit,
            popEnterTransition = NavTransitions.popEnter,
            popExitTransition = NavTransitions.popExit,
            predictivePopEnterTransition = NavTransitions.predictivePopEnter,
            predictivePopExitTransition = NavTransitions.predictivePopExit,
        ) {
            navigation<HomeGraph>(startDestination = HomeRoute) {
                composable<HomeRoute> {
                    HomeScreen(
                        onAccountClick = { accountId ->
                            tabNavController.navigate(AccountDetailsRoute(accountId))
                        },
                    )
                }
                composable<AccountDetailsRoute> {
                    AccountDetailsScreen(onBack = { tabNavController.navigateUp() })
                }
            }
            composable<PaymentsRoute> { PaymentsScreen() }
            composable<CardsRoute> { CardsScreen() }
            composable<ProfileRoute> { ProfileScreen(onLogout = onLogout) }
        }
    }
}
