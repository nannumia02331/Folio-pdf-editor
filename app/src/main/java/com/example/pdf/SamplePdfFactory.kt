package com.example.pdf

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

object SamplePdfFactory {

    private const val W = 595
    private const val H = 842

    suspend fun createQuickGuidePdf(outputFile: File): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            val pdf = PdfDocument()

            // Page 1: Cover & Welcome
            run {
                val page = pdf.startPage(PdfDocument.PageInfo.Builder(W, H, 1).create())
                val c = page.canvas
                c.drawColor(Color.parseColor("#FDFCFA"))
                c.drawRect(0f, 0f, W.toFloat(), 260f, Paint().apply { color = Color.parseColor("#161D29") })
                c.drawRect(0f, 254f, W.toFloat(), 262f, Paint().apply { color = Color.parseColor("#E05219") })

                val badge = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#E05219") }
                c.drawRoundRect(RectF(48f, 58f, 198f, 84f), 6f, 6f, badge)
                c.drawText("BUILT-IN SAMPLE PDF", 60f, 75f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.WHITE; textSize = 10f; typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                })
                c.drawText("FolioPDF Studio", 48f, 148f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.WHITE; textSize = 36f; typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                })
                c.drawText("Complete PDF Editing, Signing, Organizing & AI Guide", 48f, 184f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.parseColor("#CBD5E1"); textSize = 14f
                })

                drawSectionHeading(c, "Try Every Premium Feature on This File", 316f)
                val items = listOf(
                    "Annotate & Markup" to "Use Pen, Highlighter, Underline, Strikethrough, Shapes, and Sticky Notes directly on this page.",
                    "Fill & Sign" to "Open the Sign tool to draw or type a reusable signature, then stamp Approved or Today's Date.",
                    "Permanent Redaction" to "Switch to Redact, drag black boxes over sensitive fields, and tap Save to burn them permanently.",
                    "Organize Pages" to "Reorder, rotate 90°, duplicate, insert blank pages, delete, or extract selected pages into a new PDF.",
                    "Watermark & Compress" to "Apply diagonal watermarks, headers/footers, and compress file size with exact before/after metrics.",
                    "Gemini AI Studio" to "Tap AI to summarize this guide, extract key takeaways, translate into Bengali, or chat with any page."
                )
                var y = 356f
                items.forEachIndexed { idx, (head, desc) ->
                    c.drawCircle(60f, y - 4f, 10f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FFE9E0") })
                    c.drawText("${idx + 1}", 57f, y, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = Color.parseColor("#E05219"); textSize = 10f; typeface = Typeface.DEFAULT_BOLD
                    })
                    c.drawText(head, 80f, y, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = Color.parseColor("#161D29"); textSize = 13f; typeface = Typeface.DEFAULT_BOLD
                    })
                    c.drawText(desc.take(78), 80f, y + 18f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = Color.parseColor("#5E6673"); textSize = 10.5f
                    })
                    if (desc.length > 78) {
                        c.drawText(desc.substring(78).trim(), 80f, y + 32f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                            color = Color.parseColor("#5E6673"); textSize = 10.5f
                        })
                    }
                    y += 66f
                }

                c.drawText("Page 1 of 3  •  FolioPDF Built-in Sample", 48f, H - 30f, footerPaint())
                pdf.finishPage(page)
            }

            // Page 2: Executive Overview (great for AI Summarization & Translation!)
            run {
                val page = pdf.startPage(PdfDocument.PageInfo.Builder(W, H, 2).create())
                val c = page.canvas
                c.drawColor(Color.WHITE)
                c.drawRect(0f, 0f, W.toFloat(), 6f, Paint().apply { color = Color.parseColor("#2D5BD6") })
                drawSectionHeading(c, "Quarterly Product Operations Summary (Sample)", 62f)
                val body = listOf(
                    "Executive Summary:",
                    "During Q4 2026, our digital document workflow reduced average contract turnaround",
                    "time from 6.4 days to 1.8 days—a 72% improvement driven by mobile e-signatures",
                    "and automated AI clause review.",
                    "",
                    "Key Performance Metrics:",
                    "• Total Signed Agreements: 1,482 documents (+34% QoQ)",
                    "• Average Compression Savings: 58% smaller email attachments",
                    "• Redacted Compliance Exports: 412 verified packages",
                    "• Multilingual Translation Requests: 620 documents (English / Bengali / Spanish)",
                    "",
                    "Next Quarter Action Items:",
                    "1. Roll out standardized confidentiality watermarks for all external draft proposals.",
                    "2. Train operations teams on instant OCR extraction for scanned vendor receipts.",
                    "3. Archive Q4 invoices in compressed PDF format prior to the January audit."
                )
                var y = 112f
                body.forEach { line ->
                    val isHead = line.endsWith(":")
                    c.drawText(line, 48f, y, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = if (isHead) Color.parseColor("#161D29") else Color.parseColor("#374151")
                        textSize = if (isHead) 13.5f else 11.5f
                        typeface = if (isHead) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
                    })
                    y += if (line.isBlank()) 16f else 24f
                }

                // Visual bar chart box
                val card = RectF(48f, 520f, W - 48f, 700f)
                c.drawRoundRect(card, 12f, 12f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#F5F1EB") })
                c.drawText("Turnaround Speed (Days) — Sample Benchmark", 68f, 552f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.parseColor("#161D29"); textSize = 12f; typeface = Typeface.DEFAULT_BOLD
                })
                val quarters = listOf("Q1" to 6.4f, "Q2" to 4.9f, "Q3" to 3.1f, "Q4" to 1.8f)
                quarters.forEachIndexed { idx, (label, days) ->
                    val bx = 92f + idx * 112f
                    val bh = days * 14f
                    val top = 656f - bh
                    c.drawRoundRect(RectF(bx, top, bx + 48f, 656f), 6f, 6f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = if (idx == 3) Color.parseColor("#E05219") else Color.parseColor("#283446")
                    })
                    c.drawText("${days}d", bx + 10f, top - 8f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = Color.parseColor("#161D29"); textSize = 10f; typeface = Typeface.DEFAULT_BOLD
                    })
                    c.drawText(label, bx + 15f, 676f, footerPaint())
                }
                c.drawText("Page 2 of 3  •  Try Redact or AI Translate on this page", 48f, H - 30f, footerPaint())
                pdf.finishPage(page)
            }

            // Page 3: Sign-off sheet
            run {
                val page = pdf.startPage(PdfDocument.PageInfo.Builder(W, H, 3).create())
                val c = page.canvas
                c.drawColor(Color.WHITE)
                drawSectionHeading(c, "Document Approval & Signature Sheet", 72f)
                c.drawText("Practice placing your saved signature, stamps, and confidential redactions below:", 48f, 108f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.parseColor("#5E6673"); textSize = 11.5f
                })
                val fields = listOf("Client Name:", "Reference ID:  DEMO-9482-CONF", "Authorized Email:  billing@example-corp.org", "Review Status:")
                var fy = 176f
                fields.forEach { label ->
                    c.drawText(label, 48f, fy, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = Color.parseColor("#161D29"); textSize = 12f; typeface = Typeface.DEFAULT_BOLD
                    })
                    c.drawLine(48f, fy + 22f, W - 48f, fy + 22f, Paint().apply { color = Color.parseColor("#D6CFC4"); strokeWidth = 1f })
                    fy += 74f
                }
                c.drawRoundRect(RectF(48f, 520f, 300f, 640f), 10f, 10f, Paint().apply {
                    color = Color.parseColor("#F9F7F4")
                })
                c.drawRoundRect(RectF(48f, 520f, 300f, 640f), 10f, 10f, Paint().apply {
                    color = Color.parseColor("#E05219"); style = Paint.Style.STROKE; strokeWidth = 1.5f
                })
                c.drawText("SIGN HERE", 64f, 544f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.parseColor("#E05219"); textSize = 10f; typeface = Typeface.DEFAULT_BOLD
                })
                c.drawRoundRect(RectF(324f, 520f, W - 48f, 640f), 10f, 10f, Paint().apply {
                    color = Color.parseColor("#F9F7F4")
                })
                c.drawText("PLACE STAMP HERE", 340f, 544f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.parseColor("#1E7E63"); textSize = 10f; typeface = Typeface.DEFAULT_BOLD
                })
                c.drawText("Page 3 of 3  •  FolioPDF Built-in Sample", 48f, H - 30f, footerPaint())
                pdf.finishPage(page)
            }

            outputFile.parentFile?.mkdirs()
            FileOutputStream(outputFile).use { pdf.writeTo(it) }
            pdf.close()
            true
        }.getOrDefault(false)
    }

    private fun drawSectionHeading(canvas: Canvas, text: String, y: Float) {
        canvas.drawText(text, 48f, y, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#161D29")
            textSize = 18f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        })
        canvas.drawLine(48f, y + 12f, 128f, y + 12f, Paint().apply {
            color = Color.parseColor("#E05219")
            strokeWidth = 3f
        })
    }

    private fun footerPaint() = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#8A93A2")
        textSize = 9.5f
    }
}
