package com.example.gymprogress.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.gymprogress.ui.modelsUi.WarmUpSet

@Composable
fun WarmUpProtocolTable(
    warmUpSets: List<WarmUpSet>,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {

        Row(modifier = Modifier.padding(vertical = 8.dp)) {
            Text(
                text = "Serie",
                modifier = Modifier.weight(1f),
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Peso (kg)",
                modifier = Modifier.weight(1f),
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Reps",
                modifier = Modifier.weight(1f),
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Descanso",
                modifier = Modifier.weight(1f),
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Notas",
                modifier = Modifier.weight(1f),
                fontWeight = FontWeight.Bold
            )
        }

        warmUpSets.forEach { set ->
            Row(modifier = Modifier.padding(vertical = 8.dp)) {
                Text(text = set.series, modifier = Modifier.weight(1f))
                Text(text = set.weight, modifier = Modifier.weight(1f))
                Text(text = set.reps, modifier = Modifier.weight(1f))
                Text(text = set.rest, modifier = Modifier.weight(1f))
                Text(text = set.notes, modifier = Modifier.weight(1f))
            }
        }
    }
}



@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    MaterialTheme{
        WarmUpProtocolTable(warmUpSets = listOf())
    }
}


