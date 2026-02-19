package com.example.gymprogress.ui.utils

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object RoutineHtmlFormatter {

    fun generateHtml(routineText: String, routineType: String, days: Int): String {
        val currentDate = SimpleDateFormat("dd MMMM yyyy", Locale.getDefault()).format(Date())
        val sb = StringBuilder()

        sb.append("""
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="UTF-8">
                <style>
                    /* Base Styles */
                    body {
                        font-family: 'Helvetica Neue', Helvetica, Arial, sans-serif;
                        color: #2c3e50;
                        line-height: 1.6;
                        margin: 0;
                        padding: 30px;
                        background-color: #ffffff;
                    }
                    
                    /* Header Styles */
                    .header {
                        text-align: center;
                        margin-bottom: 40px;
                        padding-bottom: 20px;
                        border-bottom: 3px solid #1976D2;
                    }
                    .header h1 {
                        color: #1976D2;
                        font-size: 32px;
                        margin: 0;
                        text-transform: uppercase;
                        letter-spacing: 1.5px;
                    }
                    .header p {
                        color: #7f8c8d;
                        font-size: 14px;
                        margin-top: 5px;
                    }

                    /* Meta Information Card */
                    .meta-card {
                        background-color: #f8f9fa;
                        border-left: 5px solid #1976D2;
                        border-radius: 4px;
                        padding: 15px 20px;
                        margin-bottom: 30px;
                        font-size: 16px;
                        display: flex;
                        justify-content: space-between;
                        box-shadow: 0 2px 4px rgba(0,0,0,0.05);
                    }
                    .meta-item strong {
                        color: #34495e;
                        font-weight: 700;
                    }

                    /* Day Cards (The "### Día X" headers) */
                    .day-container {
                        margin-bottom: 30px;
                        page-break-inside: avoid; /* Intenta no cortar un día a la mitad entre páginas */
                    }
                    h2 {
                        background-color: #1976D2;
                        color: white;
                        font-size: 20px;
                        padding: 12px 20px;
                        margin: 0;
                        border-radius: 8px 8px 0 0;
                        text-shadow: 1px 1px 2px rgba(0,0,0,0.2);
                    }

                    /* Exercise Lists */
                    ul {
                        list-style-type: none;
                        padding: 0;
                        margin: 0;
                        background-color: #ffffff;
                        border: 1px solid #e0e0e0;
                        border-top: none;
                        border-radius: 0 0 8px 8px;
                        box-shadow: 0 2px 5px rgba(0,0,0,0.05);
                    }
                    li {
                        padding: 15px 20px;
                        border-bottom: 1px solid #f0f0f0;
                        font-size: 15px;
                        display: flex;
                        align-items: center;
                    }
                    li:last-child {
                        border-bottom: none;
                    }
                    
                    /* Styling the exercise name (bold text) */
                    li strong {
                        color: #2c3e50;
                        font-size: 16px;
                        margin-right: 10px;
                    }
                    
                    /* The " | Series x Reps" part */
                    .reps-info {
                        color: #1976D2;
                        font-weight: 600;
                        background-color: #e3f2fd;
                        padding: 4px 10px;
                        border-radius: 12px;
                        font-size: 14px;
                    }

                    /* Notes or extra text */
                    p.note {
                        background-color: #fff3cd;
                        color: #856404;
                        padding: 12px;
                        border-radius: 4px;
                        border-left: 4px solid #ffeeba;
                        font-size: 14px;
                        margin-top: 15px;
                    }

                    /* Footer */
                    .footer {
                        text-align: center;
                        color: #bdc3c7;
                        margin-top: 50px;
                        font-size: 12px;
                        border-top: 1px solid #ecf0f1;
                        padding-top: 20px;
                    }
                </style>
            </head>
            <body>
        """.trimIndent())

        // Header Structure
        sb.append("""
            <div class='header'>
                <h1>Plan de Entrenamiento</h1>
                <p>Generado con Inteligencia Artificial el $currentDate</p>
            </div>
            
            <div class='meta-card'>
                <span class='meta-item'><strong>Objetivo/Tipo:</strong> $routineType</span>
                <span class='meta-item'><strong>Frecuencia:</strong> $days días por semana</span>
            </div>
        """.trimIndent())

        var inList = false
        var isFirstDay = true

        routineText.lines().forEach { line ->
            val trimmedLine = line.trim()

            // Si encuentra un día (ej. ### Día 1: Pecho)
            if (trimmedLine.startsWith("### ")) {
                if (inList) {
                    sb.append("</ul></div>") // Cierra la lista y el div del día anterior
                    inList = false
                } else if (!isFirstDay) {
                    sb.append("</div>") // Cierra un div suelto si no había lista
                }

                // Abre el contenedor del día
                sb.append("<div class='day-container'>")
                // Limpia los asteriscos extra del título si la IA los puso
                val dayTitle = trimmedLine.substring(4).replace("**", "")
                sb.append("<h2>$dayTitle</h2>")
                isFirstDay = false

            }
            // Si encuentra un ejercicio (ej. * **Press Banca** | 3 x 10)
            else if (trimmedLine.startsWith("* **")) {
                if (!inList) {
                    sb.append("<ul>")
                    inList = true
                }

                // Separar el nombre del ejercicio de las series/reps usando el "|"
                val parts = trimmedLine.substring(2).split("|")
                if (parts.size >= 2) {
                    val exerciseName = parts[0].replace("**", "").trim()
                    val setsReps = parts[1].trim()

                    sb.append("<li>")
                    sb.append("<strong>$exerciseName</strong>")
                    sb.append("<span class='reps-info'>$setsReps</span>")
                    sb.append("</li>")
                } else {
                    // Fallback por si la IA no usó el "|" correctamente
                    val cleanLine = trimmedLine.substring(2)
                        .replaceFirst("**", "<strong>")
                        .replaceFirst("**", "</strong>")
                    sb.append("<li>$cleanLine</li>")
                }
            }
            // Notas o texto normal
            else if (trimmedLine.isNotBlank()) {
                if (inList) {
                    sb.append("</ul>")
                    inList = false
                }

                // Si es una "Nota:", darle estilo de alerta
                if (trimmedLine.startsWith("Nota:") || trimmedLine.startsWith("* Nota:")) {
                    sb.append("<p class='note'>${trimmedLine.replace("* Nota:", "<strong>Nota:</strong>")}</p>")
                } else {
                    sb.append("<p>$trimmedLine</p>")
                }
            }
        }

        if (inList) {
            sb.append("</ul></div>")
        } else if (!isFirstDay) {
            sb.append("</div>")
        }

        sb.append("<div class='footer'>GymProgress - Coach IA</div>")
        sb.append("</body></html>")

        return sb.toString()
    }
}