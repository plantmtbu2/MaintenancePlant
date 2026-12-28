package com.pama.plant2.mechanics.data.repository

import com.pama.plant2.mechanics.data.local.db.ActivityDao
import com.pama.plant2.mechanics.data.local.db.ActivityEntity
import com.pama.plant2.mechanics.data.local.db.ActivityLogDao
import com.pama.plant2.mechanics.data.local.db.BAPDao
import com.pama.plant2.mechanics.data.local.db.BAPEntity
import com.pama.plant2.mechanics.data.local.db.BUSDao
import com.pama.plant2.mechanics.data.local.db.BUSEntity
import com.pama.plant2.mechanics.data.local.db.BacklogDao
import com.pama.plant2.mechanics.data.local.db.BacklogEntity
import com.pama.plant2.mechanics.data.local.db.CodeUnitDao
import com.pama.plant2.mechanics.data.local.db.CodeUnitEntity
import com.pama.plant2.mechanics.data.local.db.DailyArticDao
import com.pama.plant2.mechanics.data.local.db.DailyCheckArticEntity
import com.pama.plant2.mechanics.data.local.db.DailyCheckRigidEntity
import com.pama.plant2.mechanics.data.local.db.DailyRigidDao
import com.pama.plant2.mechanics.data.local.db.InspectionPlanDao
import com.pama.plant2.mechanics.data.local.db.InspectionPlanEntity
import com.pama.plant2.mechanics.data.local.db.MOLDao
import com.pama.plant2.mechanics.data.local.db.MOLEntity
import com.pama.plant2.mechanics.data.local.db.MidlifeDao
import com.pama.plant2.mechanics.data.local.db.MidlifeEntity
import com.pama.plant2.mechanics.data.local.db.SavedWhatsAppGroupEntity
import com.pama.plant2.mechanics.data.local.db.UserActivityLogEntity
import com.pama.plant2.mechanics.data.local.db.WhatsAppGroupDao
import com.pama.plant2.mechanics.data.local.vault.PhotoVaultManager
import com.pama.plant2.mechanics.data.remote.PulledSheetsBundle
import com.pama.plant2.mechanics.domain.model.ActivityLogActionType
import com.pama.plant2.mechanics.domain.model.AddActivityItem
import com.pama.plant2.mechanics.domain.model.AuthUser
import com.pama.plant2.mechanics.domain.model.BAPRecord
import com.pama.plant2.mechanics.domain.model.BUSReportRecord
import com.pama.plant2.mechanics.domain.model.BacklogItem
import com.pama.plant2.mechanics.domain.model.BapStatus
import com.pama.plant2.mechanics.domain.model.CodeUnit
import com.pama.plant2.mechanics.domain.model.DailyCheckArtic
import com.pama.plant2.mechanics.domain.model.DailyCheckRigid
import com.pama.plant2.mechanics.domain.model.InspectionPlanEntry
import com.pama.plant2.mechanics.domain.model.InspectionPlanModule
import com.pama.plant2.mechanics.domain.model.InspectionUnitStatus
import com.pama.plant2.mechanics.domain.model.MOLRecord
import com.pama.plant2.mechanics.domain.model.MidlifeItem
import com.pama.plant2.mechanics.domain.model.PhotoEntityType
import com.pama.plant2.mechanics.domain.model.SavedWhatsAppGroup
import com.pama.plant2.mechanics.domain.model.UnitStatus
import com.pama.plant2.mechanics.domain.model.UserActivityLog
import com.pama.plant2.mechanics.domain.usecase.DateTimeAndFilterUseCases
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.decodeFromJsonElement
import kotlinx.serialization.json.jsonObject
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Serializable
data class FullBackupSnapshot(
    val exportedAt: String = "",
    val codeUnits: List<CodeUnit> = emptyList(),
    val bapList: List<BAPRecord> = emptyList(),
    val dailyRigidList: List<DailyCheckRigid> = emptyList(),
    val dailyArticList: List<DailyCheckArtic> = emptyList(),
    val backlogs: List<BacklogItem> = emptyList(),
    val activities: List<AddActivityItem> = emptyList(),
    val molList: List<MOLRecord> = emptyList(),
    val busList: List<BUSReportRecord> = emptyList(),
    val midlifeList: List<MidlifeItem> = emptyList(),
    val inspectionPlans: List<InspectionPlanEntry> = emptyList(),
    val whatsAppGroups: List<SavedWhatsAppGroup> = emptyList()
)

