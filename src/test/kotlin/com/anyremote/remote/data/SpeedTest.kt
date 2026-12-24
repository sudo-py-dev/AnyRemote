package com.anyremote.remote.data

import com.anyremote.remote.ui.Samples
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.measureTime
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

/** Far above what is normal, so a slow computer does not fail, but a slow new way does. */
@RunWith(RobolectricTestRunner::class)
class SpeedTest {
    private val text =
        RuntimeEnvironment.getApplication().assets.open("remote.json").bufferedReader().use { it.readText() }

    @Test fun `the catalog opens fast`() {
        repeat(5) { parseCatalog(text) }
        val time = (1..5).map { measureTime { parseCatalog(text) } }.sorted()[2]
        println("SPEED catalog $time")
        assertTrue("$time", time < 300.milliseconds)
    }

    @Test fun `a letter in the search answers fast`() {
        val index = BrandSearchIndex(Samples.catalog.devices.maxBy { it.brands.size })
        repeat(20) { index.search("samsnug") }
        val time = (1..9).map { measureTime { index.search("samsnug") } }.sorted()[4]
        println("SPEED search $time")
        assertTrue("$time", time < 50.milliseconds)
    }
}
