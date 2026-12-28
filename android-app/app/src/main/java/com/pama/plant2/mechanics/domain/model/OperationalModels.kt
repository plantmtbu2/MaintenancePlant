package com.pama.plant2.mechanics.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class CodeUnit(
    val id: String,
    val codeUnit: String,
    val egi: String = "",
    val tipeAlat: String = "",
    val brand: String = "",
    val lokasiPit: String = "",
    val currentHm: Double = 0.0,
    val statusUnit: UnitStatus = UnitStatus.READY,
    val lastInspectionDate: String? = null,
    val photoUrl: String? = null,
    val photoUrls: List<String> = emptyList()
)

@Serializable
data class BAPRecord(
    val id: String,
    val codeUnit: String,
    val hm: Double = 0.0,
    val kerusakan: String,
    val estimasiPekerjaan: String = "",
    val lokasiPekerjaan: String = "",
    val mo: String = "",
    val tanggal: String,
    val jam: String = "",
    val picMekanik: String = "",
    val status: BapStatus = BapStatus.OPEN,
    val catatanTambahan: String? = null,
    val syncedToSheets: Boolean = false,
    val photoUrl: String? = null,
    val photoUrls: List<String> = emptyList(),
    val createdAt: String
)

@Serializable
data class ChecklistItemStatus(
    val id: String,
    val name: String,
    val status: ChecklistItemStatusType = ChecklistItemStatusType.OK,
    val value: String? = null,
    val unit: String? = null,
    val remark: String? = null
)

@Serializable
data class ChecklistDefinition(
    val id: String,
    val name: String,
    val type: ChecklistFieldType = ChecklistFieldType.STATUS,
    val unit: String? = null,
    val placeholder: String? = null,
    val defaultVal: String? = null,
    val enabled: Boolean = true
)

@Serializable
data class DailyCheckRigid(
    val id: String,
    val qaType: QAType = QAType.DAILY_INSPECTION,
    val planningCategory: PlanningCategory = PlanningCategory.UNPLANNED,
    val codeUnit: String,
    val egi: String = "",
    val tanggal: String,
    val status: InspectionUnitStatus = InspectionUnitStatus.RUNNING,
    val startTime: String = "",
    val finishTime: String = "",
    val totalJam: String = "",
    val hmUnit: Double = 0.0,
    val picMekanik: String = "",
    val divalidasiOleh: String = "",
    val items: List<ChecklistItemStatus> = emptyList(),
    val temuanDeviasi: String? = null,
    val jumlahBacklog: Int = 0,
    val jumlahAktivitas: Int = 0,
    val photoUrl: String? = null,
    val photoUrls: List<String> = emptyList(),
    val syncedToSheets: Boolean = false,
    val createdAt: String
)

@Serializable
data class DailyCheckArtic(
    val id: String,
    val qaType: QAType = QAType.DAILY_INSPECTION,
    val planningCategory: PlanningCategory = PlanningCategory.UNPLANNED,
    val codeUnit: String,
    val egi: String = "",
    val tanggal: String,
    val status: InspectionUnitStatus = InspectionUnitStatus.RUNNING,
    val startTime: String = "",
    val finishTime: String = "",
    val totalJam: String = "",
    val hmUnit: Double = 0.0,
    val picMekanik: String = "",
    val divalidasiOleh: String = "",
    val items: List<ChecklistItemStatus> = emptyList(),
    val temuanDeviasi: String? = null,
    val jumlahBacklog: Int = 0,
    val jumlahAktivitas: Int = 0,
    val photoUrl: String? = null,
    val photoUrls: List<String> = emptyList(),
    val syncedToSheets: Boolean = false,
    val createdAt: String
)

@Serializable
data class BacklogPart(
    val id: String,
    val partNumber: String = "",
    val deskripsiPart: String = "",
    val qty: String = "1"
)

