package com.anyremote.remote.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.anyremote.remote.R
import com.anyremote.remote.data.RemoteDatabase
import com.anyremote.remote.data.RemoteDatabase.RemoteProfile
import com.anyremote.remote.ir.AcProtocol
import com.anyremote.remote.ir.AcState
import com.anyremote.remote.ir.IRTransmitter
import com.anyremote.remote.ir.IrCodebook
import com.anyremote.remote.ir.RemoteKey
import com.anyremote.remote.service.FavoriteManager
import com.anyremote.remote.ui.components.RemoteButton
import com.anyremote.remote.ui.components.RemoteDefaults
import com.anyremote.remote.ui.helpers.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MatchIRScreen(
    deviceId: Int,
    brandId: Int,
    onMatchSuccess: () -> Unit,
    onSaveAndReturnToDashboard: () -> Unit,
    onBackClick: () -> Unit,
) {
    val context = LocalContext.current
    RemoteDatabase.init(context)
    val haptic = rememberVibratingHapticFeedback()
    val scope = rememberCoroutineScope()
    val sheetState =
        rememberBottomSheetState(
            initialValue = SheetValue.Hidden,
            enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
        )

    val category =
        remember(deviceId) { RemoteDatabase.deviceTypes.firstOrNull { it.id == deviceId } }
    val brand = remember(brandId, category) { category?.brands?.firstOrNull { it.id == brandId } }

    val profile = brand?.profile
    val commands = (profile as? RemoteProfile.Buttons)?.commands
    val totalCodesets = if (profile != null || deviceId == 3) 1 else IrCodebook.CODESET_COUNT
    var codeset by rememberSaveable { mutableIntStateOf(1) }
    var testedCodeset by rememberSaveable { mutableStateOf<Int?>(null) }
    var closingResponse by remember { mutableStateOf(false) }
    var showSuccessDialog by rememberSaveable { mutableStateOf(false) }
    var showEditRemote by rememberSaveable { mutableStateOf(false) }

    fun nextCodeset() {
        codeset = if (codeset < totalCodesets) codeset + 1 else 1
    }
    fun previousCodeset() {
        codeset = if (codeset > 1) codeset - 1 else totalCodesets
    }

    val testKey =
        (profile as? RemoteProfile.Buttons)?.testKey
            ?: when (deviceId) {
                6 -> RemoteKey.SPEED_UP
                8 -> RemoteKey.MUTE
                else -> RemoteKey.POWER
            }
    val (testLabelRes, testIcon) =
        when (testKey) {
            RemoteKey.HOME -> R.string.cd_home to Icons.Default.Home
            RemoteKey.SPEED_UP -> R.string.button_fan_speed to Icons.Default.Air
            RemoteKey.MUTE -> R.string.button_mute to Icons.AutoMirrored.Filled.VolumeOff
            RemoteKey.SHUTTER -> R.string.cd_shutter to Icons.Default.CameraAlt
            else -> R.string.button_power to Icons.Default.PowerSettingsNew
        }

    // Same codebook as RemoteControllerScreen, so the code set that works here is the one the
    // remote uses.
    var sendingTest by remember { mutableStateOf(false) }

    suspend fun transmitTestPulse(selected: Int): Boolean {
        val pulses =
            if (deviceId == 3)
                AcState(power = true, swing = false)
                    .toPulses(
                        (profile as? RemoteProfile.AirConditioner)?.protocol ?: AcProtocol.GREE
                    )
            else commands?.pulses(testKey) ?: IrCodebook.pulses(deviceId, selected, testKey)
        return IRTransmitter.send(context, pulses)
    }

    if (showEditRemote && category != null && brand != null) {
        EditRemoteScreen(
            device = category,
            brand = brand,
            onDismiss = {
                showEditRemote = false
                onSaveAndReturnToDashboard()
            },
            onSave = { newName ->
                FavoriteManager.setCustomName(context, deviceId, brandId, newName)
                showEditRemote = false
                onSaveAndReturnToDashboard()
            },
        )
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.pair_new_remote)) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back),
                        )
                    }
                },
            )
        }
    ) { innerPadding ->
        // Which device we're pairing, and what to do.
        val summary: @Composable () -> Unit = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(32.dp),
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.size(64.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                getDeviceIcon(deviceId),
                                contentDescription = null,
                                modifier = Modifier.size(32.dp),
                            )
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    Text(
                        brand?.nameEn ?: stringResource(R.string.remote_fallback_title),
                        style = MaterialTheme.typography.headlineMedium,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        category?.localizedName()
                            ?: stringResource(R.string.controller_fallback_subtitle),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Text(
                    stringResource(R.string.point_blaster_instruction),
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                )
            }
        }

        // The test button and the code set switcher.
        val controls: @Composable () -> Unit = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(32.dp),
            ) {
                RemoteButton(
                    onClick = {
                        if (!sendingTest && testedCodeset == null) {
                            val selected = codeset
                            sendingTest = true
                            scope.launch {
                                try {
                                    if (transmitTestPulse(selected)) testedCodeset = selected
                                } finally {
                                    sendingTest = false
                                }
                            }
                        }
                    },
                    modifier = Modifier.size(168.dp),
                    enabled = !sendingTest && testedCodeset == null,
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        AnimatedContent(
                            targetState = sendingTest,
                            transitionSpec = { fadeIn(tween(130)) togetherWith fadeOut(tween(90)) },
                            label = "IR test status",
                        ) { sending ->
                            Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                                if (sending) {
                                    CircularProgressIndicator(
                                        Modifier.size(32.dp),
                                        strokeWidth = 3.dp,
                                    )
                                } else {
                                    Icon(
                                        testIcon,
                                        contentDescription = null,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            stringResource(testLabelRes),
                            style = MaterialTheme.typography.titleMedium,
                        )
                    }
                }

                // Only offer cycling when another distinct signal is available.
                if (totalCodesets > 1)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        FilledTonalIconButton(
                            enabled = !sendingTest && testedCodeset == null,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.SegmentTick)
                                previousCodeset()
                            },
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                contentDescription = stringResource(R.string.cd_previous_code),
                            )
                        }
                        AnimatedContent(
                            targetState = codeset,
                            modifier =
                                Modifier.widthIn(min = 160.dp)
                                    .padding(horizontal = 16.dp)
                                    .semantics {
                                        liveRegion = LiveRegionMode.Polite
                                    },
                            contentAlignment = Alignment.Center,
                            transitionSpec = {
                                val direction = if (targetState > initialState) 1 else -1
                                (fadeIn(tween(170)) +
                                    slideInVertically(tween(200)) {
                                        direction * it / 2
                                    }) togetherWith
                                    (fadeOut(tween(110)) +
                                        slideOutVertically(tween(170)) { -direction * it / 2 })
                            },
                            label = "Selected IR code",
                        ) { selected ->
                            Text(
                                stringResource(R.string.code_set_of, selected, totalCodesets),
                                style = MaterialTheme.typography.titleMedium,
                                textAlign = TextAlign.Center,
                            )
                        }
                        FilledTonalIconButton(
                            enabled = !sendingTest && testedCodeset == null,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.SegmentTick)
                                nextCodeset()
                            },
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = stringResource(R.string.cd_next_code),
                            )
                        }
                    }
            }
        }

        val tip: @Composable () -> Unit = {
            if (totalCodesets > 1)
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
                        Icon(
                            Icons.Outlined.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                        )
                        Spacer(Modifier.width(16.dp))
                        Text(
                            stringResource(R.string.info_banner_text),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
        }

        BoxWithConstraints(Modifier.fillMaxSize().padding(innerPadding)) {
            // A phone in landscape: side by side, so the test button is on screen without
            // scrolling past the instructions.
            val sideBySide = maxWidth >= 600.dp && maxHeight < 480.dp
            Box(
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                contentAlignment = Alignment.TopCenter,
            ) {
                if (sideBySide) {
                    Row(
                        modifier =
                            Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(32.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(24.dp),
                        ) {
                            summary()
                            tip()
                        }
                        Box(Modifier.weight(1f), contentAlignment = Alignment.Center) { controls() }
                    }
                } else {
                    Column(
                        modifier =
                            Modifier.widthIn(max = RemoteDefaults.ContentMaxWidth)
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp, vertical = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(32.dp),
                    ) {
                        summary()
                        controls()
                        tip()
                    }
                }
            }
        }
    }

    testedCodeset?.let { tested ->
        fun closeResponse(onClosed: () -> Unit) {
            if (closingResponse) return
            closingResponse = true
            scope.launch {
                try {
                    sheetState.hide()
                    testedCodeset = null
                    onClosed()
                } finally {
                    closingResponse = false
                }
            }
        }

        ModalBottomSheet(
            onDismissRequest = { if (!closingResponse) testedCodeset = null },
            sheetState = sheetState,
        ) {
            Column(
                modifier =
                    Modifier.fillMaxWidth().padding(start = 24.dp, end = 24.dp, bottom = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    stringResource(R.string.did_device_respond),
                    style = MaterialTheme.typography.headlineSmall,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    stringResource(
                        R.string.did_device_respond_detail,
                        brand?.nameEn ?: stringResource(R.string.device_word),
                    ),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(24.dp))
                Text(
                    stringResource(R.string.code_set_of, tested, totalCodesets),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
                Spacer(Modifier.height(24.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    OutlinedButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.Reject)
                            closeResponse { nextCodeset() }
                        },
                        enabled = !closingResponse,
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                    ) {
                        Text(
                            stringResource(
                                if (totalCodesets == 1) R.string.back else R.string.no_try_next
                            ),
                            textAlign = TextAlign.Center,
                        )
                    }
                    Button(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.Confirm)
                            closeResponse {
                                FavoriteManager.setCodeset(context, deviceId, brandId, tested)
                                showSuccessDialog = true
                            }
                        },
                        enabled = !closingResponse,
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                    ) {
                        Text(stringResource(R.string.yes_it_works), textAlign = TextAlign.Center)
                    }
                }
            }
        }
    }

    if (showSuccessDialog) {
        AlertDialog(
            onDismissRequest = { showSuccessDialog = false },
            icon = {
                Icon(
                    Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                )
            },
            title = {
                Text(stringResource(R.string.test_successful), textAlign = TextAlign.Center)
            },
            text = { Text(stringResource(R.string.save_remote_dialog_text)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showSuccessDialog = false
                        if (!FavoriteManager.isFavorite(context, deviceId, brandId)) {
                            FavoriteManager.toggleFavorite(context, deviceId, brandId)
                        }
                        showEditRemote = true
                    }
                ) {
                    Text(stringResource(R.string.yes_add_to_main_page))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showSuccessDialog = false
                        onMatchSuccess()
                    }
                ) {
                    Text(stringResource(R.string.just_test_controller))
                }
            },
        )
    }
}
