package com.anyremote.remote.ir

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AcStateTest {
    @Test fun `a saved state comes back the same`() {
        val state =
            AcState(power = false, temp = 17, mode = "MD", speed = "SL", swing = false, swingPosition = 4, eco = true)
        assertEquals(state, AcState.parse(state.toText()))
    }

    @Test fun `a broken state is no state`() {
        val good = AcState().toText()
        listOf(
            "",
            "true",
            "$good,true",
            good.replace("24", "99"),
            good.replace("MC", "??"),
            good.replace("true", "yes")
        )
            .forEach { assertNull(it, AcState.parse(it)) }
    }
}
