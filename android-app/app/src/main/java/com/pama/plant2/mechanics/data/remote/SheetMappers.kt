package com.pama.plant2.mechanics.data.remote

import com.pama.plant2.mechanics.data.local.vault.PhotoVaultManager
import com.pama.plant2.mechanics.domain.constants.BusCatalog
import com.pama.plant2.mechanics.domain.constants.ChecklistsCatalog
import com.pama.plant2.mechanics.domain.model.ActivityStatus
import com.pama.plant2.mechanics.domain.model.AddActivityItem
import com.pama.plant2.mechanics.domain.model.BAPRecord
import com.pama.plant2.mechanics.domain.model.BUSReportRecord
import com.pama.plant2.mechanics.domain.model.BacklogItem
import com.pama.plant2.mechanics.domain.model.BacklogPart
import com.pama.plant2.mechanics.domain.model.BacklogSource
import com.pama.plant2.mechanics.domain.model.BacklogStatus
import com.pama.plant2.mechanics.domain.model.BapStatus
import com.pama.plant2.mechanics.domain.model.ChecklistFieldType
import com.pama.plant2.mechanics.domain.model.ChecklistItemStatus
import com.pama.plant2.mechanics.domain.model.ChecklistItemStatusType
import com.pama.plant2.mechanics.domain.model.CodeUnit
import com.pama.plant2.mechanics.domain.model.DailyCheckArtic
import com.pama.plant2.mechanics.domain.model.DailyCheckRigid
import com.pama.plant2.mechanics.domain.model.InspectionUnitStatus
import com.pama.plant2.mechanics.domain.model.MOLPartItem
import com.pama.plant2.mechanics.domain.model.MOLRecord
import com.pama.plant2.mechanics.domain.model.MidlifeItem
import com.pama.plant2.mechanics.domain.model.MidlifeStatus
import com.pama.plant2.mechanics.domain.model.QAType
import com.pama.plant2.mechanics.domain.model.UnitStatus
import com.pama.plant2.mechanics.domain.usecase.DateTimeAndFilterUseCases
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.jsonPrimitive

data class PulledSheetsBundle(
    val codeUnits: List<CodeUnit>,
    val bapList: List<BAPRecord>,
    val dailyRigidList: List<DailyCheckRigid>,
    val dailyArticList: List<DailyCheckArtic>,
    val backlogs: List<BacklogItem>,
    val activities: List<AddActivityItem>,
    val molList: List<MOLRecord>,
    val busList: List<BUSReportRecord>,
    val midlifeList: List<MidlifeItem> = emptyList()
)

object SheetMappers {

    private val json = Json { ignoreUnknownKeys = true }
    private const val MAX_SHEET_CELL_CHARS = 48000

    private fun isValidPhotoString(valStr: String?): Boolean {
        val trimmed = valStr?.trim().orEmpty()
        if (trimmed.isEmpty()) return false
        return trimmed.startsWith("data:image/") ||
            trimmed.startsWith("http://") ||
            trimmed.startsWith("https://")
    }

    fun serializePhotos(
        photoVaultManager: PhotoVaultManager,
        urls: List<String>,
        single: String?
    ): String {
        val candidates = (urls.ifEmpty { listOfNotNull(single) })
            .map { it.trim() }
            .filter { it.isNotEmpty() }
        if (candidates.isEmpty()) return ""

        val (_, encodedList) = photoVaultManager.encodePhotosForSheetCell(candidates, MAX_SHEET_CELL_CHARS)
        val selected = mutableListOf<String>()
        var currentLen = 0
        val sep = " \n "
        for (p in encodedList) {
            val nextLen = if (selected.isEmpty()) p.length else currentLen + sep.length + p.length
            if (nextLen <= MAX_SHEET_CELL_CHARS) {
                selected.add(p)
                currentLen = nextLen
            }
        }
        return selected.joinToString(sep)
    }

    fun parsePhotos(cellVal: String?): Pair<String?, List<String>> {
        val str = cellVal?.trim().orEmpty()
        if (str.isEmpty()) return null to emptyList()
        val list = when {
            str.contains("\n") -> str.split("\n").map { it.trim() }.filter { isValidPhotoString(it) }
            str.contains(" ; ") -> str.split(" ; ").map { it.trim() }.filter { isValidPhotoString(it) }
            isValidPhotoString(str) -> listOf(str)
            else -> emptyList()
        }
        return list.firstOrNull() to list
    }

    private fun strCell(row: List<JsonElement>, idx: Int): String {
        val el = row.getOrNull(idx) ?: return ""
        if (el is JsonNull) return ""
        return runCatching { el.jsonPrimitive.contentOrNull ?: "" }.getOrDefault("")
    }

    private fun numCell(row: List<JsonElement>, idx: Int, fallback: Double = 0.0): Double {
        val el = row.getOrNull(idx) ?: return fallback
        if (el is JsonNull) return fallback
        return runCatching {
            val prim = el.jsonPrimitive
            prim.doubleOrNull ?: prim.contentOrNull?.toDoubleOrNull() ?: fallback
        }.getOrDefault(fallback)
    }

