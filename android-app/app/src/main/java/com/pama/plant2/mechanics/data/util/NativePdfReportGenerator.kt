package com.pama.plant2.mechanics.data.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import com.pama.plant2.mechanics.domain.constants.BusCatalog
import com.pama.plant2.mechanics.domain.model.AddActivityItem
import com.pama.plant2.mechanics.domain.model.AppSettings
import com.pama.plant2.mechanics.domain.model.BAPRecord
import com.pama.plant2.mechanics.domain.model.BUSReportRecord
import com.pama.plant2.mechanics.domain.model.BacklogItem
import com.pama.plant2.mechanics.domain.model.ChecklistItemStatus
import com.pama.plant2.mechanics.domain.model.ChecklistItemStatusType
import com.pama.plant2.mechanics.domain.model.DailyCheckArtic
import com.pama.plant2.mechanics.domain.model.DailyCheckRigid
import com.pama.plant2.mechanics.domain.model.MOLRecord
import com.pama.plant2.mechanics.domain.model.MidlifeItem
import com.pama.plant2.mechanics.domain.model.QAType
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import javax.inject.Inject
import javax.inject.Singleton

enum class ReportEntityKind {
    BAP, DAILY_RIGID, DAILY_ARTIC, BACKLOG, MIDLIFE, ACTIVITY, MOL, BUS
}