@Serializable
data class BacklogItem(
    val id: String,
    val codeUnit: String,
    val moBacklog: String = "",
    val nomorReservasi: String = "",
    val deskripsiBacklog: String = "",
    val parts: List<BacklogPart> = emptyList(),
    val partNumber: String = "",
    val deskripsiPart: String = "",
    val qty: String = "1",
    val sumberTemuan: BacklogSource = BacklogSource.MANUAL,
    val status: BacklogStatus = BacklogStatus.WAITING_PART,
    val tanggalTemuan: String,
    val pic: String = "",
    val relatedInspectionId: String? = null,
    val photoUrl: String? = null,
    val photoUrls: List<String> = emptyList(),
    val syncedToSheets: Boolean = false,
    val createdAt: String
)

@Serializable
data class MidlifeItem(
    val id: String,
    val codeUnit: String,
    val mo: String = "",
    val reservasi: String = "",
    val componentActivity: String = "",
    val status: MidlifeStatus = MidlifeStatus.OPEN,
    val tanggalEksekusi: String,
    val pic: String = "",
    val catatanTambahan: String = "",
    val relatedInspectionId: String? = null,
    val photoUrl: String? = null,
    val photoUrls: List<String> = emptyList(),
    val syncedToSheets: Boolean = false,
    val createdAt: String
)

@Serializable
data class AddActivityItem(
    val id: String,
    val codeUnit: String,
    val deskripsiAktivitas: String = "",
    val action: String = "",
    val status: ActivityStatus = ActivityStatus.DONE,
    val tanggalTemuan: String,
    val pic: String = "",
    val relatedInspectionId: String? = null,
    val photoUrl: String? = null,
    val photoUrls: List<String> = emptyList(),
    val syncedToSheets: Boolean = false,
    val createdAt: String
)

@Serializable
data class MOLPartItem(
    val id: String,
    val partName: String = "",
    val partNumber: String = "",
    val jumlah: String = "1"
)

@Serializable
data class MOLRecord(
    val id: String,
    val cn: String,
    val hm: Double = 0.0,
    val date: String,
    val notifMo: String = "",
    val moDescription: String = "",
    val originators: List<String> = emptyList(),
    val mechanics: List<String> = emptyList(),
    val parts: List<MOLPartItem> = emptyList(),
    val photoUrl: String? = null,
    val photoUrls: List<String> = emptyList(),
    val syncedToSheets: Boolean = false,
    val createdAt: String
)

@Serializable
data class BUSReportRecord(
    val id: String,
    val codeUnit: String,
    val hm: Double = 0.0,
    val tanggal: String,
    val woMo: String = "",
    val picMekanik: String = "",
    val majorComponentCode: String = "",
    val majorComponentDesc: String = "",
    val componentSectionCode: String = "",
    val componentSectionDesc: String = "",
    val subCompCode: String = "",
    val subCompDesc: String = "",
    val symptomCode: String = "",
    val symptomDesc: String = "",
    val receivedProblemDescription: String = "",
    val actualProblemDescription: String = "",
    val operatorNote: String = "",
    val problemBerulang: String = "TIDAK",
    val why1: String = "",
    val why2: String = "",
    val why3: String = "",
    val actionRepair: String = "",
    val partNumberCausingFailure: String = "",
    val failureCode: String = "",
    val failureDesc: String = "",
    val diagnosisCode: String = "",
    val diagnosisDesc: String = "",
    val reasonCode: String = "",
    val reasonDesc: String = "",
    val findingCode: String = "",
    val findingDesc: String = "",
    val areaCode: String = "",
    val areaDesc: String = "",
    val actionCode: String = "",
    val actionDesc: String = "",
    val specialInstructionCode: String = "",
    val specialInstructionDesc: String = "",
    val rfuDate: String = "",
    val rfuTime: String = "",
    val catatanTambahan: String = "",
    val photoUrl: String? = null,
    val photoUrls: List<String> = emptyList(),
    val syncedToSheets: Boolean = false,
    val createdAt: String
)
