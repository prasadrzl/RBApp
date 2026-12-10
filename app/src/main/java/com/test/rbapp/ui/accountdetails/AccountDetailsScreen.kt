package com.test.rbapp.ui.accountdetails

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.ArrowDownward
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.test.rbapp.R
import com.test.rbapp.domain.model.Account
import com.test.rbapp.domain.model.AccountType
import com.test.rbapp.domain.model.Transaction
import com.test.rbapp.ui.theme.RBAppTheme
import com.test.rbapp.ui.theme.Spacing
import com.test.rbapp.util.CurrencyFormatter
import com.test.rbapp.util.DateFormatter
import com.test.rbapp.util.ui.balanceLabelRes
import com.test.rbapp.util.ui.icon
import com.test.rbapp.util.ui.LoadingScreen
import com.test.rbapp.util.ui.labelRes
import com.test.rbapp.util.ui.maskAccountNumber
import com.test.rbapp.util.ui.spokenDigits
import java.math.BigDecimal

@Composable
fun AccountDetailsScreen(
    onBack: () -> Unit,
    viewModel: AccountDetailsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    AccountDetailsContent(uiState = uiState, onBack = onBack)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountDetailsContent(
    uiState: AccountDetailsUiState,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // Opaque background so Home doesn't show through while this screen slides.
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        TopAppBar(
            title = { Text(stringResource(R.string.account_details_title)) },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.navigate_back),
                    )
                }
            },
            // MainScreen's Scaffold already pads for the status bar.
            windowInsets = WindowInsets(0),
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.background,
            ),
        )

        when (uiState) {
            AccountDetailsUiState.Loading -> LoadingScreen(stringResource(R.string.account_details_loading))
            is AccountDetailsUiState.Success -> AccountDetailsList(uiState)
            AccountDetailsUiState.NotFound -> AccountNotFound()
        }
    }
}

@Composable
private fun AccountDetailsList(state: AccountDetailsUiState.Success) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = Spacing.lg, end = Spacing.lg, bottom = Spacing.lg),
        verticalArrangement = Arrangement.spacedBy(Spacing.md),
    ) {
        item { BalanceCard(state.account) }
        item { AccountInfoCard(state.account) }
        item {
            Text(
                text = stringResource(R.string.account_details_recent_transactions),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .padding(top = Spacing.sm)
                    .semantics { heading() },
            )
        }
        if (state.transactions.isEmpty()) {
            item {
                Text(
                    text = stringResource(R.string.account_details_no_transactions),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    state.transactions.forEachIndexed { index, transaction ->
                        if (index > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        TransactionRow(transaction)
                    }
                }
            }
        }
    }
}

@Composable
private fun BalanceCard(account: Account) {
    val typeLabel = stringResource(account.type.labelRes())
    val balance = CurrencyFormatter.format(account.balance, account.currencyCode)
    val balanceLabel = stringResource(account.type.balanceLabelRes())
    val description = stringResource(
        R.string.account_row_description,
        typeLabel,
        spokenDigits(account.lastFourDigits),
        balance,
        balanceLabel,
    )

    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clearAndSetSemantics { contentDescription = description },
    ) {
        Column(modifier = Modifier.padding(Spacing.xl)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = account.type.icon(), contentDescription = null)
                Spacer(Modifier.width(Spacing.sm))
                Text(
                    text = typeLabel,
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = maskAccountNumber(account.lastFourDigits),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            Spacer(Modifier.height(Spacing.xl))
            Text(text = balanceLabel, style = MaterialTheme.typography.labelMedium)
            Text(
                text = balance,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun AccountInfoCard(account: Account) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth(),
    ) {
        InfoRow(
            label = stringResource(R.string.account_details_type),
            value = stringResource(account.type.labelRes()),
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        InfoRow(
            label = stringResource(R.string.account_details_number),
            value = maskAccountNumber(account.lastFourDigits),
            spokenValue = stringResource(R.string.account_details_ending_in, spokenDigits(account.lastFourDigits)),
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        InfoRow(
            label = stringResource(R.string.account_details_currency),
            value = account.currencyCode,
        )
    }
}

@Composable
private fun InfoRow(label: String, value: String, spokenValue: String = value) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.lg, vertical = Spacing.md)
            .clearAndSetSemantics { contentDescription = "$label, $spokenValue" },
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
        Text(text = value, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun TransactionRow(transaction: Transaction) {
    val isCredit = transaction.amount.signum() > 0
    val formattedAmount = CurrencyFormatter.format(transaction.amount.abs(), transaction.currencyCode)
    val date = DateFormatter.formatIsoDate(transaction.date)
    val description = stringResource(
        if (isCredit) R.string.transaction_credit_description else R.string.transaction_debit_description,
        transaction.description,
        formattedAmount,
        date,
    )

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.lg, vertical = Spacing.md)
            .clearAndSetSemantics { contentDescription = description },
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(
                    if (isCredit) MaterialTheme.colorScheme.primaryContainer
                    else MaterialTheme.colorScheme.background,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = if (isCredit) Icons.Outlined.ArrowDownward else Icons.Outlined.ArrowUpward,
                contentDescription = null,
                tint = if (isCredit) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp),
            )
        }
        Spacer(Modifier.width(Spacing.md))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = transaction.description, style = MaterialTheme.typography.bodyMedium)
            Text(
                text = date,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Text(
            text = (if (isCredit) "+" else "−") + formattedAmount,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = if (isCredit) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun AccountNotFound() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = Spacing.xxl),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            imageVector = Icons.Outlined.SearchOff,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(40.dp),
        )
        Spacer(Modifier.height(Spacing.lg))
        Text(
            text = stringResource(R.string.account_details_not_found),
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun AccountDetailsContentPreview() {
    RBAppTheme {
        AccountDetailsContent(
            uiState = AccountDetailsUiState.Success(
                account = Account("1", AccountType.CURRENT, "1234", BigDecimal("5250.00")),
                transactions = listOf(
                    Transaction("t1", "Grocery store", "2026-12-07", BigDecimal("-2340.50")),
                    Transaction("t2", "Salary credit", "2026-12-01", BigDecimal("45000.00")),
                ),
            ),
            onBack = {},
        )
    }
}