    private fun intCell(row: List<JsonElement>, idx: Int, fallback: Int = 0): Int =
        numCell(row, idx, fallback.toDouble()).toInt()

    private fun splitNumberedList(rawVal: String): List<String> {
        val str = rawVal.trim()
        if (str.isEmpty()) return emptyList()
        val lines = if (str.contains("\n")) str.split(Regex("\\r?\\n")) else str.split(Regex("\\s*;\\s*"))
        return lines.map { it.replace(Regex("^\\s*\\d+\\.\\s*"), "").trim() }.filter { it.isNotEmpty() }
    }

    private fun pStr(v: String) = JsonPrimitive(v)
    private fun pNum(v: Double) = if (v % 1.0 == 0.0) JsonPrimitive(v.toLong()) else JsonPrimitive(v)
    private fun pInt(v: Int) = JsonPrimitive(v)

    // ---------------- BUILDERS ----------------

    fun buildCodeUnitRow(u: CodeUnit, vault: PhotoVaultManager): JsonArray = JsonArray(
        listOf(
            pStr(u.id),
            pStr(u.codeUnit),
            pStr(u.egi),
            pStr(u.tipeAlat),
            pStr(u.brand),
            pStr(u.lokasiPit),
            pNum(u.currentHm),
            pStr(u.statusUnit.label),
            pStr(serializePhotos(vault, u.photoUrls, u.photoUrl))
        )
    )

    fun buildBapRow(b: BAPRecord, vault: PhotoVaultManager): JsonArray = JsonArray(
        listOf(
            pStr(b.id),
            pStr(b.codeUnit),
            pNum(b.hm),
            pStr(b.kerusakan),
            pStr(b.estimasiPekerjaan),
            pStr(b.lokasiPekerjaan),
            pStr(b.mo),
            pStr(b.tanggal),
            pStr(b.jam),
            pStr(b.picMekanik),
            pStr(b.status.label),
            pStr(b.catatanTambahan.orEmpty()),
            pStr(b.createdAt),
            pStr(serializePhotos(vault, b.photoUrls, b.photoUrl))
        )
    )

    fun buildRigidRow(r: DailyCheckRigid): JsonArray {
        val qaLabel = when (r.qaType) {
            QAType.QA7_FINAL -> "QA 7 FINAL INSPECTION RIGID"
            QAType.QA1_PRE -> "QA 1 PRE INSPECTION RIGID"
            QAType.DAILY_INSPECTION -> "DAILY INSPECTION RIGID"
        }
        val itemCells = ChecklistsCatalog.DEFAULT_RIGID_CHECKLIST.map { def ->
            val found = r.items.firstOrNull { it.id == def.id || it.name == def.name }
            if (found == null) pStr("-")
            else if (def.type == ChecklistFieldType.MEASUREMENT) {
                val txt = if (!found.value.isNullOrBlank()) "${found.value} ${def.unit.orEmpty()}".trim()
                else found.status.label
                pStr(txt)
            } else {
                val txt = if (!found.remark.isNullOrBlank()) "${found.status.label} (${found.remark})"
                else found.status.label
                pStr(txt)
            }
        }
        return JsonArray(
            listOf(
                pStr(r.id),
                pStr(qaLabel),
                pStr(r.codeUnit),
                pStr(r.egi),
                pStr(r.tanggal),
                pStr(r.status.label),
                pStr(r.startTime),
                pStr(r.finishTime),
                pStr(r.totalJam),
                pNum(r.hmUnit),
                pStr(r.picMekanik)
            ) + itemCells + listOf(
                pInt(r.jumlahBacklog),
                pInt(r.jumlahAktivitas),
                pStr(r.divalidasiOleh.ifBlank { "-" }),
                pStr(r.createdAt)
            )
        )
    }

    fun buildArticRow(a: DailyCheckArtic): JsonArray {
        val qaLabel = when (a.qaType) {
            QAType.QA7_FINAL -> "QA 7 FINAL INSPECTION ARTIC"
            QAType.QA1_PRE -> "QA 1 PRE INSPECTION ARTIC"
            QAType.DAILY_INSPECTION -> "DAILY INSPECTION ARTIC"
        }
        val itemCells = ChecklistsCatalog.DEFAULT_ARTIC_CHECKLIST.map { def ->
            val found = a.items.firstOrNull { it.id == def.id || it.name == def.name }
            if (found == null) pStr("-")
            else {
                val txt = if (!found.remark.isNullOrBlank()) "${found.status.label} (${found.remark})"
                else found.status.label
                pStr(txt)
            }
        }
        return JsonArray(
            listOf(
                pStr(a.id),
                pStr(qaLabel),
                pStr(a.codeUnit),
                pStr(a.egi),
                pStr(a.tanggal),
                pStr(a.status.label),
                pStr(a.startTime),
                pStr(a.finishTime),
                pStr(a.totalJam),
                pNum(a.hmUnit),
                pStr(a.picMekanik)
            ) + itemCells + listOf(
                pInt(a.jumlahBacklog),
                pInt(a.jumlahAktivitas),
                pStr(a.divalidasiOleh.ifBlank { "-" }),
                pStr(a.createdAt)
            )
        )
    }

