package com.anyremote.remote.ui

import android.graphics.Bitmap
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import com.anyremote.remote.CatalogStates
import com.anyremote.remote.R
import com.anyremote.remote.crash.CrashReport
import com.anyremote.remote.crash.CrashScreen
import com.anyremote.remote.data.Backup
import com.anyremote.remote.data.CatalogState
import com.anyremote.remote.data.DeviceIds
import com.anyremote.remote.data.RemoteId
import com.anyremote.remote.data.SavedRemote
import com.anyremote.remote.ir.AcProtocol
import com.anyremote.remote.ir.AcState
import com.anyremote.remote.ui.layouts.AcLayout
import com.anyremote.remote.ui.screens.AboutContent
import com.anyremote.remote.ui.screens.AnswerSheet
import com.anyremote.remote.ui.screens.BrandScreen
import com.anyremote.remote.ui.screens.DeviceTypeScreen
import com.anyremote.remote.ui.screens.DiscardDialog
import com.anyremote.remote.ui.screens.EditRemoteForm
import com.anyremote.remote.ui.screens.HomeContent
import com.anyremote.remote.ui.screens.HomeRemote
import com.anyremote.remote.ui.screens.ImportDialog
import com.anyremote.remote.ui.screens.KeysPage
import com.anyremote.remote.ui.screens.LanguageDialog
import com.anyremote.remote.ui.screens.MatchContent
import com.anyremote.remote.ui.screens.MatchState
import com.anyremote.remote.ui.screens.NoEmitterCard
import com.anyremote.remote.ui.screens.RemoteOptionsSheet
import com.anyremote.remote.ui.screens.RemoteTopBar
import com.anyremote.remote.ui.screens.SettingsScreen
import com.anyremote.remote.ui.screens.TileHelpDialog
import com.anyremote.remote.ui.screens.UpdateCard
import com.anyremote.remote.ui.screens.WhatsNewContent
import com.anyremote.remote.ui.screens.readChangelog
import com.anyremote.remote.ui.theme.AnyRemoteTheme
import com.anyremote.remote.update.Release
import java.io.File
import java.time.Instant
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.ParameterizedRobolectricTestRunner.Parameters
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.GraphicsMode

