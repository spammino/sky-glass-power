package io.github.spammino.skyglasspower

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Intervallo tra un invio e il successivo mentre il tasto volume resta premuto. */
private const val VolumeRepeatDelayMs = 220L

private val ButtonColor = Color(0xFF1C1C1C)
private val IconColor = Color(0xFF9E9E9E)

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun RemoteScreen(ip: String, onEditIp: () -> Unit, onOpenScan: () -> Unit) {
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    val snackbar = remember { SnackbarHostState() }

    fun press(code: Int) {
        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        scope.launch {
            SkyClient.send(ip, code).onFailure {
                snackbar.currentSnackbarData?.dismiss()
                snackbar.showSnackbar("TV non raggiungibile ($ip)")
            }
        }
    }

    Box(Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            KeyButton(Modifier.fillMaxWidth(), onClick = { press(SkyKey.POWER) }) { PowerIcon() }

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                VolumeButton(Modifier.weight(1f), ip = ip, code = SkyKey.VOLUME_DOWN, label = "VOL-", snackbar = snackbar)
                VolumeButton(Modifier.weight(1f), ip = ip, code = SkyKey.VOLUME_UP, label = "VOL+", snackbar = snackbar)
            }

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                KeyButton(Modifier.weight(1f), onClick = { press(SkyKey.HOME) }) { HomeIcon() }
                KeyButton(Modifier.weight(1f), onClick = { press(SkyKey.BACK) }) { BackIcon() }
            }

            Spacer(Modifier.weight(1f))
            DPad(onKey = ::press)
            Spacer(Modifier.weight(1f))

            Text(
                text = "$ip · cambia",
                color = Color(0xFF6E6E6E),
                fontSize = 13.sp,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .combinedClickable(onClick = onEditIp, onLongClick = onOpenScan)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
            )
        }
        SnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter).systemBarsPadding())
    }
}

@Composable
private fun KeyButton(modifier: Modifier, onClick: () -> Unit, content: @Composable () -> Unit) {
    Box(
        modifier = modifier
            .height(72.dp)
            .clip(RoundedCornerShape(36.dp))
            .background(ButtonColor)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { content() }
}

/**
 * Come [KeyButton], ma mentre resta premuto invia il codice ripetutamente (circa 4-5 volte al
 * secondo), così il volume sale o scende senza bisogno di tanti tocchi.
 */
@Composable
private fun VolumeButton(modifier: Modifier, ip: String, code: Int, label: String, snackbar: SnackbarHostState) {
    val haptics = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    LaunchedEffect(pressed) {
        if (!pressed) return@LaunchedEffect
        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        while (true) {
            SkyClient.send(ip, code).onFailure {
                snackbar.currentSnackbarData?.dismiss()
                snackbar.showSnackbar("TV non raggiungibile ($ip)")
            }
            delay(VolumeRepeatDelayMs)
        }
    }

    Box(
        modifier = modifier
            .height(72.dp)
            .clip(RoundedCornerShape(36.dp))
            .background(ButtonColor)
            .clickable(interactionSource = interactionSource, indication = LocalIndication.current, onClick = {}),
        contentAlignment = Alignment.Center,
    ) { KeyLabel(label) }
}

@Composable
private fun KeyLabel(text: String) {
    Text(text, color = IconColor, fontSize = 22.sp)
}

@Composable
private fun DPad(onKey: (Int) -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth(0.85f)
            .aspectRatio(1f)
            .clip(CircleShape)
            .background(Color(0xFF1A1A1A)),
        contentAlignment = Alignment.Center,
    ) {
        DPadArrow(Modifier.align(Alignment.TopCenter), 0f) { onKey(SkyKey.UP) }
        DPadArrow(Modifier.align(Alignment.BottomCenter), 180f) { onKey(SkyKey.DOWN) }
        DPadArrow(Modifier.align(Alignment.CenterStart), -90f) { onKey(SkyKey.LEFT) }
        DPadArrow(Modifier.align(Alignment.CenterEnd), 90f) { onKey(SkyKey.RIGHT) }
        Box(
            Modifier
                .fillMaxWidth(0.36f)
                .aspectRatio(1f)
                .clip(CircleShape)
                .background(Color(0xFF3D3D3D))
                .clickable { onKey(SkyKey.SELECT) },
        )
    }
}

@Composable
private fun DPadArrow(modifier: Modifier, degrees: Float, onClick: () -> Unit) {
    Box(
        modifier = modifier
            .padding(12.dp)
            .size(72.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.size(28.dp)) {
            val w = this.size.width
            rotate(degrees) {
                val p = Path().apply {
                    moveTo(w * 0.15f, w * 0.65f)
                    lineTo(w * 0.5f, w * 0.3f)
                    lineTo(w * 0.85f, w * 0.65f)
                }
                drawPath(p, IconColor, style = Stroke(width = w * 0.1f, cap = StrokeCap.Round))
            }
        }
    }
}

@Composable
private fun PowerIcon(iconSize: Dp = 34.dp) {
    Canvas(Modifier.size(iconSize)) {
        val w = this.size.width
        val stroke = w * 0.1f
        drawArc(
            color = IconColor,
            startAngle = -60f,
            sweepAngle = 300f,
            useCenter = false,
            topLeft = Offset(w * 0.15f, w * 0.2f),
            size = Size(w * 0.7f, w * 0.7f),
            style = Stroke(stroke, cap = StrokeCap.Round),
        )
        drawLine(IconColor, Offset(w / 2, w * 0.05f), Offset(w / 2, w * 0.5f), stroke, StrokeCap.Round)
    }
}

@Composable
private fun HomeIcon(iconSize: Dp = 30.dp) {
    Canvas(Modifier.size(iconSize)) {
        val w = this.size.width
        val p = Path().apply {
            moveTo(w * 0.5f, w * 0.12f)
            lineTo(w * 0.92f, w * 0.5f)
            lineTo(w * 0.78f, w * 0.5f)
            lineTo(w * 0.78f, w * 0.88f)
            lineTo(w * 0.58f, w * 0.88f)
            lineTo(w * 0.58f, w * 0.62f)
            lineTo(w * 0.42f, w * 0.62f)
            lineTo(w * 0.42f, w * 0.88f)
            lineTo(w * 0.22f, w * 0.88f)
            lineTo(w * 0.22f, w * 0.5f)
            lineTo(w * 0.08f, w * 0.5f)
            close()
        }
        drawPath(p, IconColor)
    }
}

@Composable
private fun BackIcon(iconSize: Dp = 30.dp) {
    Canvas(Modifier.size(iconSize)) {
        val w = this.size.width
        val stroke = w * 0.1f
        drawLine(IconColor, Offset(w * 0.12f, w * 0.5f), Offset(w * 0.88f, w * 0.5f), stroke, StrokeCap.Round)
        drawLine(IconColor, Offset(w * 0.12f, w * 0.5f), Offset(w * 0.42f, w * 0.2f), stroke, StrokeCap.Round)
        drawLine(IconColor, Offset(w * 0.12f, w * 0.5f), Offset(w * 0.42f, w * 0.8f), stroke, StrokeCap.Round)
    }
}