    fun buildBacklogRow(bl: BacklogItem, vault: PhotoVaultManager): JsonArray {
        val mainPartNo = bl.parts.firstOrNull()?.partNumber ?: bl.partNumber
        val mainDesc = bl.parts.firstOrNull()?.deskripsiPart ?: bl.deskripsiPart
        val mainQty = bl.parts.firstOrNull()?.qty ?: bl.qty.ifBlank { "1" }
        val detailedParts = if (bl.parts.isNotEmpty()) {
            bl.parts.mapIndexed { i, p ->
                "[Part ${i + 1}] PN: ${p.partNumber} | Desc: ${p.deskripsiPart} | Qty: ${p.qty}"
            }.joinToString(" ; ")
        } else {
            "PN: ${bl.partNumber} | Desc: ${bl.deskripsiPart} | Qty: ${bl.qty}"
        }
        return JsonArray(
            listOf(
                pStr(bl.id),
                pStr(bl.codeUnit),
                pStr(bl.moBacklog),
                pStr(bl.nomorReservasi),
                pStr(bl.deskripsiBacklog),
                pStr(mainPartNo),
                pStr(mainDesc),
                pStr(mainQty),
                pStr(detailedParts),
                pStr(bl.sumberTemuan.key),
                pStr(bl.status.label),
                pStr(bl.tanggalTemuan),
                pStr(bl.pic),
                pStr(bl.createdAt.ifBlank { java.time.Instant.now().toString() }),
                pStr(serializePhotos(vault, bl.photoUrls, bl.photoUrl))
            )
        )
    }

    fun buildMidlifeRow(m: MidlifeItem, vault: PhotoVaultManager): JsonArray = JsonArray(
        listOf(
            pStr(m.id),
            pStr(m.codeUnit),
            pStr(m.mo),
            pStr(m.reservasi),
            pStr(m.componentActivity),
            pStr(m.status.label),
            pStr(m.tanggalEksekusi),
            pStr(m.pic),
            pStr(m.createdAt.ifBlank { java.time.Instant.now().toString() }),
            pStr(serializePhotos(vault, m.photoUrls, m.photoUrl))
        )
    )

    fun buildActivityRow(act: AddActivityItem, vault: PhotoVaultManager): JsonArray = JsonArray(
        listOf(
            pStr(act.id),
            pStr(act.codeUnit),
            pStr(act.deskripsiAktivitas),
            pStr(act.action),
            pStr(act.status.key),
            pStr(act.tanggalTemuan),
            pStr(act.pic),
            pStr(act.createdAt),
            pStr(serializePhotos(vault, act.photoUrls, act.photoUrl))
        )
    )

    fun buildMolRow(m: MOLRecord, vault: PhotoVaultManager): JsonArray {
        val origText = m.originators.map { it.trim() }.filter { it.isNotEmpty() }
            .mapIndexed { idx, s -> "${idx + 1}. $s" }.joinToString("\n")
        val mechText = m.mechanics.map { it.trim() }.filter { it.isNotEmpty() }
            .mapIndexed { idx, s -> "${idx + 1}. $s" }.joinToString("\n")
        val partNames = m.parts.mapIndexed { idx, p -> "${idx + 1}. ${p.partName.ifBlank { "-" }.trim()}" }.joinToString("\n")
        val partNums = m.parts.mapIndexed { idx, p -> "${idx + 1}. ${p.partNumber.ifBlank { "-" }.trim()}" }.joinToString("\n")
        val qtys = m.parts.mapIndexed { idx, p -> "${idx + 1}. ${p.jumlah.ifBlank { "1" }}" }.joinToString("\n")
        return JsonArray(
            listOf(
                pStr(m.id),
                pStr(m.cn),
                pNum(m.hm),
                pStr(m.date),
                pStr(m.notifMo),
                pStr(m.moDescription),
                pStr(origText),
                pStr(mechText),
                pStr(partNames),
                pStr(partNums),
                pStr(qtys),
                pStr(serializePhotos(vault, m.photoUrls, m.photoUrl)),
                pStr(m.createdAt.ifBlank { java.time.Instant.now().toString() })
            )
        )
    }

