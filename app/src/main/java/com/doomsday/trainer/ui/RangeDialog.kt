package com.doomsday.trainer.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.doomsday.trainer.MAX_YEAR
import com.doomsday.trainer.MIN_YEAR

private val presets = listOf(
    1900 to 2099,
    2000 to 2099,
    1800 to 2199,
    1600 to 2999,
)

@Composable
fun RangeDialog(from: Int, to: Int, onDismiss: () -> Unit, onConfirm: (Int, Int) -> Unit) {
    var fromText by rememberSaveable { mutableStateOf(from.toString()) }
    var toText by rememberSaveable { mutableStateOf(to.toString()) }

    val f = fromText.toIntOrNull()
    val t = toText.toIntOrNull()
    val error = when {
        f == null || t == null -> "Enter two years."
        f < MIN_YEAR || t > MAX_YEAR -> "Years must be between $MIN_YEAR and $MAX_YEAR (Gregorian calendar)."
        f > t -> "\"From\" must not be after \"To\"."
        else -> null
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Palette.Surface,
        title = { Text("Year range") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Dates are drawn at random from this range.", color = Palette.Muted, fontSize = 14.sp)
                presets.chunked(2).forEach { pair ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        pair.forEach { (pf, pt) ->
                            val selected = f == pf && t == pt
                            Surface(
                                onClick = { fromText = pf.toString(); toText = pt.toString() },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) Palette.AccentDim else Palette.SurfaceHigh,
                                border = BorderStroke(1.dp, if (selected) Palette.Accent else Palette.Outline),
                            ) {
                                Text(
                                    "$pf – $pt",
                                    modifier = Modifier.padding(vertical = 10.dp),
                                    textAlign = TextAlign.Center,
                                    fontWeight = FontWeight.Medium,
                                    color = if (selected) Palette.Text else Palette.Muted,
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(2.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = fromText,
                        onValueChange = { fromText = it.filter(Char::isDigit).take(4) },
                        label = { Text("From") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = toText,
                        onValueChange = { toText = it.filter(Char::isDigit).take(4) },
                        label = { Text("To") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                    )
                }
                if (error != null) Text(error, color = Palette.Bad, fontSize = 13.sp, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(f!!, t!!) }, enabled = error == null) { Text("Apply") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}
