package com.example.gymprogress.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.gymprogress.ui.state.SessionViewData

@Composable
fun SessionCard(
    session: SessionViewData,
    onClick: () -> Unit
)
{
        Card(
            modifier = Modifier.fillMaxWidth(),
            onClick = onClick,
            elevation = CardDefaults.cardElevation(2.dp)
        ){
            Column (
                modifier = Modifier.padding(16.dp)
            ){
                Row (
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ){
                    Text(session.day, style = MaterialTheme.typography.bodyMedium)
                    Text(session.date, style = MaterialTheme.typography.bodySmall)
                }
                SpacerHorizontal(8.dp)
                Column {
                    session.exerciseNames.forEach { name ->
                        Text(
                            name,
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines =  1,
                            overflow = TextOverflow.Ellipsis

                        )
                    }
                    SpacerHorizontal(8.dp)
                    Text(
                        "Volumen total: ${session.totalVolume} kg",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
}