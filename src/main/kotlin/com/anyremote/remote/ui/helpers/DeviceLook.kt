package com.anyremote.remote.ui.helpers

import android.content.Context
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.anyremote.remote.R
import com.anyremote.remote.data.CatalogRemote
import com.anyremote.remote.data.DeviceIds
import com.anyremote.remote.data.DeviceType
import com.anyremote.remote.data.RemoteName
import com.anyremote.remote.data.limitCodePoints

/** The name and the icon of each device type. */
private enum class DeviceLook(val id: Int, @StringRes val label: Int, @DrawableRes val icon: Int) {
    TV(DeviceIds.TV, R.string.category_tv, R.drawable.ic_tv),
    SET_TOP_BOX(DeviceIds.SET_TOP_BOX, R.string.category_set_top_box, R.drawable.ic_router),
    AC(DeviceIds.AC, R.string.category_ac, R.drawable.ic_ac_unit),
    DVD(DeviceIds.DVD, R.string.category_dvd_player, R.drawable.ic_dvr),
    FAN(DeviceIds.FAN, R.string.category_fan, R.drawable.ic_wind_power),
    AUDIO(DeviceIds.AUDIO, R.string.category_av_receiver, R.drawable.ic_speaker),
    PROJECTOR(DeviceIds.PROJECTOR, R.string.category_projector, R.drawable.ic_settings_input_hdmi),
    CABLE(DeviceIds.CABLE_BOX, R.string.category_cable_satellite_box, R.drawable.ic_settings_input_antenna),
    STREAMING(DeviceIds.STREAMING_BOX, R.string.category_box, R.drawable.ic_cast),
    CAMERA(DeviceIds.CAMERA, R.string.category_camera, R.drawable.ic_photo_camera)
}

private val DeviceType.look
    get() = DeviceLook.entries.firstOrNull { it.id == id }

val DeviceType.icon: Int
    @DrawableRes get() = look?.icon ?: R.drawable.ic_power

@Composable
fun DeviceType.localizedName(): String = look?.let { stringResource(it.label) } ?: nameEn

private fun DeviceType.localizedName(context: Context) = look?.let { context.getString(it.label) } ?: nameEn

/** The name of a remote until the person gives it one, such as "Samsung TV". */
fun CatalogRemote.defaultName(context: Context): String = context
    .getString(R.string.remote_default_name, brand.nameEn, device.localizedName(context))
    .limitCodePoints(RemoteName.MAX_LENGTH)
