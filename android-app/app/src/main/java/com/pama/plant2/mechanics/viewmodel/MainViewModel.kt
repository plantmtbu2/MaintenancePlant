package com.pama.plant2.mechanics.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pama.plant2.mechanics.data.local.prefs.SecureSessionManager
import com.pama.plant2.mechanics.data.local.prefs.SettingsDataStore
import com.pama.plant2.mechanics.data.local.vault.PhotoVaultManager
import com.pama.plant2.mechanics.data.remote.SheetConnectionStatus
import com.pama.plant2.mechanics.data.repository.MaintenanceRepository
import com.pama.plant2.mechanics.data.repository.SyncCoordinator
import com.pama.plant2.mechanics.data.util.NativePdfReportGenerator
import com.pama.plant2.mechanics.data.util.ReportEntityKind
import com.pama.plant2.mechanics.data.util.ShareHelper
import com.pama.plant2.mechanics.data.util.XlsxExporter
import com.pama.plant2.mechanics.domain.model.ActiveTab
import com.pama.plant2.mechanics.domain.model.ActivityLogActionType
import com.pama.plant2.mechanics.domain.model.AddActivityItem
import com.pama.plant2.mechanics.domain.model.AppSettings
import com.pama.plant2.mechanics.domain.model.BAPRecord
import com.pama.plant2.mechanics.domain.model.BUSReportRecord
import com.pama.plant2.mechanics.domain.model.BacklogItem
import com.pama.plant2.mechanics.domain.model.CodeUnit
import com.pama.plant2.mechanics.domain.model.DailyCheckArtic
import com.pama.plant2.mechanics.domain.model.DailyCheckRigid
import com.pama.plant2.mechanics.domain.model.GoogleSheetsConfig
import com.pama.plant2.mechanics.domain.model.InspectionPlanEntry
import com.pama.plant2.mechanics.domain.model.InspectionPlanModule
import com.pama.plant2.mechanics.domain.model.MOLRecord
import com.pama.plant2.mechanics.domain.model.MidlifeItem
import com.pama.plant2.mechanics.domain.model.PhotoEntityType
import com.pama.plant2.mechanics.domain.model.SavedWhatsAppGroup
import com.pama.plant2.mechanics.domain.model.ScreenLayoutMode
import com.pama.plant2.mechanics.domain.model.SyncStatus
import com.pama.plant2.mechanics.domain.model.UserActivityLog
import com.pama.plant2.mechanics.domain.model.UserRole
import com.pama.plant2.mechanics.domain.usecase.DateTimeAndFilterUseCases
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

data class ToastMessage(
    val id: Long = System.currentTimeMillis(),
    val text: String,
    val isError: Boolean = false
)

