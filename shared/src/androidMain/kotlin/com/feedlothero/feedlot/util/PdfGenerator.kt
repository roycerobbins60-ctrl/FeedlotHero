package com.feedlothero.feedlot.util

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.os.Environment
import java.io.File
import java.io.FileOutputStream

actual class PdfGenerator actual constructor() {
    actual fun generateInvoicePdf(invoiceData: InvoiceData) {
        val document = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4 Size
        val page = document.startPage(pageInfo)
        val canvas: Canvas = page.canvas
        val paint = Paint()

        // Header
        paint.color = Color.BLACK
        paint.textSize = 24f
        paint.isFakeBoldText = true
        canvas.drawText("FEEDLOT HERO INVOICE", 50f, 50f, paint)

        paint.textSize = 12f
        paint.isFakeBoldText = false
        canvas.drawText("Customer: ${invoiceData.customer.name}", 50f, 80f, paint)
        canvas.drawText("Date Range: ${invoiceData.dateRange}", 50f, 100f, paint)

        // Table Header
        paint.isFakeBoldText = true
        var yPos = 140f
        canvas.drawText("Description", 50f, yPos, paint)
        canvas.drawText("Qty", 350f, yPos, paint)
        canvas.drawText("Rate", 420f, yPos, paint)
        canvas.drawText("Amount", 500f, yPos, paint)
        
        yPos += 5f
        canvas.drawLine(50f, yPos, 550f, yPos, paint)
        
        // Items
        paint.isFakeBoldText = false
        yPos += 20f
        invoiceData.lineItems.forEach { item ->
            canvas.drawText(item.description, 50f, yPos, paint)
            canvas.drawText("%.2f".format(item.quantity), 350f, yPos, paint)
            canvas.drawText("%.2f".format(item.rate), 420f, yPos, paint)
            canvas.drawText("%.2f".format(item.amount), 500f, yPos, paint)
            yPos += 20f
        }

        // Totals
        yPos += 10f
        canvas.drawLine(50f, yPos, 550f, yPos, paint)
        yPos += 30f
        paint.isFakeBoldText = true
        paint.textSize = 16f
        canvas.drawText("TOTAL DUE: $${"%.2f".format(invoiceData.totalAmount)}", 380f, yPos, paint)

        document.finishPage(page)

        // Save file (Simplified path for demo)
        val file = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), "Invoice_${invoiceData.customer.id}.pdf")
        document.writeTo(FileOutputStream(file))
        document.close()
    }
}
