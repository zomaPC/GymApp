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
import com.example.gymprogress.domain.model.WarmUpSet
import androidx.compose.runtime.key

@Composable
fun WarmUpProtocolTable(
    warmUpSets: List<WarmUpSet>,
    modifier: Modifier = Modifier,
    headers: List<String>
) {
    Column(modifier = modifier) {

        Row(modifier = Modifier.padding(vertical = 8.dp)) {
            headers.forEach {
                key(it) {
                    Text(
                        text = it,
                        modifier = Modifier.weight(1f),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        warmUpSets.forEach { set ->
            key(set.series) {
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
}
