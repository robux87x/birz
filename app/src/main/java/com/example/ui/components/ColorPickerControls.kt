package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.ColorMath
import com.example.model.HsvColor
import com.example.ui.theme.HueSpectrumColors
import com.example.ui.theme.StudioOutline
import com.example.ui.theme.StudioOutlineFocused
import com.example.ui.theme.StudioSurface

@Composable
fun HexInputField(
    hexValue: String,
    activeColor: Color,
    isInvalid: Boolean,
    onHexChanged: (String) -> Unit,
    onBlur: () -> Unit,
    onCopyHex: () -> Unit,
    onOpenPreview: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val focusManager = LocalFocusManager.current
    var isFocused by remember { mutableStateOf(false) }

    val borderColor by animateColorAsState(
        targetValue = when {
            isInvalid -> MaterialTheme.colorScheme.error
            isFocused -> StudioOutlineFocused
            else -> StudioOutline
        },
        label = "hex_border_color",
    )

    val hexInputCd = stringResource(R.string.cd_hex_input)
    val previewCd = stringResource(R.string.cd_color_preview, hexValue)
    val copyCd = stringResource(R.string.cd_copy_format, stringResource(R.string.label_hex))
    val previewIconTint = if (ColorMath.shouldUseLightContent(activeColor)) Color.White else Color.Black

    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(StudioSurface)
            .border(
                width = if (isFocused || isInvalid) 1.5.dp else 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(16.dp),
            )
            .padding(start = 10.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .size(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .clickable(onClick = onOpenPreview)
                .semantics { contentDescription = previewCd }
                .testTag("color_preview_chip"),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(activeColor)
                    .border(
                        width = 1.dp,
                        color = Color.White.copy(alpha = 0.22f),
                        shape = RoundedCornerShape(9.dp),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.OpenInFull,
                    contentDescription = null,
                    tint = previewIconTint.copy(alpha = 0.72f),
                    modifier = Modifier.size(14.dp),
                )
            }
        }

        BasicTextField(
            value = hexValue,
            onValueChange = onHexChanged,
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyLarge.copy(
                color = if (isInvalid) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Medium,
            ),
            cursorBrush = SolidColor(MaterialTheme.colorScheme.onSurface),
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Characters,
                imeAction = ImeAction.Done,
                autoCorrectEnabled = false,
            ),
            keyboardActions = KeyboardActions(
                onDone = {
                    onBlur()
                    focusManager.clearFocus()
                },
            ),
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 8.dp, vertical = 14.dp)
                .onFocusChanged { focusState ->
                    if (isFocused && !focusState.isFocused) {
                        onBlur()
                    }
                    isFocused = focusState.isFocused
                }
                .semantics { contentDescription = hexInputCd }
                .testTag("hex_input_field"),
        )

        IconButton(
            onClick = onCopyHex,
            modifier = Modifier.testTag("hex_copy_button"),
        ) {
            Icon(
                imageVector = Icons.Rounded.ContentCopy,
                contentDescription = copyCd,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
fun SaturationValuePanel(
    hsv: HsvColor,
    onValueChanged: (saturation: Float, value: Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val pureHueColor = remember(hsv.hue) { hsv.pureHueColor() }
    val activeColor = remember(hsv) { hsv.toColor() }
    val panelCd = stringResource(R.string.cd_sv_panel)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clip(RoundedCornerShape(14.dp))
            .border(
                width = 1.dp,
                color = Color.White.copy(alpha = 0.1f),
                shape = RoundedCornerShape(14.dp),
            )
            .semantics { contentDescription = panelCd }
            .testTag("sv_gradient_panel")
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    val s = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                    val v = (1f - offset.y / size.height.toFloat()).coerceIn(0f, 1f)
                    onValueChanged(s, v)
                }
            }
            .pointerInput(Unit) {
                detectDragGestures { change, _ ->
                    change.consume()
                    val s = (change.position.x / size.width.toFloat()).coerceIn(0f, 1f)
                    val v = (1f - change.position.y / size.height.toFloat()).coerceIn(0f, 1f)
                    onValueChanged(s, v)
                }
            },
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val horizontalBrush = Brush.horizontalGradient(
                colors = listOf(Color.White, pureHueColor),
            )
            val verticalBrush = Brush.verticalGradient(
                colors = listOf(Color.Transparent, Color.Black),
            )
            drawRect(brush = horizontalBrush)
            drawRect(brush = verticalBrush)

            // Draw crisp double-ring thumb clamped cleanly inside bounds
            val outerRadius = 15.dp.toPx()
            val strokeWidth = 2.5.dp.toPx()
            val centerX = (hsv.saturation * size.width).coerceIn(outerRadius, size.width - outerRadius)
            val centerY = ((1f - hsv.value) * size.height).coerceIn(outerRadius, size.height - outerRadius)
            val thumbCenter = Offset(centerX, centerY)

            // Subtle dark outer halo for visibility over bright white corners
            drawCircle(
                color = Color.Black.copy(alpha = 0.35f),
                radius = outerRadius + 1.5.dp.toPx(),
                center = thumbCenter,
            )
            drawCircle(
                color = activeColor,
                radius = outerRadius - strokeWidth / 2f,
                center = thumbCenter,
            )
            drawCircle(
                color = Color.White,
                radius = outerRadius,
                center = thumbCenter,
                style = Stroke(width = strokeWidth),
            )
        }
    }
}

