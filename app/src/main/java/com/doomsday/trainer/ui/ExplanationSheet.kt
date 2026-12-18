package com.doomsday.trainer.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.doomsday.trainer.DAY_NAMES
import com.doomsday.trainer.Explanation
import com.doomsday.trainer.SimpleDate
import com.doomsday.trainer.Step

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExplanationSheet(date: SimpleDate, explanation: Explanation, onDismiss: () -> Unit) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = Palette.Background,
        contentColor = Palette.Text,
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text("How it's calculated", fontSize = 13.sp, color = Palette.Muted)
            Text(date.label, fontSize = 26.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            explanation.steps.forEach { StepCard(it) }
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Palette.GoodDim,
                border = BorderStroke(1.dp, Palette.Good),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    "${date.label} is a ${DAY_NAMES[explanation.answer]}",
                    modifier = Modifier.padding(16.dp),
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Palette.Good,
                )
            }
            Text(
                "Days are numbered Sunday = 0 to Saturday = 6. \"mod 7\" means the remainder after dividing by 7.",
                fontSize = 12.sp,
                color = Palette.Muted,
            )
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun StepCard(step: Step) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Palette.Surface,
        border = BorderStroke(1.dp, Palette.Outline),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(step.title, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                Spacer(Modifier.width(8.dp))
                Surface(shape = RoundedCornerShape(50), color = Palette.AccentDim) {
                    Text(
                        step.result,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Palette.Accent,
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                step.body,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = Palette.Muted,
            )
        }
    }
}
