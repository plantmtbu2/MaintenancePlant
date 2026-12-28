package com.pama.plant2.mechanics.domain.model

import com.pama.plant2.mechanics.domain.constants.ChecklistsCatalog
import kotlinx.serialization.Serializable

@Serializable
data class InspectionPlanEntry(
    val id: String,
    val date: String,
    val module: InspectionPlanModule,
    val plannedUnitCodes: List<String>,
    val updatedAt: String
)

@Serializable
data class AuthUser(
    val role: UserRole,
    val username: String,
    val displayName: String,
    val loginTime: String,
    val sessionId: String
)

@Serializable
data class UserActivityLog(
    val id: String,
    val userName: String,
    val role: UserRole,
    val sessionId: String,
    val actionType: ActivityLogActionType,
    val module: String,
    val description: String,
    val tanggal: String,
    val jam: String,
    val timestamp: String
)

@Serializable
data class GoogleSheetsConfig(
    val spreadsheetId: String,
    val spreadsheetUrl: String,
    val spreadsheetName: String,
    val lastSyncedAt: String? = null,
    val webAppUrl: String? = null,
    val isDefault: Boolean = true
)

@Serializable
data class SavedWhatsAppGroup(
    val id: String,
    val name: String,
    val inviteUrl: String = "",
    val notes: String = ""
)

@Serializable
data class ModuleAccessConfig(
    val enabledModules: List<String> = listOf(
        ActiveTab.DAILY_RIGID.key,
        ActiveTab.DAILY_ARTIC.key,
        ActiveTab.QA1_RIGID.key,
        ActiveTab.QA7_RIGID.key,
        ActiveTab.QA1_ARTIC.key,
        ActiveTab.QA7_ARTIC.key,
        ActiveTab.BAP.key,
        ActiveTab.BACKLOG.key,
        ActiveTab.MIDLIFE.key,
        ActiveTab.ACTIVITIES.key,
        ActiveTab.MOL.key,
        ActiveTab.BUS.key
    ),
    val userAllowedModules: List<String> = listOf(
        ActiveTab.DAILY_RIGID.key,
        ActiveTab.DAILY_ARTIC.key,
        ActiveTab.QA1_RIGID.key,
        ActiveTab.QA7_RIGID.key,
        ActiveTab.QA1_ARTIC.key,
        ActiveTab.QA7_ARTIC.key,
        ActiveTab.BAP.key,
        ActiveTab.BACKLOG.key,
        ActiveTab.MIDLIFE.key,
        ActiveTab.ACTIVITIES.key,
        ActiveTab.MOL.key,
        ActiveTab.BUS.key
    ),
    val userCanCreate: Boolean = true,
    val userCanEdit: Boolean = true,
    val userCanDelete: Boolean = false,
    val userCanExport: Boolean = true,
    val userCanSync: Boolean = true,
    val userCanViewUnits: Boolean = true,
    val userCanManageUnits: Boolean = false
)

@Serializable
data class UnitSettingsConfig(
    val rigidPrefixes: List<String> = listOf("DT", "RD"),
    val articPrefixes: List<String> = listOf("AD", "MG", "AT"),
    val defaultLocations: List<String> = listOf("PIT Barat", "PIT Timur", "Disposal 2", "Workshop Main", "Hauling Road")
)

@Serializable
data class InspectionSettingsConfig(
    val defaultValidatorName: String = " ",
    val defaultStartTime: String = "07:00",
    val requireValidator: Boolean = true,
    val autoCalculateDuration: Boolean = true,
    val rigidChecklist: List<ChecklistDefinition> = ChecklistsCatalog.DEFAULT_RIGID_CHECKLIST,
    val articChecklist: List<ChecklistDefinition> = ChecklistsCatalog.DEFAULT_ARTIC_CHECKLIST
)

@Serializable
data class OperationalSettingsConfig(
    val defaultBapStatus: BapStatus = BapStatus.OPEN,
    val defaultBacklogStatus: BacklogStatus = BacklogStatus.WAITING_PART,
    val defaultMidlifeStatus: MidlifeStatus = MidlifeStatus.OPEN,
    val defaultActivityStatus: ActivityStatus = ActivityStatus.DONE,
    val defaultUnitStatus: UnitStatus = UnitStatus.READY,
    val enableAutoBcsPrefix: Boolean = true,
    val backlogAutoPrefixText: String = "BCS",
    val requireBapMo: Boolean = false
)

@Serializable
data class ReportSettingsConfig(
    val companyName: String = "PLANT 2 MTBU",
    val siteName: String = "DISTRIK MTBU - PLANT 2",
    val showCompanyLogoInPdf: Boolean = true,
    val showCompanyNameInPdf: Boolean = true,
    val footerDisclaimer: String = "Dokumen dicetak otomatis melalui sistem Aplikasi Plant 2 - MTBU",
    val pdfReportSubtitle: String = "PLANT 2 • SITE MTBU • HEAVY EQUIPMENT MAINTENANCE SYSTEM",
    val whatsappHeaderNote: String = "",
    val whatsappFooterSignature: String = "",
    val defaultWaHeaderEmoji: Boolean = true,
    val includePhotosInWaText: Boolean = false
)

@Serializable
data class DashboardSettingsConfig(
    val defaultPeriod: String = "HARIAN",
    val targetDailyCoveragePct: Int = 100
)

@Serializable
data class SystemSettingsConfig(
    val appFont: AppFontFamily = AppFontFamily.INTER,
    val baseFontSizePx: Int = 14,
    val applyFontGlobally: Boolean = true,
    val autoSyncIntervalSec: Int = 30,
    val autoSyncOnStartup: Boolean = true,
    val maxPhotoUpload: Int = 10,
    val imageCompressionQuality: Double = 0.72,
    val imageMaxDimensionPx: Int = 768,
    val defaultLandingTab: ActiveTab = ActiveTab.DAILY_RIGID
)

@Serializable
data class AppSettings(
    val moduleAccess: ModuleAccessConfig = ModuleAccessConfig(),
    val unit: UnitSettingsConfig = UnitSettingsConfig(),
    val inspection: InspectionSettingsConfig = InspectionSettingsConfig(),
    val operational: OperationalSettingsConfig = OperationalSettingsConfig(),
    val report: ReportSettingsConfig = ReportSettingsConfig(),
    val dashboard: DashboardSettingsConfig = DashboardSettingsConfig(),
    val system: SystemSettingsConfig = SystemSettingsConfig(),
    val updatedAt: String = ""
)

@Serializable
data class AchievementSummary(
    val periodLabel: String,
    val planCount: Int,
    val doneCount: Int,
    val extraCount: Int,
    val achievementPercent: Double
)

@Serializable
data class PhotoVaultEntry(
    val id: String,
    val entityType: PhotoEntityType,
    val recordId: String,
    val localPaths: List<String>,
    val isCleared: Boolean = false,
    val updatedAt: Long
)
