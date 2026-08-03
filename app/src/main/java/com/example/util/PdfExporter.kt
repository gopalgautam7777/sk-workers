package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Environment
import android.widget.Toast
import androidx.core.content.FileProvider
import com.example.data.model.Advance
import com.example.data.model.Attendance
import com.example.data.model.Payment
import com.example.data.model.WorkRecord
import com.example.data.model.Worker
import java.io.File
import java.io.FileOutputStream

object PdfExporter {

    fun generateWorkerReportPdf(
        context: Context,
        worker: Worker,
        attendances: List<Attendance>,
        advances: List<Advance>,
        totalDays: Double,
        earnedWage: Double,
        totalAdvance: Double,
        remainingSalary: Double
    ): File? {
        val pdfDocument = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4 page size in points
        val page = pdfDocument.startPage(pageInfo)
        val canvas: Canvas = page.canvas

        val titlePaint = Paint().apply {
            color = Color.rgb(27, 94, 32)
            textSize = 22f
            isFakeBoldText = true
        }

        val subTitlePaint = Paint().apply {
            color = Color.DKGRAY
            textSize = 14f
        }

        val textPaint = Paint().apply {
            color = Color.BLACK
            textSize = 12f
        }

        val boldPaint = Paint().apply {
            color = Color.BLACK
            textSize = 12f
            isFakeBoldText = true
        }

        var y = 40f
        canvas.drawText("SK Workers - मिस्त्री हिसाब रिपोर्ट", 40f, y, titlePaint)
        y += 25f
        canvas.drawText("मिस्त्री नाम: ${worker.name}", 40f, y, subTitlePaint)
        y += 18f
        canvas.drawText("कामको प्रकार: ${worker.workType} | दैनिक ज्याला: ${NepaliFormatter.formatMoney(worker.dailyWage)}", 40f, y, subTitlePaint)
        y += 25f

        // Draw Summary Box
        val boxPaint = Paint().apply {
            color = Color.rgb(232, 245, 233)
            style = Paint.Style.FILL
        }
        canvas.drawRect(40f, y, 555f, y + 80f, boxPaint)

        val borderPaint = Paint().apply {
            color = Color.rgb(46, 125, 50)
            style = Paint.Style.STROKE
            strokeWidth = 1.5f
        }
        canvas.drawRect(40f, y, 555f, y + 80f, borderPaint)

        canvas.drawText("जम्मा काम गरेको दिन: $totalDays दिन", 55f, y + 25f, boldPaint)
        canvas.drawText("जम्मा कमाएको ज्याला: ${NepaliFormatter.formatMoney(earnedWage)}", 55f, y + 50f, boldPaint)
        canvas.drawText("जम्मा पेस्की रकम: ${NepaliFormatter.formatMoney(totalAdvance)}", 300f, y + 25f, boldPaint)
        canvas.drawText("दिन बाँकी तलब: ${NepaliFormatter.formatMoney(remainingSalary)}", 300f, y + 50f, boldPaint)

        y += 105f

        // Attendance Table Title
        canvas.drawText("हाजिरी विवरण (${attendances.size} वटा रिकॉर्ड)", 40f, y, boldPaint)
        y += 15f

        canvas.drawLine(40f, y, 555f, y, borderPaint)
        y += 15f

        canvas.drawText("मिती", 45f, y, boldPaint)
        canvas.drawText("स्थिति", 200f, y, boldPaint)
        canvas.drawText("गणना", 400f, y, boldPaint)
        y += 10f
        canvas.drawLine(40f, y, 555f, y, borderPaint)
        y += 15f

        attendances.take(15).forEach { att ->
            val statusLabel = when (att.status) {
                "PRESENT" -> "उपस्थित (Present)"
                "HALF_DAY" -> "आधा दिन (Half Day)"
                else -> "अनुपस्थित (Absent)"
            }
            canvas.drawText(att.date, 45f, y, textPaint)
            canvas.drawText(statusLabel, 200f, y, textPaint)
            canvas.drawText("${att.dayValue} दिन", 400f, y, textPaint)
            y += 18f
        }

        y += 20f
        // Advances Table Title
        canvas.drawText("पेस्की विवरण (${advances.size} वटा रिकॉर्ड)", 40f, y, boldPaint)
        y += 15f

        canvas.drawLine(40f, y, 555f, y, borderPaint)
        y += 15f

        canvas.drawText("मिती", 45f, y, boldPaint)
        canvas.drawText("रकम", 200f, y, boldPaint)
        canvas.drawText("टिप्पणी", 350f, y, boldPaint)
        y += 10f
        canvas.drawLine(40f, y, 555f, y, borderPaint)
        y += 15f

        advances.take(15).forEach { adv ->
            canvas.drawText(adv.date, 45f, y, textPaint)
            canvas.drawText(NepaliFormatter.formatMoney(adv.amount), 200f, y, textPaint)
            canvas.drawText(adv.remarks.ifEmpty { "-" }, 350f, y, textPaint)
            y += 18f
        }

        // Footer
        canvas.drawText("SK Workers App - Generated Report", 40f, 810f, subTitlePaint)

        pdfDocument.finishPage(page)

        return savePdfToFile(context, pdfDocument, "Worker_${worker.name}_Report.pdf")
    }

