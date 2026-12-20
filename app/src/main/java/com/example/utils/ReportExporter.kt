package com.example.utils

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.example.domain.MonthlyReportSummary
import java.io.File
import java.io.FileOutputStream

object ReportExporter {

    fun exportMonthlyReportPdf(
        context: Context,
        userName: String,
        summary: MonthlyReportSummary
    ): File {
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(dir, "INTIZOM_Hisobot_${summary.monthLabel.replace(" ", "_")}.pdf")

        val pdf = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = pdf.startPage(pageInfo)
        val canvas = page.canvas

        val bgPaint = Paint().apply { color = Color.parseColor("#F8FAFC") }
        canvas.drawRect(0f, 0f, 595f, 842f, bgPaint)

        // Header banner
        val headerPaint = Paint().apply {
            shader = LinearGradient(
                0f, 0f, 595f, 140f,
                Color.parseColor("#1E3A8A"),
                Color.parseColor("#0F172A"),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, 595f, 140f, headerPaint)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#F59E0B")
            textSize = 26f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 16f
        }
        canvas.drawText("INTIZOM — OYLIK HISOBOT", 36f, 56f, titlePaint)
        canvas.drawText("${summary.monthLabel}  |  $userName", 36f, 88f, subtitlePaint)
        canvas.drawText("Daraja: ${summary.levelEnd.badgeEmoji} ${summary.levelEnd.titleUz}", 36f, 114f, subtitlePaint)

        // Metrics rows
        val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#CBD5E1")
            style = Paint.Style.STROKE
            strokeWidth = 1.5f
        }
        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#475569")
            textSize = 13f
        }
        val valuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F172A")
            textSize = 18f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }

        val rows = listOf(
            "Umumiy yig'ilgan ball" to "${summary.totalPoints} ball",
            "O'rtacha kunlik ball" to String.format("%.1f ball", summary.averageDailyPoints),
            "Intizom foizi" to "${summary.disciplinePercent}%",
            "Ketma-ket mukammal kunlar (Streak)" to "${summary.currentStreak} kun",
            "Eng yaxshi kun" to "${summary.bestDayLabel} (${summary.bestDayPoints} ball)",
            "Eng qiyin kun" to "${summary.worstDayLabel} (${summary.worstDayPoints} ball)",
            "Eng yaxshi bajarilgan vazifa" to summary.bestCompletedTask,
            "Eng ko'p kechiktirilgan/o'tkazilgan" to summary.mostSkippedTask,
            "Daraja o'zgarishi" to "${summary.levelStart.titleUz} → ${summary.levelEnd.titleUz}",
            "Vazifalar (Vaqtida / Kech / O'tkazilgan)" to "${summary.completedCount} / ${summary.lateCount} / ${summary.skippedCount}"
        )

        var y = 175f
        rows.forEach { (label, value) ->
            val rect = RectF(36f, y, 559f, y + 52f)
            canvas.drawRoundRect(rect, 10f, 10f, cardPaint)
            canvas.drawRoundRect(rect, 10f, 10f, borderPaint)
            canvas.drawText(label, 52f, y + 21f, labelPaint)
            canvas.drawText(value, 52f, y + 42f, valuePaint)
            y += 62f
        }

        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#64748B")
            textSize = 11f
        }
        canvas.drawText("INTIZOM shaxsiy rivojlanish ilovasi orqali yaratildi.", 36f, 815f, footerPaint)

        pdf.finishPage(page)
        FileOutputStream(file).use { pdf.writeTo(it) }
        pdf.close()
        return file
    }

    fun exportMonthlyReportImage(
        context: Context,
        userName: String,
        summary: MonthlyReportSummary
    ): File {
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(dir, "INTIZOM_Natija_${summary.monthLabel.replace(" ", "_")}.png")

        val width = 1080
        val height = 1350
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val bgPaint = Paint().apply {
            shader = LinearGradient(
                0f, 0f, width.toFloat(), height.toFloat(),
                Color.parseColor("#0F172A"),
                Color.parseColor("#1E3A8A"),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        val goldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#F59E0B")
            textSize = 48f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val whiteTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 36f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#CBD5E1")
            textSize = 28f
        }
        canvas.drawText("INTIZOM • OYLIK NATIJA", 72f, 110f, goldPaint)
        canvas.drawText("$userName — ${summary.monthLabel}", 72f, 168f, whiteTitlePaint)
        canvas.drawText("Daraja: ${summary.levelEnd.badgeEmoji} ${summary.levelEnd.titleUz}", 72f, 218f, subPaint)

        val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(35, 255, 255, 255)
        }
        val metricLabel = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#94A3B8")
            textSize = 26f
        }
        val metricVal = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 38f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }

        val stats = listOf(
            "Umumiy ball" to "${summary.totalPoints} ball",
            "Intizom darajasi" to "${summary.disciplinePercent}%",
            "O'rtacha kunlik" to String.format("%.1f ball", summary.averageDailyPoints),
            "Streak (ketma-ket)" to "${summary.currentStreak} kun",
            "Eng yaxshi kun" to "${summary.bestDayLabel} (${summary.bestDayPoints})",
            "Eng zo'r vazifa" to summary.bestCompletedTask
        )

        var y = 270f
        stats.forEach { (k, v) ->
            val rect = RectF(72f, y, (width - 72).toFloat(), y + 140f)
            canvas.drawRoundRect(rect, 28f, 28f, cardPaint)
            canvas.drawText(k, 108f, y + 52f, metricLabel)
            canvas.drawText(v, 108f, y + 106f, metricVal)
            y += 165f
        }

        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        bitmap.recycle()
        return file
    }

    fun shareFile(context: Context, file: File, mimeType: String, chooserTitle: String) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, chooserTitle))
    }

    fun shareTextSummary(context: Context, text: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(intent, "Natijani ulashish"))
    }
}
