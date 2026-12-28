package com.pama.plant2.mechanics.domain.usecase

import com.pama.plant2.mechanics.domain.constants.BusCatalog
import com.pama.plant2.mechanics.domain.constants.ChecklistsCatalog
import com.pama.plant2.mechanics.domain.model.AddActivityItem
import com.pama.plant2.mechanics.domain.model.AppSettings
import com.pama.plant2.mechanics.domain.model.BAPRecord
import com.pama.plant2.mechanics.domain.model.BUSReportRecord
import com.pama.plant2.mechanics.domain.model.BacklogItem
import com.pama.plant2.mechanics.domain.model.ChecklistDefinition
import com.pama.plant2.mechanics.domain.model.ChecklistItemStatus
import com.pama.plant2.mechanics.domain.model.ChecklistItemStatusType
import com.pama.plant2.mechanics.domain.model.DailyCheckArtic
import com.pama.plant2.mechanics.domain.model.DailyCheckRigid
import com.pama.plant2.mechanics.domain.model.MOLRecord
import com.pama.plant2.mechanics.domain.model.MidlifeItem
import com.pama.plant2.mechanics.domain.model.QAType
import java.text.NumberFormat
import java.util.Locale

data class ModuleAchievementWhatsAppStat(
    val planned: Int,
    val plannedRealized: Int,
    val unplanned: Int,
    val totalRealized: Int,
    val pct: Double
)

data class DashboardAchievementSummary(
    val periodType: DashboardPeriodType,
    val periodLabel: String,
    val totalUnits: Int,
    val inspectedUnitsCount: Int,
    val uninspectedUnitsCount: Int,
    val totalInspections: Int,
    val achievementRate: Double,
    val dailyPlanned: Int? = null,
    val dailyPlannedRealized: Int? = null,
    val dailyUnplanned: Int? = null,
    val dailyTotalRealized: Int? = null,
    val dailyRigidStats: ModuleAchievementWhatsAppStat? = null,
    val dailyArticStats: ModuleAchievementWhatsAppStat? = null,
    val qa1RigidStats: ModuleAchievementWhatsAppStat? = null,
    val qa1ArticStats: ModuleAchievementWhatsAppStat? = null,
    val qa7RigidStats: ModuleAchievementWhatsAppStat? = null,
    val qa7ArticStats: ModuleAchievementWhatsAppStat? = null,
    val rigidCount: Int = 0,
    val articCount: Int = 0,
    val dailyRigidCount: Int? = null,
    val dailyArticCount: Int? = null,
    val qa1RigidCount: Int? = null,
    val qa1ArticCount: Int? = null,
    val qa7RigidCount: Int? = null,
    val qa7ArticCount: Int? = null,
    val bapTotal: Int = 0,
    val bapOpen: Int = 0,
    val bapInProgress: Int = 0,
    val bapCompleted: Int = 0,
    val backlogTotal: Int = 0,
    val backlogWaiting: Int = 0,
    val backlogReady: Int = 0,
    val backlogScheduled: Int = 0,
    val backlogClosed: Int = 0,
    val midlifeTotal: Int = 0,
    val midlifeOpen: Int = 0,
    val midlifeWaiting: Int = 0,
    val midlifeReady: Int = 0,
    val midlifeScheduled: Int = 0,
    val midlifeInProgress: Int = 0,
    val midlifeClosed: Int = 0,
    val midlifeCount: Int = 0,
    val activityTotal: Int = 0,
    val activityDone: Int = 0,
    val activityClosed: Int = 0,
    val activityMonitoring: Int = 0,
    val activityPending: Int = 0,
    val runningCount: Int = 0,
    val breakdownCount: Int = 0,
    val standbyCount: Int = 0,
    val defectItemsCount: Int = 0,
    val backlogCount: Int = 0,
    val activityCount: Int = 0,
    val uninspectedUnitCodes: List<String> = emptyList()
)

object WhatsAppFormatter {

    private fun fmtNumber(value: Double): String {
        val nf = NumberFormat.getNumberInstance(Locale.US)
        nf.maximumFractionDigits = 2
        return nf.format(value)
    }

    fun normalizeWhatsAppPhone(phone: String): String {
        var clean = phone.replace(Regex("[^0-9]"), "")
        if (clean.startsWith("0")) {
            clean = "62" + clean.substring(1)
        }
        return clean
    }

    fun normalizeWhatsAppGroupLink(input: String): String {
        val trimmed = input.trim()
        if (trimmed.isEmpty()) return ""
        if (Regex("^https?://", RegexOption.IGNORE_CASE).containsMatchIn(trimmed)) return trimmed
        if (trimmed.startsWith("chat.whatsapp.com/")) return "https://$trimmed"
        if (Regex("^[A-Za-z0-9]{15,}$").matches(trimmed)) return "https://chat.whatsapp.com/$trimmed"
        return trimmed
    }

    private fun getClosedStatusEmoji(status: String?): String =
        if (status?.trim()?.uppercase() == "CLOSED" || status?.trim()?.uppercase() == "DONE") "✅" else "🅾️"