@Composable
fun HueSliderBar(
    hue: Float,
    onHueChanged: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val pureHueColor = remember(hue) { HsvColor(hue = hue, saturation = 1f, value = 1f).toColor() }
    val sliderCd = stringResource(R.string.cd_hue_slider)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .semantics { contentDescription = sliderCd }
            .testTag("hue_slider_bar")
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    val horizontalInset = 14.dp.toPx()
                    val usableWidth = (size.width - horizontalInset * 2f).coerceAtLeast(1f)
                    val fraction = ((offset.x - horizontalInset) / usableWidth).coerceIn(0f, 1f)
                    onHueChanged(fraction * 360f)
                }
            }
            .pointerInput(Unit) {
                detectDragGestures { change, _ ->
                    change.consume()
                    val horizontalInset = 14.dp.toPx()
                    val usableWidth = (size.width - horizontalInset * 2f).coerceAtLeast(1f)
                    val fraction = ((change.position.x - horizontalInset) / usableWidth).coerceIn(0f, 1f)
                    onHueChanged(fraction * 360f)
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val trackHeight = 36.dp.toPx()
            val trackTop = (size.height - trackHeight) / 2f
            val trackCorner = CornerRadius(10.dp.toPx(), 10.dp.toPx())

            drawRoundRect(
                brush = Brush.horizontalGradient(colors = HueSpectrumColors),
                topLeft = Offset(0f, trackTop),
                size = Size(size.width, trackHeight),
                cornerRadius = trackCorner,
            )
            drawRoundRect(
                color = Color.White.copy(alpha = 0.12f),
                topLeft = Offset(0f, trackTop),
                size = Size(size.width, trackHeight),
                cornerRadius = trackCorner,
                style = Stroke(width = 1.dp.toPx()),
            )

            // Vertical pill thumb matching the screenshot's signature rounded handle
            val thumbWidth = 26.dp.toPx()
            val thumbHeight = 46.dp.toPx()
            val strokeWidth = 2.5.dp.toPx()
            val usableWidth = (size.width - thumbWidth).coerceAtLeast(1f)
            val fraction = (hue / 360f).coerceIn(0f, 1f)
            val thumbLeft = fraction * usableWidth
            val thumbTop = (size.height - thumbHeight) / 2f
            val thumbCorner = CornerRadius(10.dp.toPx(), 10.dp.toPx())

            drawRoundRect(
                color = Color.Black.copy(alpha = 0.35f),
                topLeft = Offset(thumbLeft - 1.dp.toPx(), thumbTop + 1.dp.toPx()),
                size = Size(thumbWidth + 2.dp.toPx(), thumbHeight + 1.dp.toPx()),
                cornerRadius = thumbCorner,
            )
            drawRoundRect(
                color = pureHueColor,
                topLeft = Offset(thumbLeft, thumbTop),
                size = Size(thumbWidth, thumbHeight),
                cornerRadius = thumbCorner,
            )
            drawRoundRect(
                color = Color.White,
                topLeft = Offset(thumbLeft, thumbTop),
                size = Size(thumbWidth, thumbHeight),
                cornerRadius = thumbCorner,
                style = Stroke(width = strokeWidth),
            )
        }
    }
}
