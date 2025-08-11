package com.example.gymprogress.ui.components

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.gymprogress.ui.modelsUi.ExerciseViewData
import java.io.File


@Composable
fun ExerciseItemView(
    exercise: ExerciseViewData,
    modifier: Modifier = Modifier,
    showPhoto: Boolean = true

) {
    if (showPhoto) {
        val photoPath = exercise.equipmentPhoto


        if (photoPath != null && photoPath.isNotBlank()) {
            AsyncImage(
                model = File(photoPath),
                contentDescription = "Foto del equipamiento para ${exercise.name}",
                modifier = Modifier
                    .size(50.dp)
                    .padding(top = 8.dp),
                contentScale = ContentScale.Crop,
                onSuccess = { successState ->

                },
                onError = { errorState ->


                }
            )
        } else {
            Text(
                "Error al cargar foto",
                color = Color.White,
                style = MaterialTheme.typography.bodySmall
            )
            Box(
                modifier = Modifier
                    .size(150.dp)
                    .background(Color.LightGray)
                    .padding(top = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "Añadir foto", color = Color.DarkGray
                )
            }
        }
    } else {


    }
    Column(modifier = modifier) {
        Text(
            text = exercise.name,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold
        )
        if (exercise.notes != null) {
            Text(
                text = "Notas: ${exercise.notes}",
                style = MaterialTheme.typography.bodySmall,
                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
            )
        }
        Spacer(modifier = Modifier.height(4.dp))

        if (exercise.sets.isEmpty()) {
            Text("No hay series registradas para este ejercicio.", style = MaterialTheme.typography.bodySmall)
        } else {
            exercise.sets.forEach { set ->
                SetItemView(set = set)
            }
        }
        Text(
             "Volumen del ejercicio: ${exercise.totalVolumeForExercise} kg",
             style = MaterialTheme.typography.labelSmall
         )
    }
}