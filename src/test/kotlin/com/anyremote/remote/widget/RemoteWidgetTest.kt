package com.anyremote.remote.widget

import android.view.View
import android.widget.FrameLayout
import android.widget.TextView
import com.anyremote.remote.R
import com.anyremote.remote.data.Brand
import com.anyremote.remote.data.CatalogRemote
import com.anyremote.remote.data.DeviceIds
import com.anyremote.remote.data.DeviceType
import com.anyremote.remote.data.RemoteId
import com.anyremote.remote.ir.RemoteKey
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class RemoteWidgetTest {
    private val context = RuntimeEnvironment.getApplication()

    private fun draw(remote: CatalogRemote?, name: String?): View =
        RemoteWidgetProvider.views(context, remote, name).apply(context, FrameLayout(context))

    private fun remote(device: Int, name: String): CatalogRemote {
        val brand = Brand(1, "Sony", "popular")
        return CatalogRemote(RemoteId(device, 1), DeviceType(device, name, listOf(brand)), brand)
    }

    private fun View.shown(id: Int) = findViewById<View>(id).visibility == View.VISIBLE

    private fun View.text(id: Int) = findViewById<TextView>(id).text.toString()

    @Test fun `without a remote it only offers to add one`() {
        val widget = draw(null, null)
        assertEquals("No remotes yet", widget.text(R.id.widget_name))
        assertEquals("Add remote", widget.text(R.id.btn_widget_open))
        assertEquals(listOf(false, false), listOf(R.id.btn_widget_power, R.id.btn_widget_up).map { widget.shown(it) })
    }

    @Test fun `it shows only the keys the remote has`() {
        val tv = draw(remote(DeviceIds.TV, "TV"), "Living room")
        assertEquals("Living room", tv.text(R.id.widget_name))
        assertEquals(listOf(true, true), listOf(R.id.btn_widget_power, R.id.btn_widget_up).map { tv.shown(it) })
        val ac = draw(remote(DeviceIds.AC, "AC"), null)
        assertEquals("Sony AC", ac.text(R.id.widget_name))
        assertEquals(listOf(true, false), listOf(R.id.btn_widget_power, R.id.btn_widget_up).map { ac.shown(it) })
    }

    @Test fun `a press carries the remote and the key it was drawn for`() {
        val tv = remote(DeviceIds.TV, "TV")
        val up = RemoteWidgetProvider.pressIntent(context, tv, RemoteKey.VOLUME_UP)
        assertEquals(WidgetPress(tv.id, RemoteKey.VOLUME_UP), widgetPress(up))
        val power = RemoteWidgetProvider.pressIntent(context, tv, RemoteKey.POWER)
        assertEquals(WidgetPress(tv.id, RemoteKey.POWER), widgetPress(power))
        // Each remote and key is its own press, so a stale widget keeps its own target.
        assertTrue(up.data != power.data)
        val other = RemoteWidgetProvider.pressIntent(context, remote(DeviceIds.AC, "AC"), RemoteKey.POWER)
        assertTrue(power.data != other.data)
    }

    @Test fun `a press without its remote and key, or with them crossed, is no press`() {
        val tv = remote(DeviceIds.TV, "TV")
        val bare = RemoteWidgetProvider.pressIntent(context, tv, RemoteKey.POWER).apply { replaceExtras(null) }
        assertNull(widgetPress(bare))
        val crossed = RemoteWidgetProvider.pressIntent(context, tv, RemoteKey.POWER)
            .setAction(WidgetActionReceiver.ACTION_UP)
        assertNull(widgetPress(crossed))
    }

    @Test fun `volume up can never toggle an air conditioner`() {
        val ac = remote(DeviceIds.AC, "AC")
        assertFalse(widgetPressAllowed(ac, RemoteKey.VOLUME_UP, saved = true))
        assertTrue(widgetPressAllowed(ac, RemoteKey.POWER, saved = true))
    }

    @Test fun `a press on a removed remote, or a key it does not have, does nothing`() {
        val tv = remote(DeviceIds.TV, "TV")
        assertFalse(widgetPressAllowed(tv, RemoteKey.POWER, saved = false))
        assertFalse(widgetPressAllowed(tv, RemoteKey.VOLUME_UP, saved = false))
        assertTrue(widgetPressAllowed(tv, RemoteKey.VOLUME_UP, saved = true))
        val camera = remote(DeviceIds.CAMERA, "Camera")
        assertFalse(widgetPressAllowed(camera, RemoteKey.POWER, saved = true))
        assertFalse(widgetPressAllowed(camera, RemoteKey.VOLUME_UP, saved = true))
        assertFalse(widgetPressAllowed(tv, RemoteKey.MUTE, saved = true))
    }
}
