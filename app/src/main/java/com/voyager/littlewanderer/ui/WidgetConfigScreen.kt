package com.voyager.littlewanderer.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.voyager.littlewanderer.R
import com.voyager.littlewanderer.ui.theme.Lilac
import com.voyager.littlewanderer.ui.theme.Mint
import com.voyager.littlewanderer.ui.theme.Muted
import com.voyager.littlewanderer.ui.theme.Space
import com.voyager.littlewanderer.ui.theme.StarWhite
import com.voyager.littlewanderer.ui.theme.VoyagerTheme
import com.voyager.littlewanderer.widget.WidgetPreferences
import kotlin.math.roundToInt

@Composable
fun WidgetConfigScreen(
    isNewWidget: Boolean,
    initialAlpha: Float,
    onConfirm: (Float) -> Unit,
    onCancel: () -> Unit,
) {
    var backgroundAlpha by remember { mutableFloatStateOf(initialAlpha) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF0C1222), Space, Color(0xFF090E1A)),
                ),
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(26.dp))
                .background(Color(0xFF12192B))
                .border(1.dp, Color.White.copy(alpha = 0.07f), RoundedCornerShape(26.dp))
                .padding(22.dp),
        ) {
            Text(
                text = stringResource(R.string.widget_size_label),
                color = Lilac,
                fontSize = 9.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.3.sp,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = stringResource(
                    if (isNewWidget) R.string.widget_config_add_title else R.string.widget_config_settings_title,
                ),
                color = StarWhite,
                fontSize = 23.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = (-0.3).sp,
            )
            Spacer(Modifier.height(18.dp))
            WidgetPreview(backgroundAlpha)
            Spacer(Modifier.height(20.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.widget_transparency_label),
                    modifier = Modifier.weight(1f),
                    color = StarWhite,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                )
                Text(
                    text = "${(backgroundAlpha * 100).roundToInt()}%",
                    color = Mint,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Slider(
                value = backgroundAlpha,
                onValueChange = { backgroundAlpha = it },
                valueRange = WidgetPreferences.MIN_BACKGROUND_ALPHA..WidgetPreferences.MAX_BACKGROUND_ALPHA,
                colors = SliderDefaults.colors(
                    thumbColor = Mint,
                    activeTrackColor = Mint,
                    inactiveTrackColor = Color.White.copy(alpha = 0.14f),
                ),
                modifier = Modifier.fillMaxWidth(),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = stringResource(R.string.widget_transparency_more),
                    color = Muted.copy(alpha = 0.8f),
                    fontSize = 10.sp,
                )
                Text(
                    text = stringResource(R.string.widget_transparency_less),
                    color = Muted.copy(alpha = 0.8f),
                    fontSize = 10.sp,
                )
            }
            Spacer(Modifier.height(22.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = onCancel,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = StarWhite),
                ) {
                    Text(stringResource(R.string.action_cancel), fontWeight = FontWeight.Medium)
                }
                Button(
                    onClick = { onConfirm(backgroundAlpha) },
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Mint, contentColor = Space),
                ) {
                    Text(
                        text = stringResource(if (isNewWidget) R.string.action_add else R.string.action_save),
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.widget_config_hint),
                color = Muted.copy(alpha = 0.65f),
                fontSize = 10.sp,
                lineHeight = 14.sp,
            )
        }
    }
}

@Composable
private fun WidgetPreview(alpha: Float) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(86.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF7C90AE), Color(0xFF2B3242)))),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(7.dp)
                .clip(RoundedCornerShape(15.dp))
                .background(
                    Brush.verticalGradient(listOf(Color(0xFF171E31), Color(0xFF0D1324))),
                    alpha = alpha,
                ),
        )
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Image(
                painter = painterResource(R.drawable.ic_launcher_foreground),
                contentDescription = null,
                modifier = Modifier.size(42.dp),
            )
            Spacer(Modifier.width(10.dp))
            Column {
                Text(
                    text = stringResource(R.string.widget_distance_placeholder),
                    color = StarWhite,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Light,
                    letterSpacing = (-0.2).sp,
                )
                Text(stringResource(R.string.distance_unit), color = Mint, fontSize = 8.sp)
                Spacer(Modifier.height(3.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(3.dp)
                            .clip(CircleShape)
                            .background(Mint),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.signal_value, 24, 1),
                        color = StarWhite,
                        fontSize = 8.sp,
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 800)
@Composable
private fun WidgetConfigPreview() {
    VoyagerTheme {
        WidgetConfigScreen(
            isNewWidget = true,
            initialAlpha = 0.7f,
            onConfirm = {},
            onCancel = {},
        )
    }
}
