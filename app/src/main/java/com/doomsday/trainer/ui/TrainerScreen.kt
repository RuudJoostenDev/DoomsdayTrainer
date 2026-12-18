package com.doomsday.trainer.ui

import android.os.SystemClock
import androidx.compose.animation.Animatable
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.material3.LocalTextStyle
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.doomsday.trainer.DAY_NAMES
import com.doomsday.trainer.DAY_SHORT
import com.doomsday.trainer.MONTH_NAMES
import com.doomsday.trainer.R
import com.doomsday.trainer.Round
import com.doomsday.trainer.Stats
import com.doomsday.trainer.TrainerViewModel
import java.util.Locale

@Composable
fun TrainerScreen(vm: TrainerViewModel = viewModel()) {
    var showRange by rememberSaveable { mutableStateOf(false) }
    var showExplain by rememberSaveable { mutableStateOf(false) }
    var showReset by rememberSaveable { mutableStateOf(false) }
    val haptics = LocalHapticFeedback.current

    // Background flash: jump to green/red, then fade back to the normal background.
    val flash = remember { Animatable(Color.Transparent) }
    LaunchedEffect(vm.flashId) {
        val r = vm.round as? Round.Answered ?: return@LaunchedEffect
        haptics.performHapticFeedback(if (r.isCorrect) HapticFeedbackType.Confirm else HapticFeedbackType.Reject)
        flash.snapTo((if (r.isCorrect) Palette.Good else Palette.Bad).copy(alpha = 0.55f))
        flash.animateTo(Color.Transparent, tween(durationMillis = 900))
    }
    val bg = lerp(Palette.Background, flash.value.copy(alpha = 1f), flash.value.alpha)

    Box(
        Modifier
            .fillMaxSize()
            .background(bg)
            .safeDrawingPadding(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            Modifier
                .widthIn(max = 560.dp)
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 8.dp),
        ) {
            TopBar(
                range = "${vm.fromYear} – ${vm.toYear}",
                onRange = { showRange = true },
                onReset = { showReset = true },
            )
            Spacer(Modifier.height(12.dp))
            StatsRow(vm.stats)
            Spacer(Modifier.weight(1f))
            DateCard(
                day = vm.date.day,
                month = MONTH_NAMES[vm.date.month - 1],
                year = vm.date.year,
                round = vm.round,
                onExplain = {
                    vm.reveal()
                    showExplain = true
                },
            )
            Spacer(Modifier.weight(1f))
            DayGrid(round = vm.round, onGuess = vm::guess, onNext = vm::next)
            Spacer(Modifier.height(8.dp))
        }
    }

    if (showExplain) {
        ExplanationSheet(date = vm.date, explanation = vm.explanation, onDismiss = { showExplain = false })
    }
    if (showRange) {
        RangeDialog(
            from = vm.fromYear,
            to = vm.toYear,
            onDismiss = { showRange = false },
            onConfirm = { f, t ->
                vm.setRange(f, t)
                showRange = false
            },
        )
    }
    if (showReset) {
        AlertDialog(
            onDismissRequest = { showReset = false },
            containerColor = Palette.Surface,
            title = { Text("Reset statistics?") },
            text = { Text("This clears your average time, correct and wrong counts and streaks.", color = Palette.Muted) },
            confirmButton = {
                TextButton(onClick = { vm.resetStats(); showReset = false }) { Text("Reset", color = Palette.Bad) }
            },
            dismissButton = { TextButton(onClick = { showReset = false }) { Text("Cancel") } },
        )
    }
}

@Composable
private fun TopBar(range: String, onRange: () -> Unit, onReset: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text("Doomsday", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Palette.Text)
            Text("Weekday trainer", fontSize = 13.sp, color = Palette.Muted)
        }
        Surface(
            onClick = onRange,
            shape = RoundedCornerShape(50),
            color = Palette.Surface,
            border = BorderStroke(1.dp, Palette.Outline),
        ) {
            Row(Modifier.padding(horizontal = 14.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(painterResource(R.drawable.ic_calendar), contentDescription = null, tint = Palette.Accent, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(range, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = Palette.Text)
            }
        }
        IconButton(onClick = onReset) {
            Icon(painterResource(R.drawable.ic_refresh), contentDescription = "Reset statistics", tint = Palette.Muted)
        }
    }
}

@Composable
private fun StatsRow(stats: Stats) {
    Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        StatTile("Average", if (stats.guesses == 0) "–" else formatSeconds(stats.average), Palette.Accent)
        StatTile("Correct", stats.correct.toString(), Palette.Good)
        StatTile("Wrong", stats.wrong.toString(), Palette.Bad)
        StatTile("Streak", stats.streak.toString(), Palette.Text, sub = "best ${stats.bestStreak}")
    }
}

@Composable
private fun RowScope.StatTile(label: String, value: String, color: Color, sub: String? = null) {
    Surface(
        modifier = Modifier.weight(1f).fillMaxHeight(),
        shape = RoundedCornerShape(14.dp),
        color = Palette.Surface,
        border = BorderStroke(1.dp, Palette.Outline),
    ) {
        Column(Modifier.padding(horizontal = 10.dp, vertical = 10.dp)) {
            Text(label.uppercase(), fontSize = 10.sp, letterSpacing = 0.8.sp, color = Palette.Muted, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(2.dp))
            Text(value, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = color, maxLines = 1)
            if (sub != null) Text(sub, fontSize = 10.sp, color = Palette.Muted, maxLines = 1)
        }
    }
}

