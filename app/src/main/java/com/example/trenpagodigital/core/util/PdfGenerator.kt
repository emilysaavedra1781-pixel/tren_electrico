package com.example.trenpagodigital.core.util

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import com.example.trenpagodigital.domain.model.Transaccion
import java.io.File
import java.io.FileOutputStream

object PdfGenerator {
    fun generateReceipt(context: Context, transaccion: Transaccion): File? {
        val pdfDocument = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(300, 600, 1).create()
        val page = pdfDocument.startPage(pageInfo)
        val canvas: Canvas = page.canvas
        val paint = Paint()

        paint.textSize = 12f
        canvas.drawText("TrenPago Digital - Recibo", 10f, 25f, paint)
        paint.textSize = 10f
        canvas.drawText("Operación: ${transaccion.id}", 10f, 50f, paint)
        canvas.drawText("Fecha: ${transaccion.fecha}", 10f, 70f, paint)
        canvas.drawText("Tarjeta: ${transaccion.tarjetaId}", 10f, 90f, paint)
        canvas.drawText("Monto: S/ ${transaccion.monto}", 10f, 110f, paint)
        canvas.drawText("Estado: ${transaccion.estado}", 10f, 130f, paint)

        pdfDocument.finishPage(page)

        val file = File(context.getExternalFilesDir(null), "recibo_${transaccion.id}.pdf")
        try {
            pdfDocument.writeTo(FileOutputStream(file))
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        } finally {
            pdfDocument.close()
        }
        return file
    }
}