@HiltViewModel
class MainViewModel @Inject constructor(
    private val repository: MaintenanceRepository,
    private val syncCoordinator: SyncCoordinator,
    private val settingsDataStore: SettingsDataStore,
    private val sessionManager: SecureSessionManager,
    private val photoVaultManager: PhotoVaultManager,
    private val pdfGenerator: NativePdfReportGenerator,
    private val xlsxExporter: XlsxExporter,
    private val shareHelper: ShareHelper
) : ViewModel() {

    val codeUnits: StateFlow<List<CodeUnit>> = repository.codeUnitsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val bapList: StateFlow<List<BAPRecord>> = repository.bapFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val dailyRigidList: StateFlow<List<DailyCheckRigid>> = repository.dailyRigidFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val dailyArticList: StateFlow<List<DailyCheckArtic>> = repository.dailyArticFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val backlogs: StateFlow<List<BacklogItem>> = repository.backlogsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val midlifeList: StateFlow<List<MidlifeItem>> = repository.midlifeFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val activities: StateFlow<List<AddActivityItem>> = repository.activitiesFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val molList: StateFlow<List<MOLRecord>> = repository.molFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val busList: StateFlow<List<BUSReportRecord>> = repository.busFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val inspectionPlans: StateFlow<List<InspectionPlanEntry>> = repository.inspectionPlansFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val activityLogs: StateFlow<List<UserActivityLog>> = repository.activityLogsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val whatsAppGroups: StateFlow<List<SavedWhatsAppGroup>> = repository.whatsAppGroupsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val appSettings: StateFlow<AppSettings> = settingsDataStore.appSettingsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, AppSettings())
    val isDarkTheme: StateFlow<Boolean> = settingsDataStore.isDarkThemeFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, true)
    val screenLayoutMode: StateFlow<ScreenLayoutMode> = settingsDataStore.screenLayoutModeFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, ScreenLayoutMode.AUTO)
    val groupLeaderName: StateFlow<String> = settingsDataStore.groupLeaderNameFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, "Group Leader")
    val groupLeaderPhone: StateFlow<String> = settingsDataStore.groupLeaderPhoneFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, "")
    val selectedWaGroupId: StateFlow<String> = settingsDataStore.selectedWaGroupIdFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, "")

    val sheetsConfig: StateFlow<GoogleSheetsConfig> = sessionManager.sheetsConfig
    val syncStatus: StateFlow<SyncStatus> = syncCoordinator.syncStatus
    val lastSyncMessage: StateFlow<String?> = syncCoordinator.lastSyncMessage

    private val _activeTab = MutableStateFlow(ActiveTab.DASHBOARD)
    val activeTab: StateFlow<ActiveTab> = _activeTab.asStateFlow()

    private val _selectedDate = MutableStateFlow(DateTimeAndFilterUseCases.todayIso())
    val selectedDate: StateFlow<String> = _selectedDate.asStateFlow()

    private val _globalSearchQuery = MutableStateFlow("")
    val globalSearchQuery: StateFlow<String> = _globalSearchQuery.asStateFlow()

    private val _toast = MutableStateFlow<ToastMessage?>(null)
    val toast: StateFlow<ToastMessage?> = _toast.asStateFlow()

    init {
        syncCoordinator.schedulePeriodicBackgroundSync()
        viewModelScope.launch {
            val s = settingsDataStore.getSettings()
            val landing = s.system.defaultLandingTab
            val user = sessionManager.currentUser.value
            val isAccessible = when {
                user?.role == UserRole.ADMIN -> true
                landing == ActiveTab.SETTINGS -> false
                landing == ActiveTab.DASHBOARD -> true
                landing == ActiveTab.UNITS -> s.moduleAccess.userCanViewUnits
                else -> s.moduleAccess.enabledModules.contains(landing.key) &&
                    s.moduleAccess.userAllowedModules.contains(landing.key)
            }
            if (isAccessible && _activeTab.value == ActiveTab.DASHBOARD && landing != ActiveTab.DASHBOARD) {
                _activeTab.value = landing
            }
            if (s.system.autoSyncOnStartup) {
                syncCoordinator.pullAllNow(forceReplace = false)
            }
            syncCoordinator.startPeriodicPolling(s.system.autoSyncIntervalSec)
        }
    }

    fun showToast(text: String, isError: Boolean = false) {
        _toast.value = ToastMessage(System.currentTimeMillis(), text, isError)
    }

    fun dismissToast() {
        _toast.value = null
    }

    fun selectTab(tab: ActiveTab) {
        _activeTab.value = tab
    }

    fun setSelectedDate(isoDate: String) {
        _selectedDate.value = DateTimeAndFilterUseCases.formatDateForInput(isoDate)
    }

    fun setGlobalSearchQuery(q: String) {
        _globalSearchQuery.value = q
    }

    fun setFormModalOpen(isOpen: Boolean) {
        syncCoordinator.setFormModalOpen(isOpen)
    }

    fun toggleTheme() {
        viewModelScope.launch {
            settingsDataStore.setDarkTheme(!isDarkTheme.value)
        }
    }

    fun setScreenLayoutMode(mode: ScreenLayoutMode) {
        viewModelScope.launch {
            settingsDataStore.setScreenLayoutMode(mode)
        }
    }

    fun saveSettings(next: AppSettings) {
        viewModelScope.launch {
            settingsDataStore.saveSettings(next)
            syncCoordinator.startPeriodicPolling(next.system.autoSyncIntervalSec)
            repository.appendActivityLog(
                user = sessionManager.currentUser.value,
                actionType = ActivityLogActionType.SETTINGS,
                module = "SETTINGS",
                description = "Menyimpan konfigurasi sistem & RBAC"
            )
            showToast("Pengaturan berhasil disimpan")
        }
    }

    fun resetSettings() {
        viewModelScope.launch {
            val def = settingsDataStore.resetSettings()
            syncCoordinator.startPeriodicPolling(def.system.autoSyncIntervalSec)
            showToast("Pengaturan dikembalikan ke standar pabrik")
        }
    }

    fun canUserPerform(action: String, tab: ActiveTab = activeTab.value): Boolean {
        val user = sessionManager.currentUser.value ?: return false
        if (user.role == UserRole.ADMIN) return true
        val cfg = appSettings.value.moduleAccess
        if (tab == ActiveTab.SETTINGS) return false
        if (tab == ActiveTab.UNITS) {
            return when (action) {
                "view" -> cfg.userCanViewUnits
                "create", "edit", "delete" -> cfg.userCanManageUnits
                else -> true
            }
        }
        return when (action) {
            "create" -> cfg.userCanCreate
            "edit" -> cfg.userCanEdit
            "delete" -> cfg.userCanDelete
            "export" -> cfg.userCanExport
            "sync" -> cfg.userCanSync
            else -> true
        }
    }

    // ---- Photo Processing ----

    suspend fun processPickedPhotoUris(
        entityType: PhotoEntityType,
        recordId: String,
        uris: List<Uri>,
        existingCount: Int
    ): List<String> {
        val settings = settingsDataStore.getSettings().system
        val maxAllowed = (settings.maxPhotoUpload - existingCount).coerceAtLeast(0)
        if (maxAllowed == 0 || uris.isEmpty()) return emptyList()
        val added = mutableListOf<String>()
        for (uri in uris.take(maxAllowed)) {
            val savedPath = photoVaultManager.saveCompressedPhotoFromUri(
                entityType = entityType,
                recordId = recordId,
                sourceUri = uri,
                maxDimensionPx = settings.imageMaxDimensionPx,
                quality = settings.imageCompressionQuality
            )
            if (!savedPath.isNullOrBlank()) added.add(savedPath)
        }
        return added
    }

    // ---- CRUD Operations ----

    fun saveCodeUnit(unit: CodeUnit, isEdit: Boolean) {
        viewModelScope.launch {
            repository.upsertCodeUnit(unit)
            repository.appendActivityLog(
                user = sessionManager.currentUser.value,
                actionType = if (isEdit) ActivityLogActionType.UPDATE else ActivityLogActionType.CREATE,
                module = "CODE_UNIT",
                description = "${if (isEdit) "Edit" else "Tambah"} unit ${unit.codeUnit} (${unit.statusUnit.label})"
            )
            syncCoordinator.scheduleDebouncedPush()
            showToast("Unit ${unit.codeUnit} berhasil disimpan")
        }
    }

    fun deleteCodeUnit(unit: CodeUnit) {
        viewModelScope.launch {
            repository.deleteCodeUnit(unit.id, unit.codeUnit, cascade = true)
            repository.appendActivityLog(
                user = sessionManager.currentUser.value,
                actionType = ActivityLogActionType.DELETE,
                module = "CODE_UNIT",
                description = "Hapus unit ${unit.codeUnit} beserta data terkait"
            )
            syncCoordinator.scheduleDebouncedPush()
            showToast("Unit ${unit.codeUnit} dihapus")
        }
    }

    fun saveBap(bap: BAPRecord, isEdit: Boolean) {
        viewModelScope.launch {
            repository.upsertBap(bap)
            repository.appendActivityLog(
                user = sessionManager.currentUser.value,
                actionType = if (isEdit) ActivityLogActionType.UPDATE else ActivityLogActionType.CREATE,
                module = "BAP",
                description = "${if (isEdit) "Edit" else "Tambah"} BAP ${bap.codeUnit} (${bap.id})"
            )
            syncCoordinator.scheduleDebouncedPush()
            showToast("BAP ${bap.codeUnit} disimpan")
        }
    }

    fun deleteBap(bap: BAPRecord) {
        viewModelScope.launch {
            repository.deleteBap(bap.id)
            repository.appendActivityLog(
                user = sessionManager.currentUser.value,
                actionType = ActivityLogActionType.DELETE,
                module = "BAP",
                description = "Hapus BAP ${bap.codeUnit} (${bap.id})"
            )
            syncCoordinator.scheduleDebouncedPush()
            showToast("BAP ${bap.id} dihapus")
        }
    }

    fun saveDailyRigid(item: DailyCheckRigid, isEdit: Boolean) {
        viewModelScope.launch {
            repository.upsertDailyRigid(item)
            repository.appendActivityLog(
                user = sessionManager.currentUser.value,
                actionType = if (isEdit) ActivityLogActionType.UPDATE else ActivityLogActionType.CREATE,
                module = item.qaType.key,
                description = "${if (isEdit) "Edit" else "Tambah"} inspeksi Rigid ${item.codeUnit} (${item.tanggal})"
            )
            syncCoordinator.scheduleDebouncedPush()
            showToast("Inspeksi Rigid ${item.codeUnit} disimpan")
        }
    }

    fun deleteDailyRigid(item: DailyCheckRigid) {
        viewModelScope.launch {
            repository.deleteDailyRigid(item.id)
            repository.appendActivityLog(
                user = sessionManager.currentUser.value,
                actionType = ActivityLogActionType.DELETE,
                module = item.qaType.key,
                description = "Hapus inspeksi Rigid ${item.codeUnit} (${item.id})"
            )
            syncCoordinator.scheduleDebouncedPush()
            showToast("Inspeksi Rigid ${item.codeUnit} dihapus")
        }
    }

    fun saveDailyArtic(item: DailyCheckArtic, isEdit: Boolean) {
        viewModelScope.launch {
            repository.upsertDailyArtic(item)
            repository.appendActivityLog(
                user = sessionManager.currentUser.value,
                actionType = if (isEdit) ActivityLogActionType.UPDATE else ActivityLogActionType.CREATE,
                module = item.qaType.key,
                description = "${if (isEdit) "Edit" else "Tambah"} inspeksi Artic ${item.codeUnit} (${item.tanggal})"
            )
            syncCoordinator.scheduleDebouncedPush()
            showToast("Inspeksi Artic ${item.codeUnit} disimpan")
        }
    }

    fun deleteDailyArtic(item: DailyCheckArtic) {
        viewModelScope.launch {
            repository.deleteDailyArtic(item.id)
            repository.appendActivityLog(
                user = sessionManager.currentUser.value,
                actionType = ActivityLogActionType.DELETE,
                module = item.qaType.key,
                description = "Hapus inspeksi Artic ${item.codeUnit} (${item.id})"
            )
            syncCoordinator.scheduleDebouncedPush()
            showToast("Inspeksi Artic ${item.codeUnit} dihapus")
        }
    }

    fun saveBacklog(item: BacklogItem, isEdit: Boolean) {
        viewModelScope.launch {
            repository.upsertBacklog(item)
            repository.appendActivityLog(
                user = sessionManager.currentUser.value,
                actionType = if (isEdit) ActivityLogActionType.UPDATE else ActivityLogActionType.CREATE,
                module = "BACKLOG",
                description = "${if (isEdit) "Edit" else "Tambah"} Backlog ${item.codeUnit} (${item.status.label})"
            )
            syncCoordinator.scheduleDebouncedPush()
            showToast("Backlog ${item.codeUnit} disimpan")
        }
    }

    fun deleteBacklog(item: BacklogItem) {
        viewModelScope.launch {
            repository.deleteBacklog(item.id)
            repository.appendActivityLog(
                user = sessionManager.currentUser.value,
                actionType = ActivityLogActionType.DELETE,
                module = "BACKLOG",
                description = "Hapus Backlog ${item.codeUnit} (${item.id})"
            )
            syncCoordinator.scheduleDebouncedPush()
            showToast("Backlog ${item.id} dihapus")
        }
    }

    fun saveMidlife(item: MidlifeItem, isEdit: Boolean) {
        viewModelScope.launch {
            repository.upsertMidlife(item)
            repository.appendActivityLog(
                user = sessionManager.currentUser.value,
                actionType = if (isEdit) ActivityLogActionType.UPDATE else ActivityLogActionType.CREATE,
                module = "MIDLIFE",
                description = "${if (isEdit) "Edit" else "Tambah"} Midlife ${item.codeUnit} (${item.status.label})"
            )
            syncCoordinator.scheduleDebouncedPush()
            showToast("Midlife ${item.codeUnit} disimpan")
        }
    }

    fun deleteMidlife(item: MidlifeItem) {
        viewModelScope.launch {
            repository.deleteMidlife(item.id)
            repository.appendActivityLog(
                user = sessionManager.currentUser.value,
                actionType = ActivityLogActionType.DELETE,
                module = "MIDLIFE",
                description = "Hapus Midlife ${item.codeUnit} (${item.id})"
            )
            syncCoordinator.scheduleDebouncedPush()
            showToast("Midlife ${item.id} dihapus")
        }
    }

    fun saveActivity(item: AddActivityItem, isEdit: Boolean) {
        viewModelScope.launch {
            repository.upsertActivity(item)
            repository.appendActivityLog(
                user = sessionManager.currentUser.value,
                actionType = if (isEdit) ActivityLogActionType.UPDATE else ActivityLogActionType.CREATE,
                module = "ACTIVITIES",
                description = "${if (isEdit) "Edit" else "Tambah"} Aktivitas ${item.codeUnit} (${item.status.key})"
            )
            syncCoordinator.scheduleDebouncedPush()
            showToast("Aktivitas ${item.codeUnit} disimpan")
        }
    }

    fun deleteActivity(item: AddActivityItem) {
        viewModelScope.launch {
            repository.deleteActivity(item.id)
            repository.appendActivityLog(
                user = sessionManager.currentUser.value,
                actionType = ActivityLogActionType.DELETE,
                module = "ACTIVITIES",
                description = "Hapus Aktivitas ${item.codeUnit} (${item.id})"
            )
            syncCoordinator.scheduleDebouncedPush()
            showToast("Aktivitas ${item.id} dihapus")
        }
    }

    fun saveMol(item: MOLRecord, isEdit: Boolean) {
        viewModelScope.launch {
            repository.upsertMol(item)
            repository.appendActivityLog(
                user = sessionManager.currentUser.value,
                actionType = if (isEdit) ActivityLogActionType.UPDATE else ActivityLogActionType.CREATE,
                module = "MOL",
                description = "${if (isEdit) "Edit" else "Tambah"} MOL ${item.cn} (${item.notifMo})"
            )
            syncCoordinator.scheduleDebouncedPush()
            showToast("MOL ${item.cn} disimpan")
        }
    }

    fun deleteMol(item: MOLRecord) {
        viewModelScope.launch {
            repository.deleteMol(item.id)
            repository.appendActivityLog(
                user = sessionManager.currentUser.value,
                actionType = ActivityLogActionType.DELETE,
                module = "MOL",
                description = "Hapus MOL ${item.cn} (${item.id})"
            )
            syncCoordinator.scheduleDebouncedPush()
            showToast("MOL ${item.id} dihapus")
        }
    }

    fun saveBus(item: BUSReportRecord, isEdit: Boolean) {
        viewModelScope.launch {
            repository.upsertBus(item)
            repository.appendActivityLog(
                user = sessionManager.currentUser.value,
                actionType = if (isEdit) ActivityLogActionType.UPDATE else ActivityLogActionType.CREATE,
                module = "BUS",
                description = "${if (isEdit) "Edit" else "Tambah"} BUS ${item.codeUnit} (${item.majorComponentCode})"
            )
            syncCoordinator.scheduleDebouncedPush()
            showToast("Laporan BUS ${item.codeUnit} disimpan")
        }
    }

    fun deleteBus(item: BUSReportRecord) {
        viewModelScope.launch {
            repository.deleteBus(item.id)
            repository.appendActivityLog(
                user = sessionManager.currentUser.value,
                actionType = ActivityLogActionType.DELETE,
                module = "BUS",
                description = "Hapus BUS ${item.codeUnit} (${item.id})"
            )
            syncCoordinator.scheduleDebouncedPush()
            showToast("Laporan BUS ${item.id} dihapus")
        }
    }

    // ---- Inspection Plans & Activity Logs & WA Groups ----

    fun saveInspectionPlan(date: String, module: InspectionPlanModule, unitCodes: List<String>) {
        viewModelScope.launch {
            repository.saveInspectionPlan(date, module, unitCodes)
            repository.appendActivityLog(
                user = sessionManager.currentUser.value,
                actionType = ActivityLogActionType.PLAN_UPDATE,
                module = module.key,
                description = "Update Plan ${module.label} tgl $date (${unitCodes.size} unit)"
            )
            showToast("Plan ${module.label} ($date) disimpan")
        }
    }

    fun deleteActivityLogsByIds(ids: List<String>) {
        viewModelScope.launch {
            repository.deleteActivityLogsByIds(ids)
            showToast("${ids.size} log aktivitas dihapus")
        }
    }

    fun deleteActivityLogsBySessions(sessionIds: List<String>) {
        viewModelScope.launch {
            repository.deleteActivityLogsBySessions(sessionIds)
            showToast("${sessionIds.size} sesi log dihapus")
        }
    }

    fun clearAllActivityLogs() {
        viewModelScope.launch {
            repository.clearAllActivityLogs()
            showToast("Seluruh log aktivitas dibersihkan")
        }
    }

    fun saveWhatsAppGroup(group: SavedWhatsAppGroup) {
        viewModelScope.launch {
            repository.saveWhatsAppGroup(group)
            settingsDataStore.setSelectedWaGroupId(group.id)
            showToast("Group WA \"${group.name}\" disimpan")
        }
    }

    fun deleteWhatsAppGroup(id: String) {
        viewModelScope.launch {
            repository.deleteWhatsAppGroup(id)
            showToast("Group WA dihapus")
        }
    }

    fun selectWhatsAppGroup(id: String) {
        viewModelScope.launch { settingsDataStore.setSelectedWaGroupId(id) }
    }

    fun saveGroupLeaderContact(name: String, phone: String) {
        viewModelScope.launch { settingsDataStore.saveGroupLeaderContact(name, phone) }
    }

    // ---- Sync & Google Sheets ----

    fun pullFromSheets() {
        viewModelScope.launch {
            val res = syncCoordinator.pullAllNow(forceReplace = true)
            res.onSuccess { count ->
                repository.appendActivityLog(
                    user = sessionManager.currentUser.value,
                    actionType = ActivityLogActionType.SYNC_PULL,
                    module = "GOOGLE_SHEETS",
                    description = "Pull dari Google Sheets ($count baris)"
                )
                showToast("Berhasil menarik $count data dari Google Sheets")
            }.onFailure { err ->
                showToast(err.message ?: "Gagal menarik data Google Sheets", isError = true)
            }
        }
    }

    fun pushToSheets() {
        viewModelScope.launch {
            val res = syncCoordinator.pushAllNow()
            res.onSuccess {
                repository.appendActivityLog(
                    user = sessionManager.currentUser.value,
                    actionType = ActivityLogActionType.SYNC_PUSH,
                    module = "GOOGLE_SHEETS",
                    description = "Push seluruh data lokal ke Google Sheets"
                )
                showToast("Data berhasil dikirim ke Google Sheets")
            }.onFailure { err ->
                showToast(err.message ?: "Gagal mengirim data ke Google Sheets", isError = true)
            }
        }
    }

    suspend fun testSheetConnection(
        overrideSheetId: String? = null,
        overrideWebAppUrl: String? = null,
        overrideSheetName: String? = null
    ): SheetConnectionStatus = syncCoordinator.testConnection(overrideSheetId, overrideWebAppUrl, overrideSheetName)

    fun updateSheetsConfig(config: GoogleSheetsConfig) {
        sessionManager.saveSheetsConfig(config.copy(isDefault = false))
        showToast("Konfigurasi Google Sheets diperbarui")
    }

    fun resetSheetsConfig() {
        sessionManager.resetSheetsConfig()
        showToast("Konfigurasi Google Sheets di-reset ke default Plant 2")
    }

    // ---- Export, PDF, Backup & Share ----

    fun exportLogsToExcelAndShare(context: Context, logs: List<UserActivityLog>) {
        viewModelScope.launch {
            runCatching {
                val file = xlsxExporter.exportActivityLogsToXlsx(logs)
                shareHelper.shareFile(
                    activityContext = context,
                    file = file,
                    mimeType = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                    chooserTitle = "Ekspor Log Aktivitas (.xlsx)"
                )
            }.onFailure { err ->
                showToast("Gagal mengekspor Excel: ${err.message}", isError = true)
            }
        }
    }

    suspend fun generateReportPdf(
        kind: ReportEntityKind,
        data: Any,
        linkedBacklogs: List<BacklogItem> = emptyList(),
        linkedActivities: List<AddActivityItem> = emptyList(),
        linkedMidlife: List<MidlifeItem> = emptyList()
    ): File {
        val settings = settingsDataStore.getSettings()
        val file = pdfGenerator.generatePdf(kind, data, settings, linkedBacklogs, linkedActivities, linkedMidlife)
        repository.appendActivityLog(
            user = sessionManager.currentUser.value,
            actionType = ActivityLogActionType.EXPORT_PDF,
            module = kind.name,
            description = "Cetak/Ekspor PDF laporan ${kind.name}"
        )
        return file
    }

    fun printPdfFile(activityContext: Context, pdfFile: File, jobName: String) {
        pdfGenerator.launchSystemPrint(activityContext, pdfFile, jobName)
    }

    fun shareToWhatsAppDirect(
        activityContext: Context,
        text: String,
        phone: String = "",
        photoPaths: List<String> = emptyList(),
        moduleLabel: String = "REPORT"
    ) {
        shareHelper.shareTextAndPhotosToWhatsApp(activityContext, text, phone, photoPaths)
        viewModelScope.launch {
            repository.appendActivityLog(
                user = sessionManager.currentUser.value,
                actionType = ActivityLogActionType.EXPORT_WA,
                module = moduleLabel,
                description = "Kirim laporan $moduleLabel via WhatsApp"
            )
        }
    }

    fun sharePdfFile(activityContext: Context, pdfFile: File, caption: String, preferWhatsApp: Boolean) {
        shareHelper.shareFile(
            activityContext = activityContext,
            file = pdfFile,
            mimeType = "application/pdf",
            captionText = caption,
            preferWhatsApp = preferWhatsApp,
            chooserTitle = "Bagikan PDF Laporan"
        )
    }

    fun openWhatsAppGroup(activityContext: Context, inviteLink: String, textToCopy: String) {
        shareHelper.openWhatsAppGroupInvite(activityContext, inviteLink, textToCopy)
    }

    fun openExternalUrl(activityContext: Context, url: String) {
        shareHelper.openExternalUrl(activityContext, url)
    }

    fun copyText(label: String, text: String) {
        shareHelper.copyToClipboard(label, text)
        showToast("Teks disalin ke clipboard")
    }

    fun savePhotoToGallery(path: String, name: String) {
        val ok = shareHelper.saveImageToGallery(path, name)
        showToast(if (ok) "Foto disimpan ke Galeri Pictures/Plant2MTBU" else "Gagal menyimpan foto", isError = !ok)
    }

    fun exportFullBackup(activityContext: Context) {
        viewModelScope.launch {
            runCatching {
                val jsonText = repository.exportBackupJson()
                val dir = File(activityContext.cacheDir, "reports").apply { if (!exists()) mkdirs() }
                val file = File(dir, "Plant2_Backup_${DateTimeAndFilterUseCases.todayIso()}.json")
                file.writeText(jsonText)
                shareHelper.shareFile(
                    activityContext = activityContext,
                    file = file,
                    mimeType = "application/json",
                    chooserTitle = "Simpan / Bagikan File Backup JSON"
                )
            }.onFailure {
                showToast("Gagal membuat file backup JSON", isError = true)
            }
        }
    }

    fun restoreBackupFromUri(activityContext: Context, uri: Uri) {
        viewModelScope.launch {
            runCatching {
                val raw = activityContext.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                    ?: error("File tidak dapat dibaca")
                repository.restoreBackupJson(raw)
                syncCoordinator.scheduleDebouncedPush()
                showToast("Backup JSON berhasil dipulihkan ke database lokal")
            }.onFailure { err ->
                showToast("Gagal memulihkan backup: ${err.message}", isError = true)
            }
        }
    }

    fun clearAllLocalData() {
        viewModelScope.launch {
            repository.clearAllOperationalData()
            showToast("Seluruh data operasional lokal telah dibersihkan")
        }
    }
}
