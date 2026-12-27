package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.ColorFormatValues
import com.example.model.ColorMath

@Composable
fun FullscreenColorPreview(
    activeColor: Color,
    formats: ColorFormatValues,
    onCopyHex: () -> Unit,
    onDismiss: () -> Unit,
) {
    BackHandler(onBack = onDismiss)

    val useLightContent = ColorMath.shouldUseLightContent(activeColor)
    val foreground = if (useLightContent) Color.White else Color.Black
    val badgeBg = if (useLightContent) {
        Color.Black.copy(alpha = 0.24f)
    } else {
        Color.White.copy(alpha = 0.34f)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(activeColor)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(20.dp)
            .testTag("fullscreen_color_preview"),
    ) {
        IconButton(
            onClick = onDismiss,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .clip(CircleShape)
                .background(badgeBg)
                .testTag("close_fullscreen_button"),
        ) {
            Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = stringResource(R.string.action_close_preview),
                tint = foreground,
                modifier = Modifier.size(22.dp),
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = badgeBg,
                modifier = Modifier
                    .clip(RoundedCornerShape(18.dp))
                    .clickable(onClick = onCopyHex)
                    .testTag("fullscreen_copy_hex_button"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = formats.hex,
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontSize = 30.sp,
                            fontFamily = MaterialTheme.typography.bodyLarge.fontFamily,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = foreground,
                    )
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = stringResource(R.string.action_copy),
                        tint = foreground.copy(alpha = 0.85f),
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            Text(
                text = formats.rgb,
                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp),
                color = foreground.copy(alpha = 0.88f),
            )
            Text(
                text = formats.hsl,
                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp),
                color = foreground.copy(alpha = 0.82f),
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Aa",
                        style = MaterialTheme.typography.headlineSmall.copy(fontSize = 26.sp),
                        color = Color.White,
                    )
                    Text(
                        text = ColorMath.formatContrastRatio(formats.contrastOnWhite),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.9f),
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Aa",
                        style = MaterialTheme.typography.headlineSmall.copy(fontSize = 26.sp),
                        color = Color.Black,
                    )
                    Text(
                        text = ColorMath.formatContrastRatio(formats.contrastOnBlack),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.Black.copy(alpha = 0.9f),
                    )
                }
            }
        }
    }
}
