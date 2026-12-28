package com.pama.plant2.mechanics.data.local.db

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.pama.plant2.mechanics.domain.model.ActivityLogActionType
import com.pama.plant2.mechanics.domain.model.ActivityStatus
import com.pama.plant2.mechanics.domain.model.AddActivityItem
import com.pama.plant2.mechanics.domain.model.BAPRecord
import com.pama.plant2.mechanics.domain.model.BUSReportRecord
import com.pama.plant2.mechanics.domain.model.BacklogItem
import com.pama.plant2.mechanics.domain.model.BacklogPart
import com.pama.plant2.mechanics.domain.model.BacklogSource
import com.pama.plant2.mechanics.domain.model.BacklogStatus
import com.pama.plant2.mechanics.domain.model.BapStatus
import com.pama.plant2.mechanics.domain.model.ChecklistItemStatus
import com.pama.plant2.mechanics.domain.model.CodeUnit
import com.pama.plant2.mechanics.domain.model.DailyCheckArtic
import com.pama.plant2.mechanics.domain.model.DailyCheckRigid
import com.pama.plant2.mechanics.domain.model.InspectionPlanEntry
import com.pama.plant2.mechanics.domain.model.InspectionPlanModule
import com.pama.plant2.mechanics.domain.model.InspectionUnitStatus
import com.pama.plant2.mechanics.domain.model.MOLPartItem
import com.pama.plant2.mechanics.domain.model.MOLRecord
import com.pama.plant2.mechanics.domain.model.MidlifeItem
import com.pama.plant2.mechanics.domain.model.MidlifeStatus
import com.pama.plant2.mechanics.domain.model.PhotoEntityType
import com.pama.plant2.mechanics.domain.model.PhotoVaultEntry
import com.pama.plant2.mechanics.domain.model.PlanningCategory
import com.pama.plant2.mechanics.domain.model.QAType
import com.pama.plant2.mechanics.domain.model.SavedWhatsAppGroup
import com.pama.plant2.mechanics.domain.model.UnitStatus
import com.pama.plant2.mechanics.domain.model.UserActivityLog
import com.pama.plant2.mechanics.domain.model.UserRole

@Entity(tableName = "code_units", indices = [Index(value = ["codeUnit"])])
data class CodeUnitEntity(
    @PrimaryKey val id: String,
    val codeUnit: String,
    val egi: String,
    val tipeAlat: String,
    val brand: String,
    val lokasiPit: String,
    val currentHm: Double,
    val statusUnit: String,
    val lastInspectionDate: String?,
    val photoUrl: String?,
    val photoUrls: List<String>
) {
    fun toDomain() = CodeUnit(
        id = id,
        codeUnit = codeUnit,
        egi = egi,
        tipeAlat = tipeAlat,
        brand = brand,
        lokasiPit = lokasiPit,
        currentHm = currentHm,
        statusUnit = UnitStatus.fromString(statusUnit),
        lastInspectionDate = lastInspectionDate,
        photoUrl = photoUrl,
        photoUrls = photoUrls
    )

    companion object {
        fun fromDomain(u: CodeUnit) = CodeUnitEntity(
            id = u.id,
            codeUnit = u.codeUnit,
            egi = u.egi,
            tipeAlat = u.tipeAlat,
            brand = u.brand,
            lokasiPit = u.lokasiPit,
            currentHm = u.currentHm,
            statusUnit = u.statusUnit.label,
            lastInspectionDate = u.lastInspectionDate,
            photoUrl = u.photoUrl,
            photoUrls = u.photoUrls
        )
    }
}

