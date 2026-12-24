package com.anyremote.remote.ui.screens

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import com.anyremote.remote.R
import com.anyremote.remote.ui.components.ControlShape
import com.anyremote.remote.ui.theme.Size
import com.anyremote.remote.ui.theme.Space

@Composable
internal fun SearchField(text: String, onChange: (String) -> Unit, onSearch: () -> Unit) = OutlinedTextField(
    text,
    onChange,
    Modifier
        .widthIn(max = Size.contentMax)
        .fillMaxWidth()
        .padding(horizontal = Space.l, vertical = Space.s),
    label = {
        Text(stringResource(R.string.search_placeholder), maxLines = 1, overflow = TextOverflow.Ellipsis)
    },
    leadingIcon = { Icon(painterResource(R.drawable.ic_search), contentDescription = null) },
    trailingIcon =
        if (text.isEmpty()) {
            null
        } else {
            {
                IconButton({ onChange("") }) {
                    Icon(painterResource(R.drawable.ic_close), stringResource(R.string.clear_search))
                }
            }
        },
    singleLine = true,
    shape = ControlShape,
    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
    keyboardActions = KeyboardActions(onSearch = { onSearch() })
)
