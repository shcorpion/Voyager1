package com.voyager.littlewanderer.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.voyager.littlewanderer.R
import com.voyager.littlewanderer.telemetry.VoyagerSnapshot
import com.voyager.littlewanderer.telemetry.VoyagerTelemetry
import com.voyager.littlewanderer.ui.theme.Gold
import com.voyager.littlewanderer.ui.theme.Lilac
import com.voyager.littlewanderer.ui.theme.Mint
import com.voyager.littlewanderer.ui.theme.Muted
import com.voyager.littlewanderer.ui.theme.Space
import com.voyager.littlewanderer.ui.theme.SpaceCard
import com.voyager.littlewanderer.ui.theme.StarWhite
import com.voyager.littlewanderer.ui.theme.VoyagerTheme
import kotlinx.coroutines.delay
import java.time.Instant
import kotlin.math.roundToInt

private const val NasaSourceUrl = "https://www.nasa.gov/news-release/nasas-voyager-1-makes-history-reaching-one-light-day-from-earth/"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VoyagerApp() {
    val snapshot by produceState(initialValue = VoyagerTelemetry.at()) {
        while (true) {
            value = VoyagerTelemetry.at(Instant.now())
            delay(1_000)
        }
    }
    var showAbout by rememberSaveable { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val uriHandler = LocalUriHandler.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF0C1222), Space, Color(0xFF090E1A)),
                ),
            ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 20.dp),
        ) {
            Spacer(Modifier.height(14.dp))
            Header(onAboutClick = { showAbout = true })
            Spacer(Modifier.height(28.dp))
            val headlineFirst = stringResource(R.string.headline_first)
            val headlineSecond = stringResource(R.string.headline_second)
            Text(
                text = buildAnnotatedString {
                    append(headlineFirst)
                    append("\n")
                    withStyle(SpanStyle(color = Mint)) { append(headlineSecond) }
                },
                color = StarWhite,
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.SemiBold,
                fontSize = 31.sp,
                lineHeight = 36.sp,
                letterSpacing = (-0.7).sp,
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = stringResource(R.string.intro_subtitle),
                color = Muted,
                fontSize = 14.sp,
                lineHeight = 21.sp,
            )
            Spacer(Modifier.height(22.dp))
            SpaceScene(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(322.dp),
            )
            Spacer(Modifier.height(26.dp))
            DistanceSection(snapshot)
            Spacer(Modifier.height(22.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                StatCard(
                    modifier = Modifier.weight(1f),
                    label = stringResource(R.string.stat_signal_label),
                    value = formatSignalDelay(snapshot.oneWaySignalSeconds),
                    caption = stringResource(R.string.stat_signal_caption),
                    icon = StatIcon.SIGNAL,
                )
                StatCard(
                    modifier = Modifier.weight(1f),
                    label = stringResource(R.string.stat_speed_label),
                    value = stringResource(R.string.speed_value, snapshot.speedKmPerSecond.roundToInt()),
                    caption = stringResource(R.string.stat_speed_caption),
                    icon = StatIcon.SPEED,
                )
            }
            Spacer(Modifier.height(16.dp))
            Postcard()
            Spacer(Modifier.height(20.dp))
            Text(
                text = stringResource(R.string.footer_note),
                modifier = Modifier.fillMaxWidth(),
                color = Muted.copy(alpha = 0.65f),
                fontSize = 10.sp,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(24.dp))
        }
    }

    if (showAbout) {
        ModalBottomSheet(
            onDismissRequest = { showAbout = false },
            sheetState = sheetState,
            containerColor = Color(0xFF12192B),
            contentColor = StarWhite,
            dragHandle = {
                Box(
                    modifier = Modifier
                        .padding(vertical = 12.dp)
                        .size(width = 36.dp, height = 4.dp)
                        .clip(CircleShape)
                        .background(Muted.copy(alpha = 0.45f)),
                )
            },
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp),
            ) {
                Text(
                    text = stringResource(R.string.about_title),
                    fontSize = 27.sp,
                    lineHeight = 33.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = (-0.4).sp,
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = stringResource(R.string.about_intro),
                    color = Muted,
                    fontSize = 14.sp,
                    lineHeight = 22.sp,
                )
                Spacer(Modifier.height(24.dp))
                MissionMoment(
                    year = "1977",
                    title = stringResource(R.string.mission_1977_title),
                    description = stringResource(R.string.mission_1977_text),
                )
                MissionMoment(
                    year = "2012",
                    title = stringResource(R.string.mission_2012_title),
                    description = stringResource(R.string.mission_2012_text),
                )
                MissionMoment(
                    year = "2026",
                    title = stringResource(R.string.mission_2026_title),
                    description = stringResource(R.string.mission_2026_text),
                )
                Spacer(Modifier.height(8.dp))
                HorizontalDivider(color = Color(0xFF293249))
                Spacer(Modifier.height(18.dp))
                Text(
                    text = stringResource(R.string.about_calc_label),
                    color = Lilac,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.4.sp,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.about_calc_text),
                    color = Muted,
                    fontSize = 13.sp,
                    lineHeight = 20.sp,
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = stringResource(R.string.about_source),
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { uriHandler.openUri(NasaSourceUrl) }
                        .padding(vertical = 8.dp),
                    color = Mint,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                )
                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = { showAbout = false },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Mint, contentColor = Space),
                ) {
                    Text(stringResource(R.string.about_continue), fontWeight = FontWeight.SemiBold)
                }
                Spacer(Modifier.height(20.dp))
            }
        }
    }
}