@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class PicturesTest(private val look: Look) {
    @get:Rule val compose = createComposeRule()

    private val snackbar = SnackbarHostState()

    @Test fun home() = draw("home") { Home(Samples.home) }

    @Test fun homeEmpty() = draw("home-empty") { Home(emptyList()) }

    @Test fun homeCards() = draw("home-cards") {
        Home(Samples.home) {
            NoEmitterCard {}
            UpdateCard(Release("0.0.9", "Remotes can be saved in a file and brought back"), {}, {})
        }
    }

    @Test fun options() = draw("options") {
        RemoteOptionsSheet(Samples.home[1].copy(name = "מזגן Electra סלון"), {}, {}, {}, {})
    }

    @Test fun catalogFailed() = draw("catalog-failed") { CatalogStates(CatalogState.Failed, {}) {} }

    @Test fun deviceTypes() = draw("device-types") { DeviceTypeScreen(Samples.catalog.devices, {}, {}) }

    @Test fun brands() = draw("brands") { BrandScreen(Samples.catalog.devices.first(), {}, {}) }

    @Test fun setUp() = draw("set-up") {
        MatchContent(Samples.first(DeviceIds.TV), MatchState(2, 4), snackbar, {}, {}, {}, {})
    }

    @Test fun answer() = draw("answer") { AnswerSheet("Samsung", R.string.no_try_next, {}, {}, {}) }

    @Test fun setUpNone() = draw("set-up-none") {
        MatchContent(Samples.first(DeviceIds.TV), MatchState(4, 4, exhausted = true), snackbar, {}, {}, {}, {})
    }

    @Test fun edit() = draw("edit") { EditRemoteForm("Living room TV", "Samsung TV", {}, {}) }

    @Test fun discard() = draw("discard") { DiscardDialog({}, {}) }

    @Test fun ac() = draw("ac") { Ac(AcState()) }

    @Test fun acOff() = draw("ac-off") { Ac(AcState(power = false)) }

    @Test fun acAmcor() = draw("ac-amcor") { Ac(AcState(mode = "MH", speed = "SM"), AcProtocol.AMCOR) }

    @Test fun tv() = draw("tv") { Keys(DeviceIds.TV, "Living room TV") }

    @Test fun tvModel() = draw("tv-model") { Keys(DeviceIds.TV, "Bedroom TV", ownCodes = true) }

    @Test fun fan() = draw("fan") { Keys(DeviceIds.FAN, "Bedroom fan") }

    @Test fun audio() = draw("audio") { Keys(DeviceIds.AUDIO, "Speakers") }

    @Test fun projector() = draw("projector") { Keys(DeviceIds.PROJECTOR, "Projector") }

    @Test fun camera() = draw("camera") { Keys(DeviceIds.CAMERA, "Camera") }

    @Test fun settings() = draw("settings") { SettingsScreen(Samples.catalog, {}, {}, {}) }

    @Test fun language() = draw("language") { LanguageDialog("iw", {}, {}) }

    @Test fun tileHelp() = draw("tile-help") { TileHelpDialog {} }

    @Test fun import() {
        val remotes = (1..12).map { SavedRemote(RemoteId(1, it)) }
        draw("import") { ImportDialog(Backup(Instant.parse("2026-12-24T10:00:00Z"), remotes), {}, {}) }
    }

    @Test fun about() = draw("about") { AboutContent(hasReport = false, snackbar, {}, {}, {}) }

    @Test fun whatsNew() {
        val notes = readChangelog(File("CHANGELOG.md").readText())
        draw("whats-new") { WhatsNewContent(notes, {}) {} }
    }

    @Test fun whatsNewError() = draw("whats-new-error") { WhatsNewContent(emptyList(), {}) {} }

    @Test fun crash() {
        val report = CrashReport.format("0.0.9 (9), github", "16 (API 36)", "Google Pixel 9", IllegalStateException())
        draw("crash") { CrashScreen(report, crashed = true, snackbar, {}, {}, {}) }
    }

    @Composable
    private fun Home(remotes: List<HomeRemote>, notice: @Composable () -> Unit = {}) =
        HomeContent(remotes, notice, snackbar, {}, {}, {}, {})

    @Composable
    private fun Ac(state: AcState, protocol: AcProtocol = AcProtocol.GREE) = Scaffold(
        topBar = { RemoteTopBar("Tadiran AC", isSaved = true, {}, {}, {}, {}) }
    ) { edges ->
        AcLayout(
            state,
            {},
            Modifier.fillMaxSize().padding(edges),
            protocol,
            Samples.catalog::hasAcOption
        )
    }

    @Composable
    private fun Keys(device: Int, name: String, ownCodes: Boolean = false) =
        Scaffold(topBar = { RemoteTopBar(name, isSaved = true, {}, {}, {}, {}) }) { edges ->
            KeysPage(Samples.first(device, ownCodes), Modifier.padding(edges)) { true }
        }

    private fun draw(name: String, screen: @Composable () -> Unit) {
        RuntimeEnvironment.setQualifiers(look.phone)
        RuntimeEnvironment.setFontScale(look.text)
        // why: a cursor or a loading sign never stops, and the test would wait forever
        compose.mainClock.autoAdvance = false
        compose.setContent { AnyRemoteTheme(look.dark) { Surface { screen() } } }
        compose.mainClock.advanceTimeBy(1_000) // opening animations are over
        compose.checkNames(name)
        val hasDialog = compose.onAllNodes(isDialog()).fetchSemanticsNodes().isNotEmpty() // a sheet is one too
        val picture =
            (if (hasDialog) compose.onNode(isDialog()) else compose.onRoot()).captureToImage().asAndroidBitmap()
        val file = File(System.getProperty("pictures"), "${look.name}/$name.png")
        file.parentFile?.mkdirs()
        file.outputStream().use { picture.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    companion object {
        private val asked = System.getProperty("looks").orEmpty().split(",").filter { it.isNotEmpty() }

        @JvmStatic
        @Parameters(name = "{0}")
        fun looks() = Look.entries.filter { asked.isEmpty() || it.name in asked }
    }
}