    fun buildBusRow(b: BUSReportRecord, vault: PhotoVaultManager): JsonArray {
        val special = if (b.specialInstructionCode.isNotBlank() || b.specialInstructionDesc.isNotBlank()) {
            BusCatalog.formatBusCodePair(b.specialInstructionCode, b.specialInstructionDesc)
        } else ""
        return JsonArray(
            listOf(
                pStr(b.id),
                pStr(b.codeUnit),
                pNum(b.hm),
                pStr(b.tanggal),
                pStr(b.woMo),
                pStr(b.picMekanik),
                pStr(BusCatalog.formatBusCodePair(b.majorComponentCode, b.majorComponentDesc)),
                pStr(BusCatalog.formatBusCodePair(b.componentSectionCode, b.componentSectionDesc)),
                pStr(BusCatalog.formatBusCodePair(b.subCompCode, b.subCompDesc)),
                pStr(BusCatalog.formatBusCodePair(b.symptomCode, b.symptomDesc)),
                pStr(BusCatalog.formatBusCodePair(b.failureCode, b.failureDesc)),
                pStr(BusCatalog.formatBusCodePair(b.diagnosisCode, b.diagnosisDesc)),
                pStr(BusCatalog.formatBusCodePair(b.reasonCode, b.reasonDesc)),
                pStr(BusCatalog.formatBusCodePair(b.findingCode, b.findingDesc)),
                pStr(BusCatalog.formatBusCodePair(b.areaCode, b.areaDesc)),
                pStr(BusCatalog.formatBusCodePair(b.actionCode, b.actionDesc)),
                pStr(special),
                pStr(b.catatanTambahan),
                pStr(serializePhotos(vault, b.photoUrls, b.photoUrl)),
                pStr(b.createdAt.ifBlank { java.time.Instant.now().toString() }),
                pStr(b.receivedProblemDescription),
                pStr(b.actualProblemDescription),
                pStr(b.operatorNote),
                pStr(b.problemBerulang.ifBlank { "TIDAK" }),
                pStr(b.why1),
                pStr(b.why2),
                pStr(b.why3),
                pStr(b.actionRepair),
                pStr(b.partNumberCausingFailure),
                pStr(b.rfuDate),
                pStr(b.rfuTime)
            )
        )
    }

    // ---------------- PARSERS ----------------

    private fun <T> dedupeById(list: List<T>, idSelector: (T) -> String): List<T> {
        val seen = linkedSetOf<String>()
        val result = mutableListOf<T>()
        for (item in list) {
            val id = idSelector(item)
            if (id.isNotBlank() && seen.add(id)) {
                result.add(item)
            }
        }
        return result
    }

    fun parseCodeUnitRows(rows: List<List<JsonElement>>): List<CodeUnit> {
        val mapped = rows.filter { strCell(it, 0).isNotBlank() && strCell(it, 1).isNotBlank() }
            .map { r ->
                val (primary, list) = parsePhotos(strCell(r, 8))
                CodeUnit(
                    id = strCell(r, 0),
                    codeUnit = strCell(r, 1).uppercase(),
                    egi = strCell(r, 2),
                    tipeAlat = strCell(r, 3).ifBlank { "Rigid Dump Truck" },
                    brand = strCell(r, 4).ifBlank { "Caterpillar" },
                    lokasiPit = strCell(r, 5).ifBlank { "PIT Area" },
                    currentHm = numCell(r, 6, 0.0),
                    statusUnit = UnitStatus.fromString(strCell(r, 7)),
                    photoUrl = primary,
                    photoUrls = list
                )
            }
        return dedupeById(mapped) { it.id }
    }

    fun parseBapRows(rows: List<List<JsonElement>>): List<BAPRecord> {
        val mapped = rows.filter { strCell(it, 0).isNotBlank() && strCell(it, 1).isNotBlank() }
            .map { r ->
                val (primary, list) = parsePhotos(strCell(r, 13))
                BAPRecord(
                    id = strCell(r, 0),
                    codeUnit = strCell(r, 1),
                    hm = numCell(r, 2, 0.0),
                    kerusakan = strCell(r, 3),
                    estimasiPekerjaan = strCell(r, 4).ifBlank { "4 Jam" },
                    lokasiPekerjaan = strCell(r, 5).ifBlank { "PIT Area" },
                    mo = strCell(r, 6),
                    tanggal = DateTimeAndFilterUseCases.formatDateForInput(strCell(r, 7)),
                    jam = strCell(r, 8).ifBlank { "08:00" },
                    picMekanik = strCell(r, 9),
                    status = BapStatus.fromString(strCell(r, 10)),
                    catatanTambahan = strCell(r, 11).ifBlank { null },
                    syncedToSheets = true,
                    createdAt = strCell(r, 12).ifBlank { java.time.Instant.now().toString() },
                    photoUrl = primary,
                    photoUrls = list
                )
            }
        return dedupeById(mapped) { it.id }
    }