@Entity(tableName = "bap_records", indices = [Index(value = ["codeUnit"]), Index(value = ["tanggal"])])
data class BAPEntity(
    @PrimaryKey val id: String,
    val codeUnit: String,
    val hm: Double,
    val kerusakan: String,
    val estimasiPekerjaan: String,
    val lokasiPekerjaan: String,
    val mo: String,
    val tanggal: String,
    val jam: String,
    val picMekanik: String,
    val status: String,
    val catatanTambahan: String?,
    val syncedToSheets: Boolean,
    val photoUrl: String?,
    val photoUrls: List<String>,
    val createdAt: String
) {
    fun toDomain() = BAPRecord(
        id = id,
        codeUnit = codeUnit,
        hm = hm,
        kerusakan = kerusakan,
        estimasiPekerjaan = estimasiPekerjaan,
        lokasiPekerjaan = lokasiPekerjaan,
        mo = mo,
        tanggal = tanggal,
        jam = jam,
        picMekanik = picMekanik,
        status = BapStatus.fromString(status),
        catatanTambahan = catatanTambahan,
        syncedToSheets = syncedToSheets,
        photoUrl = photoUrl,
        photoUrls = photoUrls,
        createdAt = createdAt
    )

    companion object {
        fun fromDomain(b: BAPRecord) = BAPEntity(
            id = b.id,
            codeUnit = b.codeUnit,
            hm = b.hm,
            kerusakan = b.kerusakan,
            estimasiPekerjaan = b.estimasiPekerjaan,
            lokasiPekerjaan = b.lokasiPekerjaan,
            mo = b.mo,
            tanggal = b.tanggal,
            jam = b.jam,
            picMekanik = b.picMekanik,
            status = b.status.label,
            catatanTambahan = b.catatanTambahan,
            syncedToSheets = b.syncedToSheets,
            photoUrl = b.photoUrl,
            photoUrls = b.photoUrls,
            createdAt = b.createdAt
        )
    }
}

@Entity(tableName = "daily_rigid", indices = [Index(value = ["codeUnit"]), Index(value = ["tanggal"]), Index(value = ["qaType"])])
data class DailyCheckRigidEntity(
    @PrimaryKey val id: String,
    val qaType: String,
    val planningCategory: String,
    val codeUnit: String,
    val egi: String,
    val tanggal: String,
    val status: String,
    val startTime: String,
    val finishTime: String,
    val totalJam: String,
    val hmUnit: Double,
    val picMekanik: String,
    val divalidasiOleh: String,
    val items: List<ChecklistItemStatus>,
    val temuanDeviasi: String?,
    val jumlahBacklog: Int,
    val jumlahAktivitas: Int,
    val photoUrl: String?,
    val photoUrls: List<String>,
    val syncedToSheets: Boolean,
    val createdAt: String
) {
    fun toDomain() = DailyCheckRigid(
        id = id,
        qaType = QAType.fromString(qaType),
        planningCategory = PlanningCategory.fromString(planningCategory),
        codeUnit = codeUnit,
        egi = egi,
        tanggal = tanggal,
        status = InspectionUnitStatus.fromString(status),
        startTime = startTime,
        finishTime = finishTime,
        totalJam = totalJam,
        hmUnit = hmUnit,
        picMekanik = picMekanik,
        divalidasiOleh = divalidasiOleh,
        items = items,
        temuanDeviasi = temuanDeviasi,
        jumlahBacklog = jumlahBacklog,
        jumlahAktivitas = jumlahAktivitas,
        photoUrl = photoUrl,
        photoUrls = photoUrls,
        syncedToSheets = syncedToSheets,
        createdAt = createdAt
    )

    companion object {
        fun fromDomain(d: DailyCheckRigid) = DailyCheckRigidEntity(
            id = d.id,
            qaType = d.qaType.key,
            planningCategory = d.planningCategory.key,
            codeUnit = d.codeUnit,
            egi = d.egi,
            tanggal = d.tanggal,
            status = d.status.label,
            startTime = d.startTime,
            finishTime = d.finishTime,
            totalJam = d.totalJam,
            hmUnit = d.hmUnit,
            picMekanik = d.picMekanik,
            divalidasiOleh = d.divalidasiOleh,
            items = d.items,
            temuanDeviasi = d.temuanDeviasi,
            jumlahBacklog = d.jumlahBacklog,
            jumlahAktivitas = d.jumlahAktivitas,
            photoUrl = d.photoUrl,
            photoUrls = d.photoUrls,
            syncedToSheets = d.syncedToSheets,
            createdAt = d.createdAt
        )
    }
}

