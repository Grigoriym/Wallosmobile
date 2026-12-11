package com.grappim.wallosmobile.feature.settings.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.grappim.kit.uikit.NativeText
import com.grappim.kit.uikit.widgets.topbar.LocalTopBarConfig
import com.grappim.kit.uikit.widgets.topbar.NavigationIconConfig
import com.grappim.kit.uikit.widgets.topbar.TopBarConfig
import com.grappim.wallosmobile.strings.RString
import com.grappim.wallosmobile.strings.generated.resources.settings_about
import com.grappim.wallosmobile.strings.generated.resources.settings_about_description
import com.grappim.wallosmobile.strings.generated.resources.settings_custom_headers
import com.grappim.wallosmobile.strings.generated.resources.settings_custom_headers_description
import com.grappim.wallosmobile.strings.generated.resources.settings_disconnect
import com.grappim.wallosmobile.strings.generated.resources.settings_disconnect_description
import com.grappim.wallosmobile.strings.generated.resources.settings_interface
import com.grappim.wallosmobile.strings.generated.resources.settings_interface_description
import com.grappim.wallosmobile.strings.generated.resources.settings_profile
import com.grappim.wallosmobile.strings.generated.resources.settings_profile_description
import com.grappim.wallosmobile.strings.generated.resources.settings_server
import com.grappim.wallosmobile.strings.generated.resources.settings_start_destination
import com.grappim.wallosmobile.strings.generated.resources.settings_start_destination_description
import com.grappim.wallosmobile.strings.generated.resources.settings_title
import com.grappim.wallosmobile.strings.generated.resources.settings_trusted_certificates
import com.grappim.wallosmobile.strings.generated.resources.settings_trusted_certificates_description
import com.grappim.wallosmobile.uikit.WallosMobilePreviewTheme
import com.grappim.wallosmobile.uikit.utils.PreviewWallosDarkLight
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

// Six callbacks without defaults, so `viewModel` moves last: `compose:parameter-order` only
// exempts a *single* trailing function from having to follow the defaulted params.
@Composable
fun SettingsScreen(
    onInterfaceClick: () -> Unit,
    onStartDestinationClick: () -> Unit,
    onAboutClick: () -> Unit,
    onProfileClick: () -> Unit,
    onTrustedCertsClick: () -> Unit,
    onCustomHeadersClick: () -> Unit,
    viewModel: SettingsViewModel = koinViewModel<SettingsViewModel>()
) {
    val topBarController = LocalTopBarConfig.current
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        topBarController.update(
            TopBarConfig(
                title = NativeText.Resource(RString.settings_title),
                navigationIcon = NavigationIconConfig.Menu
            )
        )
    }

    SettingsContent(
        uiState = uiState,
        onInterfaceClick = onInterfaceClick,
        onStartDestinationClick = onStartDestinationClick,
        onAboutClick = onAboutClick,
        onProfileClick = onProfileClick,
        onTrustedCertsClick = onTrustedCertsClick,
        onCustomHeadersClick = onCustomHeadersClick
    )
}

@Composable
private fun SettingsContent(
    uiState: SettingsUiState,
    onInterfaceClick: () -> Unit,
    onStartDestinationClick: () -> Unit,
    onAboutClick: () -> Unit,
    onProfileClick: () -> Unit,
    onTrustedCertsClick: () -> Unit,
    onCustomHeadersClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // A fixed set of items, so a `Column` rather than a `LazyColumn`.
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(SCREEN_PADDING),
        verticalArrangement = Arrangement.spacedBy(ITEM_SPACING)
    ) {
        // Sub-screens rather than sections on this one: the theme is device state, the budget is
        // account state and the version is build state.
        SettingsRow(
            title = RString.settings_interface,
            subtitle = RString.settings_interface_description,
            onClick = onInterfaceClick
        )

        SettingsRow(
            title = RString.settings_start_destination,
            subtitle = RString.settings_start_destination_description,
            onClick = onStartDestinationClick
        )

        SettingsRow(
            title = RString.settings_profile,
            subtitle = RString.settings_profile_description,
            onClick = onProfileClick
        )

        SettingsRow(
            title = RString.settings_about,
            subtitle = RString.settings_about_description,
            onClick = onAboutClick
        )

        SettingsRow(
            title = RString.settings_trusted_certificates,
            subtitle = RString.settings_trusted_certificates_description,
            onClick = onTrustedCertsClick
        )

        HorizontalDivider()

        SettingsField(title = RString.settings_server, value = uiState.serverUrl)

        SettingsRow(
            title = RString.settings_custom_headers,
            subtitle = RString.settings_custom_headers_description,
            onClick = onCustomHeadersClick
        )

        Text(
            text = stringResource(RString.settings_disconnect_description),
            style = MaterialTheme.typography.bodyMedium
        )

        Button(
            onClick = uiState.onDisconnectClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(RString.settings_disconnect))
        }
    }
}

@Composable
private fun SettingsRow(
    title: StringResource,
    subtitle: StringResource,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = ROW_PADDING)
    ) {
        Text(
            text = stringResource(title),
            style = MaterialTheme.typography.titleMedium
        )

        Text(
            text = stringResource(subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun SettingsField(title: StringResource, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = stringResource(title),
            style = MaterialTheme.typography.titleMedium
        )

        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private val SCREEN_PADDING = 16.dp
private val ITEM_SPACING = 16.dp
private val ROW_PADDING = 8.dp

@PreviewWallosDarkLight
@Composable
private fun SettingsContentPreview() = WallosMobilePreviewTheme {
    SettingsContent(
        uiState = SettingsUiState(serverUrl = "https://wallos.example.com"),
        onInterfaceClick = {},
        onStartDestinationClick = {},
        onAboutClick = {},
        onProfileClick = {},
        onTrustedCertsClick = {},
        onCustomHeadersClick = {}
    )
}