    private fun getWaBrandFooter(settings: AppSettings, withMtbu: Boolean = true): String {
        val showBrand = settings.report.showCompanyNameInPdf
        val rawCompany = settings.report.companyName.trim()
        val company = if (rawCompany.isNotBlank() && !rawCompany.contains("pama", ignoreCase = true)) {
            rawCompany
        } else {
            "PLANT 2 MTBU"
        }
        return if (showBrand) {
            if (withMtbu) "_Aplikasi Plant 2 MTBU - $company_" else "_Aplikasi Plant 2 - $company_"
        } else {
            if (withMtbu) "_Aplikasi Plant 2 MTBU_" else "_Aplikasi Plant 2_"
        }
    }

    fun applyWhatsAppSignature(rawText: String, settings: AppSettings): String {
        val header = settings.report.whatsappHeaderNote.trim()
        val signature = settings.report.whatsappFooterSignature.trim()
        val rawOut = buildString {
            if (header.isNotEmpty()) {
                append(header)
                append("\n\n")
            }
            append(rawText.trimEnd())
            if (signature.isNotEmpty()) {
                append("\n\n")
                append(signature)
            }
        }
        return rawOut
    }

    fun getUnitBacklogAndActivityPhotos(
        codeUnit: String,
        backlogs: List<BacklogItem>,
        activities: List<AddActivityItem>,
        midlifeList: List<MidlifeItem> = emptyList()
    ): List<String> {
        val targetUnit = codeUnit.trim().uppercase()
        val unitBacklogs = if (targetUnit.isNotEmpty()) {
            backlogs.filter { it.codeUnit.trim().uppercase() == targetUnit }
        } else backlogs
        val unitActivities = if (targetUnit.isNotEmpty()) {
            activities.filter { it.codeUnit.trim().uppercase() == targetUnit }
        } else activities
        val unitMidlife = if (targetUnit.isNotEmpty()) {
            midlifeList.filter { it.codeUnit.trim().uppercase() == targetUnit }
        } else midlifeList

        val collected = linkedSetOf<String>()
        unitBacklogs.forEach { b ->
            if (b.photoUrls.isNotEmpty()) b.photoUrls.forEach { if (it.isNotBlank()) collected.add(it.trim()) }
            else if (!b.photoUrl.isNullOrBlank()) collected.add(b.photoUrl.trim())
        }
        unitActivities.forEach { a ->
            if (a.photoUrls.isNotEmpty()) a.photoUrls.forEach { if (it.isNotBlank()) collected.add(it.trim()) }
            else if (!a.photoUrl.isNullOrBlank()) collected.add(a.photoUrl.trim())
        }
        unitMidlife.forEach { m ->
            if (m.photoUrls.isNotEmpty()) m.photoUrls.forEach { if (it.isNotBlank()) collected.add(it.trim()) }
            else if (!m.photoUrl.isNullOrBlank()) collected.add(m.photoUrl.trim())
        }
        return collected.toList()
    }

    private fun normalizeChecklist(
        items: List<ChecklistItemStatus>,
        defs: List<ChecklistDefinition>
    ): List<ChecklistItemStatus> {
        val mapped = defs.map { def ->
            val found = items.firstOrNull { it.id == def.id || it.name == def.name }
            if (found != null) {
                found.copy(id = def.id, name = def.name, unit = found.unit ?: def.unit)
            } else {
                ChecklistItemStatus(
                    id = def.id,
                    name = def.name,
                    status = ChecklistItemStatusType.OK,
                    value = def.defaultVal ?: "",
                    unit = def.unit,
                    remark = ""
                )
            }
        }
        val extras = items.filter { item ->
            defs.none { def -> def.id == item.id || def.name == item.name }
        }
        return mapped + extras
    }

    private fun formatChecklistLines(items: List<ChecklistItemStatus>): String {
        if (items.isEmpty()) return "Tidak ada data item checklist"
        return items.joinToString("\n") { it ->
            val icon = when (it.status) {
                ChecklistItemStatusType.DEFECT -> "❌"
                ChecklistItemStatusType.MONITOR -> "⚠️"
                ChecklistItemStatusType.NA -> "⚪"
                ChecklistItemStatusType.OK -> "✅"
            }
            val valClean = it.value?.trim().orEmpty()
            val unitClean = it.unit?.trim().orEmpty()
            val valText = if (valClean.isNotEmpty()) {
                " [$valClean${if (unitClean.isNotEmpty()) " $unitClean" else ""}]"
            } else ""
            val remarkClean = it.remark?.trim().orEmpty()
            val remarkText = if (remarkClean.isNotEmpty()) " (Ket: $remarkClean)" else ""
            "$icon ${it.name}: *${it.status.label}*$valText$remarkText"
        }
    }

