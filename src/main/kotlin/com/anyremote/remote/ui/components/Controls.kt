package com.anyremote.remote.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import com.anyremote.remote.R
import com.anyremote.remote.ui.theme.Corner
import com.anyremote.remote.ui.theme.Size

/*
 * The only place that uses Material's own buttons, chips and fields, so all of them have the same
 * corners.
 */

internal val ControlShape = RoundedCornerShape(Corner.control)

@Composable
fun AppButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    @DrawableRes icon: Int? = null,
    enabled: Boolean = true
) = Button(onClick, modifier.heightIn(min = Size.touchMin), enabled, shape = ControlShape) {
    ButtonContent(text, icon)
}

@Composable
fun AppOutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    @DrawableRes icon: Int? = null,
    enabled: Boolean = true
) = OutlinedButton(onClick, modifier.heightIn(min = Size.touchMin), enabled, shape = ControlShape) {
    ButtonContent(text, icon)
}

@Composable
fun AppTextButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    danger: Boolean = false
) = TextButton(
    onClick,
    modifier.heightIn(min = Size.touchMin),
    enabled,
    shape = ControlShape,
    colors =
        ButtonDefaults.textButtonColors(
            contentColor =
                if (danger) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
        )
) {
    ButtonContent(text, icon = null)
}

@Composable
private fun ButtonContent(text: String, @DrawableRes icon: Int?) {
    if (icon != null) {
        Icon(painterResource(icon), contentDescription = null, Modifier.size(ButtonDefaults.IconSize))
        Spacer(Modifier.width(ButtonDefaults.IconSpacing))
    }
    Text(text, textAlign = TextAlign.Center)
}

@Composable
fun AppChip(text: String, selected: Boolean, onClick: () -> Unit, enabled: Boolean = true) = FilterChip(
    selected,
    onClick,
    label = { Text(text) },
    modifier = Modifier.heightIn(min = Size.touchMin),
    enabled = enabled,
    leadingIcon =
        if (selected) {
            { Icon(painterResource(R.drawable.ic_check), null, Modifier.size(ButtonDefaults.IconSize)) }
        } else {
            null
        },
    shape = ControlShape
)

@Composable
fun AppTextField(
    value: String,
    onChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    hint: String = "",
    isError: Boolean = false,
    keyboard: KeyboardOptions = KeyboardOptions.Default,
    onDone: () -> Unit = {}
) = OutlinedTextField(
    value,
    onChange,
    modifier,
    label = { Text(label) },
    supportingText = { Text(hint) },
    isError = isError,
    singleLine = true,
    keyboardOptions = keyboard,
    keyboardActions = KeyboardActions(onDone = { onDone() }),
    shape = ControlShape
)
