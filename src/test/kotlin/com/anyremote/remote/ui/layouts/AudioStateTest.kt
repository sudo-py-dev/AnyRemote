package com.anyremote.remote.ui.layouts

import com.anyremote.remote.ir.RemoteKey
import org.junit.Assert.assertEquals
import org.junit.Test

class AudioStateTest {
    @Test fun `power flips only the power`() {
        val on = AudioState(power = true, volume = 7, source = RemoteKey.SOURCE_HDMI)
        assertEquals(on.copy(power = false), on.afterSent(RemoteKey.POWER))
        assertEquals(on, on.copy(power = false).afterSent(RemoteKey.POWER))
    }

    @Test fun `any other key means the receiver is on`() {
        val off = AudioState(power = false, volume = 7)
        assertEquals(off.copy(power = true), off.afterSent(RemoteKey.MUTE))
        assertEquals(off.copy(power = true, volume = 8), off.afterSent(RemoteKey.VOLUME_UP))
        assertEquals(off.copy(power = true, volume = 6), off.afterSent(RemoteKey.VOLUME_DOWN))
    }

    @Test fun `volume stops at both ends`() {
        assertEquals(30, AudioState(volume = 30).afterSent(RemoteKey.VOLUME_UP).volume)
        assertEquals(0, AudioState(volume = 0).afterSent(RemoteKey.VOLUME_DOWN).volume)
    }

    @Test fun `a source key changes the source and turns it on`() {
        val off = AudioState(power = false, source = RemoteKey.SOURCE_BLUETOOTH)
        assertEquals(
            off.copy(power = true, source = RemoteKey.SOURCE_OPTICAL),
            off.afterSent(RemoteKey.SOURCE_OPTICAL)
        )
    }
}