    fun formatBAPWhatsApp(bap: BAPRecord, settings: AppSettings): String {
        val photoCount = if (bap.photoUrls.isNotEmpty()) bap.photoUrls.size else if (!bap.photoUrl.isNullOrBlank()) 1 else 0
        return buildString {
            appendLine("🚨 *BERITA ACARA PEMERIKSAAN (BAP)* 🚨")
            appendLine("*FLEET MAINTENANCE LOG*")
            appendLine("---------------------------------------")
            appendLine("📋 *No. BAP:* ${bap.id}")
            appendLine("🚛 *Code Unit:* ${bap.codeUnit}")
            appendLine("⏱️ *Hour Meter (HM):* ${fmtNumber(bap.hm)} Jam")
            appendLine("🛠️ *No. MO:* ${bap.mo}")
            appendLine("📍 *Lokasi:* ${bap.lokasiPekerjaan}")
            appendLine("📅 *Waktu:* ${bap.tanggal} ${bap.jam}")
            appendLine("👷 *PIC Mekanik:* ${bap.picMekanik}")
            appendLine("📌 *Status:* ${bap.status.label}")
            appendLine()
            appendLine("⚠️ *DESKRIPSI KERUSAKAN:*")
            appendLine(bap.kerusakan)
            appendLine()
            appendLine("⏳ *ESTIMASI PEKERJAAN:*")
            appendLine(bap.estimasiPekerjaan)
            if (!bap.catatanTambahan.isNullOrBlank()) {
                appendLine("\n📝 *Catatan Tambahan:*\n${bap.catatanTambahan}")
            }
            if (photoCount > 0) {
                appendLine("\n📷 *DOKUMENTASI FOTO:* Terlampir $photoCount Foto Dokumentasi")
            }
            appendLine("---------------------------------------")
            append(getWaBrandFooter(settings, withMtbu = false))
        }
    }

    fun formatDailyRigidWhatsApp(
        item: DailyCheckRigid,
        linkedBacklogs: List<BacklogItem>,
        linkedActivities: List<AddActivityItem>,
        settings: AppSettings,
        linkedMidlife: List<MidlifeItem> = emptyList()
    ): String {
        val qaTitle = when (item.qaType) {
            QAType.DAILY_INSPECTION -> "DAILY INSPECTION RIGID"
            QAType.QA7_FINAL -> "2. QA 7 FINAL INSPECTION RIGID"
            QAType.QA1_PRE -> "1. QA 1 PRE INSPECTION RIGID"
        }
        val defs = settings.inspection.rigidChecklist.ifEmpty { ChecklistsCatalog.DEFAULT_RIGID_CHECKLIST }
        val allItems = normalizeChecklist(item.items, defs)
        val defects = allItems.filter { it.status == ChecklistItemStatusType.DEFECT }
        val monitors = allItems.filter { it.status == ChecklistItemStatusType.MONITOR }
        val okCount = allItems.count { it.status == ChecklistItemStatusType.OK }
        val naCount = allItems.count { it.status == ChecklistItemStatusType.NA }

        val targetUnit = item.codeUnit.trim().uppercase()
        val unitBacklogs = linkedBacklogs.filter { it.codeUnit.trim().uppercase() == targetUnit }
        val unitActivities = linkedActivities.filter { it.codeUnit.trim().uppercase() == targetUnit }
        val unitMidlife = linkedMidlife.filter { it.codeUnit.trim().uppercase() == targetUnit }
        val linkedPhotos = getUnitBacklogAndActivityPhotos(item.codeUnit, unitBacklogs, unitActivities, unitMidlife)

        return buildString {
            appendLine("📋 *LAPORAN $qaTitle* 🚛")
            appendLine("---------------------------------------")
            appendLine("🚛 *Code Unit:* ${item.codeUnit}")
            appendLine("🔖 *EGI:* ${item.egi}")
            appendLine("📅 *Tanggal:* ${item.tanggal}")
            appendLine("⚡ *Status Unit:* ${item.status.label}")
            appendLine("⏱️ *HM Unit:* ${fmtNumber(item.hmUnit)} Jam")
            appendLine("⏰ *Waktu Inspeksi:* ${item.startTime} - ${item.finishTime} (${item.totalJam})")
            appendLine("👷 *PIC Mekanik:* ${item.picMekanik}")
            appendLine("✅ *Divalidasi Oleh:* ${item.divalidasiOleh.ifBlank { "-" }}")
            appendLine()
            appendLine("📊 *RINGKASAN STATUS ITEM:*")
            appendLine("• Kondisi OK: *$okCount Item*")
            appendLine("• Defect/Rusak: *${defects.size} Item*")
            appendLine("• Perlu Monitoring: *${monitors.size} Item*")
            appendLine("• N/A: *$naCount Item*")
            if (defects.isNotEmpty()) {
                appendLine("\n❌ *TEMUAN DEFECT/RUSAK (${defects.size}):*")
                defects.forEach { d ->
                    appendLine("• ${d.name}${if (!d.remark.isNullOrBlank()) " (${d.remark})" else ""}")
                }
            }
            if (monitors.isNotEmpty()) {
                appendLine("\n⚠️ *MONITOR/PERHATIAN (${monitors.size}):*")
                monitors.forEach { m ->
                    appendLine("• ${m.name}${if (!m.remark.isNullOrBlank()) " (${m.remark})" else ""}")
                }
            }
            appendLine("\n📝 *HASIL SEMUA PARAMETER CHECKLIST (${allItems.size} ITEM):*")
            appendLine(formatChecklistLines(allItems))
            appendLine("\n📋 *BACKLOG TERKAIT (${unitBacklogs.size}):*")
            if (unitBacklogs.isNotEmpty()) {
                unitBacklogs.forEach { b ->
                    appendLine("${getClosedStatusEmoji(b.status.label)} [${b.status.label}] ${b.deskripsiBacklog}")
                }
            } else {
                appendLine("• Tidak ada backlog untuk unit ini")
            }
            appendLine("\n🛠️ *MIDLIFE TERKAIT (${unitMidlife.size}):*")
            if (unitMidlife.isNotEmpty()) {
                unitMidlife.forEach { m ->
                    val moPart = if (m.mo.isNotBlank() && m.mo != "-") " (MO: ${m.mo})" else ""
                    val datePart = if (m.tanggalEksekusi.isNotBlank()) " - Tgl: ${m.tanggalEksekusi}" else ""
                    appendLine("${getClosedStatusEmoji(m.status.label)} [${m.status.label}] ${m.componentActivity}$moPart$datePart")
                }
            } else {
                appendLine("• Tidak ada jadwal midlife untuk unit ini")
            }
            appendLine("\n🔧 *ADD ACTIVITIES (${unitActivities.size}):*")
            if (unitActivities.isNotEmpty()) {
                unitActivities.forEach { a ->
                    appendLine("${getClosedStatusEmoji(a.status.key)} [${a.status.key}] ${a.deskripsiAktivitas}${if (a.action.isNotBlank()) " (Action: ${a.action})" else ""}")
                }
            } else {
                appendLine("• Tidak ada add activity untuk unit ini")
            }
            if (linkedPhotos.isNotEmpty()) {
                appendLine("\n📷 *DOKUMENTASI FOTO (BACKLOG, MIDLIFE & ADD ACTIVITY):* Terlampir ${linkedPhotos.size} Foto")
            }
            appendLine("---------------------------------------")
            append(getWaBrandFooter(settings, withMtbu = true))
        }
    }