    fun generateWorkAndPaymentPdf(
        context: Context,
        workRecords: List<WorkRecord>,
        payments: List<Payment>,
        totalWorkAmount: Double,
        totalPaymentReceived: Double,
        remainingDue: Double
    ): File? {
        val pdfDocument = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = pdfDocument.startPage(pageInfo)
        val canvas: Canvas = page.canvas

        val titlePaint = Paint().apply {
            color = Color.rgb(27, 94, 32)
            textSize = 22f
            isFakeBoldText = true
        }

        val textPaint = Paint().apply {
            color = Color.BLACK
            textSize = 12f
        }

        val boldPaint = Paint().apply {
            color = Color.BLACK
            textSize = 12f
            isFakeBoldText = true
        }

        var y = 40f
        canvas.drawText("SK Workers - काम तथा भुक्तानी रिपोर्ट", 40f, y, titlePaint)
        y += 30f

        // Draw Summary Box
        val boxPaint = Paint().apply {
            color = Color.rgb(232, 245, 233)
            style = Paint.Style.FILL
        }
        canvas.drawRect(40f, y, 555f, y + 70f, boxPaint)

        canvas.drawText("जम्मा कामको रकम: ${NepaliFormatter.formatMoney(totalWorkAmount)}", 55f, y + 25f, boldPaint)
        canvas.drawText("प्राप्त भुक्तानी: ${NepaliFormatter.formatMoney(totalPaymentReceived)}", 55f, y + 50f, boldPaint)
        canvas.drawText("लिन बाँकी रकम: ${NepaliFormatter.formatMoney(remainingDue)}", 300f, y + 37f, boldPaint)

        y += 95f

        canvas.drawText("काम विवरणहरू (${workRecords.size})", 40f, y, boldPaint)
        y += 15f

        workRecords.take(12).forEach { work ->
            canvas.drawText("${work.date} | ${work.workName} | Qty: ${work.quantity} ${work.unit} @ ${work.rate} = ${NepaliFormatter.formatMoney(work.totalAmount)}", 45f, y, textPaint)
            y += 18f
        }

        y += 25f
        canvas.drawText("भुक्तानी विवरणहरू (${payments.size})", 40f, y, boldPaint)
        y += 15f

        payments.take(12).forEach { p ->
            canvas.drawText("${p.date} | प्राप्त रकम: ${NepaliFormatter.formatMoney(p.amount)} | ${p.remarks}", 45f, y, textPaint)
            y += 18f
        }

        pdfDocument.finishPage(page)
        return savePdfToFile(context, pdfDocument, "Work_Payment_Report.pdf")
    }

    private fun savePdfToFile(context: Context, pdfDocument: PdfDocument, filename: String): File? {
        return try {
            val fileDir = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS) ?: context.filesDir
            val pdfFile = File(fileDir, filename)
            val outputStream = FileOutputStream(pdfFile)
            pdfDocument.writeTo(outputStream)
            pdfDocument.close()
            outputStream.close()
            pdfFile
        } catch (e: Exception) {
            e.printStackTrace()
            pdfDocument.close()
            null
        }
    }

    fun sharePdfFile(context: Context, file: File) {
        try {
            val uri: Uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, "PDF सेयर गर्नुहोस्"))
        } catch (e: Exception) {
            Toast.makeText(context, "फाइल सेयर गर्न सकिएन: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }
}
