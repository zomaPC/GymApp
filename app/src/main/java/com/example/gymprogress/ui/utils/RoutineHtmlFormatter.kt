package com.example.gymprogress.ui.utils

object RoutineHtmlFormatter {

    fun generateHtml(routineText: String, routineType: String, days: Int): String {
        val sb = StringBuilder()

        sb.append("""
            <html>
            <head>
                <style>
                    body { font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, "Helvetica Neue", Arial, sans-serif; line-height: 1.6; padding: 25px; color: #333; }
                    h1 { color: #00529B; font-size: 28px; border-bottom: 3px solid #00529B; padding-bottom: 10px; margin-bottom: 15px; }
                    h2 { color: #333; font-size: 22px; margin-top: 30px; border-bottom: 1px solid #ccc; padding-bottom: 8px; }
                    .meta { background-color: #e7f3fe; border: 1px solid #b3d9ff; border-radius: 8px; padding: 15px; margin: 20px 0; font-size: 16px; }
                    ul { list-style-type: none; padding: 0; margin-top: 15px; }
                    li { background-color: #f9f9f9; border-left: 5px solid #00529B; padding: 12px; margin-bottom: 8px; font-size: 16px; }
                    strong { color: #000; }
                    p.footer { text-align: center; color: #aaa; margin-top: 50px; font-size: 12px; }
                </style>
            </head>
            <body>
        """.trimIndent())

        sb.append("<h1>Plan de Entrenamiento (IA)</h1>")
        sb.append("<div class='meta'><strong>Tipo:</strong> $routineType | <strong>Frecuencia:</strong> $days días/semana</div>")

        var inList = false
        routineText.lines().forEach { line ->
            val trimmedLine = line.trim()
            if (trimmedLine.startsWith("### ")) {
                if (inList) {
                    sb.append("</ul>")
                    inList = false
                }
                sb.append("<h2>${trimmedLine.substring(4)}</h2>")
            } else if (trimmedLine.startsWith("* **")) {
                if (!inList) {
                    sb.append("<ul>")
                    inList = true
                }
                val cleanLine = trimmedLine.substring(2)
                                    .replaceFirst("** |", "</strong> |")
                                    .replaceFirst("**", "<strong>")
                sb.append("<li>$cleanLine</li>")
            } else if (trimmedLine.isNotBlank()) {
                 if (inList) {
                    sb.append("</ul>")
                    inList = false
                }
                sb.append("<p>$trimmedLine</p>")
            }
        }
        if (inList) {
            sb.append("</ul>")
        }

        sb.append("<p class='footer'>Generado por Coach IA de GymProgress</p>")
        sb.append("</body></html>")

        return sb.toString()
    }
}
