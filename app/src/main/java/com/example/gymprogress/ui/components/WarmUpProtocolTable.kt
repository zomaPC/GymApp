package com.example.gymprogress.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.gymprogress.domain.model.WarmUpSet

@Composable
fun WarmUpProtocolTable(
    warmUpSets: List<WarmUpSet>,
    modifier: Modifier = Modifier,
    headers: List<String>
) {
    Column(
        modifier = modifier
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f), shape = MaterialTheme.shapes.medium)
            .padding(8.dp)
    ) {
        // Fila de la cabecera
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp, horizontal = 4.dp)
        ) {
            headers.forEach {
                Text(
                    text = it,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        // Filas de datos
        warmUpSets.forEach { set ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp, horizontal = 4.dp)
            ) {
                Text(text = set.series, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                Text(text = set.weight, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                Text(text = set.reps, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                Text(text = set.rest, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                Text(text = set.notes, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
        }
    }
}
