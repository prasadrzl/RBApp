package com.test.rbapp.ui.home

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.test.rbapp.R
import com.test.rbapp.domain.model.Account
import com.test.rbapp.domain.model.AccountType
import com.test.rbapp.ui.theme.RBAppTheme
import com.test.rbapp.ui.theme.Spacing
import com.test.rbapp.util.CurrencyFormatter
import java.math.BigDecimal

@Composable
fun AccountRow(account: Account, modifier: Modifier = Modifier) {
    val typeLabel = stringResource(account.type.labelRes())
    val balance = CurrencyFormatter.format(account.balance, account.currencyCode)
    val balanceLabel = stringResource(
        if (account.type == AccountType.CREDIT_CARD) R.string.account_available_credit else R.string.account_available,
    )
    // Spaced digits so TalkBack reads "1 2 3 4" rather than "one thousand two hundred…"
    val description = stringResource(
        R.string.account_row_description,
        typeLabel,
        account.lastFourDigits.toList().joinToString(" "),
        balance,
        balanceLabel,
    )

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = modifier
            .fillMaxWidth()
            .clearAndSetSemantics { contentDescription = description },
    ) {
        Row(
            modifier = Modifier.padding(Spacing.lg),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = account.type.icon(),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
            Spacer(Modifier.width(Spacing.md))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = typeLabel, style = MaterialTheme.typography.titleSmall)
                Text(
                    text = maskAccountNumber(account.lastFourDigits),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = balance,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = balanceLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

internal fun maskAccountNumber(lastFourDigits: String): String = "•••• $lastFourDigits"

@StringRes
private fun AccountType.labelRes(): Int = when (this) {
    AccountType.CURRENT -> R.string.account_type_current
    AccountType.SAVINGS -> R.string.account_type_savings
    AccountType.CREDIT_CARD -> R.string.account_type_credit_card
}

private fun AccountType.icon(): ImageVector = when (this) {
    AccountType.CURRENT -> Icons.Outlined.AccountBalanceWallet
    AccountType.SAVINGS -> Icons.Outlined.Savings
    AccountType.CREDIT_CARD -> Icons.Outlined.CreditCard
}

@Preview
@Composable
private fun AccountRowPreview() {
    RBAppTheme {
        AccountRow(
            Account(
                id = "1",
                type = AccountType.CURRENT,
                lastFourDigits = "1234",
                balance = BigDecimal("5250.00"),
            ),
        )
    }
}
