package com.test.rbapp.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.ui.graphics.vector.ImageVector
import com.test.rbapp.R

enum class BottomNavItem(
    val route: Any,
    @param:StringRes val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
) {
    HOME(HomeGraph, R.string.tab_home, Icons.Filled.Home, Icons.Outlined.Home),
    PAYMENTS(PaymentsRoute, R.string.tab_payments, Icons.Filled.SwapHoriz, Icons.Outlined.SwapHoriz),
    CARDS(CardsRoute, R.string.tab_cards, Icons.Filled.CreditCard, Icons.Outlined.CreditCard),
    PROFILE(ProfileRoute, R.string.tab_profile, Icons.Filled.Person, Icons.Outlined.Person),
}
