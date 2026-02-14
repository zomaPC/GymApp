package com.example.gymprogress.ui.utils

import android.content.Context
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient

object PdfPrinter {

    fun printHtml(context: Context, htmlContent: String, jobName: String) {
        // Creamos un WebView invisible para renderizar el HTML
        val webView = WebView(context)

        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest) = false

            // Esperamos a que termine de cargar para imprimir
            override fun onPageFinished(view: WebView, url: String) {
                createWebPrintJob(view, context, jobName)
                // Limpiamos el WebView después (opcional, pero buena práctica)
                // Nota: No podemos destruir el WebView inmediatamente o la impresión fallará,
                // el sistema de impresión maneja su ciclo de vida en este contexto.
            }
        }

        // Cargamos el HTML
        webView.loadDataWithBaseURL(null, htmlContent, "text/HTML", "UTF-8", null)
    }

    private fun createWebPrintJob(webView: WebView, context: Context, jobName: String) {
        // Obtenemos el servicio de impresión
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager

        // Creamos el adaptador
        val printAdapter = webView.createPrintDocumentAdapter(jobName)

        // Configuramos atributos (A4, Color, etc.)
        val builder = PrintAttributes.Builder()
        builder.setMediaSize(PrintAttributes.MediaSize.ISO_A4)

        // Lanzamos la impresión
        printManager?.print(
            jobName,
            printAdapter,
            builder.build()
        )
    }
}