package com.anyremote.remote

import androidx.lifecycle.Lifecycle
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import kotlinx.serialization.Serializable

@Serializable data object DashboardRoute

@Serializable data object DeviceTypeRoute

@Serializable data class BrandRoute(val deviceId: Int)

@Serializable data class MatchIrRoute(val deviceId: Int, val brandId: Int)

@Serializable data class RemoteRoute(val deviceId: Int, val brandId: Int)

@Serializable data class EditRoute(val deviceId: Int, val brandId: Int)

@Serializable data object SettingsRoute

@Serializable data object WhatsNewRoute

@Serializable data object AboutRoute

/** One place for moving between screens. A second fast press does nothing. */
internal class Navigator(private val controller: NavHostController, private val from: NavBackStackEntry) {
    private val ready
        get() = from.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)

    fun open(route: Any) {
        if (ready) controller.navigate(route) { launchSingleTop = true }
    }

    /** Back from the new screen goes to the first one, and not through adding a remote again. */
    fun finishWith(route: Any) {
        if (ready) controller.navigate(route) { popUpTo(DashboardRoute) }
    }

    fun back() {
        if (ready) controller.popBackStack()
    }
}