@Composable
private fun Header(onAboutClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        LogoMark(Modifier.size(42.dp))
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.brand_label),
                color = Muted,
                fontSize = 9.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.6.sp,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = stringResource(R.string.brand_title),
                color = StarWhite,
                fontSize = 19.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.045f))
                .border(1.dp, Color.White.copy(alpha = 0.08f), CircleShape)
                .clickable(onClick = onAboutClick),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "i",
                color = Muted,
                fontFamily = FontFamily.Serif,
                fontSize = 21.sp,
                fontWeight = FontWeight.Medium,
            )
        }
    }
}

@Composable
private fun LogoMark(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val unit = size.minDimension / 42f
        drawCircle(Color.White.copy(alpha = 0.04f))
        drawCircle(
            color = Mint.copy(alpha = 0.35f),
            radius = 15f * unit,
            style = Stroke(width = 0.8f * unit),
        )
        drawLine(
            color = StarWhite,
            start = Offset(21f * unit, 9f * unit),
            end = Offset(21f * unit, 33f * unit),
            strokeWidth = 1.4f * unit,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = StarWhite,
            start = Offset(9f * unit, 21f * unit),
            end = Offset(33f * unit, 21f * unit),
            strokeWidth = 1.4f * unit,
            cap = StrokeCap.Round,
        )
        drawCircle(Gold, 3f * unit, Offset(32f * unit, 10f * unit))
    }
}

@Composable
private fun DistanceSection(snapshot: VoyagerSnapshot) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(Gold),
            )
            Text(
                text = stringResource(R.string.distance_label),
                modifier = Modifier.padding(start = 6.dp),
                color = Muted,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.4.sp,
            )
        }
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = stringResource(R.string.distance_value, snapshot.distanceKm / 1_000_000_000.0),
                color = StarWhite,
                fontSize = 52.sp,
                lineHeight = 56.sp,
                fontWeight = FontWeight.Light,
                letterSpacing = (-2).sp,
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = stringResource(R.string.distance_unit),
                modifier = Modifier.padding(bottom = 7.dp),
                color = Mint,
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
            )
        }
        Spacer(Modifier.height(5.dp))
        Text(
            text = stringResource(R.string.distance_secondary, snapshot.distanceAu),
            color = Muted,
            fontSize = 12.sp,
        )
    }
}

private enum class StatIcon { SIGNAL, SPEED }

@Composable
private fun StatCard(
    modifier: Modifier = Modifier,
    label: String,
    value: String,
    caption: String,
    icon: StatIcon,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(SpaceCard.copy(alpha = 0.72f))
            .border(1.dp, Color.White.copy(alpha = 0.055f), RoundedCornerShape(20.dp))
            .padding(15.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            SmallStatIcon(icon)
            Spacer(Modifier.width(6.dp))
            Text(
                text = label,
                color = Muted,
                fontSize = 9.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.9.sp,
            )
        }
        Spacer(Modifier.height(12.dp))
        Text(
            text = value,
            color = StarWhite,
            fontSize = 19.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = (-0.3).sp,
            maxLines = 1,
        )
        Spacer(Modifier.height(3.dp))
        Text(
            text = caption,
            color = Muted.copy(alpha = 0.75f),
            fontSize = 10.sp,
            maxLines = 1,
        )
    }
}

