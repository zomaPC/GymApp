package com.example.gymprogress.ui.utils

import com.example.gymprogress.ui.state.ProfileUiState
import com.example.gymprogress.data.entities.BodyMeasurement
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ProfileHtmlFormatter {

    fun generateHtml(
        userState: ProfileUiState,
        latestMeasurement: BodyMeasurement?,
        bmiValue: Double,
        bmiLabel: String
    ): String {
        // Fecha actual del reporte
        val currentDate = SimpleDateFormat("dd MMMM yyyy", Locale.getDefault()).format(Date())

        val sb = StringBuilder()

        // Estilos CSS (Igual que antes)
        sb.append("""
            <html>
            <head>
                <style>
                    body { font-family: Helvetica, Arial, sans-serif; padding: 30px; color: #333; line-height: 1.6; }
                    .header { text-align: center; margin-bottom: 40px; border-bottom: 3px solid #1976D2; padding-bottom: 20px; }
                    .header h1 { margin: 0; color: #1976D2; text-transform: uppercase; letter-spacing: 2px; }
                    .header p { margin: 5px 0; color: #666; }
                    
                    .section { margin-bottom: 30px; background: #fdfdfd; border: 1px solid #eee; border-radius: 8px; padding: 20px; }
                    .section-title { font-size: 1.2em; font-weight: bold; color: #444; border-bottom: 1px solid #ddd; padding-bottom: 10px; margin-bottom: 15px; }
                    
                    .grid { display: table; width: 100%; border-collapse: collapse; }
                    .row { display: table-row; }
                    .cell { display: table-cell; width: 50%; padding: 8px; border-bottom: 1px solid #f0f0f0; }
                    .label { font-weight: bold; color: #555; }
                    .value { text-align: right; color: #000; }
                    
                    .highlight-card { background-color: #e3f2fd; border-left: 5px solid #1976D2; padding: 15px; margin-bottom: 20px; }
                    .bmi-score { font-size: 2em; font-weight: bold; color: #1976D2; }
                    
                    .footer { margin-top: 50px; text-align: center; font-size: 0.8em; color: #999; border-top: 1px solid #eee; padding-top: 20px; }
                </style>
            </head>
            <body>
        """.trimIndent())

        // Header
        sb.append("""
            <div class='header'>
                <h1>Reporte de Progreso</h1>
                <p>Generado el: $currentDate</p>
                <p>Usuario: ${userState.currentUserName ?: "Usuario"}</p>
            </div>
        """.trimIndent())

        // Sección Resumen (IMC)
        sb.append("<div class='section'>")
        sb.append("<div class='section-title'>Resumen General</div>")

        sb.append("""
            <div class='highlight-card'>
                <div>Índice de Masa Corporal (IMC)</div>
                <div class='bmi-score'>${String.format("%.1f", bmiValue)}</div>
                <div>$bmiLabel</div>
            </div>
        """.trimIndent())

        sb.append("<div class='grid'>")
        sb.append(rowHtml("Peso Actual", "${userState.weight ?: "--"} kg"))
        sb.append(rowHtml("Altura", "${userState.height ?: "--"} cm"))
        sb.append(rowHtml("Edad", "${userState.age ?: "--"} años"))
        sb.append(rowHtml("Género", userState.gender ?: "--"))
        sb.append("</div></div>")

        // Sección Medidas Corporales
        if (latestMeasurement != null) {
            // CORRECCIÓN AQUÍ: Usamos latestMeasurement.date directamente
            val measureDate = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(latestMeasurement.date)

            sb.append("<div class='section'>")
            sb.append("<div class='section-title'>Medidas Corporales ($measureDate)</div>")
            sb.append("<div class='grid'>")

            latestMeasurement.bodyFatPercentage?.let { sb.append(rowHtml("% Grasa Corporal", "$it %")) }
            latestMeasurement.chestCircumference?.let { sb.append(rowHtml("Pecho", "$it cm")) }
            latestMeasurement.armCircumference?.let { sb.append(rowHtml("Brazo", "$it cm")) }
            latestMeasurement.waistCircumference?.let { sb.append(rowHtml("Cintura", "$it cm")) }
            latestMeasurement.hipCircumference?.let { sb.append(rowHtml("Cadera", "$it cm")) }
            latestMeasurement.thighCircumference?.let { sb.append(rowHtml("Muslo", "$it cm")) }
            latestMeasurement.calfCircumference?.let { sb.append(rowHtml("Pantorrilla", "$it cm")) }

            sb.append("</div></div>")
        }

        // Footer
        sb.append("""
            <div class='footer'>
                <p>GymProgress App - Tu compañero de entrenamiento</p>
            </div>
            </body></html>
        """.trimIndent())

        return sb.toString()
    }

    private fun rowHtml(label: String, value: String): String {
        return """
            <div class='row'>
                <div class='cell label'>$label</div>
                <div class='cell value'>$value</div>
            </div>
        """.trimIndent()
    }
}