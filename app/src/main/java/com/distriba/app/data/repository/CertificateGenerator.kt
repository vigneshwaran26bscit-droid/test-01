package com.distriba.app.data.repository

import android.content.ContentValues
import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import java.io.File
import java.io.FileOutputStream

object CertificateGenerator {
    fun saveCertificatePdf(
        context: Context,
        userName: String,
        completionDate: String,
        overallPercent: Int
    ): Result<String> = runCatching {
        val document = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(842, 595, 1).create() // A4 Landscape
        val page = document.startPage(pageInfo)
        val canvas = page.canvas

        // Clean background
        canvas.drawColor(Color.WHITE)

        // Outer blue border
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 10f
            color = Color.parseColor("#1565C0")
        }
        canvas.drawRoundRect(RectF(28f, 28f, 814f, 567f), 18f, 18f, borderPaint)

        // Inner subtle border
        val innerBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 2f
            color = Color.parseColor("#90CAF9")
        }
        canvas.drawRoundRect(RectF(42f, 42f, 800f, 553f), 12f, 12f, innerBorder)

        val centerX = 421f

        val brandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1565C0")
            textSize = 24f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        canvas.drawText("DISTRIBA · DISASTER MANAGEMENT & RELIEF", centerX, 118f, brandPaint)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F172A")
            textSize = 44f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        canvas.drawText("Certificate of Completion", centerX, 195f, titlePaint)

        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#475569")
            textSize = 18f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        canvas.drawText("This certifies that", centerX, 255f, bodyPaint)

        val namePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0D47A1")
            textSize = 36f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        canvas.drawText(userName, centerX, 315f, namePaint)

        // Divider under name
        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1565C0")
            strokeWidth = 2f
        }
        canvas.drawLine(220f, 332f, 622f, 332f, linePaint)

        canvas.drawText(
            "has successfully completed the Distriba Disaster Preparedness",
            centerX,
            382f,
            bodyPaint
        )
        canvas.drawText(
            "& Relief Distribution Learning Program (Score: $overallPercent%).",
            centerX,
            412f,
            bodyPaint
        )

        val metaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#334155")
            textSize = 16f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        canvas.drawText("Date Issued: $completionDate", 240f, 495f, metaPaint)
        canvas.drawText("Learn, Prepare, Respond", 602f, 495f, metaPaint)

        document.finishPage(page)

        val fileName = "Distriba_Certificate_${userName.replace(Regex("[^A-Za-z0-9]"), "_")}.pdf"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val values = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                put(MediaStore.Downloads.MIME_TYPE, "application/pdf")
                put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
            }
            val uri = context.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                ?: error("Unable to create certificate file in Downloads")
            context.contentResolver.openOutputStream(uri)?.use { out ->
                document.writeTo(out)
            } ?: error("Unable to write certificate file")
        } else {
            val dir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) ?: context.filesDir
            val outFile = File(dir, fileName)
            FileOutputStream(outFile).use { out -> document.writeTo(out) }
        }
        document.close()
        fileName
    }
}