@Singleton
class MaintenanceRepository @Inject constructor(
    private val codeUnitDao: CodeUnitDao,
    private val bapDao: BAPDao,
    private val dailyRigidDao: DailyRigidDao,
    private val dailyArticDao: DailyArticDao,
    private val backlogDao: BacklogDao,
    private val midlifeDao: MidlifeDao,
    private val activityDao: ActivityDao,
    private val molDao: MOLDao,
    private val busDao: BUSDao,
    private val inspectionPlanDao: InspectionPlanDao,
    private val activityLogDao: ActivityLogDao,
    private val whatsAppGroupDao: WhatsAppGroupDao,
    private val photoVaultManager: PhotoVaultManager
) {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        prettyPrint = true
    }

    val codeUnitsFlow: Flow<List<CodeUnit>> = codeUnitDao.observeAll().map { it.map { e -> e.toDomain() } }
    val bapFlow: Flow<List<BAPRecord>> = bapDao.observeAll().map { it.map { e -> e.toDomain() } }
    val dailyRigidFlow: Flow<List<DailyCheckRigid>> = dailyRigidDao.observeAll().map { it.map { e -> e.toDomain() } }
    val dailyArticFlow: Flow<List<DailyCheckArtic>> = dailyArticDao.observeAll().map { it.map { e -> e.toDomain() } }
    val backlogsFlow: Flow<List<BacklogItem>> = backlogDao.observeAll().map { it.map { e -> e.toDomain() } }
    val midlifeFlow: Flow<List<MidlifeItem>> = midlifeDao.observeAll().map { it.map { e -> e.toDomain() } }
    val activitiesFlow: Flow<List<AddActivityItem>> = activityDao.observeAll().map { it.map { e -> e.toDomain() } }
    val molFlow: Flow<List<MOLRecord>> = molDao.observeAll().map { it.map { e -> e.toDomain() } }
    val busFlow: Flow<List<BUSReportRecord>> = busDao.observeAll().map { it.map { e -> e.toDomain() } }
    val inspectionPlansFlow: Flow<List<InspectionPlanEntry>> = inspectionPlanDao.observeAll().map { it.map { e -> e.toDomain() } }
    val activityLogsFlow: Flow<List<UserActivityLog>> = activityLogDao.observeAll().map { it.map { e -> e.toDomain() } }
    val whatsAppGroupsFlow: Flow<List<SavedWhatsAppGroup>> = whatsAppGroupDao.observeAll().map { it.map { e -> e.toDomain() } }

    suspend fun getAllSnapshot(): FullBackupSnapshot = FullBackupSnapshot(
        exportedAt = java.time.Instant.now().toString(),
        codeUnits = codeUnitDao.getAll().map { it.toDomain() },
        bapList = bapDao.getAll().map { it.toDomain() },
        dailyRigidList = dailyRigidDao.getAll().map { it.toDomain() },
        dailyArticList = dailyArticDao.getAll().map { it.toDomain() },
        backlogs = backlogDao.getAll().map { it.toDomain() },
        activities = activityDao.getAll().map { it.toDomain() },
        molList = molDao.getAll().map { it.toDomain() },
        busList = busDao.getAll().map { it.toDomain() },
        midlifeList = midlifeDao.getAll().map { it.toDomain() },
        inspectionPlans = inspectionPlanDao.getAll().map { it.toDomain() },
        whatsAppGroups = whatsAppGroupDao.getAll().map { it.toDomain() }
    )

    suspend fun exportBackupJson(): String = json.encodeToString(getAllSnapshot())

    suspend fun restoreBackupJson(rawJson: String) {
        val root = json.parseToJsonElement(rawJson).jsonObject
        val snap = if (root["data"] is JsonObject) {
            json.decodeFromJsonElement<FullBackupSnapshot>(root["data"]!!.jsonObject)
        } else {
            json.decodeFromJsonElement<FullBackupSnapshot>(root)
        }
        codeUnitDao.deleteAll()
        bapDao.deleteAll()
        dailyRigidDao.deleteAll()
        dailyArticDao.deleteAll()
        backlogDao.deleteAll()
        midlifeDao.deleteAll()
        activityDao.deleteAll()
        molDao.deleteAll()
        busDao.deleteAll()
        codeUnitDao.upsertAll(snap.codeUnits.map { CodeUnitEntity.fromDomain(it) })
        bapDao.upsertAll(snap.bapList.map { BAPEntity.fromDomain(it) })
        dailyRigidDao.upsertAll(snap.dailyRigidList.map { DailyCheckRigidEntity.fromDomain(it) })
        dailyArticDao.upsertAll(snap.dailyArticList.map { DailyCheckArticEntity.fromDomain(it) })
        backlogDao.upsertAll(snap.backlogs.map { BacklogEntity.fromDomain(it) })
        midlifeDao.upsertAll(snap.midlifeList.map { MidlifeEntity.fromDomain(it) })
        activityDao.upsertAll(snap.activities.map { ActivityEntity.fromDomain(it) })
        molDao.upsertAll(snap.molList.map { MOLEntity.fromDomain(it) })
        busDao.upsertAll(snap.busList.map { BUSEntity.fromDomain(it) })
        if (snap.inspectionPlans.isNotEmpty()) {
            inspectionPlanDao.deleteAll()
            inspectionPlanDao.upsertAll(snap.inspectionPlans.map { InspectionPlanEntity.fromDomain(it) })
        }
        if (snap.whatsAppGroups.isNotEmpty()) {
            whatsAppGroupDao.deleteAll()
            snap.whatsAppGroups.forEach { whatsAppGroupDao.upsert(SavedWhatsAppGroupEntity.fromDomain(it)) }
        }
    }

    suspend fun upsertCodeUnit(unit: CodeUnit) {
        val photos = unit.photoUrls.ifEmpty { listOfNotNull(unit.photoUrl) }.filter { it.isNotBlank() }
        val normalized = unit.copy(
            codeUnit = unit.codeUnit.trim().uppercase(),
            photoUrl = photos.firstOrNull(),
            photoUrls = photos
        )
        photoVaultManager.syncVaultPhotos(PhotoEntityType.UNITS, normalized.id, photos)
        codeUnitDao.upsert(CodeUnitEntity.fromDomain(normalized))
    }

    suspend fun deleteCodeUnit(id: String, codeUnit: String, cascade: Boolean = true) {
        codeUnitDao.deleteById(id)
        photoVaultManager.deleteVaultForRecord(PhotoEntityType.UNITS, id)
        if (cascade) {
            bapDao.getAll().filter { it.codeUnit.equals(codeUnit, true) }.forEach {
                photoVaultManager.deleteVaultForRecord(PhotoEntityType.BAP, it.id)
            }
            bapDao.deleteByCodeUnit(codeUnit)

            dailyRigidDao.getAll().filter { it.codeUnit.equals(codeUnit, true) }.forEach {
                photoVaultManager.deleteVaultForRecord(PhotoEntityType.DAILY_RIGID, it.id)
            }
            dailyRigidDao.deleteByCodeUnit(codeUnit)

            dailyArticDao.getAll().filter { it.codeUnit.equals(codeUnit, true) }.forEach {
                photoVaultManager.deleteVaultForRecord(PhotoEntityType.DAILY_ARTIC, it.id)
            }
            dailyArticDao.deleteByCodeUnit(codeUnit)

            backlogDao.getAll().filter { it.codeUnit.equals(codeUnit, true) }.forEach {
                photoVaultManager.deleteVaultForRecord(PhotoEntityType.BACKLOG, it.id)
            }
            backlogDao.deleteByCodeUnit(codeUnit)

            midlifeDao.getAll().filter { it.codeUnit.equals(codeUnit, true) }.forEach {
                photoVaultManager.deleteVaultForRecord(PhotoEntityType.MIDLIFE, it.id)
            }
            midlifeDao.deleteByCodeUnit(codeUnit)

            activityDao.getAll().filter { it.codeUnit.equals(codeUnit, true) }.forEach {
                photoVaultManager.deleteVaultForRecord(PhotoEntityType.ACTIVITIES, it.id)
            }
            activityDao.deleteByCodeUnit(codeUnit)

            molDao.getAll().filter { it.cn.equals(codeUnit, true) }.forEach {
                photoVaultManager.deleteVaultForRecord(PhotoEntityType.MOL, it.id)
            }
            molDao.deleteByCodeUnit(codeUnit)

            busDao.getAll().filter { it.codeUnit.equals(codeUnit, true) }.forEach {
                photoVaultManager.deleteVaultForRecord(PhotoEntityType.BUS, it.id)
            }
            busDao.deleteByCodeUnit(codeUnit)
        }
    }

    suspend fun upsertBap(bap: BAPRecord) {
        val photos = bap.photoUrls.ifEmpty { listOfNotNull(bap.photoUrl) }.filter { it.isNotBlank() }
        val normalized = bap.copy(
            codeUnit = bap.codeUnit.trim().uppercase(),
            photoUrl = photos.firstOrNull(),
            photoUrls = photos,
            syncedToSheets = false
        )
        photoVaultManager.syncVaultPhotos(PhotoEntityType.BAP, normalized.id, photos)
        bapDao.upsert(BAPEntity.fromDomain(normalized))

        if (normalized.status == BapStatus.OPEN) {
            ensureUnitExists(
                code = normalized.codeUnit,
                hm = normalized.hm,
                status = UnitStatus.BREAKDOWN,
                lastDate = normalized.tanggal,
                lokasi = normalized.lokasiPekerjaan
            )
        } else {
            ensureUnitExists(code = normalized.codeUnit, hm = normalized.hm, lastDate = normalized.tanggal)
        }
    }

    suspend fun deleteBap(id: String) {
        bapDao.deleteById(id)
        photoVaultManager.deleteVaultForRecord(PhotoEntityType.BAP, id)
    }

    suspend fun upsertDailyRigid(item: DailyCheckRigid) {
        val photos = item.photoUrls.ifEmpty { listOfNotNull(item.photoUrl) }.filter { it.isNotBlank() }
        val normalized = item.copy(
            codeUnit = item.codeUnit.trim().uppercase(),
            photoUrl = photos.firstOrNull(),
            photoUrls = photos,
            syncedToSheets = false
        )
        photoVaultManager.syncVaultPhotos(PhotoEntityType.DAILY_RIGID, normalized.id, photos)
        dailyRigidDao.upsert(DailyCheckRigidEntity.fromDomain(normalized))

        val mappedStatus = when (normalized.status) {
            InspectionUnitStatus.BREAKDOWN -> UnitStatus.BREAKDOWN
            InspectionUnitStatus.SCHEDULED_SERVICE -> UnitStatus.MAINTENANCE
            InspectionUnitStatus.STANDBY -> UnitStatus.STANDBY
            InspectionUnitStatus.RUNNING -> UnitStatus.READY
        }
        ensureUnitExists(
            code = normalized.codeUnit,
            hm = normalized.hmUnit,
            egi = normalized.egi,
            tipeAlat = "Rigid Dump Truck",
            status = mappedStatus,
            lastDate = normalized.tanggal
        )
    }

    suspend fun deleteDailyRigid(id: String) {
        dailyRigidDao.deleteById(id)
        photoVaultManager.deleteVaultForRecord(PhotoEntityType.DAILY_RIGID, id)
    }

    suspend fun upsertDailyArtic(item: DailyCheckArtic) {
        val photos = item.photoUrls.ifEmpty { listOfNotNull(item.photoUrl) }.filter { it.isNotBlank() }
        val normalized = item.copy(
            codeUnit = item.codeUnit.trim().uppercase(),
            photoUrl = photos.firstOrNull(),
            photoUrls = photos,
            syncedToSheets = false
        )
        photoVaultManager.syncVaultPhotos(PhotoEntityType.DAILY_ARTIC, normalized.id, photos)
        dailyArticDao.upsert(DailyCheckArticEntity.fromDomain(normalized))

        val mappedStatus = when (normalized.status) {
            InspectionUnitStatus.BREAKDOWN -> UnitStatus.BREAKDOWN
            InspectionUnitStatus.SCHEDULED_SERVICE -> UnitStatus.MAINTENANCE
            InspectionUnitStatus.STANDBY -> UnitStatus.STANDBY
            InspectionUnitStatus.RUNNING -> UnitStatus.READY
        }
        ensureUnitExists(
            code = normalized.codeUnit,
            hm = normalized.hmUnit,
            egi = normalized.egi,
            tipeAlat = "Articulated / Support",
            status = mappedStatus,
            lastDate = normalized.tanggal
        )
    }

    suspend fun deleteDailyArtic(id: String) {
        dailyArticDao.deleteById(id)
        photoVaultManager.deleteVaultForRecord(PhotoEntityType.DAILY_ARTIC, id)
    }

    suspend fun upsertBacklog(item: BacklogItem) {
        val photos = item.photoUrls.ifEmpty { listOfNotNull(item.photoUrl) }.filter { it.isNotBlank() }
        val normalized = item.copy(
            codeUnit = item.codeUnit.trim().uppercase(),
            photoUrl = photos.firstOrNull(),
            photoUrls = photos,
            syncedToSheets = false
        )
        photoVaultManager.syncVaultPhotos(PhotoEntityType.BACKLOG, normalized.id, photos)
        backlogDao.upsert(BacklogEntity.fromDomain(normalized))
        ensureUnitExists(code = normalized.codeUnit)
    }

    suspend fun deleteBacklog(id: String) {
        backlogDao.deleteById(id)
        photoVaultManager.deleteVaultForRecord(PhotoEntityType.BACKLOG, id)
    }

    suspend fun upsertMidlife(item: MidlifeItem) {
        val photos = item.photoUrls.ifEmpty { listOfNotNull(item.photoUrl) }.filter { it.isNotBlank() }
        val normalized = item.copy(
            codeUnit = item.codeUnit.trim().uppercase(),
            photoUrl = photos.firstOrNull(),
            photoUrls = photos,
            syncedToSheets = false
        )
        photoVaultManager.syncVaultPhotos(PhotoEntityType.MIDLIFE, normalized.id, photos)
        midlifeDao.upsert(MidlifeEntity.fromDomain(normalized))
        ensureUnitExists(code = normalized.codeUnit)
    }

    suspend fun deleteMidlife(id: String) {
        midlifeDao.deleteById(id)
        photoVaultManager.deleteVaultForRecord(PhotoEntityType.MIDLIFE, id)
    }

    suspend fun upsertActivity(item: AddActivityItem) {
        val photos = item.photoUrls.ifEmpty { listOfNotNull(item.photoUrl) }.filter { it.isNotBlank() }
        val normalized = item.copy(
            codeUnit = item.codeUnit.trim().uppercase(),
            photoUrl = photos.firstOrNull(),
            photoUrls = photos,
            syncedToSheets = false
        )
        photoVaultManager.syncVaultPhotos(PhotoEntityType.ACTIVITIES, normalized.id, photos)
        activityDao.upsert(ActivityEntity.fromDomain(normalized))
        ensureUnitExists(code = normalized.codeUnit)
    }

    suspend fun deleteActivity(id: String) {
        activityDao.deleteById(id)
        photoVaultManager.deleteVaultForRecord(PhotoEntityType.ACTIVITIES, id)
    }

    suspend fun upsertMol(item: MOLRecord) {
        val photos = item.photoUrls.ifEmpty { listOfNotNull(item.photoUrl) }.filter { it.isNotBlank() }
        val normalized = item.copy(
            cn = item.cn.trim().uppercase(),
            photoUrl = photos.firstOrNull(),
            photoUrls = photos,
            syncedToSheets = false
        )
        photoVaultManager.syncVaultPhotos(PhotoEntityType.MOL, normalized.id, photos)
        molDao.upsert(MOLEntity.fromDomain(normalized))
        ensureUnitExists(code = normalized.cn, hm = normalized.hm, lastDate = normalized.date)
    }

    suspend fun deleteMol(id: String) {
        molDao.deleteById(id)
        photoVaultManager.deleteVaultForRecord(PhotoEntityType.MOL, id)
    }

    suspend fun upsertBus(item: BUSReportRecord) {
        val photos = item.photoUrls.ifEmpty { listOfNotNull(item.photoUrl) }.filter { it.isNotBlank() }
        val normalized = item.copy(
            codeUnit = item.codeUnit.trim().uppercase(),
            photoUrl = photos.firstOrNull(),
            photoUrls = photos,
            syncedToSheets = false
        )
        photoVaultManager.syncVaultPhotos(PhotoEntityType.BUS, normalized.id, photos)
        busDao.upsert(BUSEntity.fromDomain(normalized))
        ensureUnitExists(code = normalized.codeUnit, hm = normalized.hm, lastDate = normalized.tanggal)
    }

    suspend fun deleteBus(id: String) {
        busDao.deleteById(id)
        photoVaultManager.deleteVaultForRecord(PhotoEntityType.BUS, id)
    }

    private suspend fun ensureUnitExists(
        code: String,
        hm: Double = 0.0,
        egi: String = "",
        tipeAlat: String = "Heavy Equipment",
        status: UnitStatus? = null,
        lastDate: String? = null,
        lokasi: String? = null
    ) {
        val clean = code.trim().uppercase()
        if (clean.isEmpty()) return
        val existing = codeUnitDao.findByCode(clean)
        if (existing != null) {
            val updated = existing.copy(
                currentHm = maxOf(existing.currentHm, hm),
                egi = existing.egi.ifBlank { egi },
                statusUnit = status?.label ?: existing.statusUnit,
                lastInspectionDate = lastDate ?: existing.lastInspectionDate,
                lokasiPit = if (!lokasi.isNullOrBlank()) lokasi else existing.lokasiPit
            )
            codeUnitDao.upsert(updated)
        } else {
            codeUnitDao.upsert(
                CodeUnitEntity(
                    id = "CU-${clean}-${System.currentTimeMillis().toString().takeLast(4)}",
                    codeUnit = clean,
                    egi = egi,
                    tipeAlat = tipeAlat,
                    brand = "Heavy Equipment",
                    lokasiPit = lokasi?.ifBlank { "PIT Area" } ?: "PIT Area",
                    currentHm = hm,
                    statusUnit = status?.label ?: UnitStatus.READY.label,
                    lastInspectionDate = lastDate,
                    photoUrl = null,
                    photoUrls = emptyList()
                )
            )
        }
    }

    suspend fun saveInspectionPlan(date: String, module: InspectionPlanModule, unitCodes: List<String>) {
        val cleanCodes = unitCodes.map { it.trim().uppercase() }.filter { it.isNotEmpty() }.distinct()
        val id = "${date}__${module.key}"
        if (cleanCodes.isEmpty()) {
            inspectionPlanDao.deleteById(id)
        } else {
            inspectionPlanDao.upsert(
                InspectionPlanEntity(
                    id = id,
                    date = date,
                    module = module.key,
                    plannedUnitCodes = cleanCodes,
                    updatedAt = java.time.Instant.now().toString()
                )
            )
        }
    }

    suspend fun saveWhatsAppGroup(group: SavedWhatsAppGroup) {
        whatsAppGroupDao.upsert(SavedWhatsAppGroupEntity.fromDomain(group))
    }

    suspend fun deleteWhatsAppGroup(id: String) {
        whatsAppGroupDao.deleteById(id)
    }

    suspend fun appendActivityLog(
        user: AuthUser?,
        actionType: ActivityLogActionType,
        module: String,
        description: String
    ) {
        val actor = user ?: return
        val log = UserActivityLog(
            id = "LOG-${UUID.randomUUID().toString().take(8)}",
            userName = actor.displayName.ifBlank { actor.username },
            role = actor.role,
            sessionId = actor.sessionId,
            actionType = actionType,
            module = module,
            description = description,
            tanggal = DateTimeAndFilterUseCases.todayIso(),
            jam = DateTimeAndFilterUseCases.nowHHMMSS(),
            timestamp = java.time.Instant.now().toString()
        )
        activityLogDao.insert(UserActivityLogEntity.fromDomain(log))
        activityLogDao.trimOldLogs()
    }

    suspend fun deleteActivityLogsByIds(ids: List<String>) {
        if (ids.isNotEmpty()) activityLogDao.deleteByIds(ids)
    }

    suspend fun deleteActivityLogsBySessions(sessionIds: List<String>) {
        if (sessionIds.isNotEmpty()) activityLogDao.deleteBySessionIds(sessionIds)
    }

    suspend fun clearAllActivityLogs() {
        activityLogDao.deleteAll()
    }

    suspend fun replaceFromPulledSheets(bundle: PulledSheetsBundle) {
        val hydratedUnits = bundle.codeUnits.map { u ->
            val incoming = u.photoUrls.ifEmpty { listOfNotNull(u.photoUrl) }
            val resolved = photoVaultManager.resolveOrHydratePhotos(PhotoEntityType.UNITS, u.id, incoming)
            u.copy(photoUrl = resolved.firstOrNull(), photoUrls = resolved)
        }
        val hydratedBap = bundle.bapList.map { b ->
            val incoming = b.photoUrls.ifEmpty { listOfNotNull(b.photoUrl) }
            val resolved = photoVaultManager.resolveOrHydratePhotos(PhotoEntityType.BAP, b.id, incoming)
            b.copy(photoUrl = resolved.firstOrNull(), photoUrls = resolved)
        }
        val hydratedRigid = bundle.dailyRigidList.map { r ->
            val incoming = r.photoUrls.ifEmpty { listOfNotNull(r.photoUrl) }
            val resolved = photoVaultManager.resolveOrHydratePhotos(PhotoEntityType.DAILY_RIGID, r.id, incoming)
            r.copy(photoUrl = resolved.firstOrNull(), photoUrls = resolved)
        }
        val hydratedArtic = bundle.dailyArticList.map { a ->
            val incoming = a.photoUrls.ifEmpty { listOfNotNull(a.photoUrl) }
            val resolved = photoVaultManager.resolveOrHydratePhotos(PhotoEntityType.DAILY_ARTIC, a.id, incoming)
            a.copy(photoUrl = resolved.firstOrNull(), photoUrls = resolved)
        }
        val hydratedBacklogs = bundle.backlogs.map { bl ->
            val incoming = bl.photoUrls.ifEmpty { listOfNotNull(bl.photoUrl) }
            val resolved = photoVaultManager.resolveOrHydratePhotos(PhotoEntityType.BACKLOG, bl.id, incoming)
            bl.copy(photoUrl = resolved.firstOrNull(), photoUrls = resolved)
        }
        val hydratedActivities = bundle.activities.map { act ->
            val incoming = act.photoUrls.ifEmpty { listOfNotNull(act.photoUrl) }
            val resolved = photoVaultManager.resolveOrHydratePhotos(PhotoEntityType.ACTIVITIES, act.id, incoming)
            act.copy(photoUrl = resolved.firstOrNull(), photoUrls = resolved)
        }
        val hydratedMols = bundle.molList.map { mol ->
            val incoming = mol.photoUrls.ifEmpty { listOfNotNull(mol.photoUrl) }
            val resolved = photoVaultManager.resolveOrHydratePhotos(PhotoEntityType.MOL, mol.id, incoming)
            mol.copy(photoUrl = resolved.firstOrNull(), photoUrls = resolved)
        }
        val hydratedBus = bundle.busList.map { bus ->
            val incoming = bus.photoUrls.ifEmpty { listOfNotNull(bus.photoUrl) }
            val resolved = photoVaultManager.resolveOrHydratePhotos(PhotoEntityType.BUS, bus.id, incoming)
            bus.copy(photoUrl = resolved.firstOrNull(), photoUrls = resolved)
        }
        val hydratedMidlife = bundle.midlifeList.map { ml ->
            val incoming = ml.photoUrls.ifEmpty { listOfNotNull(ml.photoUrl) }
            val resolved = photoVaultManager.resolveOrHydratePhotos(PhotoEntityType.MIDLIFE, ml.id, incoming)
            ml.copy(photoUrl = resolved.firstOrNull(), photoUrls = resolved)
        }

        codeUnitDao.deleteAll(); codeUnitDao.upsertAll(hydratedUnits.map { CodeUnitEntity.fromDomain(it) })
        bapDao.deleteAll(); bapDao.upsertAll(hydratedBap.map { BAPEntity.fromDomain(it) })
        dailyRigidDao.deleteAll(); dailyRigidDao.upsertAll(hydratedRigid.map { DailyCheckRigidEntity.fromDomain(it) })
        dailyArticDao.deleteAll(); dailyArticDao.upsertAll(hydratedArtic.map { DailyCheckArticEntity.fromDomain(it) })
        backlogDao.deleteAll(); backlogDao.upsertAll(hydratedBacklogs.map { BacklogEntity.fromDomain(it) })
        midlifeDao.deleteAll(); midlifeDao.upsertAll(hydratedMidlife.map { MidlifeEntity.fromDomain(it) })
        activityDao.deleteAll(); activityDao.upsertAll(hydratedActivities.map { ActivityEntity.fromDomain(it) })
        molDao.deleteAll(); molDao.upsertAll(hydratedMols.map { MOLEntity.fromDomain(it) })
        busDao.deleteAll(); busDao.upsertAll(hydratedBus.map { BUSEntity.fromDomain(it) })
    }

    suspend fun clearAllOperationalData() {
        codeUnitDao.deleteAll()
        bapDao.deleteAll()
        dailyRigidDao.deleteAll()
        dailyArticDao.deleteAll()
        backlogDao.deleteAll()
        midlifeDao.deleteAll()
        activityDao.deleteAll()
        molDao.deleteAll()
        busDao.deleteAll()
        photoVaultManager.clearAllVault()
    }
}
