package com.anyremote.remote.data

/** The remote for one brand of one device type. Its text form is what older versions saved too. */
data class RemoteId(val device: Int, val brand: Int) {
    override fun toString() = "${device}_$brand"

    companion object {
        fun parse(text: String): RemoteId? {
            val parts = text.split("_")
            if (parts.size != 2) return null
            val device = parts[0].toIntOrNull() ?: return null
            val brand = parts[1].toIntOrNull() ?: return null
            return RemoteId(device, brand)
        }
    }
}