@Entity(tableName = "daily_artic", indices = [Index(value = ["codeUnit"]), Index(value = ["tanggal"]), Index(value = ["qaType"])])
data class DailyCheckArticEntity(
    @PrimaryKey val id: String,
    val qaType: String,
    val planningCategory: String,
    val codeUnit: String,
    val egi: String,
    val tanggal: String,
    val status: String,
    val startTime: String,
    val finishTime: String,
    val totalJam: String,
    val hmUnit: Double,
    val picMekanik: String,
    val divalidasiOleh: String,
    val items: List<ChecklistItemStatus>,
    val temuanDeviasi: String?,
    val jumlahBacklog: Int,
    val jumlahAktivitas: Int,
    val photoUrl: String?,
    val photoUrls: List<String>,
    val syncedToSheets: Boolean,
    val createdAt: String
) {
    fun toDomain() = DailyCheckArtic(
        id = id,
        qaType = QAType.fromString(qaType),
        planningCategory = PlanningCategory.fromString(planningCategory),
        codeUnit = codeUnit,
        egi = egi,
        tanggal = tanggal,
        status = InspectionUnitStatus.fromString(status),
        startTime = startTime,
        finishTime = finishTime,
        totalJam = totalJam,
        hmUnit = hmUnit,
        picMekanik = picMekanik,
        divalidasiOleh = divalidasiOleh,
        items = items,
        temuanDeviasi = temuanDeviasi,
        jumlahBacklog = jumlahBacklog,
        jumlahAktivitas = jumlahAktivitas,
        photoUrl = photoUrl,
        photoUrls = photoUrls,
        syncedToSheets = syncedToSheets,
        createdAt = createdAt
    )

    companion object {
        fun fromDomain(d: DailyCheckArtic) = DailyCheckArticEntity(
            id = d.id,
            qaType = d.qaType.key,
            planningCategory = d.planningCategory.key,
            codeUnit = d.codeUnit,
            egi = d.egi,
            tanggal = d.tanggal,
            status = d.status.label,
            startTime = d.startTime,
            finishTime = d.finishTime,
            totalJam = d.totalJam,
            hmUnit = d.hmUnit,
            picMekanik = d.picMekanik,
            divalidasiOleh = d.divalidasiOleh,
            items = d.items,
            temuanDeviasi = d.temuanDeviasi,
            jumlahBacklog = d.jumlahBacklog,
            jumlahAktivitas = d.jumlahAktivitas,
            photoUrl = d.photoUrl,
            photoUrls = d.photoUrls,
            syncedToSheets = d.syncedToSheets,
            createdAt = d.createdAt
        )
    }
}

@Entity(tableName = "backlogs", indices = [Index(value = ["codeUnit"]), Index(value = ["tanggalTemuan"])])
data class BacklogEntity(
    @PrimaryKey val id: String,
    val codeUnit: String,
    val moBacklog: String,
    val nomorReservasi: String,
    val deskripsiBacklog: String,
    val parts: List<BacklogPart>,
    val partNumber: String,
    val deskripsiPart: String,
    val qty: String,
    val sumberTemuan: String,
    val status: String,
    val tanggalTemuan: String,
    val pic: String,
    val relatedInspectionId: String?,
    val photoUrl: String?,
    val photoUrls: List<String>,
    val syncedToSheets: Boolean,
    val createdAt: String
) {
    fun toDomain() = BacklogItem(
        id = id,
        codeUnit = codeUnit,
        moBacklog = moBacklog,
        nomorReservasi = nomorReservasi,
        deskripsiBacklog = deskripsiBacklog,
        parts = parts,
        partNumber = partNumber,
        deskripsiPart = deskripsiPart,
        qty = qty,
        sumberTemuan = BacklogSource.fromString(sumberTemuan),
        status = BacklogStatus.fromString(status),
        tanggalTemuan = tanggalTemuan,
        pic = pic,
        relatedInspectionId = relatedInspectionId,
        photoUrl = photoUrl,
        photoUrls = photoUrls,
        syncedToSheets = syncedToSheets,
        createdAt = createdAt
    )

    companion object {
        fun fromDomain(b: BacklogItem) = BacklogEntity(
            id = b.id,
            codeUnit = b.codeUnit,
            moBacklog = b.moBacklog,
            nomorReservasi = b.nomorReservasi,
            deskripsiBacklog = b.deskripsiBacklog,
            parts = b.parts,
            partNumber = b.partNumber,
            deskripsiPart = b.deskripsiPart,
            qty = b.qty,
            sumberTemuan = b.sumberTemuan.key,
            status = b.status.label,
            tanggalTemuan = b.tanggalTemuan,
            pic = b.pic,
            relatedInspectionId = b.relatedInspectionId,
            photoUrl = b.photoUrl,
            photoUrls = b.photoUrls,
            syncedToSheets = b.syncedToSheets,
            createdAt = b.createdAt
        )
    }
}