    fun parseRigidRows(rows: List<List<JsonElement>>): List<DailyCheckRigid> {
        val mapped = rows.filter { strCell(it, 0).isNotBlank() && (strCell(it, 1).isNotBlank() || strCell(it, 2).isNotBlank()) }
            .map { r ->
                val isUnsummarized = r.size >= 30
                if (isUnsummarized) {
                    val id = strCell(r, 0)
                    val qaTypeRaw = strCell(r, 1)
                    val qaType = when {
                        qaTypeRaw.contains("QA 7") || id.startsWith("QA7") -> QAType.QA7_FINAL
                        qaTypeRaw.contains("DAILY") || id.startsWith("DAILY") -> QAType.DAILY_INSPECTION
                        else -> QAType.QA1_PRE
                    }
                    val items = ChecklistsCatalog.DEFAULT_RIGID_CHECKLIST.mapIndexed { idx, def ->
                        val rawVal = strCell(r, 11 + idx).ifBlank { "OK" }.trim()
                        val upper = rawVal.uppercase()
                        val statusVal = when {
                            upper.startsWith("DEFECT") -> ChecklistItemStatusType.DEFECT
                            upper.startsWith("MONITOR") -> ChecklistItemStatusType.MONITOR
                            upper.startsWith("NA") -> ChecklistItemStatusType.NA
                            else -> ChecklistItemStatusType.OK
                        }
                        if (def.type == ChecklistFieldType.MEASUREMENT) {
                            val statusOnly = upper in setOf("OK", "DEFECT", "MONITOR", "NA", "-", "")
                            val cleanVal = if (statusOnly) "" else {
                                val unitEscaped = Regex.escape(def.unit.orEmpty())
                                rawVal.replace(Regex("\\s*$unitEscaped$", RegexOption.IGNORE_CASE), "").trim()
                            }
                            ChecklistItemStatus(def.id, def.name, statusVal, value = cleanVal, unit = def.unit)
                        } else {
                            val remark = Regex("\\((.*?)\\)").find(rawVal)?.groupValues?.getOrNull(1)
                            ChecklistItemStatus(def.id, def.name, statusVal, remark = remark)
                        }
                    }
                    val isLegacy36Cols = r.size >= 35
                    DailyCheckRigid(
                        id = id,
                        qaType = qaType,
                        codeUnit = strCell(r, 2),
                        egi = strCell(r, 3),
                        tanggal = DateTimeAndFilterUseCases.formatDateForInput(strCell(r, 4)),
                        status = InspectionUnitStatus.fromString(strCell(r, 5)),
                        startTime = strCell(r, 6),
                        finishTime = strCell(r, 7),
                        totalJam = strCell(r, 8),
                        hmUnit = numCell(r, 9, 0.0),
                        picMekanik = strCell(r, 10),
                        items = items,
                        temuanDeviasi = "",
                        jumlahBacklog = intCell(r, if (isLegacy36Cols) 31 else 30, 0),
                        jumlahAktivitas = intCell(r, if (isLegacy36Cols) 32 else 31, 0),
                        divalidasiOleh = strCell(r, if (isLegacy36Cols) 33 else 32),
                        createdAt = strCell(r, if (isLegacy36Cols) 34 else 33).ifBlank { java.time.Instant.now().toString() },
                        syncedToSheets = true
                    )
                } else {
                    val id = strCell(r, 0)
                    val parsedItems = runCatching {
                        val rawJson = strCell(r, 16)
                        if (rawJson.isNotBlank()) json.decodeFromString<List<ChecklistItemStatus>>(rawJson)
                        else emptyList()
                    }.getOrDefault(emptyList()).ifEmpty {
                        ChecklistsCatalog.DEFAULT_RIGID_CHECKLIST.map {
                            ChecklistItemStatus(it.id, it.name, ChecklistItemStatusType.OK, value = "")
                        }
                    }
                    val (primary, list) = parsePhotos(strCell(r, 18))
                    val qaType = when {
                        id.startsWith("DAILY") -> QAType.DAILY_INSPECTION
                        id.startsWith("QA7") -> QAType.QA7_FINAL
                        else -> QAType.QA1_PRE
                    }
                    DailyCheckRigid(
                        id = id,
                        qaType = qaType,
                        codeUnit = strCell(r, 1),
                        egi = strCell(r, 2),
                        tanggal = DateTimeAndFilterUseCases.formatDateForInput(strCell(r, 3)),
                        status = InspectionUnitStatus.fromString(strCell(r, 4)),
                        startTime = strCell(r, 5),
                        finishTime = strCell(r, 6),
                        totalJam = strCell(r, 7),
                        hmUnit = numCell(r, 8, 0.0),
                        picMekanik = strCell(r, 9),
                        temuanDeviasi = strCell(r, 11),
                        jumlahBacklog = intCell(r, 12, 0),
                        jumlahAktivitas = intCell(r, 13, 0),
                        divalidasiOleh = strCell(r, 14),
                        items = parsedItems,
                        syncedToSheets = true,
                        createdAt = strCell(r, 17).ifBlank { java.time.Instant.now().toString() },
                        photoUrl = primary,
                        photoUrls = list
                    )
                }
            }
        return dedupeById(mapped) { it.id }
    }