@Singleton
class NativePdfReportGenerator @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val pageWidth = 595
    private val pageHeight = 842
    private val margin = 34f
    private val contentWidth = pageWidth - margin * 2

    private val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#0F172A")
        textSize = 14f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    private val subTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#475569")
        textSize = 8.5f
    }
    private val formCodePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#B45309")
        textSize = 8.5f
        typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        textAlign = Paint.Align.RIGHT
    }
    private val sectionPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#0F172A")
        textSize = 10.5f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#64748B")
        textSize = 8.5f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    private val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#1E293B")
        textSize = 9.2f
    }
    private val smallPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#64748B")
        textSize = 7.8f
    }
    private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#CBD5E1")
        strokeWidth = 0.8f
    }
    private val headerBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#F1F5F9")
        style = Paint.Style.FILL
    }
    private val cardBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#CBD5E1")
        style = Paint.Style.STROKE
        strokeWidth = 0.8f
    }

    suspend fun generatePdf(
        kind: ReportEntityKind,
        data: Any,
        settings: AppSettings,
        linkedBacklogs: List<BacklogItem> = emptyList(),
        linkedActivities: List<AddActivityItem> = emptyList(),
        linkedMidlife: List<MidlifeItem> = emptyList()
    ): File = withContext(Dispatchers.IO) {
        val doc = PdfDocument()
        var pageNum = 1
        var page = doc.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create())
        var canvas = page.canvas
        var y = drawHeader(canvas, kind, data, settings)

        fun ensureSpace(needed: Float) {
            if (y + needed > pageHeight - 48f) {
                drawFooter(canvas, settings, pageNum)
                doc.finishPage(page)
                pageNum++
                page = doc.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create())
                canvas = page.canvas
                y = margin + 12f
            }
        }

        fun drawKeyValuePairs(pairs: List<Pair<String, String>>) {
            val colW = contentWidth / 2f
            var i = 0
            while (i < pairs.size) {
                ensureSpace(34f)
                val left = pairs[i]
                val right = pairs.getOrNull(i + 1)
                canvas.drawText(left.first.uppercase(), margin, y, labelPaint)
                drawWrappedText(canvas, left.second.ifBlank { "-" }, margin, y + 12f, colW - 10f, bodyPaint)
                if (right != null) {
                    canvas.drawText(right.first.uppercase(), margin + colW, y, labelPaint)
                    drawWrappedText(canvas, right.second.ifBlank { "-" }, margin + colW, y + 12f, colW - 10f, bodyPaint)
                }
                y += 30f
                i += 2
            }
        }

        fun drawSectionTitle(title: String) {
            ensureSpace(26f)
            canvas.drawRect(margin, y, margin + contentWidth, y + 18f, headerBgPaint)
            canvas.drawText(title.uppercase(), margin + 6f, y + 13f, sectionPaint)
            y += 24f
        }

        fun drawParagraph(label: String, content: String) {
            if (content.isBlank()) return
            ensureSpace(36f)
            canvas.drawText(label.uppercase(), margin, y, labelPaint)
            y += 13f
            y = drawWrappedText(canvas, content, margin, y, contentWidth, bodyPaint) + 8f
        }

        fun drawChecklistTable(items: List<ChecklistItemStatus>) {
            drawSectionTitle("Parameter Checklist (${items.size} Item)")
            items.forEachIndexed { idx, it ->
                ensureSpace(20f)
                if (idx % 2 == 0) {
                    canvas.drawRect(margin, y - 10f, margin + contentWidth, y + 7f, headerBgPaint)
                }
                val statusColor = when (it.status) {
                    ChecklistItemStatusType.DEFECT -> Color.parseColor("#DC2626")
                    ChecklistItemStatusType.MONITOR -> Color.parseColor("#D97706")
                    ChecklistItemStatusType.NA -> Color.parseColor("#64748B")
                    ChecklistItemStatusType.OK -> Color.parseColor("#059669")
                }
                val stPaint = Paint(bodyPaint).apply {
                    color = statusColor
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                }
                canvas.drawText(it.name.take(46), margin + 4f, y, bodyPaint)
                val valStr = buildString {
                    if (!it.value.isNullOrBlank()) append("${it.value} ${it.unit.orEmpty()}".trim())
                    if (!it.remark.isNullOrBlank()) {
                        if (isNotEmpty()) append(" | ")
                        append(it.remark)
                    }
                }
                if (valStr.isNotEmpty()) {
                    canvas.drawText(valStr.take(28), margin + 275f, y, smallPaint)
                }
                stPaint.textAlign = Paint.Align.RIGHT
                canvas.drawText(it.status.label, margin + contentWidth - 4f, y, stPaint)
                y += 17f
            }
            y += 6f
        }

        fun drawPhotosGrid(photos: List<String>) {
            val validFiles = photos.mapNotNull { path ->
                val f = File(path)
                if (f.exists() && f.isFile) f else null
            }.take(6)
            if (validFiles.isEmpty()) return

            drawSectionTitle("Dokumentasi Foto (${validFiles.size} Lampiran)")
            val cellW = (contentWidth - 12f) / 2f
            val cellH = 145f
            var idx = 0
            while (idx < validFiles.size) {
                ensureSpace(cellH + 16f)
                for (col in 0..1) {
                    val file = validFiles.getOrNull(idx + col) ?: break
                    val left = margin + col * (cellW + 12f)
                    val rect = RectF(left, y, left + cellW, y + cellH)
                    canvas.drawRect(rect, cardBorderPaint)
                    runCatching {
                        val bmp = decodeSampledBitmap(file, 480)
                        if (bmp != null) {
                            drawBitmapCentered(canvas, bmp, rect)
                            bmp.recycle()
                        }
                    }
                }
                y += cellH + 10f
                idx += 2
            }
        }

        when (kind) {
            ReportEntityKind.BAP -> {
                val b = data as BAPRecord
                drawKeyValuePairs(
                    listOf(
                        "No. Dokumen BAP" to b.id,
                        "Code Unit" to b.codeUnit,
                        "Hour Meter (HM)" to "${b.hm} Jam",
                        "No. MO / WO" to b.mo,
                        "Lokasi Pekerjaan" to b.lokasiPekerjaan,
                        "Tanggal / Jam" to "${b.tanggal} ${b.jam}",
                        "PIC Mekanik" to b.picMekanik,
                        "Status BAP" to b.status.label
                    )
                )
                drawSectionTitle("Deskripsi Kerusakan & Estimasi")
                drawParagraph("Deskripsi Kerusakan", b.kerusakan)
                drawParagraph("Estimasi Pekerjaan", b.estimasiPekerjaan)
                drawParagraph("Catatan Tambahan", b.catatanTambahan.orEmpty())
                drawPhotosGrid(b.photoUrls.ifEmpty { listOfNotNull(b.photoUrl) })
                ensureSpace(88f)
                drawThreeColumnSignatures(canvas, y, b.picMekanik, "Supervisor Plant")
                y += 76f
            }

            ReportEntityKind.DAILY_RIGID -> {
                val r = data as DailyCheckRigid
                drawKeyValuePairs(
                    listOf(
                        "ID Inspeksi" to r.id,
                        "Tipe QA" to r.qaType.label,
                        "Code Unit" to r.codeUnit,
                        "EGI" to r.egi,
                        "Tanggal" to r.tanggal,
                        "Status Unit" to r.status.label,
                        "Hour Meter (HM)" to "${r.hmUnit} Jam",
                        "Waktu Inspeksi" to "${r.startTime} - ${r.finishTime} (${r.totalJam})",
                        "PIC Mekanik" to r.picMekanik,
                        "Divalidasi Oleh" to r.divalidasiOleh.ifBlank { "-" }
                    )
                )
                drawChecklistTable(r.items)
                if (!r.temuanDeviasi.isNullOrBlank()) {
                    drawParagraph("Temuan Deviasi", r.temuanDeviasi)
                }
                val unitBacklogs = linkedBacklogs.filter { it.codeUnit.equals(r.codeUnit, ignoreCase = true) }
                val unitMidlife = linkedMidlife.filter { it.codeUnit.equals(r.codeUnit, ignoreCase = true) }
                val unitActivities = linkedActivities.filter { it.codeUnit.equals(r.codeUnit, ignoreCase = true) }
                if (unitBacklogs.isNotEmpty()) {
                    drawSectionTitle("Backlog Terkait (${unitBacklogs.size})")
                    unitBacklogs.forEach { bl ->
                        ensureSpace(16f)
                        canvas.drawText("• [${bl.status.label}] ${bl.deskripsiBacklog.take(72)}", margin, y, bodyPaint)
                        y += 14f
                    }
                    y += 4f
                }
                if (unitMidlife.isNotEmpty()) {
                    drawSectionTitle("Midlife Terkait (${unitMidlife.size})")
                    unitMidlife.forEach { ml ->
                        ensureSpace(16f)
                        canvas.drawText("• [${ml.status.label}] ${ml.componentActivity.take(72)}", margin, y, bodyPaint)
                        y += 14f
                    }
                    y += 4f
                }
                if (unitActivities.isNotEmpty()) {
                    drawSectionTitle("Add Activities Terkait (${unitActivities.size})")
                    unitActivities.forEach { act ->
                        ensureSpace(16f)
                        canvas.drawText("• [${act.status.key}] ${act.deskripsiAktivitas.take(72)}", margin, y, bodyPaint)
                        y += 14f
                    }
                    y += 4f
                }
                drawPhotosGrid(r.photoUrls.ifEmpty { listOfNotNull(r.photoUrl) })
                ensureSpace(88f)
                drawThreeColumnSignatures(canvas, y, r.picMekanik, r.divalidasiOleh.ifBlank { "Group Leader" })
                y += 76f
            }

            ReportEntityKind.DAILY_ARTIC -> {
                val a = data as DailyCheckArtic
                drawKeyValuePairs(
                    listOf(
                        "ID Inspeksi" to a.id,
                        "Tipe QA" to a.qaType.label,
                        "Code Unit" to a.codeUnit,
                        "EGI" to a.egi,
                        "Tanggal" to a.tanggal,
                        "Status Unit" to a.status.label,
                        "Hour Meter (HM)" to "${a.hmUnit} Jam",
                        "Waktu Inspeksi" to "${a.startTime} - ${a.finishTime} (${a.totalJam})",
                        "PIC Mekanik" to a.picMekanik,
                        "Divalidasi Oleh" to a.divalidasiOleh.ifBlank { "-" }
                    )
                )
                drawChecklistTable(a.items)
                if (!a.temuanDeviasi.isNullOrBlank()) {
                    drawParagraph("Temuan Deviasi", a.temuanDeviasi)
                }
                val unitBacklogs = linkedBacklogs.filter { it.codeUnit.equals(a.codeUnit, ignoreCase = true) }
                val unitMidlife = linkedMidlife.filter { it.codeUnit.equals(a.codeUnit, ignoreCase = true) }
                val unitActivities = linkedActivities.filter { it.codeUnit.equals(a.codeUnit, ignoreCase = true) }
                if (unitBacklogs.isNotEmpty()) {
                    drawSectionTitle("Backlog Terkait (${unitBacklogs.size})")
                    unitBacklogs.forEach { bl ->
                        ensureSpace(16f)
                        canvas.drawText("• [${bl.status.label}] ${bl.deskripsiBacklog.take(72)}", margin, y, bodyPaint)
                        y += 14f
                    }
                    y += 4f
                }
                if (unitMidlife.isNotEmpty()) {
                    drawSectionTitle("Midlife Terkait (${unitMidlife.size})")
                    unitMidlife.forEach { ml ->
                        ensureSpace(16f)
                        canvas.drawText("• [${ml.status.label}] ${ml.componentActivity.take(72)}", margin, y, bodyPaint)
                        y += 14f
                    }
                    y += 4f
                }
                if (unitActivities.isNotEmpty()) {
                    drawSectionTitle("Add Activities Terkait (${unitActivities.size})")
                    unitActivities.forEach { act ->
                        ensureSpace(16f)
                        canvas.drawText("• [${act.status.key}] ${act.deskripsiAktivitas.take(72)}", margin, y, bodyPaint)
                        y += 14f
                    }
                    y += 4f
                }
                drawPhotosGrid(a.photoUrls.ifEmpty { listOfNotNull(a.photoUrl) })
                ensureSpace(88f)
                drawThreeColumnSignatures(canvas, y, a.picMekanik, a.divalidasiOleh.ifBlank { "Group Leader" })
                y += 76f
            }

            ReportEntityKind.BACKLOG -> {
                val bl = data as BacklogItem
                drawKeyValuePairs(
                    listOf(
                        "ID Backlog" to bl.id,
                        "Code Unit" to bl.codeUnit,
                        "MO Backlog" to bl.moBacklog,
                        "No. Reservasi" to bl.nomorReservasi.ifBlank { "-" },
                        "Sumber Temuan" to bl.sumberTemuan.label,
                        "Status Backlog" to bl.status.label,
                        "Tanggal Temuan" to bl.tanggalTemuan,
                        "PIC Pelapor" to bl.pic
                    )
                )
                drawSectionTitle("Deskripsi & Kebutuhan Sparepart")
                drawParagraph("Deskripsi Temuan", bl.deskripsiBacklog)
                val partsList = if (bl.parts.isNotEmpty()) {
                    bl.parts.mapIndexed { idx, p ->
                        "${idx + 1}. PN: ${p.partNumber.ifBlank { "-" }} — ${p.deskripsiPart.ifBlank { "-" }} (Qty: ${p.qty})"
                    }
                } else {
                    listOf("1. PN: ${bl.partNumber.ifBlank { "-" }} — ${bl.deskripsiPart.ifBlank { "-" }} (Qty: ${bl.qty})")
                }
                partsList.forEach { line ->
                    ensureSpace(16f)
                    canvas.drawText(line, margin, y, bodyPaint)
                    y += 15f
                }
                y += 8f
                drawPhotosGrid(bl.photoUrls.ifEmpty { listOfNotNull(bl.photoUrl) })
                ensureSpace(88f)
                drawThreeColumnSignatures(canvas, y, bl.pic, "Planner / Group Leader")
                y += 76f
            }

            ReportEntityKind.MIDLIFE -> {
                val ml = data as MidlifeItem
                drawKeyValuePairs(
                    listOf(
                        "ID Midlife" to ml.id,
                        "Code Unit" to ml.codeUnit,
                        "No. MO" to ml.mo.ifBlank { "-" },
                        "No. Reservasi" to ml.reservasi.ifBlank { "-" },
                        "Tanggal Eksekusi" to ml.tanggalEksekusi.ifBlank { "-" },
                        "Status Midlife" to ml.status.label,
                        "PIC Mekanik" to ml.pic.ifBlank { "-" },
                        "Ref Inspeksi" to (ml.relatedInspectionId ?: "-")
                    )
                )
                drawSectionTitle("Detail Pekerjaan & Komponen Midlife")
                drawParagraph("Component / Activity", ml.componentActivity)
                drawParagraph("Catatan Tambahan", ml.catatanTambahan)
                drawPhotosGrid(ml.photoUrls.ifEmpty { listOfNotNull(ml.photoUrl) })
                ensureSpace(88f)
                drawThreeColumnSignatures(canvas, y, ml.pic, "Planner / Group Leader")
                y += 76f
            }

            ReportEntityKind.ACTIVITY -> {
                val act = data as AddActivityItem
                drawKeyValuePairs(
                    listOf(
                        "ID Aktivitas" to act.id,
                        "Code Unit" to act.codeUnit,
                        "Tanggal" to act.tanggalTemuan,
                        "Status" to act.status.key,
                        "PIC Mekanik" to act.pic,
                        "Ref Inspeksi" to (act.relatedInspectionId ?: "-")
                    )
                )
                drawSectionTitle("Rincian Aktivitas & Tindakan")
                drawParagraph("Deskripsi Aktivitas", act.deskripsiAktivitas)
                drawParagraph("Action / Tindakan Perbaikan", act.action)
                drawPhotosGrid(act.photoUrls.ifEmpty { listOfNotNull(act.photoUrl) })
                ensureSpace(88f)
                drawThreeColumnSignatures(canvas, y, act.pic, "Supervisor Plant")
                y += 76f
            }

            ReportEntityKind.MOL -> {
                val m = data as MOLRecord
                drawKeyValuePairs(
                    listOf(
                        "CN (Code Unit)" to m.cn,
                        "Hour Meter (HM)" to "${m.hm} Jam",
                        "DATE" to m.date,
                        "NOTIF / MO" to m.notifMo,
                        "ID MOL" to m.id,
                        "MO DESCRIPTION" to m.moDescription
                    )
                )
                drawSectionTitle("Originator & Mechanic")
                drawParagraph("ORIGINATOR", m.originators.mapIndexed { i, s -> "${i + 1}. $s" }.joinToString("\n").ifBlank { "1. -" })
                drawParagraph("MECHANIC", m.mechanics.mapIndexed { i, s -> "${i + 1}. $s" }.joinToString("\n").ifBlank { "1. -" })
                drawSectionTitle("Part List (${m.parts.size} Item)")
                if (m.parts.isEmpty()) {
                    canvas.drawText("1. -", margin, y, bodyPaint)
                    y += 16f
                } else {
                    m.parts.forEachIndexed { i, p ->
                        ensureSpace(18f)
                        canvas.drawText("${i + 1}. ${p.partName.ifBlank { "-" }}  |  PN: ${p.partNumber.ifBlank { "-" }}  |  Qty: ${p.jumlah}", margin, y, bodyPaint)
                        y += 16f
                    }
                }
                y += 8f
                drawPhotosGrid(m.photoUrls.ifEmpty { listOfNotNull(m.photoUrl) })
                ensureSpace(32f)
                val thanksPaint = Paint(sectionPaint).apply {
                    color = Color.parseColor("#0F172A")
                    textAlign = Paint.Align.CENTER
                }
                canvas.drawText("TERIMA KASIH", pageWidth / 2f, y + 16f, thanksPaint)
                y += 28f
            }

            ReportEntityKind.BUS -> {
                val b = data as BUSReportRecord
                drawKeyValuePairs(
                    listOf(
                        "ID BUS" to b.id,
                        "Code Unit" to b.codeUnit,
                        "HM Unit" to "${b.hm} Jam",
                        "Tanggal" to b.tanggal,
                        "WO / MO" to b.woMo,
                        "PIC Mekanik" to b.picMekanik
                    )
                )
                drawSectionTitle("1. Hierarchy Component & Symptom")
                drawKeyValuePairs(
                    listOf(
                        "Major Component" to BusCatalog.formatBusCodePair(b.majorComponentCode, b.majorComponentDesc),
                        "Component Section" to BusCatalog.formatBusCodePair(b.componentSectionCode, b.componentSectionDesc),
                        "Sub Comp / Parts" to BusCatalog.formatBusCodePair(b.subCompCode, b.subCompDesc),
                        "Symptom" to BusCatalog.formatBusCodePair(b.symptomCode, b.symptomDesc)
                    )
                )
                drawParagraph("Received Problem", b.receivedProblemDescription)
                drawParagraph("Actual Problem", b.actualProblemDescription)
                drawParagraph("Operator Note", b.operatorNote)
                val whyJoined = listOfNotNull(
                    b.why1.takeIf { it.isNotBlank() }?.let { "Why 1: $it" },
                    b.why2.takeIf { it.isNotBlank() }?.let { "Why 2: $it" },
                    b.why3.takeIf { it.isNotBlank() }?.let { "Why 3: $it" }
                ).joinToString("\n")
                drawParagraph("Root Cause (3 Why) • Berulang: ${b.problemBerulang}", whyJoined)
                drawParagraph("Action Repair & Part Failure (${b.partNumberCausingFailure})", b.actionRepair)

                drawSectionTitle("2. Breakdown Analysis Codes")
                drawKeyValuePairs(
                    listOf(
                        "Failure Code" to BusCatalog.formatBusCodePair(b.failureCode, b.failureDesc),
                        "Diagnosis Code" to BusCatalog.formatBusCodePair(b.diagnosisCode, b.diagnosisDesc),
                        "Reason Code" to BusCatalog.formatBusCodePair(b.reasonCode, b.reasonDesc),
                        "Finding Code" to BusCatalog.formatBusCodePair(b.findingCode, b.findingDesc),
                        "Area Code" to BusCatalog.formatBusCodePair(b.areaCode, b.areaDesc),
                        "Action Code" to BusCatalog.formatBusCodePair(b.actionCode, b.actionDesc),
                        "Special Instruction" to BusCatalog.formatBusCodePair(b.specialInstructionCode, b.specialInstructionDesc),
                        "RFU Date / Time" to "${b.rfuDate.ifBlank { "-" }} ${b.rfuTime}".trim()
                    )
                )
                drawParagraph("Catatan Tambahan", b.catatanTambahan)
                drawPhotosGrid(b.photoUrls.ifEmpty { listOfNotNull(b.photoUrl) })
                ensureSpace(88f)
                drawThreeColumnSignatures(canvas, y, b.picMekanik, "Plant Engineer / Supervisor")
                y += 76f
            }
        }

        drawFooter(canvas, settings, pageNum)
        doc.finishPage(page)

        val dir = File(context.cacheDir, "reports").apply { if (!exists()) mkdirs() }
        val fileName = "${kind.name}_Report_${System.currentTimeMillis()}.pdf"
        val outFile = File(dir, fileName)
        FileOutputStream(outFile).use { doc.writeTo(it) }
        doc.close()
        outFile
    }

    fun launchSystemPrint(activityContext: Context, pdfFile: File, jobName: String) {
        val printManager = activityContext.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
        val adapter = object : PrintDocumentAdapter() {
            override fun onLayout(
                oldAttributes: PrintAttributes?,
                newAttributes: PrintAttributes,
                cancellationSignal: CancellationSignal?,
                callback: LayoutResultCallback,
                extras: Bundle?
            ) {
                if (cancellationSignal?.isCanceled == true) {
                    callback.onLayoutCancelled()
                    return
                }
                val info = PrintDocumentInfo.Builder(pdfFile.name)
                    .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                    .build()
                callback.onLayoutFinished(info, true)
            }

            override fun onWrite(
                pages: Array<out PageRange>?,
                destination: ParcelFileDescriptor,
                cancellationSignal: CancellationSignal?,
                callback: WriteResultCallback
            ) {
                runCatching {
                    FileInputStream(pdfFile).use { input ->
                        FileOutputStream(destination.fileDescriptor).use { output ->
                            input.copyTo(output)
                        }
                    }
                }.onSuccess {
                    callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                }.onFailure { err ->
                    callback.onWriteFailed(err.message)
                }
            }
        }
        printManager.print(jobName, adapter, PrintAttributes.Builder().setMediaSize(PrintAttributes.MediaSize.ISO_A4).build())
    }

    private fun drawHeader(canvas: Canvas, kind: ReportEntityKind, data: Any, settings: AppSettings): Float {
        var xStart = margin
        if (settings.report.showCompanyLogoInPdf) {
            val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#F59E0B")
                style = Paint.Style.FILL
            }
            canvas.drawRoundRect(RectF(margin, margin + 2f, margin + 6f, margin + 40f), 3f, 3f, badgePaint)
            xStart = margin + 14f
        }

        val formCode = resolveFormCode(kind, data)
        val reportTitle = resolveReportTitle(kind, data)

        if (settings.report.showCompanyNameInPdf) {
            val cleanCompany = settings.report.companyName
                .takeIf { it.isNotBlank() && !it.contains("pama", ignoreCase = true) }
                ?: "PLANT 2 MTBU"
            canvas.drawText(cleanCompany, xStart, margin + 12f, labelPaint)
        }
        canvas.drawText(reportTitle, xStart, margin + 27f, titlePaint)
        canvas.drawText(settings.report.pdfReportSubtitle, xStart, margin + 39f, subTitlePaint)
        canvas.drawText(formCode, pageWidth - margin, margin + 14f, formCodePaint)

        val bottomY = margin + 48f
        canvas.drawLine(margin, bottomY, pageWidth - margin, bottomY, linePaint)
        return bottomY + 14f
    }

    private fun drawFooter(canvas: Canvas, settings: AppSettings, pageNum: Int) {
        val y = pageHeight - 24f
        canvas.drawLine(margin, y - 10f, pageWidth - margin, y - 10f, linePaint)
        canvas.drawText(settings.report.footerDisclaimer.take(75), margin, y, smallPaint)
        val pPaint = Paint(smallPaint).apply { textAlign = Paint.Align.RIGHT }
        canvas.drawText("Halaman $pageNum", pageWidth - margin, y, pPaint)
    }

    private fun drawThreeColumnSignatures(canvas: Canvas, y: Float, picName: String, validatorName: String) {
        val colW = contentWidth / 3f
        val titles = listOf("Dibuat Oleh (Mekanik)", "Diperiksa (Group Leader)", "Mengetahui (Supervisor)")
        val names = listOf(picName.ifBlank { "......................." }, validatorName.ifBlank { "......................." }, ".......................")
        titles.forEachIndexed { idx, t ->
            val cx = margin + colW * idx + colW / 2f
            val p = Paint(smallPaint).apply { textAlign = Paint.Align.CENTER }
            val nameP = Paint(bodyPaint).apply {
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            canvas.drawText(t, cx, y + 12f, p)
            canvas.drawLine(margin + colW * idx + 14f, y + 54f, margin + colW * (idx + 1) - 14f, y + 54f, linePaint)
            canvas.drawText(names[idx].take(22), cx, y + 66f, nameP)
        }
    }

    private fun drawWrappedText(
        canvas: Canvas,
        text: String,
        x: Float,
        startY: Float,
        maxWidth: Float,
        paint: Paint
    ): Float {
        var y = startY
        text.split("\n").forEach { paragraph ->
            val words = paragraph.split(" ")
            var line = StringBuilder()
            for (word in words) {
                val candidate = if (line.isEmpty()) word else "$line $word"
                if (paint.measureText(candidate) > maxWidth && line.isNotEmpty()) {
                    canvas.drawText(line.toString(), x, y, paint)
                    y += 12.5f
                    line = StringBuilder(word)
                } else {
                    line = StringBuilder(candidate)
                }
            }
            if (line.isNotEmpty()) {
                canvas.drawText(line.toString(), x, y, paint)
                y += 12.5f
            }
        }
        return y
    }

    private fun resolveFormCode(kind: ReportEntityKind, data: Any): String = when (kind) {
        ReportEntityKind.BAP -> "FORM-BAP-MTBU"
        ReportEntityKind.DAILY_RIGID -> when ((data as DailyCheckRigid).qaType) {
            QAType.QA1_PRE -> "FORM-QA1-RGD-MTBU"
            QAType.QA7_FINAL -> "FORM-QA7-RGD-MTBU"
            QAType.DAILY_INSPECTION -> "FORM-DCR-MTBU"
        }
        ReportEntityKind.DAILY_ARTIC -> when ((data as DailyCheckArtic).qaType) {
            QAType.QA1_PRE -> "FORM-QA1-ART-MTBU"
            QAType.QA7_FINAL -> "FORM-QA7-ART-MTBU"
            QAType.DAILY_INSPECTION -> "FORM-DCA-MTBU"
        }
        ReportEntityKind.BACKLOG -> "FORM-BLG-MTBU"
        ReportEntityKind.MIDLIFE -> "FORM-MDL-MTBU"
        ReportEntityKind.ACTIVITY -> "FORM-ACT-MTBU"
        ReportEntityKind.MOL -> "FORM-MOL-MTBU"
        ReportEntityKind.BUS -> "FORM-BUS-MTBU"
    }

    private fun resolveReportTitle(kind: ReportEntityKind, data: Any): String = when (kind) {
        ReportEntityKind.BAP -> "BERITA ACARA PEMERIKSAAN (BAP)"
        ReportEntityKind.DAILY_RIGID -> when ((data as DailyCheckRigid).qaType) {
            QAType.QA1_PRE -> "QA 1 PRE INSPECTION - RIGID"
            QAType.QA7_FINAL -> "QA 7 FINAL INSPECTION - RIGID"
            QAType.DAILY_INSPECTION -> "DAILY CHECK INSPECTION - RIGID"
        }
        ReportEntityKind.DAILY_ARTIC -> when ((data as DailyCheckArtic).qaType) {
            QAType.QA1_PRE -> "QA 1 PRE INSPECTION - ARTIC"
            QAType.QA7_FINAL -> "QA 7 FINAL INSPECTION - ARTIC"
            QAType.DAILY_INSPECTION -> "DAILY CHECK INSPECTION - ARTIC"
        }
        ReportEntityKind.BACKLOG -> "LAPORAN BACKLOG SPAREPART UNIT"
        ReportEntityKind.MIDLIFE -> "LAPORAN MONITORING MIDLIFE KOMPONEN"
        ReportEntityKind.ACTIVITY -> "LAPORAN AKTIVITAS MEKANIK"
        ReportEntityKind.MOL -> "MECHANIC ORDER LIST (MOL)"
        ReportEntityKind.BUS -> "BUS REPORT - COMPONENT FAILURE ANALYSIS"
    }

    private fun decodeSampledBitmap(file: File, reqDim: Int): Bitmap? {
        val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.absolutePath, opts)
        val maxSide = maxOf(opts.outWidth, opts.outHeight)
        var sample = 1
        while (maxSide / sample > reqDim * 2) sample *= 2
        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sample }
        return BitmapFactory.decodeFile(file.absolutePath, decodeOpts)
    }

    private fun drawBitmapCentered(canvas: Canvas, bmp: Bitmap, rect: RectF) {
        val ratio = minOf(rect.width() / bmp.width, rect.height() / bmp.height)
        val drawW = bmp.width * ratio
        val drawH = bmp.height * ratio
        val left = rect.left + (rect.width() - drawW) / 2f
        val top = rect.top + (rect.height() - drawH) / 2f
        val dst = RectF(left, top, left + drawW, top + drawH)
        canvas.drawBitmap(bmp, Rect(0, 0, bmp.width, bmp.height), dst, null)
    }
}