@Entity(tableName = "midlife_items", indices = [Index(value = ["codeUnit"]), Index(value = ["tanggalEksekusi"])])
data class MidlifeEntity(
    @PrimaryKey val id: String,
    val codeUnit: String,
    val mo: String,
    val reservasi: String,
    val componentActivity: String,
    val status: String,
    val tanggalEksekusi: String,
    val pic: String,
    val catatanTambahan: String,
    val relatedInspectionId: String?,
    val photoUrl: String?,
    val photoUrls: List<String>,
    val syncedToSheets: Boolean,
    val createdAt: String
) {
    fun toDomain() = MidlifeItem(
        id = id,
        codeUnit = codeUnit,
        mo = mo,
        reservasi = reservasi,
        componentActivity = componentActivity,
        status = MidlifeStatus.fromString(status),
        tanggalEksekusi = tanggalEksekusi,
        pic = pic,
        catatanTambahan = catatanTambahan,
        relatedInspectionId = relatedInspectionId,
        photoUrl = photoUrl,
        photoUrls = photoUrls,
        syncedToSheets = syncedToSheets,
        createdAt = createdAt
    )

    companion object {
        fun fromDomain(m: MidlifeItem) = MidlifeEntity(
            id = m.id,
            codeUnit = m.codeUnit,
            mo = m.mo,
            reservasi = m.reservasi,
            componentActivity = m.componentActivity,
            status = m.status.label,
            tanggalEksekusi = m.tanggalEksekusi,
            pic = m.pic,
            catatanTambahan = m.catatanTambahan,
            relatedInspectionId = m.relatedInspectionId,
            photoUrl = m.photoUrl,
            photoUrls = m.photoUrls,
            syncedToSheets = m.syncedToSheets,
            createdAt = m.createdAt
        )
    }
}

@Entity(tableName = "activities", indices = [Index(value = ["codeUnit"]), Index(value = ["tanggalTemuan"])])
data class ActivityEntity(
    @PrimaryKey val id: String,
    val codeUnit: String,
    val deskripsiAktivitas: String,
    val action: String,
    val status: String,
    val tanggalTemuan: String,
    val pic: String,
    val relatedInspectionId: String?,
    val photoUrl: String?,
    val photoUrls: List<String>,
    val syncedToSheets: Boolean,
    val createdAt: String
) {
    fun toDomain() = AddActivityItem(
        id = id,
        codeUnit = codeUnit,
        deskripsiAktivitas = deskripsiAktivitas,
        action = action,
        status = ActivityStatus.fromString(status),
        tanggalTemuan = tanggalTemuan,
        pic = pic,
        relatedInspectionId = relatedInspectionId,
        photoUrl = photoUrl,
        photoUrls = photoUrls,
        syncedToSheets = syncedToSheets,
        createdAt = createdAt
    )

    companion object {
        fun fromDomain(a: AddActivityItem) = ActivityEntity(
            id = a.id,
            codeUnit = a.codeUnit,
            deskripsiAktivitas = a.deskripsiAktivitas,
            action = a.action,
            status = a.status.key,
            tanggalTemuan = a.tanggalTemuan,
            pic = a.pic,
            relatedInspectionId = a.relatedInspectionId,
            photoUrl = a.photoUrl,
            photoUrls = a.photoUrls,
            syncedToSheets = a.syncedToSheets,
            createdAt = a.createdAt
        )
    }
}

@Entity(tableName = "mol_records", indices = [Index(value = ["cn"]), Index(value = ["date"])])
data class MOLEntity(
    @PrimaryKey val id: String,
    val cn: String,
    val hm: Double,
    val date: String,
    val notifMo: String,
    val moDescription: String,
    val originators: List<String>,
    val mechanics: List<String>,
    val parts: List<MOLPartItem>,
    val photoUrl: String?,
    val photoUrls: List<String>,
    val syncedToSheets: Boolean,
    val createdAt: String
) {
    fun toDomain() = MOLRecord(
        id = id,
        cn = cn,
        hm = hm,
        date = date,
        notifMo = notifMo,
        moDescription = moDescription,
        originators = originators,
        mechanics = mechanics,
        parts = parts,
        photoUrl = photoUrl,
        photoUrls = photoUrls,
        syncedToSheets = syncedToSheets,
        createdAt = createdAt
    )

    companion object {
        fun fromDomain(m: MOLRecord) = MOLEntity(
            id = m.id,
            cn = m.cn,
            hm = m.hm,
            date = m.date,
            notifMo = m.notifMo,
            moDescription = m.moDescription,
            originators = m.originators,
            mechanics = m.mechanics,
            parts = m.parts,
            photoUrl = m.photoUrl,
            photoUrls = m.photoUrls,
            syncedToSheets = m.syncedToSheets,
            createdAt = m.createdAt
        )
    }
}