    fun parseArticRows(rows: List<List<JsonElement>>): List<DailyCheckArtic> {
        val mapped = rows.filter { strCell(it, 0).isNotBlank() && (strCell(it, 1).isNotBlank() || strCell(it, 2).isNotBlank()) }
            .map { r ->
                val isUnsummarized = r.size >= 45
                if (isUnsummarized) {
                    val id = strCell(r, 0)
                    val qaTypeRaw = strCell(r, 1)
                    val qaType = when {
                        qaTypeRaw.contains("QA 7") || id.startsWith("QA7") -> QAType.QA7_FINAL
                        qaTypeRaw.contains("DAILY") || id.startsWith("DAILY") -> QAType.DAILY_INSPECTION
                        else -> QAType.QA1_PRE
                    }
                    val items = ChecklistsCatalog.DEFAULT_ARTIC_CHECKLIST.mapIndexed { idx, def ->
                        val rawVal = strCell(r, 11 + idx).ifBlank { "OK" }.trim()
                        val upper = rawVal.uppercase()
                        val statusVal = when {
                            upper.startsWith("DEFECT") -> ChecklistItemStatusType.DEFECT
                            upper.startsWith("MONITOR") -> ChecklistItemStatusType.MONITOR
                            upper.startsWith("NA") -> ChecklistItemStatusType.NA
                            else -> ChecklistItemStatusType.OK
                        }
                        val remark = Regex("\\((.*?)\\)").find(rawVal)?.groupValues?.getOrNull(1)
                        ChecklistItemStatus(def.id, def.name, statusVal, remark = remark)
                    }
                    val isLegacy53Cols = r.size >= 52
                    DailyCheckArtic(
                        id = id,
                        qaType = qaType,
                        codeUnit = strCell(r, 2),
                        egi = strCell(r, 3),
                        tanggal = DateTimeAndFilterUseCases.formatDateForInput(strCell(r, 4)),
                        status = InspectionUnitStatus.fromString(strCell(r, 5)),
                        startTime = strCell(r, 6),
                        finishTime = strCell(r, 7),
                        totalJam = strCell(r, 8),
                        hmUnit = numCell(r, 9, 0.0),
                        picMekanik = strCell(r, 10),
                        items = items,
                        temuanDeviasi = "",
                        jumlahBacklog = intCell(r, if (isLegacy53Cols) 48 else 47, 0),
                        jumlahAktivitas = intCell(r, if (isLegacy53Cols) 49 else 48, 0),
                        divalidasiOleh = strCell(r, if (isLegacy53Cols) 50 else 49),
                        createdAt = strCell(r, if (isLegacy53Cols) 51 else 50).ifBlank { java.time.Instant.now().toString() },
                        syncedToSheets = true
                    )
                } else {
                    val id = strCell(r, 0)
                    val parsedItems = runCatching {
                        val rawJson = strCell(r, 15)
                        if (rawJson.isNotBlank()) json.decodeFromString<List<ChecklistItemStatus>>(rawJson)
                        else emptyList()
                    }.getOrDefault(emptyList()).ifEmpty {
                        ChecklistsCatalog.DEFAULT_ARTIC_CHECKLIST.map {
                            ChecklistItemStatus(it.id, it.name, ChecklistItemStatusType.OK, value = "")
                        }
                    }
                    val (primary, list) = parsePhotos(strCell(r, 17))
                    val qaType = when {
                        id.startsWith("DAILY") -> QAType.DAILY_INSPECTION
                        id.startsWith("QA7") -> QAType.QA7_FINAL
                        else -> QAType.QA1_PRE
                    }
                    DailyCheckArtic(
                        id = id,
                        qaType = qaType,
                        codeUnit = strCell(r, 1),
                        egi = strCell(r, 2),
                        tanggal = DateTimeAndFilterUseCases.formatDateForInput(strCell(r, 3)),
                        status = InspectionUnitStatus.fromString(strCell(r, 4)),
                        startTime = strCell(r, 5),
                        finishTime = strCell(r, 6),
                        totalJam = strCell(r, 7),
                        hmUnit = numCell(r, 8, 0.0),
                        picMekanik = strCell(r, 9),
                        temuanDeviasi = strCell(r, 11),
                        jumlahBacklog = intCell(r, 12, 0),
                        jumlahAktivitas = intCell(r, 13, 0),
                        divalidasiOleh = strCell(r, 14),
                        items = parsedItems,
                        syncedToSheets = true,
                        createdAt = strCell(r, 16).ifBlank { java.time.Instant.now().toString() },
                        photoUrl = primary,
                        photoUrls = list
                    )
                }
            }
        return dedupeById(mapped) { it.id }
    }

