package com.example.photoeditor.ui.components

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.example.photoeditor.model.EditKey
import com.example.photoeditor.ui.theme.Spacing
import com.example.photoeditor.ui.theme.Tokens
import java.util.Locale

/** Slider edit. Ketuk dua kali label/nilai = reset ke 0. onCommit dipanggil saat jari dilepas. */
@Composable
fun EditSlider(
    key: EditKey,
    value: Float,
    onChange: (Float) -> Unit,
    onCommit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val changed = value != 0f
    val display = if (key == EditKey.Exposure) String.format(Locale.US, "%+.2f", value) else String.format(Locale.US, "%+d", value.toInt())
    Column(modifier.fillMaxWidth().padding(horizontal = Spacing.s4)) {
        Row(
            Modifier
                .fillMaxWidth()
                .heightIn(min = 32.dp)
                .pointerInput(key) {
                    detectTapGestures(onDoubleTap = { onChange(0f); onCommit() })
                },
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(key.label, style = MaterialTheme.typography.bodyMedium, color = if (changed) Tokens.Text else Tokens.TextMuted)
            Text(display, style = MaterialTheme.typography.labelSmall, color = if (changed) Tokens.Accent else Tokens.TextMuted)
        }
        Slider(
            value = value,
            onValueChange = onChange,
            onValueChangeFinished = onCommit,
            valueRange = key.min..key.max,
            colors = SliderDefaults.colors(
                thumbColor = Tokens.Text,
                activeTrackColor = Tokens.Accent,
                inactiveTrackColor = Tokens.Border,
            ),
            modifier = Modifier
                .heightIn(min = 48.dp)
                .semantics {
                    contentDescription = key.label
                    stateDescription = display
                },
        )
    }
}
