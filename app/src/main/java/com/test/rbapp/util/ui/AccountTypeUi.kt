package com.test.rbapp.util.ui

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.ui.graphics.vector.ImageVector
import com.test.rbapp.R
import com.test.rbapp.domain.model.AccountType

// Shared by the Home account rows and the Account details screen.

@StringRes
fun AccountType.labelRes(): Int = when (this) {
    AccountType.CURRENT -> R.string.account_type_current
    AccountType.SAVINGS -> R.string.account_type_savings
    AccountType.CREDIT_CARD -> R.string.account_type_credit_card
}

@StringRes
fun AccountType.balanceLabelRes(): Int =
    if (this == AccountType.CREDIT_CARD) R.string.account_available_credit else R.string.account_available

fun AccountType.icon(): ImageVector = when (this) {
    AccountType.CURRENT -> Icons.Outlined.AccountBalanceWallet
    AccountType.SAVINGS -> Icons.Outlined.Savings
    AccountType.CREDIT_CARD -> Icons.Outlined.CreditCard
}

fun maskAccountNumber(lastFourDigits: String): String = "•••• $lastFourDigits"

/** Spaced digits so TalkBack reads "1 2 3 4" rather than "one thousand two hundred…". */
fun spokenDigits(digits: String): String = digits.toList().joinToString(" ")