    fun parseBacklogRows(rows: List<List<JsonElement>>): List<BacklogItem> {
        val mapped = rows.filter { strCell(it, 0).isNotBlank() && strCell(it, 1).isNotBlank() }
            .map { r ->
                if (r.size >= 14) {
                    val id = strCell(r, 0)
                    val mainPartNo = strCell(r, 5)
                    val mainDesc = strCell(r, 6)
                    val mainQty = strCell(r, 7).ifBlank { "1" }
                    val rawDetailedParts = strCell(r, 8)
                    val parts: List<BacklogPart> = if (rawDetailedParts.contains("[Part")) {
                        rawDetailedParts.split(" ; ").mapIndexed { idx, entry ->
                            val pn = Regex("PN:\\s*([^|]+)").find(entry)?.groupValues?.getOrNull(1)?.trim() ?: mainPartNo
                            val desc = Regex("Desc:\\s*([^|]+)").find(entry)?.groupValues?.getOrNull(1)?.trim() ?: mainDesc
                            val q = Regex("Qty:\\s*(.+)").find(entry)?.groupValues?.getOrNull(1)?.trim() ?: "1"
                            BacklogPart("part-$idx-$id", pn, desc, q)
                        }
                    } else emptyList()

                    val (primary, list) = parsePhotos(strCell(r, 14))
                    BacklogItem(
                        id = id,
                        codeUnit = strCell(r, 1),
                        moBacklog = strCell(r, 2),
                        nomorReservasi = strCell(r, 3),
                        deskripsiBacklog = strCell(r, 4),
                        partNumber = mainPartNo,
                        deskripsiPart = mainDesc,
                        qty = mainQty,
                        parts = parts,
                        sumberTemuan = BacklogSource.fromString(strCell(r, 9)),
                        status = BacklogStatus.fromString(strCell(r, 10)),
                        tanggalTemuan = DateTimeAndFilterUseCases.formatDateForInput(strCell(r, 11)),
                        pic = strCell(r, 12),
                        createdAt = strCell(r, 13).ifBlank { java.time.Instant.now().toString() },
                        photoUrl = primary,
                        photoUrls = list,
                        syncedToSheets = true
                    )
                } else {
                    val (primary, list) = parsePhotos(strCell(r, 12))
                    BacklogItem(
                        id = strCell(r, 0),
                        codeUnit = strCell(r, 1),
                        moBacklog = strCell(r, 2),
                        nomorReservasi = strCell(r, 3),
                        deskripsiBacklog = strCell(r, 4),
                        partNumber = strCell(r, 5),
                        deskripsiPart = strCell(r, 6),
                        qty = strCell(r, 7).ifBlank { "1" },
                        sumberTemuan = BacklogSource.fromString(strCell(r, 8)),
                        status = BacklogStatus.fromString(strCell(r, 9)),
                        tanggalTemuan = DateTimeAndFilterUseCases.formatDateForInput(strCell(r, 10)),
                        pic = strCell(r, 11),
                        syncedToSheets = true,
                        createdAt = java.time.Instant.now().toString(),
                        photoUrl = primary,
                        photoUrls = list
                    )
                }
            }
        return dedupeById(mapped) { it.id }
    }

    fun parseMidlifeRows(rows: List<List<JsonElement>>): List<MidlifeItem> {
        val mapped = rows.filter { strCell(it, 0).isNotBlank() && strCell(it, 1).isNotBlank() }
            .map { r ->
                val (primary, list) = parsePhotos(strCell(r, 9))
                val rawDate = strCell(r, 6)
                MidlifeItem(
                    id = strCell(r, 0),
                    codeUnit = strCell(r, 1).uppercase(),
                    mo = strCell(r, 2),
                    reservasi = strCell(r, 3),
                    componentActivity = strCell(r, 4),
                    status = MidlifeStatus.fromString(strCell(r, 5)),
                    tanggalEksekusi = if (rawDate.isNotBlank()) DateTimeAndFilterUseCases.formatDateForInput(rawDate) else "",
                    pic = strCell(r, 7),
                    createdAt = strCell(r, 8).ifBlank { java.time.Instant.now().toString() },
                    photoUrl = primary,
                    photoUrls = list,
                    syncedToSheets = true
                )
            }
        return dedupeById(mapped) { it.id }
    }

    fun parseActivityRows(rows: List<List<JsonElement>>): List<AddActivityItem> {
        val mapped = rows.filter { strCell(it, 0).isNotBlank() && strCell(it, 1).isNotBlank() }
            .map { r ->
                val (primary, list) = parsePhotos(strCell(r, 8))
                AddActivityItem(
                    id = strCell(r, 0),
                    codeUnit = strCell(r, 1),
                    deskripsiAktivitas = strCell(r, 2),
                    action = strCell(r, 3),
                    status = ActivityStatus.fromString(strCell(r, 4)),
                    tanggalTemuan = DateTimeAndFilterUseCases.formatDateForInput(strCell(r, 5)),
                    pic = strCell(r, 6),
                    syncedToSheets = true,
                    createdAt = strCell(r, 7).ifBlank { java.time.Instant.now().toString() },
                    photoUrl = primary,
                    photoUrls = list
                )
            }
        return dedupeById(mapped) { it.id }
    }

