package com.anyremote.remote

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.anyremote.remote.crash.CrashTrail
import com.anyremote.remote.data.Catalog
import com.anyremote.remote.data.RemoteId
import com.anyremote.remote.service.SavedRemotes
import com.anyremote.remote.ui.screens.AboutScreen
import com.anyremote.remote.ui.screens.BrandScreen
import com.anyremote.remote.ui.screens.DashboardScreen
import com.anyremote.remote.ui.screens.DeviceTypeScreen
import com.anyremote.remote.ui.screens.EditRemoteScreen
import com.anyremote.remote.ui.screens.MatchIRScreen
import com.anyremote.remote.ui.screens.RemoteControllerScreen
import com.anyremote.remote.ui.screens.SettingsScreen
import com.anyremote.remote.ui.screens.WhatsNewScreen
import com.anyremote.remote.ui.theme.Motion

/** [open] is a remote from a shortcut or the widget. Another app can send any id, so it is checked. */
@Composable
fun AppNavigation(catalog: Catalog, open: RemoteId?, onOpened: () -> Unit) {
    val controller = rememberNavController()
    val context = LocalContext.current
    val forward = if (LocalLayoutDirection.current == LayoutDirection.Ltr) 1 else -1

    NavHost(
        controller,
        startDestination = DashboardRoute,
        enterTransition = { enter(forward) },
        exitTransition = { exit(-forward) },
        popEnterTransition = { enter(-forward) },
        popExitTransition = { exit(forward) }
    ) {
        dashboard(controller, catalog)
        addRemote(controller, catalog)
        remotes(controller, catalog)
        settings(controller, catalog)
    }

    LaunchedEffect(open) {
        val id = open ?: return@LaunchedEffect
        if (SavedRemotes.isSaved(context, id) && catalog.find(id) != null) {
            controller.navigate(RemoteRoute(id.device, id.brand)) {
                popUpTo(DashboardRoute)
                launchSingleTop = true
            }
        } else {
            controller.popBackStack(DashboardRoute, inclusive = false)
        }
        onOpened()
    }
}

private const val SLIDE_PART = 10

private fun enter(direction: Int): EnterTransition =
    fadeIn(tween(Motion.SCREEN_MS)) + slideInHorizontally(tween(Motion.SCREEN_MS)) { direction * it / SLIDE_PART }

private fun exit(direction: Int): ExitTransition =
    fadeOut(tween(Motion.SMALL_MS)) + slideOutHorizontally(tween(Motion.SCREEN_MS)) { direction * it / SLIDE_PART }

private fun NavGraphBuilder.dashboard(controller: NavHostController, catalog: Catalog) =
    composable<DashboardRoute> { entry ->
        NoteScreen("dashboard")
        val navigator = remember(entry) { Navigator(controller, entry) }
        DashboardScreen(
            catalog,
            onAdd = { navigator.open(DeviceTypeRoute) },
            onOpen = { navigator.open(RemoteRoute(it.device, it.brand)) },
            onRename = { navigator.open(EditRoute(it.device, it.brand)) },
            onSettings = { navigator.open(SettingsRoute) }
        )
    }

private fun NavGraphBuilder.addRemote(controller: NavHostController, catalog: Catalog) {
    composable<DeviceTypeRoute> { entry ->
        NoteScreen("device type")
        val navigator = remember(entry) { Navigator(controller, entry) }
        DeviceTypeScreen(catalog.devices, onPick = { navigator.open(BrandRoute(it.id)) }, onBack = navigator::back)
    }
    composable<BrandRoute> { entry ->
        NoteScreen("brand")
        val navigator = remember(entry) { Navigator(controller, entry) }
        val device = catalog.devices.firstOrNull { it.id == entry.toRoute<BrandRoute>().deviceId }
        if (device != null) {
            BrandScreen(device, onPick = { navigator.open(MatchIrRoute(device.id, it.id)) }, onBack = navigator::back)
        } else {
            GoBack(navigator)
        }
    }
    composable<MatchIrRoute> { entry ->
        NoteScreen("set up remote")
        val navigator = remember(entry) { Navigator(controller, entry) }
        val route = entry.toRoute<MatchIrRoute>()
        val remote = catalog.find(RemoteId(route.deviceId, route.brandId))
        if (remote != null) {
            MatchIRScreen(
                remote,
                // Saved under its default name. Renaming waits in the remote's menu.
                onSaved = { navigator.finishWith(RemoteRoute(route.deviceId, route.brandId)) },
                onBack = navigator::back
            )
        } else {
            GoBack(navigator)
        }
    }
}

private fun NavGraphBuilder.remotes(controller: NavHostController, catalog: Catalog) {
    composable<RemoteRoute> { entry ->
        NoteScreen("remote")
        val navigator = remember(entry) { Navigator(controller, entry) }
        val route = entry.toRoute<RemoteRoute>()
        val remote = catalog.find(RemoteId(route.deviceId, route.brandId))
        if (remote != null) {
            RemoteControllerScreen(
                catalog,
                remote,
                onRename = { navigator.open(EditRoute(route.deviceId, route.brandId)) },
                onBack = navigator::back
            )
        } else {
            GoBack(navigator)
        }
    }
    composable<EditRoute> { entry ->
        NoteScreen("edit remote")
        val navigator = remember(entry) { Navigator(controller, entry) }
        val route = entry.toRoute<EditRoute>()
        val remote = catalog.find(RemoteId(route.deviceId, route.brandId))
        if (remote != null) EditRemoteScreen(remote, navigator::back) else GoBack(navigator)
    }
}

private fun NavGraphBuilder.settings(controller: NavHostController, catalog: Catalog) {
    composable<SettingsRoute> { entry ->
        NoteScreen("settings")
        val navigator = remember(entry) { Navigator(controller, entry) }
        SettingsScreen(
            catalog,
            onWhatsNew = { navigator.open(WhatsNewRoute) },
            onAbout = { navigator.open(AboutRoute) },
            onBack = navigator::back
        )
    }
    composable<WhatsNewRoute> { entry ->
        NoteScreen("what is new")
        WhatsNewScreen(remember(entry) { Navigator(controller, entry) }::back)
    }
    composable<AboutRoute> { entry ->
        NoteScreen("about")
        AboutScreen(remember(entry) { Navigator(controller, entry) }::back)
    }
}

/** For the crash report: where it happened. */
@Composable
private fun NoteScreen(name: String) = LaunchedEffect(name) { CrashTrail.screen = name }

/** The remote is not in the catalog any more. */
@Composable
private fun GoBack(navigator: Navigator) = LaunchedEffect(Unit) { navigator.back() }