    fun formatDailyArticWhatsApp(
        item: DailyCheckArtic,
        linkedBacklogs: List<BacklogItem>,
        linkedActivities: List<AddActivityItem>,
        settings: AppSettings,
        linkedMidlife: List<MidlifeItem> = emptyList()
    ): String {
        val qaTitle = when (item.qaType) {
            QAType.DAILY_INSPECTION -> "DAILY INSPECTION ARTIC"
            QAType.QA7_FINAL -> "4. QA 7 FINAL INSPECTION ARTIC"
            QAType.QA1_PRE -> "3. QA 1 PRE INSPECTION ARTIC"
        }
        val defs = settings.inspection.articChecklist.ifEmpty { ChecklistsCatalog.DEFAULT_ARTIC_CHECKLIST }
        val allItems = normalizeChecklist(item.items, defs)
        val defects = allItems.filter { it.status == ChecklistItemStatusType.DEFECT }
        val monitors = allItems.filter { it.status == ChecklistItemStatusType.MONITOR }
        val okCount = allItems.count { it.status == ChecklistItemStatusType.OK }
        val naCount = allItems.count { it.status == ChecklistItemStatusType.NA }

        val targetUnit = item.codeUnit.trim().uppercase()
        val unitBacklogs = linkedBacklogs.filter { it.codeUnit.trim().uppercase() == targetUnit }
        val unitActivities = linkedActivities.filter { it.codeUnit.trim().uppercase() == targetUnit }
        val unitMidlife = linkedMidlife.filter { it.codeUnit.trim().uppercase() == targetUnit }
        val linkedPhotos = getUnitBacklogAndActivityPhotos(item.codeUnit, unitBacklogs, unitActivities, unitMidlife)

        return buildString {
            appendLine("🚜 *LAPORAN $qaTitle* 🚜")
            appendLine("---------------------------------------")
            appendLine("🚜 *Code Unit:* ${item.codeUnit}")
            appendLine("🔖 *EGI:* ${item.egi}")
            appendLine("📅 *Tanggal:* ${item.tanggal}")
            appendLine("⚡ *Status Unit:* ${item.status.label}")
            appendLine("⏱️ *HM Unit:* ${fmtNumber(item.hmUnit)} Jam")
            appendLine("⏰ *Waktu Inspeksi:* ${item.startTime} - ${item.finishTime} (${item.totalJam})")
            appendLine("👷 *PIC Mekanik:* ${item.picMekanik}")
            appendLine("✅ *Divalidasi Oleh:* ${item.divalidasiOleh.ifBlank { "-" }}")
            appendLine()
            appendLine("📊 *RINGKASAN STATUS ITEM:*")
            appendLine("• Kondisi OK: *$okCount Item*")
            appendLine("• Defect/Rusak: *${defects.size} Item*")
            appendLine("• Perlu Monitoring: *${monitors.size} Item*")
            appendLine("• N/A: *$naCount Item*")
            if (defects.isNotEmpty()) {
                appendLine("\n❌ *TEMUAN DEFECT (${defects.size}):*")
                defects.forEach { d ->
                    appendLine("• ${d.name}${if (!d.remark.isNullOrBlank()) " (${d.remark})" else ""}")
                }
            }
            if (monitors.isNotEmpty()) {
                appendLine("\n⚠️ *MONITOR/PERHATIAN (${monitors.size}):*")
                monitors.forEach { m ->
                    appendLine("• ${m.name}${if (!m.remark.isNullOrBlank()) " (${m.remark})" else ""}")
                }
            }
            appendLine("\n📝 *HASIL SEMUA PARAMETER CHECKLIST (${allItems.size} ITEM):*")
            appendLine(formatChecklistLines(allItems))
            appendLine("\n📋 *BACKLOG TERKAIT (${unitBacklogs.size}):*")
            if (unitBacklogs.isNotEmpty()) {
                unitBacklogs.forEach { b ->
                    appendLine("${getClosedStatusEmoji(b.status.label)} [${b.status.label}] ${b.deskripsiBacklog}")
                }
            } else {
                appendLine("• Tidak ada backlog untuk unit ini")
            }
            appendLine("\n🛠️ *MIDLIFE TERKAIT (${unitMidlife.size}):*")
            if (unitMidlife.isNotEmpty()) {
                unitMidlife.forEach { m ->
                    val moPart = if (m.mo.isNotBlank() && m.mo != "-") " (MO: ${m.mo})" else ""
                    val datePart = if (m.tanggalEksekusi.isNotBlank()) " - Tgl: ${m.tanggalEksekusi}" else ""
                    appendLine("${getClosedStatusEmoji(m.status.label)} [${m.status.label}] ${m.componentActivity}$moPart$datePart")
                }
            } else {
                appendLine("• Tidak ada jadwal midlife untuk unit ini")
            }
            appendLine("\n🔧 *ADD ACTIVITIES (${unitActivities.size}):*")
            if (unitActivities.isNotEmpty()) {
                unitActivities.forEach { a ->
                    appendLine("${getClosedStatusEmoji(a.status.key)} [${a.status.key}] ${a.deskripsiAktivitas}${if (a.action.isNotBlank()) " (Action: ${a.action})" else ""}")
                }
            } else {
                appendLine("• Tidak ada add activity untuk unit ini")
            }
            if (linkedPhotos.isNotEmpty()) {
                appendLine("\n📷 *DOKUMENTASI FOTO (BACKLOG, MIDLIFE & ADD ACTIVITY):* Terlampir ${linkedPhotos.size} Foto")
            }
            appendLine("---------------------------------------")
            append(getWaBrandFooter(settings, withMtbu = true))
        }
    }