@Composable
private fun SmallStatIcon(icon: StatIcon) {
    Canvas(modifier = Modifier.size(14.dp)) {
        val u = size.minDimension / 14f
        when (icon) {
            StatIcon.SIGNAL -> {
                drawCircle(Mint, 1.5f * u, Offset(4f * u, 10f * u))
                drawArc(
                    color = Mint,
                    startAngle = 270f,
                    sweepAngle = 90f,
                    useCenter = false,
                    topLeft = Offset(2f * u, 5f * u),
                    size = androidx.compose.ui.geometry.Size(7f * u, 7f * u),
                    style = Stroke(width = 1.2f * u, cap = StrokeCap.Round),
                )
                drawArc(
                    color = Mint.copy(alpha = 0.6f),
                    startAngle = 270f,
                    sweepAngle = 90f,
                    useCenter = false,
                    topLeft = Offset(1f * u, 2f * u),
                    size = androidx.compose.ui.geometry.Size(13f * u, 13f * u),
                    style = Stroke(width = 1f * u, cap = StrokeCap.Round),
                )
            }
            StatIcon.SPEED -> {
                drawLine(
                    color = Lilac,
                    start = Offset(1f * u, 10f * u),
                    end = Offset(12f * u, 3f * u),
                    strokeWidth = 1.5f * u,
                    cap = StrokeCap.Round,
                )
                drawLine(
                    color = Lilac,
                    start = Offset(7f * u, 3f * u),
                    end = Offset(12f * u, 3f * u),
                    strokeWidth = 1.5f * u,
                    cap = StrokeCap.Round,
                )
                drawLine(
                    color = Lilac,
                    start = Offset(12f * u, 3f * u),
                    end = Offset(12f * u, 8f * u),
                    strokeWidth = 1.5f * u,
                    cap = StrokeCap.Round,
                )
            }
        }
    }
}

@Composable
private fun Postcard() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(Mint.copy(alpha = 0.065f))
            .border(1.dp, Mint.copy(alpha = 0.1f), RoundedCornerShape(22.dp))
            .padding(18.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Canvas(modifier = Modifier.size(40.dp)) {
            val u = size.minDimension / 40f
            drawCircle(Gold.copy(alpha = 0.12f), 20f * u)
            drawCircle(Gold, 12f * u, style = Stroke(width = 1.2f * u))
            drawCircle(Gold, 3f * u)
            drawLine(
                color = Gold.copy(alpha = 0.75f),
                start = Offset(9f * u, 29f * u),
                end = Offset(28f * u, 8f * u),
                strokeWidth = 1.2f * u,
            )
        }
        Spacer(Modifier.width(14.dp))
        Column {
            Text(
                text = stringResource(R.string.postcard_quote),
                color = StarWhite,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                fontWeight = FontWeight.Medium,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.postcard_line),
                color = Mint.copy(alpha = 0.8f),
                fontSize = 12.sp,
            )
        }
    }
}

@Composable
private fun MissionMoment(year: String, title: String, description: String) {
    Row(modifier = Modifier.padding(bottom = 20.dp)) {
        Text(
            text = year,
            modifier = Modifier.width(50.dp),
            color = Gold,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
        )
        Column {
            Text(title, color = StarWhite, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(4.dp))
            Text(description, color = Muted, fontSize = 13.sp, lineHeight = 19.sp)
        }
    }
}

@Composable
private fun formatSignalDelay(seconds: Double): String {
    val totalMinutes = (seconds / 60.0).roundToInt()
    return stringResource(R.string.signal_value, totalMinutes / 60, totalMinutes % 60)
}

@Preview(showBackground = true, widthDp = 390, heightDp = 900)
@Composable
private fun VoyagerPreview() {
    VoyagerTheme {
        VoyagerApp()
    }
}
