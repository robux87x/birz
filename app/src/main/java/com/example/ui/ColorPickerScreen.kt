package com.example.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.ui.components.ColorCodeCard
import com.example.ui.components.FullscreenColorPreview
import com.example.ui.components.HexInputField
import com.example.ui.components.HueSliderBar
import com.example.ui.components.SaturationValuePanel
import kotlinx.coroutines.launch

@Composable
fun ColorPickerScreen(
    viewModel: ColorPickerViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val focusManager = LocalFocusManager.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val activeColor = remember(state.hsv) { state.hsv.toColor() }

    fun copyAndNotify(textToCopy: String, message: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText("Color Code", textToCopy))
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(
                message = message,
                duration = SnackbarDuration.Short,
            )
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = {
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier.navigationBarsPadding(),
                ) { data ->
                    Snackbar(
                        snackbarData = data,
                        shape = RoundedCornerShape(14.dp),
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                    )
                }
            },
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .imePadding(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // Header directly echoing the reference design: centered "Chọn một màu" + right pill "Chọn"
                PickerTopBar(
                    onSelectClick = {
                        focusManager.clearFocus()
                        val currentHex = state.formats.hex
                        copyAndNotify(
                            textToCopy = currentHex,
                            message = context.getString(R.string.action_copied, currentHex),
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 900.dp)
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                )

                BoxWithConstraints(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                ) {
                    val isWideLayout = maxWidth >= 640.dp
                    val scrollState = rememberScrollState()

                    if (isWideLayout) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = 920.dp)
                                .align(Alignment.TopCenter)
                                .verticalScroll(scrollState)
                                .padding(horizontal = 24.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(24.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                                verticalArrangement = Arrangement.spacedBy(16.dp),
                            ) {
                                SaturationValuePanel(
                                    hsv = state.hsv,
                                    onValueChanged = viewModel::onSaturationValueChanged,
                                )
                                HueSliderBar(
                                    hue = state.hsv.hue,
                                    onHueChanged = viewModel::onHueChanged,
                                )
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(14.dp),
                            ) {
                                HexInputSection(
                                    state = state,
                                    activeColor = activeColor,
                                    onHexChanged = viewModel::onHexInputChanged,
                                    onBlur = viewModel::normalizeHexInputOnBlur,
                                    onCopyHex = {
                                        copyAndNotify(
                                            textToCopy = state.formats.hex,
                                            message = context.getString(
                                                R.string.action_copied,
                                                state.formats.hex,
                                            ),
                                        )
                                    },
                                    onOpenPreview = viewModel::openFullscreenPreview,
                                )
                                ColorCodeCard(
                                    formats = state.formats,
                                    onCopyFormat = { _, value ->
                                        copyAndNotify(
                                            textToCopy = value,
                                            message = context.getString(R.string.action_copied, value),
                                        )
                                    },
                                )
                            }
                        }
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = 520.dp)
                                .align(Alignment.TopCenter)
                                .verticalScroll(scrollState)
                                .padding(horizontal = 20.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            HexInputSection(
                                state = state,
                                activeColor = activeColor,
                                onHexChanged = viewModel::onHexInputChanged,
                                onBlur = viewModel::normalizeHexInputOnBlur,
                                onCopyHex = {
                                    copyAndNotify(
                                        textToCopy = state.formats.hex,
                                        message = context.getString(
                                            R.string.action_copied,
                                            state.formats.hex,
                                        ),
                                    )
                                },
                                onOpenPreview = viewModel::openFullscreenPreview,
                            )

                            SaturationValuePanel(
                                hsv = state.hsv,
                                onValueChanged = viewModel::onSaturationValueChanged,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .widthIn(max = 360.dp),
                            )

                            HueSliderBar(
                                hue = state.hsv.hue,
                                onHueChanged = viewModel::onHueChanged,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .widthIn(max = 360.dp),
                            )

                            ColorCodeCard(
                                formats = state.formats,
                                onCopyFormat = { _, value ->
                                    copyAndNotify(
                                        textToCopy = value,
                                        message = context.getString(R.string.action_copied, value),
                                    )
                                },
                            )

                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = state.isFullscreenPreviewOpen,
            enter = fadeIn(),
            exit = fadeOut(),
        ) {
            FullscreenColorPreview(
                activeColor = activeColor,
                formats = state.formats,
                onCopyHex = {
                    copyAndNotify(
                        textToCopy = state.formats.hex,
                        message = context.getString(R.string.action_copied, state.formats.hex),
                    )
                },
                onDismiss = viewModel::closeFullscreenPreview,
            )
        }
    }
}

@Composable
private fun PickerTopBar(
    onSelectClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.heightIn(min = 52.dp),
    ) {
        Text(
            text = stringResource(R.string.title_pick_color),
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.align(Alignment.Center),
        )

        FilledTonalButton(
            onClick = onSelectClick,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.filledTonalButtonColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                contentColor = MaterialTheme.colorScheme.onSurface,
            ),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .heightIn(min = 48.dp)
                .testTag("select_color_button"),
        ) {
            Text(
                text = stringResource(R.string.action_select),
                style = MaterialTheme.typography.labelLarge,
            )
        }
    }
}

@Composable
private fun HexInputSection(
    state: ColorPickerUiState,
    activeColor: androidx.compose.ui.graphics.Color,
    onHexChanged: (String) -> Unit,
    onBlur: () -> Unit,
    onCopyHex: () -> Unit,
    onOpenPreview: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        HexInputField(
            hexValue = state.hexInput,
            activeColor = activeColor,
            isInvalid = state.isHexInvalid,
            onHexChanged = onHexChanged,
            onBlur = onBlur,
            onCopyHex = onCopyHex,
            onOpenPreview = onOpenPreview,
        )
        AnimatedVisibility(visible = state.isHexInvalid) {
            Text(
                text = stringResource(R.string.error_invalid_hex),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(start = 12.dp),
            )
        }
    }
}
