package com.test.rbapp.ui.profile

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.Business
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.test.rbapp.R
import com.test.rbapp.domain.model.Customer
import com.test.rbapp.ui.theme.RBAppTheme
import com.test.rbapp.ui.theme.Spacing
import com.test.rbapp.util.ui.ErrorScreen
import com.test.rbapp.util.ui.InitialsAvatar
import com.test.rbapp.util.ui.LoadingScreen
import com.test.rbapp.util.ui.ScreenTitle
import com.test.rbapp.util.ui.toMessageRes

@Composable
fun ProfileScreen(
    onLogout: () -> Unit,
    viewModel: ProfileViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val currentOnLogout by rememberUpdatedState(onLogout)

    LaunchedEffect(uiState.isLoggedOut) {
        if (uiState.isLoggedOut) currentOnLogout()
    }

    ProfileContent(
        uiState = uiState,
        onRetry = viewModel::retry,
        onLogout = viewModel::logout,
    )
}

@Composable
fun ProfileContent(
    uiState: ProfileUiState,
    onRetry: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize()) {
        ScreenTitle(stringResource(R.string.tab_profile))

        Box(modifier = Modifier.weight(1f)) {
            when (val customer = uiState.customer) {
                CustomerState.Loading -> LoadingScreen(stringResource(R.string.profile_loading))
                is CustomerState.Error -> ErrorScreen(
                    title = stringResource(R.string.error_title),
                    message = stringResource(customer.type.toMessageRes()),
                    onRetry = onRetry,
                )
                is CustomerState.Loaded -> ProfileDetails(customer.customer)
            }
        }

        // Always available, even if the profile failed to load.
        OutlinedButton(
            onClick = onLogout,
            enabled = !uiState.isLoggingOut,
            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.lg),
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.Logout,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(Spacing.sm))
            Text(stringResource(R.string.profile_logout))
        }
    }
}

@Composable
private fun ProfileDetails(customer: Customer) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Spacing.lg),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            InitialsAvatar(name = customer.name, size = 48.dp)
            Spacer(Modifier.width(Spacing.md))
            Column {
                Text(
                    text = customer.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "@${customer.username}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Spacer(Modifier.height(Spacing.lg))

        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth(),
        ) {
            val rows = listOf(
                Triple(Icons.Outlined.Email, R.string.profile_email, customer.email),
                Triple(Icons.Outlined.Phone, R.string.profile_phone, customer.phone),
                Triple(Icons.Outlined.Language, R.string.profile_website, customer.website),
                Triple(Icons.Outlined.LocationOn, R.string.profile_address, customer.address),
                Triple(Icons.Outlined.Business, R.string.profile_company, customer.companyName),
            ).filter { (_, _, value) -> value.isNotBlank() }

            rows.forEachIndexed { index, (icon, labelRes, value) ->
                if (index > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                ProfileDetailRow(icon = icon, label = stringResource(labelRes), value = value)
            }
        }
    }
}

@Composable
private fun ProfileDetailRow(icon: ImageVector, label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.lg, vertical = Spacing.md)
            .semantics(mergeDescendants = true) {},
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(18.dp),
        )
        Spacer(Modifier.width(Spacing.md))
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(text = value, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ProfileContentPreview() {
    RBAppTheme {
        ProfileContent(
            uiState = ProfileUiState(
                customer = CustomerState.Loaded(
                    Customer(
                        id = 1,
                        name = "Leanne Graham",
                        username = "Bret",
                        email = "Sincere@april.biz",
                        phone = "1-770-736-8031 x56442",
                        website = "hildegard.org",
                        address = "Kulas Light, Apt. 556, Gwenborough, 92998-3874",
                        companyName = "Romaguera-Crona",
                    ),
                ),
            ),
            onRetry = {},
            onLogout = {},
        )
    }
}
