package com.anyremote.remote.ui.screens

import com.anyremote.remote.data.Brand
import com.anyremote.remote.data.CatalogRemote
import com.anyremote.remote.data.DeviceIds
import com.anyremote.remote.data.DeviceType
import com.anyremote.remote.data.RemoteId
import com.anyremote.remote.data.RemoteProfile
import com.anyremote.remote.ir.AcProtocol
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MatchTest {
    private fun remote(device: Int, profile: RemoteProfile? = null) = CatalogRemote(
        RemoteId(device, 1),
        DeviceType(device, "Device", emptyList()),
        Brand(1, "Brand", "brand", profile = profile)
    )

    @Test fun `no moves to the next generic code set`() {
        assertEquals(2, afterNo(codeset = 1, codesets = 4, generic = true))
        assertEquals(4, afterNo(codeset = 3, codesets = 4, generic = true))
    }

    @Test fun `no on the last generic code set ends instead of wrapping`() {
        assertNull(afterNo(codeset = 4, codesets = 4, generic = true))
        assertNull(afterNo(codeset = 1, codesets = 1, generic = true))
    }

    @Test fun `no on a remote with its own codes tries the same set again`() {
        assertEquals(1, afterNo(codeset = 1, codesets = 1, generic = false))
    }

    @Test fun `the generic note shows for a generic air conditioner too`() {
        val genericAc = remote(DeviceIds.AC)
        assertEquals(1, codesets(genericAc))
        assertTrue(showsGenericNote(genericAc))
        assertTrue(showsGenericNote(remote(DeviceIds.TV)))
    }

    @Test fun `the generic note hides when the brand has its own codes`() {
        val own = RemoteProfile.AirConditioner(AcProtocol.GREE)
        assertFalse(showsGenericNote(remote(DeviceIds.AC, own)))
        assertFalse(showsGenericNote(remote(DeviceIds.TV, own)))
    }
}
