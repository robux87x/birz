package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.ColorFormatType
import com.example.model.ColorFormatValues
import com.example.ui.theme.StudioSuccess
import kotlinx.coroutines.delay

@Composable
fun ColorCodeCard(
    formats: ColorFormatValues,
    onCopyFormat: (label: String, value: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var recentlyCopiedType by remember { mutableStateOf<ColorFormatType?>(null) }

    LaunchedEffect(recentlyCopiedType) {
        if (recentlyCopiedType != null) {
            delay(1400L)
            recentlyCopiedType = null
        }
    }

    val rows = listOf(
        Triple(ColorFormatType.HEX, stringResource(R.string.label_hex), formats.hex),
        Triple(ColorFormatType.RGB, stringResource(R.string.label_rgb), formats.rgb),
        Triple(ColorFormatType.HSL, stringResource(R.string.label_hsl), formats.hsl),
        Triple(ColorFormatType.HSV, stringResource(R.string.label_hsv), formats.hsv),
        Triple(ColorFormatType.ARGB, stringResource(R.string.label_argb), formats.argb),
    )

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        tonalElevation = 1.dp,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            rows.forEachIndexed { index, (type, label, value) ->
                val isCopied = recentlyCopiedType == type
                ColorFormatRow(
                    label = label,
                    value = value,
                    isCopied = isCopied,
                    onClick = {
                        recentlyCopiedType = type
                        onCopyFormat(label, value)
                    },
                    testTag = "copy_row_${type.name.lowercase()}",
                )
                if (index < rows.lastIndex) {
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        thickness = 0.5.dp,
                        color = MaterialTheme.colorScheme.outlineVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun ColorFormatRow(
    label: String,
    value: String,
    isCopied: Boolean,
    onClick: () -> Unit,
    testTag: String,
) {
    val iconTint by animateColorAsState(
        targetValue = if (isCopied) StudioSuccess else MaterialTheme.colorScheme.onSurfaceVariant,
        label = "copy_icon_tint",
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(width = 48.dp, height = 20.dp),
            maxLines = 1,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge.copy(
                fontSize = MaterialTheme.typography.bodyMedium.fontSize,
                fontWeight = FontWeight.Medium,
            ),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Icon(
            imageVector = if (isCopied) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
            contentDescription = stringResource(R.string.cd_copy_format, label),
            tint = iconTint,
            modifier = Modifier.size(18.dp),
        )
    }
}