@Entity(tableName = "bus_reports", indices = [Index(value = ["codeUnit"]), Index(value = ["tanggal"])])
data class BUSEntity(
    @PrimaryKey val id: String,
    val codeUnit: String,
    val hm: Double,
    val tanggal: String,
    val woMo: String,
    val picMekanik: String,
    val majorComponentCode: String,
    val majorComponentDesc: String,
    val componentSectionCode: String,
    val componentSectionDesc: String,
    val subCompCode: String,
    val subCompDesc: String,
    val symptomCode: String,
    val symptomDesc: String,
    val receivedProblemDescription: String,
    val actualProblemDescription: String,
    val operatorNote: String,
    val problemBerulang: String,
    val why1: String,
    val why2: String,
    val why3: String,
    val actionRepair: String,
    val partNumberCausingFailure: String,
    val failureCode: String,
    val failureDesc: String,
    val diagnosisCode: String,
    val diagnosisDesc: String,
    val reasonCode: String,
    val reasonDesc: String,
    val findingCode: String,
    val findingDesc: String,
    val areaCode: String,
    val areaDesc: String,
    val actionCode: String,
    val actionDesc: String,
    val specialInstructionCode: String,
    val specialInstructionDesc: String,
    val rfuDate: String,
    val rfuTime: String,
    val catatanTambahan: String,
    val photoUrl: String?,
    val photoUrls: List<String>,
    val syncedToSheets: Boolean,
    val createdAt: String
) {
    fun toDomain() = BUSReportRecord(
        id = id,
        codeUnit = codeUnit,
        hm = hm,
        tanggal = tanggal,
        woMo = woMo,
        picMekanik = picMekanik,
        majorComponentCode = majorComponentCode,
        majorComponentDesc = majorComponentDesc,
        componentSectionCode = componentSectionCode,
        componentSectionDesc = componentSectionDesc,
        subCompCode = subCompCode,
        subCompDesc = subCompDesc,
        symptomCode = symptomCode,
        symptomDesc = symptomDesc,
        receivedProblemDescription = receivedProblemDescription,
        actualProblemDescription = actualProblemDescription,
        operatorNote = operatorNote,
        problemBerulang = problemBerulang,
        why1 = why1,
        why2 = why2,
        why3 = why3,
        actionRepair = actionRepair,
        partNumberCausingFailure = partNumberCausingFailure,
        failureCode = failureCode,
        failureDesc = failureDesc,
        diagnosisCode = diagnosisCode,
        diagnosisDesc = diagnosisDesc,
        reasonCode = reasonCode,
        reasonDesc = reasonDesc,
        findingCode = findingCode,
        findingDesc = findingDesc,
        areaCode = areaCode,
        areaDesc = areaDesc,
        actionCode = actionCode,
        actionDesc = actionDesc,
        specialInstructionCode = specialInstructionCode,
        specialInstructionDesc = specialInstructionDesc,
        rfuDate = rfuDate,
        rfuTime = rfuTime,
        catatanTambahan = catatanTambahan,
        photoUrl = photoUrl,
        photoUrls = photoUrls,
        syncedToSheets = syncedToSheets,
        createdAt = createdAt
    )

    companion object {
        fun fromDomain(r: BUSReportRecord) = BUSEntity(
            id = r.id,
            codeUnit = r.codeUnit,
            hm = r.hm,
            tanggal = r.tanggal,
            woMo = r.woMo,
            picMekanik = r.picMekanik,
            majorComponentCode = r.majorComponentCode,
            majorComponentDesc = r.majorComponentDesc,
            componentSectionCode = r.componentSectionCode,
            componentSectionDesc = r.componentSectionDesc,
            subCompCode = r.subCompCode,
            subCompDesc = r.subCompDesc,
            symptomCode = r.symptomCode,
            symptomDesc = r.symptomDesc,
            receivedProblemDescription = r.receivedProblemDescription,
            actualProblemDescription = r.actualProblemDescription,
            operatorNote = r.operatorNote,
            problemBerulang = r.problemBerulang,
            why1 = r.why1,
            why2 = r.why2,
            why3 = r.why3,
            actionRepair = r.actionRepair,
            partNumberCausingFailure = r.partNumberCausingFailure,
            failureCode = r.failureCode,
            failureDesc = r.failureDesc,
            diagnosisCode = r.diagnosisCode,
            diagnosisDesc = r.diagnosisDesc,
            reasonCode = r.reasonCode,
            reasonDesc = r.reasonDesc,
            findingCode = r.findingCode,
            findingDesc = r.findingDesc,
            areaCode = r.areaCode,
            areaDesc = r.areaDesc,
            actionCode = r.actionCode,
            actionDesc = r.actionDesc,
            specialInstructionCode = r.specialInstructionCode,
            specialInstructionDesc = r.specialInstructionDesc,
            rfuDate = r.rfuDate,
            rfuTime = r.rfuTime,
            catatanTambahan = r.catatanTambahan,
            photoUrl = r.photoUrl,
            photoUrls = r.photoUrls,
            syncedToSheets = r.syncedToSheets,
            createdAt = r.createdAt
        )
    }
}