    fun formatBacklogWhatsApp(bl: BacklogItem, settings: AppSettings): String {
        val partsText = if (bl.parts.isNotEmpty()) {
            val totalQty = bl.parts.sumOf { it.qty.toDoubleOrNull() ?: 0.0 }
            val lines = bl.parts.mapIndexed { idx, p ->
                "${idx + 1}. *[${p.partNumber.ifBlank { "-" }}]* ${p.deskripsiPart.ifBlank { "-" }} (Qty: *${p.qty} Pcs*)"
            }.joinToString("\n")
            "📦 *DAFTAR KEBUTUHAN SPAREPART (${bl.parts.size} Item, Total ${fmtNumber(totalQty)} Pcs):*\n$lines"
        } else {
            "📦 *Kebutuhan Sparepart:*\n• Part No: *${bl.partNumber}*\n• Part Name: *${bl.deskripsiPart}*\n• Qty: *${bl.qty} Pcs*"
        }
        val photoCount = if (bl.photoUrls.isNotEmpty()) bl.photoUrls.size else if (!bl.photoUrl.isNullOrBlank()) 1 else 0

        return buildString {
            appendLine("⚠️ *LAPORAN BACKLOG ALAT BERAT* ⚠️")
            appendLine("---------------------------------------")
            appendLine("🚛 *Code Unit:* ${bl.codeUnit}")
            appendLine("📝 *ID Backlog:* ${bl.id}")
            appendLine("🛠️ *MO Backlog:* ${bl.moBacklog}")
            appendLine("🎫 *No. Reservasi:* ${bl.nomorReservasi.ifBlank { "-" }}")
            appendLine("📅 *Tanggal Temuan:* ${bl.tanggalTemuan}")
            appendLine("👷 *PIC Pelapor:* ${bl.pic}")
            appendLine("🔍 *Sumber Temuan:* ${bl.sumberTemuan.key}")
            appendLine("📌 *Status:* ${getClosedStatusEmoji(bl.status.label)} ${bl.status.label}")
            appendLine("\n📋 *Deskripsi Temuan / Kerusakan:*\n${bl.deskripsiBacklog}")
            appendLine("\n$partsText")
            if (photoCount > 0) {
                appendLine("\n📷 *DOKUMENTASI FOTO:* Terlampir $photoCount Foto Part / Kerusakan")
            }
            appendLine("---------------------------------------")
            append(getWaBrandFooter(settings, withMtbu = true))
        }
    }

    fun formatMidlifeWhatsApp(ml: MidlifeItem, settings: AppSettings): String {
        val photoCount = if (ml.photoUrls.isNotEmpty()) ml.photoUrls.size else if (!ml.photoUrl.isNullOrBlank()) 1 else 0
        return buildString {
            appendLine("🛠️ *LAPORAN MONITORING MIDLIFE KOMPONEN* 🛠️")
            appendLine("---------------------------------------")
            appendLine("🚛 *Code Unit:* ${ml.codeUnit}")
            appendLine("🆔 *ID Midlife:* ${ml.id}")
            appendLine("🛠️ *No. MO:* ${ml.mo.ifBlank { "-" }}")
            appendLine("🎫 *No. Reservasi:* ${ml.reservasi.ifBlank { "-" }}")
            appendLine("📅 *Tanggal Eksekusi:* ${ml.tanggalEksekusi.ifBlank { "-" }}")
            appendLine("📌 *Status:* ${getClosedStatusEmoji(ml.status.label)} ${ml.status.label}")
            if (ml.pic.isNotBlank()) {
                appendLine("👷 *PIC Mekanik:* ${ml.pic}")
            }
            appendLine("\n⚙️ *Component / Activity:*\n${ml.componentActivity.ifBlank { "-" }}")
            if (ml.catatanTambahan.isNotBlank()) {
                appendLine("\n📝 *Catatan Tambahan:*\n${ml.catatanTambahan}")
            }
            if (photoCount > 0) {
                appendLine("\n📷 *DOKUMENTASI FOTO:* Terlampir $photoCount Foto Midlife")
            }
            appendLine("---------------------------------------")
            append(getWaBrandFooter(settings, withMtbu = true))
        }
    }

