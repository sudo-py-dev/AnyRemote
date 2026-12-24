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
import org.junit.Assert.assertEquals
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
}
