package com.grappim.wallosmobile.composeapp

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.grappim.kit.navigation.Navigator
import com.grappim.kit.storage.NetworkMonitor
import com.grappim.kit.uikit.NativeText
import com.grappim.kit.uikit.asString
import com.grappim.kit.uikit.widgets.drawer.DrawerWidget
import com.grappim.kit.uikit.widgets.topbar.LocalTopBarConfig
import com.grappim.kit.uikit.widgets.topbar.TopBar
import com.grappim.kit.uikit.widgets.topbar.TopBarController
import com.grappim.wallosmobile.composeapp.nav.DrawerDestination
import com.grappim.wallosmobile.composeapp.nav.DrawerItemsBuilder
import com.grappim.wallosmobile.composeapp.nav.FabConfig
import com.grappim.wallosmobile.composeapp.nav.MainNavHost
import com.grappim.wallosmobile.strings.RString
import com.grappim.wallosmobile.strings.generated.resources.app_name
import com.grappim.wallosmobile.strings.generated.resources.uikit_back_content_description
import com.grappim.wallosmobile.strings.generated.resources.uikit_menu_content_description
import com.grappim.wallosmobile.uikit.widgets.network.LocalIsOffline
import com.grappim.wallosmobile.uikit.widgets.snackbar.LocalSnackbarHostController
import com.grappim.wallosmobile.uikit.widgets.snackbar.SnackbarHostController
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject

/**
 * The shell every screen renders inside: drawer, top app bar, and the nav display.
 */
@Composable
fun AuthenticatedMainScreen(
    appState: MainAppState,
    modifier: Modifier = Modifier,
    drawerItemsBuilder: DrawerItemsBuilder = koinInject(),
    networkMonitor: NetworkMonitor = koinInject(),
    snackbarHostController: SnackbarHostController = remember { SnackbarHostController() }
) {
    val navigator = remember(appState) { Navigator(appState.navigationState) }
    val topBarController = remember { TopBarController() }
    val drawerItems = remember(drawerItemsBuilder) { drawerItemsBuilder.build() }

    /*
     * A `StateFlow`, so this reads its current value in the *first* composition. Anything that
     * arrives a pass later would push `MainNavHost` down with it, and `rememberNavBackStack`
     * consumes its restored state only in the first pass (§5.5) — the same trap `WallosAppContent`
     * seeds `lastKnownConnected` to avoid.
     */
    val isOnline by networkMonitor.isOnline.collectAsState()

    CompositionLocalProvider(
        LocalTopBarConfig provides topBarController,
        LocalIsOffline provides !isOnline,
        LocalSnackbarHostController provides snackbarHostController
    ) {
        DrawerWidget(
            modifier = modifier,
            drawerItems = drawerItems,
            currentTopLevelDestination = appState.currentDrawerDestination,
            drawerState = appState.drawerState,
            headerTitle = NativeText.Resource(RString.app_name),
            onDrawerItemClick = { destination: DrawerDestination ->
                appState.coroutineScope.launch {
                    appState.drawerState.close()
                }
                navigator.navigate(destination.route)
            },
            gesturesEnabled = appState.drawerGesturesEnabled
        ) {
            MainScaffold(
                appState = appState,
                navigator = navigator,
                topBarController = topBarController,
                snackbarHostController = snackbarHostController
            )
        }
    }
}

@Composable
private fun MainScaffold(
    appState: MainAppState,
    navigator: Navigator,
    topBarController: TopBarController,
    snackbarHostController: SnackbarHostController,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.imePadding(),
        topBar = {
            /*
             * Always laid out, even before a screen's `LaunchedEffect` has set its config: a bar
             * that appears one frame late makes the first frame after a recreation taller, and a
             * restored `verticalScroll` is clamped to that frame's smaller `maxValue` (plan §5.4).
             */
            TopBar(
                isVisible = true,
                drawerState = appState.drawerState,
                topBarConfig = topBarController.config,
                defaultGoBack = { navigator.goBack() },
                backContentDescription = stringResource(RString.uikit_back_content_description),
                menuContentDescription = stringResource(RString.uikit_menu_content_description)
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostController.hostState) },
        floatingActionButton = {
            // Navigating to the editor is not itself a write — the offline gate belongs on that
            // screen's Save button, not here, the same reasoning `SubscriptionsScreen`'s Filter
            // action never needed one.
            when (val fabConfig = appState.currentRouteConfig.fabConfig) {
                is FabConfig.Standard -> FloatingActionButton(onClick = { navigator.navigate(fabConfig.navigateTo) }) {
                    Icon(imageVector = fabConfig.icon, contentDescription = fabConfig.contentDescription.asString())
                }

                FabConfig.None -> Unit
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            LocalNetworkBanner()
            MainNavHost(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                navigationState = appState.navigationState,
                navigator = navigator
            )
        }

        /**
         * Composed *after* [MainNavHost] deliberately: of several enabled back handlers the one
         * composed last wins, and composing this first leaves back navigating the stack with the
         * drawer still open. `isAnimationRunning` covers the drawer that looks open but isn't yet.
         */
        NavigationBackHandler(
            state = rememberNavigationEventState(NavigationEventInfo.None),
            isBackEnabled = appState.drawerState.isOpen || appState.drawerState.isAnimationRunning,
            onBackCompleted = {
                appState.coroutineScope.launch {
                    appState.drawerState.close()
                }
            }
        )
    }
}