    fun formatActivityWhatsApp(act: AddActivityItem, settings: AppSettings): String {
        val photoCount = if (act.photoUrls.isNotEmpty()) act.photoUrls.size else if (!act.photoUrl.isNullOrBlank()) 1 else 0
        return buildString {
            appendLine("🔧 *LAPORAN AKTIVITAS MEKANIK* 🔧")
            appendLine("---------------------------------------")
            appendLine("🚛 *Code Unit:* ${act.codeUnit}")
            appendLine("🆔 *ID Aktivitas:* ${act.id}")
            appendLine("📅 *Tanggal:* ${act.tanggalTemuan}")
            appendLine("👷 *PIC Mekanik:* ${act.pic}")
            appendLine("📌 *Status:* ${getClosedStatusEmoji(act.status.key)} ${act.status.key}")
            appendLine("\n📝 *Deskripsi Aktivitas:*\n${act.deskripsiAktivitas}")
            appendLine("\n⚡ *Action (Tindakan):*\n${act.action}")
            if (photoCount > 0) {
                appendLine("\n📷 *DOKUMENTASI FOTO:* Terlampir $photoCount Foto Progres Pekerjaan")
            }
            appendLine("---------------------------------------")
            append(getWaBrandFooter(settings, withMtbu = true))
        }
    }

    fun formatMolWhatsApp(mol: MOLRecord): String {
        val originators = mol.originators.map { it.trim() }.filter { it.isNotEmpty() }
        val mechanics = mol.mechanics.map { it.trim() }.filter { it.isNotEmpty() }
        val parts = mol.parts.filter { it.partName.isNotBlank() || it.partNumber.isNotBlank() }

        val origLines = if (originators.isNotEmpty()) originators.mapIndexed { i, n -> "${i + 1}. $n" }.joinToString("\n") else "1. -"
        val mechLines = if (mechanics.isNotEmpty()) mechanics.mapIndexed { i, n -> "${i + 1}. $n" }.joinToString("\n") else "1. -"
        val partLines = if (parts.isNotEmpty()) {
            parts.mapIndexed { i, p ->
                "${i + 1}. ${p.partName.ifBlank { "-" }.trim()} | PN: ${p.partNumber.ifBlank { "-" }.trim()} | Qty: ${p.jumlah.ifBlank { "1" }}"
            }.joinToString("\n")
        } else "1. -"

        val photoCount = if (mol.photoUrls.isNotEmpty()) mol.photoUrls.size else if (!mol.photoUrl.isNullOrBlank()) 1 else 0

        return buildString {
            appendLine("MECHANIC ORDER LIST")
            appendLine("CN      : ${mol.cn.ifBlank { "-" }}")
            appendLine("HM     : ${if (mol.hm > 0) fmtNumber(mol.hm) else "-"}")
            appendLine("DATE  : ${mol.date.ifBlank { "-" }}")
            appendLine("NOTIF/MO : ${mol.notifMo.ifBlank { "-" }}")
            appendLine("MO DESC   : ${mol.moDescription.ifBlank { "-" }}")
            appendLine()
            appendLine("ORIGINATOR")
            appendLine(origLines)
            appendLine()
            appendLine("MECHANIC")
            appendLine(mechLines)
            appendLine()
            appendLine("PART LIST")
            append(partLines)
            if (photoCount > 0) {
                append("\n\n📷 *FOTO / GAMBAR MOL:* Terlampir $photoCount Foto")
            }
            append("\n\nTERIMA KASIH")
        }
    }

