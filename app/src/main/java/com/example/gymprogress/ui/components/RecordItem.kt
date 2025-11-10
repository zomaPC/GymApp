package com.example.gymprogress.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.gymprogress.domain.model.PersonalRecord
import com.example.gymprogress.domain.model.Record

@Composable
fun RecordItem(
    record: Record,
    showDivider: Boolean = true
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = record.type,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = "${record.weight} (${record.date})",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        if (showDivider) {
            Divider(
                color = MaterialTheme.colorScheme.outlineVariant,
                thickness = 1.dp,
                modifier = Modifier.padding(vertical = 4.dp)
            )
        }
    }
}

fun getSamplePersonalRecords(): List<PersonalRecord> {
    return listOf(
        PersonalRecord(
            exerciseName = "Press Plano con Barra",
            records = listOf(
                Record("1 RM", "100 kg", "15 Oct 2024"),
                Record("Máx. para 5 reps", "90 kg", "10 Oct 2024"),
                Record("Máx. para 8 reps", "80 kg", "05 Oct 2024")
            )
        ),
        PersonalRecord(
            exerciseName = "Sentadilla Libre",
            records = listOf(
                Record("1 RM", "120 kg", "12 Oct 2024"),
                Record("Máx. para 3 reps", "110 kg", "12 Oct 2024")
            )
        ),
        PersonalRecord(
            exerciseName = "Peso Muerto",
            records = listOf(
                Record("1 RM", "140 kg", "08 Oct 2024"),
                Record("Máx. para 5 reps", "125 kg", "08 Oct 2024")
            )
        )
    )
}