@Composable
private fun DateCard(day: Int, month: String, year: Int, round: Round, onExplain: () -> Unit) {
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Text("$day $month", fontSize = 30.sp, fontWeight = FontWeight.SemiBold, color = Palette.Text, textAlign = TextAlign.Center)
        Text(
            year.toString(),
            fontSize = 72.sp,
            lineHeight = 76.sp,
            fontWeight = FontWeight.Black,
            color = Palette.Text,
            letterSpacing = (-1).sp,
        )
        Spacer(Modifier.height(12.dp))
        TimerText(round)
        Spacer(Modifier.height(10.dp))
        ResultLine(round)
        Spacer(Modifier.height(14.dp))
        Surface(
            onClick = onExplain,
            shape = RoundedCornerShape(50),
            color = Palette.AccentDim,
        ) {
            Row(Modifier.padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(painterResource(R.drawable.ic_info), contentDescription = null, tint = Palette.Accent, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("How is this calculated?", fontSize = 14.sp, color = Palette.Text, fontWeight = FontWeight.Medium)
            }
        }
    }
}

@Composable
private fun TimerText(round: Round) {
    var now by remember { mutableLongStateOf(SystemClock.elapsedRealtime()) }
    if (round is Round.Guessing) {
        LaunchedEffect(round) {
            while (true) withFrameMillis { now = SystemClock.elapsedRealtime() }
        }
    }
    val seconds = when (round) {
        is Round.Guessing -> ((now - round.startedAt).coerceAtLeast(0)) / 1000.0
        is Round.Answered -> round.seconds
        is Round.Revealed -> round.seconds
    }
    val color by animateColorAsState(
        when (round) {
            is Round.Guessing -> Palette.Text
            is Round.Answered -> if (round.isCorrect) Palette.Good else Palette.Bad
            is Round.Revealed -> Palette.Muted
        },
        label = "timerColor",
    )
    Text(
        formatSeconds(seconds),
        fontSize = 44.sp,
        fontWeight = FontWeight.Medium,
        style = LocalTextStyle.current.copy(fontFeatureSettings = "tnum"),
        color = color,
    )
}

@Composable
private fun ResultLine(round: Round) {
    val (text, color) = when (round) {
        is Round.Guessing -> "Which day of the week?" to Palette.Muted
        is Round.Answered ->
            if (round.isCorrect) "Correct · ${DAY_NAMES[round.correct]}" to Palette.Good
            else "Wrong · it was ${DAY_NAMES[round.correct]}" to Palette.Bad
        is Round.Revealed -> "Revealed · ${DAY_NAMES[round.correct]} (not scored)" to Palette.Muted
    }
    Text(text, fontSize = 16.sp, fontWeight = FontWeight.Medium, color = color, textAlign = TextAlign.Center)
}

@Composable
private fun DayGrid(round: Round, onGuess: (Int) -> Unit, onNext: () -> Unit) {
    val rows = listOf(listOf(0, 1, 2, 3), listOf(4, 5, 6, -1)) // -1 = Next / Skip cell
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        rows.forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { i ->
                    if (i >= 0) DayButton(i, round, onGuess) else NextButton(round, onNext)
                }
            }
        }
    }
}

@Composable
private fun RowScope.DayButton(index: Int, round: Round, onGuess: (Int) -> Unit) {
    val correct = when (round) {
        is Round.Answered -> round.correct
        is Round.Revealed -> round.correct
        else -> null
    }
    val guess = (round as? Round.Answered)?.guess
    val (container, border, content) = when {
        correct == null -> Triple(Palette.Surface, Palette.Outline, Palette.Text)
        index == correct -> Triple(Palette.GoodDim, Palette.Good, Palette.Good)
        index == guess -> Triple(Palette.BadDim, Palette.Bad, Palette.Bad)
        else -> Triple(Palette.Surface, Palette.Outline, Palette.Muted.copy(alpha = 0.5f))
    }
    val containerAnim by animateColorAsState(container, label = "dayBg")
    Surface(
        onClick = { onGuess(index) },
        enabled = round is Round.Guessing,
        modifier = Modifier.weight(1f).height(72.dp),
        shape = RoundedCornerShape(16.dp),
        color = containerAnim,
        border = BorderStroke(1.dp, border),
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Text(index.toString(), fontSize = 11.sp, color = Palette.Muted, fontFamily = FontFamily.Monospace)
            Text(DAY_SHORT[index], fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = content)
        }
    }
}

@Composable
private fun RowScope.NextButton(round: Round, onNext: () -> Unit) {
    val done = round !is Round.Guessing
    val container by animateColorAsState(if (done) Palette.Accent else Palette.Surface, label = "nextBg")
    val content = if (done) Color(0xFF14102E) else Palette.Muted
    Surface(
        onClick = onNext,
        modifier = Modifier.weight(1f).height(72.dp),
        shape = RoundedCornerShape(16.dp),
        color = container,
        border = if (done) null else BorderStroke(1.dp, Palette.Outline),
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Icon(painterResource(R.drawable.ic_arrow_forward), contentDescription = null, tint = content, modifier = Modifier.size(20.dp))
            Text(if (done) "Next" else "Skip", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = content)
        }
    }
}

internal fun formatSeconds(s: Double) = String.format(Locale.US, "%.1fs", s)
