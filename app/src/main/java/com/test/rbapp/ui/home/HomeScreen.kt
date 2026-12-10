package com.test.rbapp.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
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
import com.test.rbapp.domain.model.Customer
import com.test.rbapp.ui.home.state.HomeUiState
import com.test.rbapp.ui.theme.RBAppTheme
import com.test.rbapp.ui.theme.Spacing
import com.test.rbapp.util.ui.ErrorScreen
import com.test.rbapp.util.ui.InitialsAvatar
import com.test.rbapp.util.ui.LoadingScreen
import com.test.rbapp.util.ui.toMessageRes
import java.math.BigDecimal

@Composable
fun HomeScreen(
    onAccountClick: (accountId: String) -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    HomeContent(
        uiState = uiState,
        onRetry = viewModel::retry,
        onRefresh = viewModel::refresh,
        onAccountClick = onAccountClick,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeContent(
    uiState: HomeUiState,
    onRetry: () -> Unit,
    onRefresh: () -> Unit,
    onAccountClick: (accountId: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    when (uiState) {
        HomeUiState.Loading -> LoadingScreen(
            message = stringResource(R.string.home_loading),
            modifier = modifier,
        )

        is HomeUiState.Error -> ErrorScreen(
            title = stringResource(R.string.error_title),
            message = stringResource(uiState.type.toMessageRes()),
            onRetry = onRetry,
            modifier = modifier,
        )

        is HomeUiState.Success -> PullToRefreshBox(
            isRefreshing = uiState.isRefreshing,
            onRefresh = onRefresh,
            modifier = modifier.fillMaxSize(),
        ) {
            AccountSummaryList(uiState, onAccountClick)
        }
    }
}

@Composable
private fun AccountSummaryList(
    state: HomeUiState.Success,
    onAccountClick: (accountId: String) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(Spacing.lg),
        verticalArrangement = Arrangement.spacedBy(Spacing.sm),
    ) {
        item { WelcomeHeader(state.customer.name) }
        if (state.refreshFailed) {
            item { RefreshFailedBanner() }
        }
        item { CustomerInfoCard(state.customer) }
        item { AccountsHeader(count = state.accounts.size) }
        items(state.accounts, key = { it.id }) { account ->
            AccountRow(account = account, onClick = { onAccountClick(account.id) })
        }
        item {
            Text(
                text = stringResource(R.string.home_pull_to_refresh),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = Spacing.sm),
            )
        }
    }
}

@Composable
private fun WelcomeHeader(name: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(bottom = Spacing.sm),
    ) {
        InitialsAvatar(name = name)
        Spacer(Modifier.width(Spacing.md))
        Column(modifier = Modifier.semantics(mergeDescendants = true) { heading() }) {
            Text(
                text = stringResource(R.string.home_welcome),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun CustomerInfoCard(customer: Customer) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth(),
    ) {
        InfoRow(Icons.Outlined.Person, stringResource(R.string.home_username), customer.username)
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        InfoRow(Icons.Outlined.Email, stringResource(R.string.home_email), customer.email)
    }
}

@Composable
private fun InfoRow(icon: ImageVector, label: String, value: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.lg, vertical = Spacing.md)
            .semantics(mergeDescendants = true) {},
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp),
        )
        Spacer(Modifier.width(Spacing.md))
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
private fun AccountsHeader(count: Int) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = Spacing.md),
    ) {
        Text(
            text = stringResource(R.string.home_your_accounts),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier
                .weight(1f)
                .semantics { heading() },
        )
        Text(
            text = pluralStringResource(R.plurals.home_account_count, count, count),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun RefreshFailedBanner() {
    Surface(
        color = MaterialTheme.colorScheme.errorContainer,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text = stringResource(R.string.home_refresh_failed),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onErrorContainer,
            modifier = Modifier.padding(Spacing.md),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeContentPreview() {
    RBAppTheme {
        HomeContent(
            uiState = HomeUiState.Success(
                customer = Customer(
                    id = 1,
                    name = "Leanne Graham",
                    username = "Bret",
                    email = "Sincere@april.biz",
                    phone = "",
                    website = "",
                    address = "",
                    companyName = "",
                ),
                accounts = listOf(
                    Account("1", AccountType.CURRENT, "1234", BigDecimal("5250.00")),
                    Account("2", AccountType.SAVINGS, "5678", BigDecimal("12750.00")),
                    Account("3", AccountType.CREDIT_CARD, "9012", BigDecimal("1200.00")),
                ),
            ),
            onRetry = {},
            onRefresh = {},
            onAccountClick = {},
        )
    }
}
