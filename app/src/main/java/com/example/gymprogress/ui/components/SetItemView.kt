package com.example.gymprogress.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.gymprogress.ui.modelsUi.SetViewData

@Composable
fun SetItemView(set: SetViewData) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 8.dp, top = 2.dp, bottom = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = "Serie ${set.setNumber}:",
            style = MaterialTheme.typography.bodyMedium
        )
        Text(
            text = "${set.weight} kg x ${set.reps} reps",
            style = MaterialTheme.typography.bodyMedium
        )
    }
    if (set.notes != null) {
        Text(
            text = "  Notas: ${set.notes}",
            style = MaterialTheme.typography.bodySmall,
            fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
            modifier = Modifier.padding(start = 16.dp)
        )
    }
}