package com.anyremote.remote.ir

enum class ButtonProtocol {
    NEC,
    SAMSUNG32,
}

/** Address bytes and logical button commands loaded from the catalog. */
data class ModelCommands(
    val address: Int,
    val secondAddress: Int,
    val keys: Map<RemoteKey, Int>,
    val protocol: ButtonProtocol = ButtonProtocol.NEC,
) {
    fun pulses(key: RemoteKey): IntArray {
        val command = keys[key] ?: return intArrayOf()
        return when (protocol) {
            ButtonProtocol.NEC ->
                IREncodingEngine.compileGenericNec(address, command, secondAddress)
            ButtonProtocol.SAMSUNG32 -> IREncodingEngine.compileSamsung32(address, command)
        }
    }
}