    fun parseMolRows(rows: List<List<JsonElement>>): List<MOLRecord> {
        val mapped = rows.filter { strCell(it, 0).isNotBlank() && strCell(it, 1).isNotBlank() }
            .map { r ->
                val id = strCell(r, 0)
                val originators = splitNumberedList(strCell(r, 6))
                val mechanics = splitNumberedList(strCell(r, 7))
                val partNames = splitNumberedList(strCell(r, 8))
                val partNumbers = splitNumberedList(strCell(r, 9))
                val jumlahs = splitNumberedList(strCell(r, 10))
                val maxParts = maxOf(partNames.size, partNumbers.size, jumlahs.size)
                val parts = mutableListOf<MOLPartItem>()
                for (i in 0 until maxParts) {
                    val pn = partNames.getOrNull(i)?.takeIf { it != "-" }.orEmpty()
                    val pnum = partNumbers.getOrNull(i)?.takeIf { it != "-" }.orEmpty()
                    val qty = jumlahs.getOrNull(i)?.ifBlank { "1" } ?: "1"
                    if (pn.isNotEmpty() || pnum.isNotEmpty()) {
                        parts.add(MOLPartItem("mol-part-$i-$id", pn, pnum, qty))
                    }
                }
                val (primary, list) = parsePhotos(strCell(r, 11))
                MOLRecord(
                    id = id,
                    cn = strCell(r, 1).uppercase(),
                    hm = numCell(r, 2, 0.0),
                    date = DateTimeAndFilterUseCases.formatDateForInput(strCell(r, 3)),
                    notifMo = strCell(r, 4),
                    moDescription = strCell(r, 5),
                    originators = originators,
                    mechanics = mechanics,
                    parts = parts,
                    photoUrl = primary,
                    photoUrls = list,
                    syncedToSheets = true,
                    createdAt = strCell(r, 12).ifBlank { java.time.Instant.now().toString() }
                )
            }
        return dedupeById(mapped) { it.id }
    }

    fun parseBusRows(rows: List<List<JsonElement>>): List<BUSReportRecord> {
        val mapped = rows.filter { strCell(it, 0).isNotBlank() && strCell(it, 1).isNotBlank() }
            .map { r ->
                val major = BusCatalog.parseBusCodePair(strCell(r, 6))
                val section = BusCatalog.parseBusCodePair(strCell(r, 7))
                val subComp = BusCatalog.parseBusCodePair(strCell(r, 8))
                val symptom = BusCatalog.parseBusCodePair(strCell(r, 9))
                val failure = BusCatalog.parseBusCodePair(strCell(r, 10))
                val diagnosis = BusCatalog.parseBusCodePair(strCell(r, 11))
                val reason = BusCatalog.parseBusCodePair(strCell(r, 12))
                val finding = BusCatalog.parseBusCodePair(strCell(r, 13))
                val area = BusCatalog.parseBusCodePair(strCell(r, 14))
                val action = BusCatalog.parseBusCodePair(strCell(r, 15))
                val special = BusCatalog.parseBusCodePair(strCell(r, 16))
                val (primary, list) = parsePhotos(strCell(r, 18))
                val berulang = if (strCell(r, 23).trim().uppercase() == "YA") "YA" else "TIDAK"

                BUSReportRecord(
                    id = strCell(r, 0),
                    codeUnit = strCell(r, 1).uppercase(),
                    hm = numCell(r, 2, 0.0),
                    tanggal = DateTimeAndFilterUseCases.formatDateForInput(strCell(r, 3)),
                    woMo = strCell(r, 4),
                    picMekanik = strCell(r, 5),
                    majorComponentCode = major.code,
                    majorComponentDesc = major.description,
                    componentSectionCode = section.code,
                    componentSectionDesc = section.description,
                    subCompCode = subComp.code,
                    subCompDesc = subComp.description,
                    symptomCode = symptom.code,
                    symptomDesc = symptom.description,
                    receivedProblemDescription = strCell(r, 20),
                    actualProblemDescription = strCell(r, 21),
                    operatorNote = strCell(r, 22),
                    problemBerulang = berulang,
                    why1 = strCell(r, 24),
                    why2 = strCell(r, 25),
                    why3 = strCell(r, 26),
                    actionRepair = strCell(r, 27),
                    partNumberCausingFailure = strCell(r, 28),
                    failureCode = failure.code,
                    failureDesc = failure.description,
                    diagnosisCode = diagnosis.code,
                    diagnosisDesc = diagnosis.description,
                    reasonCode = reason.code,
                    reasonDesc = reason.description,
                    findingCode = finding.code,
                    findingDesc = finding.description,
                    areaCode = area.code,
                    areaDesc = area.description,
                    actionCode = action.code,
                    actionDesc = action.description,
                    specialInstructionCode = special.code,
                    specialInstructionDesc = special.description,
                    rfuDate = strCell(r, 29),
                    rfuTime = strCell(r, 30),
                    catatanTambahan = strCell(r, 17),
                    photoUrl = primary,
                    photoUrls = list,
                    syncedToSheets = true,
                    createdAt = strCell(r, 19).ifBlank { java.time.Instant.now().toString() }
                )
            }
        return dedupeById(mapped) { it.id }
    }
}
