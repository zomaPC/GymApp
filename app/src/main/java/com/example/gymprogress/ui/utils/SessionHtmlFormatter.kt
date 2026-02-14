package com.example.gymprogress.ui.utils

import android.os.Build
import androidx.annotation.RequiresApi
import com.example.gymprogress.domain.model.Session
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

object SessionHtmlFormatter {
    @RequiresApi(Build.VERSION_CODES.O)
    fun generateHtml(session: Session): String {
        val dateFormatter = DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL)
        val formattedDate = LocalDate.parse(session.date).format(dateFormatter)
        val sb = StringBuilder()

        sb.append("""
            <html>
            <head>
                <style>
                    body { font-family: Helvetica, Arial, sans-serif; padding: 20px; color: #333; }
                    h1 { color: #1976D2; border-bottom: 2px solid #1976D2; padding-bottom: 10px; }
                    h2 { color: #444; margin-top: 20px; }
                    .meta { color: #666; font-style: italic; margin-bottom: 20px; }
                    .card { border: 1px solid #ddd; border-radius: 8px; padding: 15px; margin-bottom: 15px; background-color: #f9f9f9; }
                    .exercise-title { font-size: 1.2em; font-weight: bold; color: #000; margin-bottom: 5px; }
                    .notes { background-color: #fff3cd; padding: 10px; border-radius: 4px; border-left: 4px solid #ffc107; margin-bottom: 15px; }
                    ul { list-style-type: none; padding: 0; }
                    li { padding: 5px 0; border-bottom: 1px solid #eee; }
                    li:last-child { border-bottom: none; }
                </style>
            </head>
            <body>
        """.trimIndent())

        sb.append("<h1>Resumen de Entrenamiento</h1>")
        sb.append("<p class='meta'>$formattedDate | Día: ${session.day}</p>")

        if (!session.notes.isNullOrBlank()) {
            sb.append("<div class='notes'><strong>Notas de la sesión:</strong><br>${session.notes}</div>")
        }

        // Ejercicios
        if (session.exercises.isNotEmpty()) {
            sb.append("<h2>Ejercicios Realizados</h2>")

            session.exercises.forEach { exercise ->
                sb.append("<div class='card'>")
                sb.append("<div class='exercise-title'>${exercise.name.uppercase()}</div>")

                if (!exercise.notes.isNullOrBlank()) {
                    sb.append("<p style='color: #666; font-size: 0.9em;'><em>Nota: ${exercise.notes}</em></p>")
                }

                sb.append("<ul>")
                exercise.sets.forEachIndexed { index, set ->
                    sb.append("<li>")
                    sb.append("<strong>Set ${index + 1}:</strong> ${set.reps} reps")
                    if (set.weight > 0) sb.append(" con ${set.weight} kg")
                    if (set.restTime != null && set.restTime!! > 0) sb.append(" (Descanso: ${set.restTime}s)")
                    sb.append("</li>")
                }
                sb.append("</ul>")
                sb.append("</div>") // Cierre card
            }
        } else {
            sb.append("<p>No hay ejercicios registrados.</p>")
        }

        sb.append("<p style='text-align: center; color: #999; margin-top: 40px; font-size: 0.8em;'>Generado por GymProgress App</p>")
        sb.append("</body></html>")

        return sb.toString()
    }
}