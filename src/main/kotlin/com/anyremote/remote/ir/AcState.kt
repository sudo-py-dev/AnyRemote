package com.anyremote.remote.ir

/** Full Gree AC state; every key press sends the whole state, so it lives in one value. */
data class AcState(
    val power: Boolean = true,
    val temp: Int = 24,
    val mode: String = "MC",
    val speed: String = "SA",
    val swing: Boolean = true,
    /** Fixed vane position 1..5, or 0 when none was chosen. Ignored while [swing] is on. */
    val swingPosition: Int = 0,
    val turbo: Boolean = false,
    val light: Boolean = true,
    val eco: Boolean = false,
    val swingH: Boolean = false,
    val tempDisplay: Boolean = false
) {
    fun toBytes(): ByteArray = IREncodingEngine.greeState(
        power = power,
        temp = temp,
        mode = mode,
        fanSpeed = speed,
        swing = swing,
        swingPosition = swingPosition,
        turbo = turbo,
        light = light,
        eco = eco,
        swingH = swingH,
        tempDisplay = tempDisplay
    )

    fun toPulses(protocol: AcProtocol = AcProtocol.GREE): IntArray = when (protocol) {
        AcProtocol.GREE -> IREncodingEngine.encodeGree(toBytes())
        AcProtocol.ELECTRA -> electraPulses()
        AcProtocol.AMCOR -> amcorPulses()
    }

    /** One line of text, for saving. [parse] reads it back. */
    fun toText(): String =
        listOf(power, temp, mode, speed, swing, swingPosition, turbo, light, eco, swingH, tempDisplay)
            .joinToString(",")

    companion object {
        val MODES = listOf("MC", "MH", "MD", "MV", "MA")
        val SPEEDS = listOf("SA", "SL", "SM", "SH")
        private val TEMPERATURES = AcProtocol.entries.minOf { it.minTemp }..AcProtocol.entries.maxOf { it.maxTemp }
        private const val PARTS = 11

        /** Null when the text is not a state this app wrote. */
        fun parse(text: String): AcState? {
            val parts = text.split(",")
            if (parts.size != PARTS || parts[2] !in MODES || parts[3] !in SPEEDS) return null
            val temp = parts[1].toIntOrNull()?.takeIf { it in TEMPERATURES } ?: return null
            val swingPosition = parts[5].toIntOrNull()?.takeIf { it in 0..5 } ?: return null
            val switches = listOf(0, 4, 6, 7, 8, 9, 10).associateWith { parts[it].toBooleanStrictOrNull() }
            fun on(part: Int) = switches[part] ?: throw IllegalArgumentException("Bad switch")
            return try {
                AcState(
                    power = on(0),
                    temp = temp,
                    mode = parts[2],
                    speed = parts[3],
                    swing = on(4),
                    swingPosition = swingPosition,
                    turbo = on(6),
                    light = on(7),
                    eco = on(8),
                    swingH = on(9),
                    tempDisplay = on(10)
                )
            } catch (_: IllegalArgumentException) {
                null
            }
        }
    }
}
