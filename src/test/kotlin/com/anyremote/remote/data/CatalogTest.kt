package com.anyremote.remote.data

import com.anyremote.remote.ir.IrCodebook
import com.anyremote.remote.service.RemoteSignals
import org.json.JSONException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class CatalogTest {
    private val catalog =
        parseCatalog(
            RuntimeEnvironment.getApplication().assets.open("remote.json").bufferedReader().use { it.readText() }
        )

    @Test fun `every remote in the app has a signal to test it with`() {
        catalog.devices.forEach { device ->
            device.brands.forEach { brand ->
                val remote = requireNotNull(catalog.find(RemoteId(device.id, brand.id)))
                if (remote.sendsAcState) return@forEach
                val key = RemoteSignals.testKey(remote)
                val pulses = remote.commands?.pulses(key) ?: IrCodebook.pulses(device.id, 1, key)
                assertTrue("${device.nameEn} ${brand.nameEn}", pulses.isNotEmpty())
            }
        }
    }

    @Test fun `ids of remotes that people saved never change`() {
        assertEquals("TV", catalog.devices.first { it.id == DeviceIds.TV }.nameEn)
        assertNotNull(catalog.find(RemoteId(DeviceIds.AC, 661)))
        assertNull(catalog.find(RemoteId(-1, 5)))
        assertNull(catalog.find(RemoteId(DeviceIds.TV, 999_999)))
    }

    @Test fun `a broken catalog is an error and not an empty list`() {
        listOf("", "{", "{}", "{\"devices\": [{}]}").forEach { text ->
            assertThrows(JSONException::class.java) { parseCatalog(text) }
        }
        val brand = "{\"id\": 1, \"nameEn\": \"A\", \"category\": \"normal\"}"
        assertThrows(IllegalArgumentException::class.java) {
            parseCatalog("{\"devices\": [{\"id\": 1, \"nameEn\": \"TV\", \"brands\": [$brand, $brand]}]}")
        }
    }

    @Test fun `the id of a remote is written as older versions wrote it`() {
        assertEquals("3_12", RemoteId(3, 12).toString())
        assertEquals(RemoteId(3, 12), RemoteId.parse("3_12"))
        listOf("", "3", "3_", "a_b", "1_2_3").forEach { assertNull(it, RemoteId.parse(it)) }
    }
}
