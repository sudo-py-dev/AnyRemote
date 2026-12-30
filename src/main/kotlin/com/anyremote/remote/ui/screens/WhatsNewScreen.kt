package com.anyremote.remote.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextDirection
import com.anyremote.remote.R
import com.anyremote.remote.ui.components.AppButton
import com.anyremote.remote.ui.components.BackTopBar
import com.anyremote.remote.ui.components.LateLoading
import com.anyremote.remote.ui.components.Message
import com.anyremote.remote.ui.theme.Size
import com.anyremote.remote.ui.theme.Space
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class VersionNotes(val version: String, val points: List<String>)

/** Reads CHANGELOG.md, which the build puts in the app. Lines that go on are joined to their point. */
internal fun readChangelog(text: String): List<VersionNotes> = text.split(Regex("(?m)^## ")).drop(1).map { part ->
    val lines = part.lines()
    val points =
        lines.drop(1).joinToString("\n").split(Regex("(?m)^- ")).drop(1).map {
            it.trim().replace(Regex("\\s+"), " ")
        }
    VersionNotes(lines.first().trim(), points)
}

@Composable
fun WhatsNewScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val (attempt, setAttempt) = rememberSaveable { mutableIntStateOf(0) }
    val notes by
        produceState<List<VersionNotes>?>(null, attempt) {
            value = null
            value =
                withContext(Dispatchers.IO) {
                    try {
                        readChangelog(context.assets.open("CHANGELOG.md").bufferedReader().use { it.readText() })
                    } catch (_: IOException) {
                        emptyList()
                    }
                }
        }
    WhatsNewContent(notes, onRetry = { setAttempt(attempt + 1) }, onBack)
}

@Composable
internal fun WhatsNewContent(notes: List<VersionNotes>?, onRetry: () -> Unit, onBack: () -> Unit) =
    Scaffold(topBar = { BackTopBar(stringResource(R.string.whats_new), onBack) }) { edges ->
        Box(Modifier.fillMaxSize().padding(edges), Alignment.TopCenter) {
            when {
                notes == null -> LateLoading(Modifier.align(Alignment.Center))

                notes.isEmpty() ->
                    Message(R.drawable.ic_error, stringResource(R.string.something_wrong)) {
                        AppButton(stringResource(R.string.try_again), onRetry)
                    }

                else ->
                    LazyColumn(
                        Modifier.widthIn(max = Size.contentMax).fillMaxSize(),
                        contentPadding = PaddingValues(Space.l),
                        verticalArrangement = Arrangement.spacedBy(Space.m)
                    ) {
                        items(notes, key = { it.version }) { VersionCard(it) }
                    }
            }
        }
    }

@Composable
private fun VersionCard(notes: VersionNotes) =
    Surface(Modifier.fillMaxWidth(), MaterialTheme.shapes.large, MaterialTheme.colorScheme.surfaceContainer) {
        Column(Modifier.padding(Space.l), Arrangement.spacedBy(Space.s)) {
            Text(
                stringResource(R.string.update_version, notes.version),
                Modifier.semantics { heading() },
                style = MaterialTheme.typography.titleMedium
            )
            notes.points.forEach { point ->
                Text(
                    "• $point",
                    Modifier.fillMaxWidth(),
                    // The notes are in English, so they read from left to right in every language.
                    style = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Content)
                )
            }
        }
    }
