package com.test.rbapp.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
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

    Scaffold(bottomBar = { BottomBar(tabNavController) }) { innerPadding ->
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
