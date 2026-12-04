package com.example.data

import android.content.ContentValues
import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.example.model.PortfolioContent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream

data class GeneratedResumePdf(
    val shareableUri: Uri,
    val savedToDownloads: Boolean,
    val fileName: String
)

class ResumePdfGenerator(private val context: Context) {

    suspend fun generateAndDownload(content: PortfolioContent): Result<GeneratedResumePdf> =
        withContext(Dispatchers.IO) {
            runCatching {
                val pdfBytes = renderResumePdfBytes(content)
                val fileName = "resume.pdf"

                // 1. Write to app cache for reliable FileProvider viewing & sharing across all API levels
                val resumeDir = File(context.cacheDir, "resume").apply { mkdirs() }
                val cacheFile = File(resumeDir, fileName)
                FileOutputStream(cacheFile).use { it.write(pdfBytes) }

                val shareableUri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    cacheFile
                )

                // 2. Also export a copy directly into Downloads/ via MediaStore on API 29+ (zero permissions)
                val savedToDownloads = saveToPublicDownloadsIfSupported(fileName, pdfBytes)

                GeneratedResumePdf(
                    shareableUri = shareableUri,
                    savedToDownloads = savedToDownloads,
                    fileName = fileName
                )
            }
        }

    private fun saveToPublicDownloadsIfSupported(fileName: String, bytes: ByteArray): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            return false
        }
        return runCatching {
            val resolver = context.contentResolver
            val values = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                put(MediaStore.Downloads.MIME_TYPE, "application/pdf")
                put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                put(MediaStore.Downloads.IS_PENDING, 1)
            }
            val collection = MediaStore.Downloads.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
            val uri = resolver.insert(collection, values) ?: return false
            resolver.openOutputStream(uri)?.use { out ->
                out.write(bytes)
            } ?: return false
            values.clear()
            values.put(MediaStore.Downloads.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
            true
        }.getOrDefault(false)
    }

    private fun renderResumePdfBytes(content: PortfolioContent): ByteArray {
        val document = PdfDocument()
        val pageWidth = 595 // A4 points (72 dpi)
        val pageHeight = 842
        val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
        val page = document.startPage(pageInfo)
        val canvas = page.canvas

        val margin = 42f
        val contentWidth = pageWidth - (margin * 2)
        var y = 48f

        val inkDark = Color.rgb(16, 24, 40)
        val inkMuted = Color.rgb(71, 84, 103)
        val accentCobalt = Color.rgb(29, 78, 216)
        val dividerGray = Color.rgb(218, 222, 228)

        val namePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = inkDark
            textSize = 24f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val rolePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentCobalt
            textSize = 12.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val metaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = inkMuted
            textSize = 9.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        val sectionHeaderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentCobalt
            textSize = 10.5f
            letterSpacing = 0.08f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val itemTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = inkDark
            textSize = 11f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = inkDark
            textSize = 9.8f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = dividerGray
            strokeWidth = 1f
        }

        fun drawWrappedText(
            text: String,
            paint: Paint,
            startX: Float,
            maxWidth: Float,
            lineSpacing: Float = 13.5f
        ) {
            val words = text.split(" ")
            var line = StringBuilder()
            for (word in words) {
                val candidate = if (line.isEmpty()) word else "$line $word"
                if (paint.measureText(candidate) <= maxWidth) {
                    line = StringBuilder(candidate)
                } else {
                    if (line.isNotEmpty()) {
                        canvas.drawText(line.toString(), startX, y, paint)
                        y += lineSpacing
                    }
                    line = StringBuilder(word)
                }
            }
            if (line.isNotEmpty()) {
                canvas.drawText(line.toString(), startX, y, paint)
                y += lineSpacing
            }
        }

        fun drawSectionHeader(title: String) {
            y += 8f
            canvas.drawText(title, margin, y, sectionHeaderPaint)
            y += 5f
            canvas.drawLine(margin, y, pageWidth - margin, y, linePaint)
            y += 14f
        }

        // Header
        val profile = content.profile
        canvas.drawText(profile.name, margin, y, namePaint)
        y += 18f
        canvas.drawText(profile.role, margin, y, rolePaint)
        y += 15f
        canvas.drawText(
            "${profile.location}  •  ${profile.email}  •  ${profile.githubHandle}",
            margin,
            y,
            metaPaint
        )
        y += 12f
        canvas.drawText(profile.linkedInHandle, margin, y, metaPaint)
        y += 12f
        canvas.drawLine(margin, y, pageWidth - margin, y, linePaint)
        y += 15f

        // Summary
        drawWrappedText(profile.bio, bodyPaint, margin, contentWidth)

        // Experience
        drawSectionHeader("EXPERIENCE")
        content.experiences.forEach { exp ->
            canvas.drawText("${exp.role} — ${exp.company}", margin, y, itemTitlePaint)
            val periodText = "${exp.period} | ${exp.location}"
            val periodWidth = metaPaint.measureText(periodText)
            canvas.drawText(periodText, pageWidth - margin - periodWidth, y, metaPaint)
            y += 13f
            exp.achievements.forEach { bullet ->
                drawWrappedText("• $bullet", bodyPaint, margin + 8f, contentWidth - 8f, 12.5f)
            }
            y += 5f
        }

        // Education
        drawSectionHeader("EDUCATION")
        val edu = content.education
        canvas.drawText("${edu.degree} — ${edu.university}", margin, y, itemTitlePaint)
        val eduRight = "${edu.graduationYear} | GPA ${edu.gpa}"
        val eduRightWidth = metaPaint.measureText(eduRight)
        canvas.drawText(eduRight, pageWidth - margin - eduRightWidth, y, metaPaint)
        y += 13f
        drawWrappedText(
            "Coursework: ${edu.coursework.joinToString(", ")}",
            metaPaint,
            margin,
            contentWidth,
            12.5f
        )

        // Technical Skills
        drawSectionHeader("TECHNICAL SKILLS")
        content.skillGroups.forEach { group ->
            drawWrappedText(
                "${group.category.displayName}: ${group.skills.joinToString(", ")}",
                bodyPaint,
                margin,
                contentWidth,
                13f
            )
        }

        // Selected Projects
        drawSectionHeader("SELECTED PROJECTS")
        content.projects.forEach { project ->
            if (y < pageHeight - 40f) {
                canvas.drawText(
                    "${project.title} (${project.techStack.take(4).joinToString(", ")})",
                    margin,
                    y,
                    itemTitlePaint
                )
                y += 12.5f
                drawWrappedText(project.description, bodyPaint, margin, contentWidth, 12.5f)
                y += 3f
            }
        }

        document.finishPage(page)

        val stream = ByteArrayOutputStream()
        document.writeTo(stream)
        document.close()
        return stream.toByteArray()
    }
}