    fun formatBusWhatsApp(bus: BUSReportRecord, settings: AppSettings): String {
        val photos = if (bus.photoUrls.isNotEmpty()) bus.photoUrls else listOfNotNull(bus.photoUrl).filter { it.isNotBlank() }
        val problemLines = buildList {
            if (bus.receivedProblemDescription.isNotBlank()) add("• *Received Problem:* ${bus.receivedProblemDescription.trim()}")
            if (bus.actualProblemDescription.isNotBlank()) add("• *Actual Problem:* ${bus.actualProblemDescription.trim()}")
            if (bus.operatorNote.isNotBlank()) add("• *Operator Note:* ${bus.operatorNote.trim()}")
            if (bus.problemBerulang.isNotBlank()) add("• *Problem Berulang:* ${if (bus.problemBerulang == "YA") "Ya" else "Tidak"}")
            val whys = buildList {
                if (bus.why1.isNotBlank()) add("  - Why 1: ${bus.why1.trim()}")
                if (bus.why2.isNotBlank()) add("  - Why 2: ${bus.why2.trim()}")
                if (bus.why3.isNotBlank()) add("  - Why 3: ${bus.why3.trim()}")
            }
            if (whys.isNotEmpty()) add("• *Analysis:*\n${whys.joinToString("\n")}")
            if (bus.actionRepair.isNotBlank()) add("• *Action Repair:* ${bus.actionRepair.trim()}")
            if (bus.partNumberCausingFailure.isNotBlank()) add("• *Part Number Causing Failure:* ${bus.partNumberCausingFailure.trim()}")
        }

        return buildString {
            appendLine("📋 *BUS REPORT (COMPONENT FAILURE ANALYSIS)* 📋")
            appendLine("---------------------------------------")
            appendLine("🚛 *Code Unit:* ${bus.codeUnit}")
            appendLine("⏱️ *HM Unit:* ${if (bus.hm > 0) fmtNumber(bus.hm) else "-"}")
            appendLine("📅 *Tanggal:* ${bus.tanggal.ifBlank { "-" }}")
            appendLine("🛠️ *WO / MO:* ${bus.woMo.ifBlank { "-" }}")
            appendLine("👷 *PIC Mekanik:* ${bus.picMekanik.ifBlank { "-" }}")
            appendLine("🆔 *ID BUS:* ${bus.id}")
            appendLine()
            appendLine("🔎 *1. HIERARCHY COMPONENT & SYMPTOM:*")
            appendLine("• *Major Component:* ${BusCatalog.formatBusCodePair(bus.majorComponentCode, bus.majorComponentDesc).ifBlank { "-" }}")
            appendLine("• *Component Section:* ${BusCatalog.formatBusCodePair(bus.componentSectionCode, bus.componentSectionDesc).ifBlank { "-" }}")
            appendLine("• *Sub Comp / Parts Group:* ${BusCatalog.formatBusCodePair(bus.subCompCode, bus.subCompDesc).ifBlank { "-" }}")
            append("• *Symptom Code & Description:* ${BusCatalog.formatBusCodePair(bus.symptomCode, bus.symptomDesc).ifBlank { "-" }}")
            if (problemLines.isNotEmpty()) {
                append("\n\n📝 *PROBLEM & ANALYSIS:*\n${problemLines.joinToString("\n")}")
            }
            appendLine("\n\n⚙️ *2. FAILURE, DIAGNOSIS, REASON, FINDING, AREA & ACTION:*")
            appendLine("• *Failure Code:* ${BusCatalog.formatBusCodePair(bus.failureCode, bus.failureDesc).ifBlank { "-" }}")
            appendLine("• *Diagnosis Code:* ${BusCatalog.formatBusCodePair(bus.diagnosisCode, bus.diagnosisDesc).ifBlank { "-" }}")
            appendLine("• *Reason Code:* ${BusCatalog.formatBusCodePair(bus.reasonCode, bus.reasonDesc).ifBlank { "-" }}")
            appendLine("• *Finding Code:* ${BusCatalog.formatBusCodePair(bus.findingCode, bus.findingDesc).ifBlank { "-" }}")
            appendLine("• *Area Code:* ${BusCatalog.formatBusCodePair(bus.areaCode, bus.areaDesc).ifBlank { "-" }}")
            append("• *Action Code:* ${BusCatalog.formatBusCodePair(bus.actionCode, bus.actionDesc).ifBlank { "-" }}")
            if (bus.specialInstructionCode.isNotBlank() || bus.specialInstructionDesc.isNotBlank()) {
                append("\n• *Special Instruction:* ${BusCatalog.formatBusCodePair(bus.specialInstructionCode, bus.specialInstructionDesc)}")
            }
            if (bus.rfuDate.isNotBlank() || bus.rfuTime.isNotBlank()) {
                append("\n• *RFU Date / Time:* ${bus.rfuDate.ifBlank { "-" }} ${if (bus.rfuTime.isNotBlank()) "(${bus.rfuTime})" else ""}")
            }
            if (bus.catatanTambahan.isNotBlank()) {
                append("\n📝 *Catatan Tambahan:*\n${bus.catatanTambahan.trim()}")
            }
            if (photos.isNotEmpty()) {
                append("\n\n📷 *FOTO PROBLEM:* Terlampir ${photos.size} Foto")
            }
            appendLine("\n---------------------------------------")
            append(getWaBrandFooter(settings, withMtbu = true))
        }
    }

    private fun fmtStat(st: ModuleAchievementWhatsAppStat?, fallbackCount: Int = 0): String {
        if (st == null) return "*$fallbackCount Form*"
        return "*${String.format(Locale.US, "%.1f", st.pct)}%* (Total: ${st.totalRealized}/${st.planned} | Plan: ${st.plannedRealized}, Tambahan: ${st.unplanned})"
    }