@Entity(tableName = "inspection_plans", indices = [Index(value = ["date", "module"])])
data class InspectionPlanEntity(
    @PrimaryKey val id: String,
    val date: String,
    val module: String,
    val plannedUnitCodes: List<String>,
    val updatedAt: String
) {
    fun toDomain() = InspectionPlanEntry(
        id = id,
        date = date,
        module = InspectionPlanModule.fromString(module) ?: InspectionPlanModule.DAILY_RIGID,
        plannedUnitCodes = plannedUnitCodes,
        updatedAt = updatedAt
    )

    companion object {
        fun fromDomain(e: InspectionPlanEntry) = InspectionPlanEntity(
            id = e.id,
            date = e.date,
            module = e.module.key,
            plannedUnitCodes = e.plannedUnitCodes,
            updatedAt = e.updatedAt
        )
    }
}

@Entity(tableName = "user_activity_logs", indices = [Index(value = ["sessionId"]), Index(value = ["timestamp"])])
data class UserActivityLogEntity(
    @PrimaryKey val id: String,
    val userName: String,
    val role: String,
    val sessionId: String,
    val actionType: String,
    val module: String,
    val description: String,
    val tanggal: String,
    val jam: String,
    val timestamp: String
) {
    fun toDomain() = UserActivityLog(
        id = id,
        userName = userName,
        role = UserRole.fromKey(role),
        sessionId = sessionId,
        actionType = ActivityLogActionType.fromString(actionType),
        module = module,
        description = description,
        tanggal = tanggal,
        jam = jam,
        timestamp = timestamp
    )

    companion object {
        fun fromDomain(l: UserActivityLog) = UserActivityLogEntity(
            id = l.id,
            userName = l.userName,
            role = l.role.key,
            sessionId = l.sessionId,
            actionType = l.actionType.key,
            module = l.module,
            description = l.description,
            tanggal = l.tanggal,
            jam = l.jam,
            timestamp = l.timestamp
        )
    }
}

@Entity(tableName = "photo_vault", indices = [Index(value = ["entityType", "recordId"])])
data class PhotoVaultEntity(
    @PrimaryKey val id: String,
    val entityType: String,
    val recordId: String,
    val localPaths: List<String>,
    val isCleared: Boolean,
    val updatedAt: Long
) {
    fun toDomain() = PhotoVaultEntry(
        id = id,
        entityType = PhotoEntityType.entries.firstOrNull { it.folder == entityType } ?: PhotoEntityType.UNITS,
        recordId = recordId,
        localPaths = localPaths,
        isCleared = isCleared,
        updatedAt = updatedAt
    )

    companion object {
        fun fromDomain(p: PhotoVaultEntry) = PhotoVaultEntity(
            id = p.id,
            entityType = p.entityType.folder,
            recordId = p.recordId,
            localPaths = p.localPaths,
            isCleared = p.isCleared,
            updatedAt = p.updatedAt
        )
    }
}

@Entity(tableName = "whatsapp_groups")
data class SavedWhatsAppGroupEntity(
    @PrimaryKey val id: String,
    val name: String,
    val inviteUrl: String,
    val notes: String
) {
    fun toDomain() = SavedWhatsAppGroup(
        id = id,
        name = name,
        inviteUrl = inviteUrl,
        notes = notes
    )

    companion object {
        fun fromDomain(g: SavedWhatsAppGroup) = SavedWhatsAppGroupEntity(
            id = g.id,
            name = g.name,
            inviteUrl = g.inviteUrl,
            notes = g.notes
        )
    }
}
