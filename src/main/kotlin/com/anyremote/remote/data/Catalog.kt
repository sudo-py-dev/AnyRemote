package com.anyremote.remote.data

import com.anyremote.remote.ir.AcProtocol
import com.anyremote.remote.ir.ButtonProtocol
import com.anyremote.remote.ir.ModelCommands
import com.anyremote.remote.ir.RemoteKey
import org.json.JSONArray
import org.json.JSONObject

/** Ids of the device types in remote.json. Saved remotes use them, so they never change. */
object DeviceIds {
    const val TV = 1
    const val SET_TOP_BOX = 2
    const val AC = 3
    const val DVD = 4
    const val FAN = 6
    const val AUDIO = 8
    const val PROJECTOR = 10
    const val CABLE_BOX = 11
    const val STREAMING_BOX = 12
    const val CAMERA = 13
}

sealed interface RemoteProfile {
    data class AirConditioner(val protocol: AcProtocol) : RemoteProfile

    data class Buttons(val commands: ModelCommands, val testKey: RemoteKey) : RemoteProfile
}

data class Brand(
    val id: Int,
    val nameEn: String,
    val category: String,
    val aliases: List<String> = emptyList(),
    val profile: RemoteProfile? = null
)

data class DeviceType(val id: Int, val nameEn: String, val brands: List<Brand>)

/** Everything in remote.json: the devices, their brands, and the options of an air conditioner. */
data class Catalog(val devices: List<DeviceType>, val acOptions: Set<String> = emptySet()) {
    private val normalizedOptions = acOptions.map(::normalize).toSet()

    fun hasAcOption(key: String) = acOptions.isEmpty() || normalize(key) in normalizedOptions

    fun find(id: RemoteId): CatalogRemote? {
        val device = devices.firstOrNull { it.id == id.device } ?: return null
        val brand = device.brands.firstOrNull { it.id == id.brand } ?: return null
        return CatalogRemote(id, device, brand)
    }

    private fun normalize(key: String) = key.lowercase().replace("_", "")
}

/** A device type and a brand, which together make one remote. */
data class CatalogRemote(val id: RemoteId, val device: DeviceType, val brand: Brand) {
    val commands
        get() = (brand.profile as? RemoteProfile.Buttons)?.commands

    val acProtocol
        get() = (brand.profile as? RemoteProfile.AirConditioner)?.protocol ?: AcProtocol.GREE

    /** An air conditioner gets its whole state at once, and not one key. */
    val sendsAcState
        get() = device.id == DeviceIds.AC && commands == null
}

/** Reads remote.json. Throws when the file is broken, so a half catalog is never shown. */
fun parseCatalog(text: String): Catalog {
    val json = JSONObject(text)
    val devices = json.getJSONArray("devices").readList { getJSONObject(it).readDevice() }
    require(devices.distinctBy { it.id }.size == devices.size) { "Duplicate device ID" }
    return Catalog(devices, json.optJSONObject("acOptions")?.keys()?.asSequence()?.toSet().orEmpty())
}

private fun JSONObject.readDevice(): DeviceType {
    val brands = getJSONArray("brands").readList { getJSONObject(it).readBrand() }
    require(brands.distinctBy { it.id }.size == brands.size) { "Duplicate brand ID" }
    return DeviceType(getInt("id"), getString("nameEn"), brands)
}

private fun JSONObject.readBrand() = Brand(
    id = getInt("id"),
    nameEn = getString("nameEn"),
    category = getString("category"),
    aliases = optJSONArray("aliases")?.readList { getString(it) }.orEmpty(),
    profile = optJSONObject("ir")?.readProfile()
)

private fun JSONObject.readProfile(): RemoteProfile {
    val protocolName = getString("protocol")
    val protocol =
        ButtonProtocol.entries.firstOrNull { it.name == protocolName }
            ?: return RemoteProfile.AirConditioner(AcProtocol.valueOf(protocolName))

    val codes = getJSONObject("keys")
    val keys = codes.keys().asSequence().associate { RemoteKey.valueOf(it) to codes.readByte(it) }
    val testKey = RemoteKey.valueOf(optString("testKey", RemoteKey.POWER.name))
    require(testKey in keys) { "Missing test command" }
    val address = readByte("address")
    val secondAddress =
        when (protocol) {
            ButtonProtocol.NEC -> readByte("secondAddress")
            ButtonProtocol.SAMSUNG32 -> address
        }
    return RemoteProfile.Buttons(ModelCommands(address, secondAddress, keys, protocol), testKey)
}

private fun JSONObject.readByte(key: String): Int =
    getInt(key).also { require(it in 0..255) { "Invalid IR byte for $key" } }

internal fun <T> JSONArray.readList(read: JSONArray.(Int) -> T): List<T> = List(length()) { read(it) }