    fun formatDashboardAchievementWhatsApp(s: DashboardAchievementSummary, settings: AppSettings): String {
        val statusEmoji = when {
            s.achievementRate >= 85.0 -> "🟢"
            s.achievementRate >= 60.0 -> "🟡"
            else -> "🔴"
        }
        val uninspectedText = if (s.uninspectedUnitCodes.isNotEmpty()) {
            "⚠️ *Unit Planned Belum Terpenuhi / Tanpa HM (${s.uninspectedUnitCodes.size}):*\n${s.uninspectedUnitCodes.joinToString(", ")}"
        } else {
            "✅ *Semua Unit Rencana Telah Terealisasi (HM Terisi)!*"
        }
        val dailyRatioText = if (s.dailyPlanned != null) {
            "*${String.format(Locale.US, "%.1f", s.achievementRate)}%* (${s.dailyTotalRealized ?: s.inspectedUnitsCount}/${s.dailyPlanned} Unit | Plan: ${s.dailyPlannedRealized ?: 0}, Tambahan: ${s.dailyUnplanned ?: 0})"
        } else {
            "*${String.format(Locale.US, "%.1f", s.achievementRate)}%* (${s.inspectedUnitsCount}/${s.totalUnits} Unit)"
        }
        val showBrand = settings.report.showCompanyNameInPdf
        val cleanCompany = settings.report.companyName.trim()
            .takeIf { it.isNotBlank() && !it.contains("pama", ignoreCase = true) }
            ?: "PLANT 2 MTBU"
        val companyBanner = if (showBrand) {
            "\n*$cleanCompany - MTBU*"
        } else ""

        return buildString {
            appendLine("📊 *DASHBOARD PENCAPAIAN & MONITORING PLANT 2* 📊$companyBanner")
            appendLine("---------------------------------------")
            appendLine("📅 *Periode:* ${s.periodType.label} (${s.periodLabel})")
            appendLine("_(Syarat: HM Unit Terisi > 0 | Plan + Tambahan)_")
            appendLine("$statusEmoji *Pencapaian Daily Check:* $dailyRatioText")
            appendLine()
            appendLine("1️⃣ *DAILY CHECK (RIGID DT & ARTIC GR/CP/WL):*")
            appendLine("• Daily Rigid (DT): ${fmtStat(s.dailyRigidStats, s.dailyRigidCount ?: s.rigidCount)}")
            appendLine("• Daily Artic (GR/CP/WL): ${fmtStat(s.dailyArticStats, s.dailyArticCount ?: s.articCount)}")
            appendLine("• Total Inspeksi Valid HM: *${s.totalInspections} Form*")
            appendLine()
            appendLine("2️⃣ *QA 1 PRE & QA 7 FINAL INSPECTION:*")
            appendLine("• QA 1 Pre Rigid (DT): ${fmtStat(s.qa1RigidStats, s.qa1RigidCount ?: 0)}")
            appendLine("• QA 1 Pre Artic (GR/CP/WL): ${fmtStat(s.qa1ArticStats, s.qa1ArticCount ?: 0)}")
            appendLine("• QA 7 Final Rigid (DT): ${fmtStat(s.qa7RigidStats, s.qa7RigidCount ?: 0)}")
            appendLine("• QA 7 Final Artic (GR/CP/WL): ${fmtStat(s.qa7ArticStats, s.qa7ArticCount ?: 0)}")
            appendLine()
            appendLine("3️⃣ *MONITORING BAP (${s.periodType.label}):*")
            appendLine("• Total BAP: *${s.bapTotal}* (Open: ${s.bapOpen} | In Progress: ${s.bapInProgress} | Completed: ${s.bapCompleted})")
            appendLine()
            appendLine("4️⃣ *MONITORING BACKLOG (${s.periodType.label}):*")
            appendLine("• Total Backlog: *${s.backlogTotal}* (Waiting: ${s.backlogWaiting} | Ready: ${s.backlogReady} | Scheduled: ${s.backlogScheduled} | Closed: ${s.backlogClosed})")
            appendLine()
            appendLine("5️⃣ *MONITORING MIDLIFE (${s.periodType.label}):*")
            appendLine("• Total Midlife: *${s.midlifeTotal}* (Open: ${s.midlifeOpen} | Scheduled: ${s.midlifeScheduled} | In Progress: ${s.midlifeInProgress} | Closed: ${s.midlifeClosed})")
            appendLine()
            appendLine("6️⃣ *MONITORING ADD ACTIVITY (${s.periodType.label}):*")
            appendLine("• Total Activity: *${s.activityTotal}* (Done/Closed: ${s.activityDone + s.activityClosed} | Monitoring: ${s.activityMonitoring} | Pending: ${s.activityPending})")
            appendLine()
            appendLine("7️⃣ *RANGKUMAN STATUS UNIT:*")
            appendLine("• Ready / Running: *${s.runningCount} Unit*")
            appendLine("• Breakdown: *${s.breakdownCount} Unit*")
            appendLine("• Standby / Service: *${s.standbyCount} Unit*")
            appendLine("• Temuan Defect Checklist: *${s.defectItemsCount} Item*")
            appendLine()
            appendLine("---------------------------------------")
            appendLine(uninspectedText)
            appendLine("---------------------------------------")
            append("_Dilaporkan via Sistem Aplikasi Plant 2 MTBU_")
        }
    }

    fun formatGroupLeaderReportWhatsApp(
        reportBody: String,
        groupLeaderName: String = "Bapak/Ibu GroupLeader",
        sheetUrl: String? = null
    ): String {
        val header = if (groupLeaderName.isNotBlank()) {
            "*Yth. ${groupLeaderName.trim()}*\nMohon izin mengirimkan laporan inspeksi & perawatan unit alat berat:\n\n"
        } else ""
        val sheetFooter = if (!sheetUrl.isNullOrBlank()) "\n\n📊 *Live Google Sheets:* $sheetUrl" else ""
        return "$header$reportBody$sheetFooter"
    }
}
