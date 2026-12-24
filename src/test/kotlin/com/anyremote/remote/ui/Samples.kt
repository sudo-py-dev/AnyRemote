package com.anyremote.remote.ui

import com.anyremote.remote.data.Catalog
import com.anyremote.remote.data.CatalogRemote
import com.anyremote.remote.data.DeviceIds
import com.anyremote.remote.data.RemoteId
import com.anyremote.remote.data.parseCatalog
import com.anyremote.remote.ui.screens.HomeRemote
import org.robolectric.RuntimeEnvironment

/** The real catalog, read once, and a few remotes from it for pictures and tests. */
object Samples {
    val catalog: Catalog by lazy {
        val assets = RuntimeEnvironment.getApplication().assets
        parseCatalog(assets.open("remote.json").bufferedReader().use { it.readText() })
    }

    fun remote(device: Int, name: String): CatalogRemote {
        val brand = catalog.devices.first { it.id == device }.brands.first { it.nameEn == name }
        return requireNotNull(catalog.find(RemoteId(device, brand.id)))
    }

    /** The first remote of a device type with, or without, codes of its own. */
    fun first(device: Int, ownCodes: Boolean = false): CatalogRemote = catalog.devices
        .first { it.id == device }
        .brands
        .mapNotNull { catalog.find(RemoteId(device, it.id)) }
        .first { (it.commands != null) == ownCodes }

    val home: List<HomeRemote>
        get() =
            listOf(
                HomeRemote(first(DeviceIds.TV), "Living room TV"),
                HomeRemote(first(DeviceIds.AC), "מזגן Electra סלון"),
                HomeRemote(first(DeviceIds.FAN), "Bedroom fan with a very long name"),
                HomeRemote(first(DeviceIds.AUDIO), "Speakers")
            )
}
