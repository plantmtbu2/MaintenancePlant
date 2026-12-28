package com.pama.plant2.mechanics.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.pama.plant2.mechanics.data.util.ReportEntityKind
import com.pama.plant2.mechanics.domain.model.ActiveTab
import com.pama.plant2.mechanics.domain.model.AddActivityItem
import com.pama.plant2.mechanics.domain.model.BAPRecord
import com.pama.plant2.mechanics.domain.model.BUSReportRecord
import com.pama.plant2.mechanics.domain.model.BacklogItem
import com.pama.plant2.mechanics.domain.model.BacklogSource
import com.pama.plant2.mechanics.domain.model.CodeUnit
import com.pama.plant2.mechanics.domain.model.DailyCheckArtic
import com.pama.plant2.mechanics.domain.model.DailyCheckRigid
import com.pama.plant2.mechanics.domain.model.InspectionPlanModule
import com.pama.plant2.mechanics.domain.model.MOLRecord
import com.pama.plant2.mechanics.domain.model.MidlifeItem
import com.pama.plant2.mechanics.domain.model.QAType
import com.pama.plant2.mechanics.domain.usecase.WhatsAppFormatter
import com.pama.plant2.mechanics.ui.components.ActivityFormSheet
import com.pama.plant2.mechanics.ui.components.BacklogFormSheet
import com.pama.plant2.mechanics.ui.components.BapFormSheet
import com.pama.plant2.mechanics.ui.components.BusFormSheet
import com.pama.plant2.mechanics.ui.components.CodeUnitFormSheet
import com.pama.plant2.mechanics.ui.components.ConfirmDeleteDialog
import com.pama.plant2.mechanics.ui.components.DetailTarget
import com.pama.plant2.mechanics.ui.components.DetailViewSheet
import com.pama.plant2.mechanics.ui.components.GlobalSearchDialog
import com.pama.plant2.mechanics.ui.components.GoogleSheetsConfigSheet
import com.pama.plant2.mechanics.ui.components.InspectionFormSheet
import com.pama.plant2.mechanics.ui.components.InspectionPlanSheet
import com.pama.plant2.mechanics.ui.components.MidlifeFormSheet
import com.pama.plant2.mechanics.ui.components.MolFormSheet
import com.pama.plant2.mechanics.ui.components.PhotoPreviewDialog
import com.pama.plant2.mechanics.ui.components.Plant2BottomNav
import com.pama.plant2.mechanics.ui.components.Plant2Sidebar
import com.pama.plant2.mechanics.ui.components.Plant2TopBar
import com.pama.plant2.mechanics.ui.components.PrintReportPreviewSheet
import com.pama.plant2.mechanics.ui.components.SearchHit
import com.pama.plant2.mechanics.ui.components.ToastBanner
import com.pama.plant2.mechanics.ui.components.UserProfileDialog
import com.pama.plant2.mechanics.ui.components.WhatsAppGroupShareSheet
import com.pama.plant2.mechanics.ui.screens.ActivitiesScreen
import com.pama.plant2.mechanics.ui.screens.BacklogScreen
import com.pama.plant2.mechanics.ui.screens.BapScreen
import com.pama.plant2.mechanics.ui.screens.BusScreen
import com.pama.plant2.mechanics.ui.screens.DashboardScreen
import com.pama.plant2.mechanics.ui.screens.InspectionListScreen
import com.pama.plant2.mechanics.ui.screens.LoginScreen
import com.pama.plant2.mechanics.ui.screens.MidlifeScreen
import com.pama.plant2.mechanics.ui.screens.MolScreen
import com.pama.plant2.mechanics.ui.screens.SettingsScreen
import com.pama.plant2.mechanics.ui.screens.UnitsScreen
import com.pama.plant2.mechanics.ui.theme.EffectiveLayoutTier
import com.pama.plant2.mechanics.ui.theme.LocalLayoutTier
import com.pama.plant2.mechanics.viewmodel.AuthViewModel
import com.pama.plant2.mechanics.viewmodel.MainViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private sealed class ActiveModal {
    data class InspectionForm(
        val isRigid: Boolean,
        val qaType: QAType,
        val rigid: DailyCheckRigid? = null,
        val artic: DailyCheckArtic? = null
    ) : ActiveModal()

    data class BapForm(val existing: BAPRecord? = null) : ActiveModal()
    data class BacklogForm(
        val existing: BacklogItem? = null,
        val prefillCodeUnit: String = "",
        val prefillSource: BacklogSource = BacklogSource.MANUAL,
        val prefillInspectionId: String? = null
    ) : ActiveModal()

    data class MidlifeForm(
        val existing: MidlifeItem? = null,
        val prefillCodeUnit: String = "",
        val prefillInspectionId: String? = null
    ) : ActiveModal()

    data class ActivityForm(
        val existing: AddActivityItem? = null,
        val prefillCodeUnit: String = "",
        val prefillInspectionId: String? = null
    ) : ActiveModal()

    data class MolForm(val existing: MOLRecord? = null) : ActiveModal()
    data class BusForm(val existing: BUSReportRecord? = null) : ActiveModal()
    data class UnitForm(val existing: CodeUnit? = null) : ActiveModal()
}

private data class DeleteTarget(
    val title: String,
    val message: String,
    val onConfirm: () -> Unit
)

@Composable
fun Plant2App(
    authViewModel: AuthViewModel,
    mainViewModel: MainViewModel
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val layoutTier = LocalLayoutTier.current
    val isDesktop = layoutTier == EffectiveLayoutTier.DESKTOP

    val currentUser by authViewModel.currentUser.collectAsState()
    val authError by authViewModel.authError.collectAsState()
    val isDark by mainViewModel.isDarkTheme.collectAsState()
    val layoutMode by mainViewModel.screenLayoutMode.collectAsState()
    val syncStatus by mainViewModel.syncStatus.collectAsState()
    val settings by mainViewModel.appSettings.collectAsState()
    val activeTab by mainViewModel.activeTab.collectAsState()
    val selectedDate by mainViewModel.selectedDate.collectAsState()
    val globalSearchQuery by mainViewModel.globalSearchQuery.collectAsState()
    val toast by mainViewModel.toast.collectAsState()

    val codeUnits by mainViewModel.codeUnits.collectAsState()
    val bapList by mainViewModel.bapList.collectAsState()
    val dailyRigidList by mainViewModel.dailyRigidList.collectAsState()
    val dailyArticList by mainViewModel.dailyArticList.collectAsState()
    val backlogs by mainViewModel.backlogs.collectAsState()
    val midlifeList by mainViewModel.midlifeList.collectAsState()
    val activities by mainViewModel.activities.collectAsState()
    val molList by mainViewModel.molList.collectAsState()
    val busList by mainViewModel.busList.collectAsState()
    val inspectionPlans by mainViewModel.inspectionPlans.collectAsState()
    val activityLogs by mainViewModel.activityLogs.collectAsState()
    val waGroups by mainViewModel.whatsAppGroups.collectAsState()
    val selectedWaGroupId by mainViewModel.selectedWaGroupId.collectAsState()
    val groupLeaderName by mainViewModel.groupLeaderName.collectAsState()
    val groupLeaderPhone by mainViewModel.groupLeaderPhone.collectAsState()
    val sheetsConfig by mainViewModel.sheetsConfig.collectAsState()

    LaunchedEffect(toast?.id) {
        if (toast != null) {
            delay(3200)
            mainViewModel.dismissToast()
        }
    }

    if (currentUser == null) {
        LoginScreen(
            isDark = isDark,
            syncStatus = syncStatus,
            authError = authError,
            onToggleTheme = { mainViewModel.toggleTheme() },
            onClearError = { authViewModel.clearError() },
            onLoginUser = { authViewModel.loginAsUser(it) },
            onLoginAdmin = { pass, name -> authViewModel.loginAsAdmin(pass, name) }
        )
        return
    }

    val navController = rememberNavController()
    val drawerState = rememberDrawerState(DrawerValue.Closed)

    LaunchedEffect(activeTab) {
        val currentRoute = navController.currentDestination?.route
        if (currentRoute != activeTab.key) {
            navController.navigate(activeTab.key) {
                popUpTo(ActiveTab.DASHBOARD.key) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    fun navigateToTab(tab: ActiveTab) {
        mainViewModel.selectTab(tab)
        navController.navigate(tab.key) {
            popUpTo(ActiveTab.DASHBOARD.key) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
        scope.launch { drawerState.close() }
    }

    var activeModal by remember { mutableStateOf<ActiveModal?>(null) }
    var detailTarget by remember { mutableStateOf<DetailTarget?>(null) }
    var printTarget by remember { mutableStateOf<Pair<ReportEntityKind, Any>?>(null) }
    var waSharePayload by remember { mutableStateOf<Pair<String, List<String>>?>(null) }
    var planSheetModule by remember { mutableStateOf<InspectionPlanModule?>(null) }
    var showSheetsModal by remember { mutableStateOf(false) }
    var showSearchDialog by remember { mutableStateOf(false) }
    var showProfileDialog by remember { mutableStateOf(false) }
    var photoPreview by remember { mutableStateOf<Pair<List<String>, Int>?>(null) }
    var deleteTarget by remember { mutableStateOf<DeleteTarget?>(null) }

    val counts = remember(
        dailyRigidList, dailyArticList, bapList, backlogs, midlifeList, activities, molList, busList, codeUnits
    ) {
        mapOf(
            ActiveTab.DAILY_RIGID to dailyRigidList.count { it.qaType == QAType.DAILY_INSPECTION },
            ActiveTab.DAILY_ARTIC to dailyArticList.count { it.qaType == QAType.DAILY_INSPECTION },
            ActiveTab.QA1_RIGID to dailyRigidList.count { it.qaType == QAType.QA1_PRE },
            ActiveTab.QA7_RIGID to dailyRigidList.count { it.qaType == QAType.QA7_FINAL },
            ActiveTab.QA1_ARTIC to dailyArticList.count { it.qaType == QAType.QA1_PRE },
            ActiveTab.QA7_ARTIC to dailyArticList.count { it.qaType == QAType.QA7_FINAL },
            ActiveTab.BAP to bapList.size,
            ActiveTab.BACKLOG to backlogs.size,
            ActiveTab.MIDLIFE to midlifeList.size,
            ActiveTab.ACTIVITIES to activities.size,
            ActiveTab.MOL to molList.size,
            ActiveTab.BUS to busList.size,
            ActiveTab.UNITS to codeUnits.size
        )
    }

    val mainContent: @Composable () -> Unit = {
        Scaffold(
            topBar = {
                Plant2TopBar(
                    activeTab = activeTab,
                    user = currentUser,
                    isDark = isDark,
                    layoutMode = layoutMode,
                    syncStatus = syncStatus,
                    showMenuButton = !isDesktop,
                    onOpenDrawer = { scope.launch { drawerState.open() } },
                    onToggleTheme = { mainViewModel.toggleTheme() },
                    onCycleLayoutMode = { mainViewModel.setScreenLayoutMode(it) },
                    onOpenSearch = { showSearchDialog = true },
                    onOpenSheetsModal = { showSheetsModal = true },
                    onQuickSync = { mainViewModel.pullFromSheets() },
                    onOpenProfile = { showProfileDialog = true }
                )
            },
            bottomBar = {
                if (!isDesktop) {
                    Plant2BottomNav(
                        activeTab = activeTab,
                        onSelectTab = { navigateToTab(it) },
                        onOpenDrawer = { scope.launch { drawerState.open() } }
                    )
                }
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                ToastBanner(toast = toast, onDismiss = { mainViewModel.dismissToast() })

                Box(modifier = Modifier.weight(1f)) {
                    NavHost(
                        navController = navController,
                        startDestination = ActiveTab.DASHBOARD.key
                    ) {
                        composable(ActiveTab.DASHBOARD.key) {
                            DashboardScreen(
                                user = currentUser,
                                settings = settings,
                                selectedDate = selectedDate,
                                codeUnits = codeUnits,
                                bapList = bapList,
                                dailyRigidList = dailyRigidList,
                                dailyArticList = dailyArticList,
                                backlogs = backlogs,
                                activities = activities,
                                midlifeList = midlifeList,
                                inspectionPlans = inspectionPlans,
                                activityLogs = activityLogs,
                                onDateChanged = { mainViewModel.setSelectedDate(it) },
                                onOpenPlanSheet = { planSheetModule = it },
                                onShareDashboardWa = { text -> waSharePayload = text to emptyList() },
                                onNavigateTab = { navigateToTab(it) },
                                onDeleteLogsByIds = { mainViewModel.deleteActivityLogsByIds(it) },
                                onDeleteLogsBySessions = { mainViewModel.deleteActivityLogsBySessions(it) },
                                onClearAllLogs = { mainViewModel.clearAllActivityLogs() },
                                onExportLogsExcel = { logs -> mainViewModel.exportLogsToExcelAndShare(context, logs) }
                            )
                        }

                        val inspectionTabs = listOf(
                            Triple(ActiveTab.DAILY_RIGID, true, QAType.DAILY_INSPECTION to InspectionPlanModule.DAILY_RIGID),
                            Triple(ActiveTab.DAILY_ARTIC, false, QAType.DAILY_INSPECTION to InspectionPlanModule.DAILY_ARTIC),
                            Triple(ActiveTab.QA1_RIGID, true, QAType.QA1_PRE to InspectionPlanModule.QA1_RIGID),
                            Triple(ActiveTab.QA7_RIGID, true, QAType.QA7_FINAL to InspectionPlanModule.QA7_RIGID),
                            Triple(ActiveTab.QA1_ARTIC, false, QAType.QA1_PRE to InspectionPlanModule.QA1_ARTIC),
                            Triple(ActiveTab.QA7_ARTIC, false, QAType.QA7_FINAL to InspectionPlanModule.QA7_ARTIC)
                        )
                        inspectionTabs.forEach { (tab, isRigid, pair) ->
                            val (qaType, planMod) = pair
                            composable(tab.key) {
                                InspectionListScreen(
                                    tab = tab,
                                    isRigid = isRigid,
                                    qaType = qaType,
                                    planModule = planMod,
                                    selectedDate = selectedDate,
                                    rigids = dailyRigidList,
                                    artics = dailyArticList,
                                    backlogs = backlogs,
                                    activities = activities,
                                    midlifeList = midlifeList,
                                    inspectionPlans = inspectionPlans,
                                    settings = settings,
                                    canCreate = mainViewModel.canUserPerform("create", tab),
                                    canEdit = mainViewModel.canUserPerform("edit", tab),
                                    canDelete = mainViewModel.canUserPerform("delete", tab),
                                    canExport = mainViewModel.canUserPerform("export", tab),
                                    onDateSelected = { mainViewModel.setSelectedDate(it) },
                                    onOpenPlanSheet = { planSheetModule = it },
                                    onAddNew = { activeModal = ActiveModal.InspectionForm(isRigid, qaType) },
                                    onEditRigid = { r -> activeModal = ActiveModal.InspectionForm(true, qaType, rigid = r) },
                                    onEditArtic = { a -> activeModal = ActiveModal.InspectionForm(false, qaType, artic = a) },
                                    onDeleteRigid = { r ->
                                        deleteTarget = DeleteTarget(
                                            "Hapus Inspeksi ${r.codeUnit}?",
                                            "Data inspeksi Rigid ${r.codeUnit} (${r.tanggal}) akan dihapus permanen."
                                        ) { mainViewModel.deleteDailyRigid(r) }
                                    },
                                    onDeleteArtic = { a ->
                                        deleteTarget = DeleteTarget(
                                            "Hapus Inspeksi ${a.codeUnit}?",
                                            "Data inspeksi Artic ${a.codeUnit} (${a.tanggal}) akan dihapus permanen."
                                        ) { mainViewModel.deleteDailyArtic(a) }
                                    },
                                    onViewDetail = { detailTarget = it },
                                    onPrintPdf = { kind, item -> printTarget = kind to item },
                                    onShareWaGroup = { txt, ph -> waSharePayload = txt to ph },
                                    onQuickAddBacklog = { cu, src, inspId ->
                                        activeModal = ActiveModal.BacklogForm(null, cu, src, inspId)
                                    },
                                    onQuickAddActivity = { cu, inspId ->
                                        activeModal = ActiveModal.ActivityForm(null, cu, inspId)
                                    },
                                    onQuickAddMidlife = { cu, inspId ->
                                        activeModal = ActiveModal.MidlifeForm(null, cu, inspId)
                                    }
                                )
                            }
                        }

                        composable(ActiveTab.BAP.key) {
                            BapScreen(
                                selectedDate = selectedDate,
                                baps = bapList,
                                settings = settings,
                                canCreate = mainViewModel.canUserPerform("create", ActiveTab.BAP),
                                canEdit = mainViewModel.canUserPerform("edit", ActiveTab.BAP),
                                canDelete = mainViewModel.canUserPerform("delete", ActiveTab.BAP),
                                canExport = mainViewModel.canUserPerform("export", ActiveTab.BAP),
                                onDateSelected = { mainViewModel.setSelectedDate(it) },
                                onAdd = { activeModal = ActiveModal.BapForm() },
                                onEdit = { activeModal = ActiveModal.BapForm(it) },
                                onDelete = { b ->
                                    deleteTarget = DeleteTarget("Hapus BAP ${b.codeUnit}?", "BAP ${b.id} akan dihapus permanen.") {
                                        mainViewModel.deleteBap(b)
                                    }
                                },
                                onDetail = { detailTarget = it },
                                onPdf = { kind, item -> printTarget = kind to item },
                                onShareWa = { txt, ph -> waSharePayload = txt to ph }
                            )
                        }

                        composable(ActiveTab.BACKLOG.key) {
                            BacklogScreen(
                                selectedDate = selectedDate,
                                backlogs = backlogs,
                                settings = settings,
                                canCreate = mainViewModel.canUserPerform("create", ActiveTab.BACKLOG),
                                canEdit = mainViewModel.canUserPerform("edit", ActiveTab.BACKLOG),
                                canDelete = mainViewModel.canUserPerform("delete", ActiveTab.BACKLOG),
                                canExport = mainViewModel.canUserPerform("export", ActiveTab.BACKLOG),
                                onDateSelected = { mainViewModel.setSelectedDate(it) },
                                onAdd = { activeModal = ActiveModal.BacklogForm() },
                                onEdit = { activeModal = ActiveModal.BacklogForm(it) },
                                onDelete = { bl ->
                                    deleteTarget = DeleteTarget("Hapus Backlog ${bl.codeUnit}?", "Backlog ${bl.id} akan dihapus permanen.") {
                                        mainViewModel.deleteBacklog(bl)
                                    }
                                },
                                onDetail = { detailTarget = it },
                                onPdf = { kind, item -> printTarget = kind to item },
                                onShareWa = { txt, ph -> waSharePayload = txt to ph }
                            )
                        }

                        composable(ActiveTab.MIDLIFE.key) {
                            MidlifeScreen(
                                selectedDate = selectedDate,
                                midlifeList = midlifeList,
                                settings = settings,
                                canCreate = mainViewModel.canUserPerform("create", ActiveTab.MIDLIFE),
                                canEdit = mainViewModel.canUserPerform("edit", ActiveTab.MIDLIFE),
                                canDelete = mainViewModel.canUserPerform("delete", ActiveTab.MIDLIFE),
                                canExport = mainViewModel.canUserPerform("export", ActiveTab.MIDLIFE),
                                onDateSelected = { mainViewModel.setSelectedDate(it) },
                                onAdd = { activeModal = ActiveModal.MidlifeForm() },
                                onEdit = { activeModal = ActiveModal.MidlifeForm(it) },
                                onDelete = { ml ->
                                    deleteTarget = DeleteTarget("Hapus Midlife ${ml.codeUnit}?", "Midlife ${ml.id} akan dihapus permanen.") {
                                        mainViewModel.deleteMidlife(ml)
                                    }
                                },
                                onDetail = { detailTarget = it },
                                onPdf = { kind, item -> printTarget = kind to item },
                                onShareWa = { txt, ph -> waSharePayload = txt to ph }
                            )
                        }

                        composable(ActiveTab.ACTIVITIES.key) {
                            ActivitiesScreen(
                                selectedDate = selectedDate,
                                activities = activities,
                                settings = settings,
                                canCreate = mainViewModel.canUserPerform("create", ActiveTab.ACTIVITIES),
                                canEdit = mainViewModel.canUserPerform("edit", ActiveTab.ACTIVITIES),
                                canDelete = mainViewModel.canUserPerform("delete", ActiveTab.ACTIVITIES),
                                canExport = mainViewModel.canUserPerform("export", ActiveTab.ACTIVITIES),
                                onDateSelected = { mainViewModel.setSelectedDate(it) },
                                onAdd = { activeModal = ActiveModal.ActivityForm() },
                                onEdit = { activeModal = ActiveModal.ActivityForm(it) },
                                onDelete = { act ->
                                    deleteTarget = DeleteTarget("Hapus Aktivitas ${act.codeUnit}?", "Data aktivitas ${act.id} akan dihapus permanen.") {
                                        mainViewModel.deleteActivity(act)
                                    }
                                },
                                onDetail = { detailTarget = it },
                                onPdf = { kind, item -> printTarget = kind to item },
                                onShareWa = { txt, ph -> waSharePayload = txt to ph }
                            )
                        }

                        composable(ActiveTab.MOL.key) {
                            MolScreen(
                                selectedDate = selectedDate,
                                molList = molList,
                                canCreate = mainViewModel.canUserPerform("create", ActiveTab.MOL),
                                canEdit = mainViewModel.canUserPerform("edit", ActiveTab.MOL),
                                canDelete = mainViewModel.canUserPerform("delete", ActiveTab.MOL),
                                canExport = mainViewModel.canUserPerform("export", ActiveTab.MOL),
                                onDateSelected = { mainViewModel.setSelectedDate(it) },
                                onAdd = { activeModal = ActiveModal.MolForm() },
                                onEdit = { activeModal = ActiveModal.MolForm(it) },
                                onDelete = { m ->
                                    deleteTarget = DeleteTarget("Hapus MOL ${m.cn}?", "MOL ${m.notifMo} akan dihapus permanen.") {
                                        mainViewModel.deleteMol(m)
                                    }
                                },
                                onDetail = { detailTarget = it },
                                onPdf = { kind, item -> printTarget = kind to item },
                                onShareWa = { txt, ph -> waSharePayload = txt to ph }
                            )
                        }

                        composable(ActiveTab.BUS.key) {
                            BusScreen(
                                selectedDate = selectedDate,
                                busList = busList,
                                settings = settings,
                                canCreate = mainViewModel.canUserPerform("create", ActiveTab.BUS),
                                canEdit = mainViewModel.canUserPerform("edit", ActiveTab.BUS),
                                canDelete = mainViewModel.canUserPerform("delete", ActiveTab.BUS),
                                canExport = mainViewModel.canUserPerform("export", ActiveTab.BUS),
                                onDateSelected = { mainViewModel.setSelectedDate(it) },
                                onAdd = { activeModal = ActiveModal.BusForm() },
                                onEdit = { activeModal = ActiveModal.BusForm(it) },
                                onDelete = { b ->
                                    deleteTarget = DeleteTarget("Hapus Laporan BUS ${b.codeUnit}?", "Laporan BUS ${b.id} akan dihapus permanen.") {
                                        mainViewModel.deleteBus(b)
                                    }
                                },
                                onDetail = { detailTarget = it },
                                onPdf = { kind, item -> printTarget = kind to item },
                                onShareWa = { txt, ph -> waSharePayload = txt to ph }
                            )
                        }

                        composable(ActiveTab.UNITS.key) {
                            UnitsScreen(
                                units = codeUnits,
                                canManage = mainViewModel.canUserPerform("edit", ActiveTab.UNITS),
                                onAdd = { activeModal = ActiveModal.UnitForm() },
                                onEdit = { activeModal = ActiveModal.UnitForm(it) },
                                onDelete = { u ->
                                    deleteTarget = DeleteTarget(
                                        "Hapus Unit ${u.codeUnit}?",
                                        "Menghapus unit juga akan menghapus seluruh inspeksi, BAP, Backlog, Midlife, Activity, MOL, dan BUS untuk unit ini!"
                                    ) { mainViewModel.deleteCodeUnit(u) }
                                },
                                onDetail = { detailTarget = it }
                            )
                        }

                        composable(ActiveTab.SETTINGS.key) {
                            SettingsScreen(
                                settings = settings,
                                onSaveSettings = { mainViewModel.saveSettings(it) },
                                onResetSettings = { mainViewModel.resetSettings() },
                                onChangeAdminPassword = { oldP, newP -> authViewModel.changeAdminPassword(oldP, newP) },
                                onResetAdminPassword = { authViewModel.resetAdminPasswordToDefault() },
                                onExportJsonBackup = { mainViewModel.exportFullBackup(context) },
                                onRestoreJsonBackup = { uri -> mainViewModel.restoreBackupFromUri(context, uri) },
                                onClearAllLocalData = { mainViewModel.clearAllLocalData() }
                            )
                        }
                    }
                }
            }
        }
    }

    if (isDesktop) {
        Row(modifier = Modifier.fillMaxSize()) {
            Plant2Sidebar(
                activeTab = activeTab,
                user = currentUser,
                settings = settings,
                counts = counts,
                onSelectTab = { navigateToTab(it) },
                onOpenSheetsModal = { showSheetsModal = true },
                onLogout = { authViewModel.logout() }
            )
            VerticalDivider(modifier = Modifier.fillMaxHeight())
            Box(modifier = Modifier.weight(1f)) {
                mainContent()
            }
        }
    } else {
        ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = {
                ModalDrawerSheet {
                    Plant2Sidebar(
                        activeTab = activeTab,
                        user = currentUser,
                        settings = settings,
                        counts = counts,
                        onSelectTab = { navigateToTab(it) },
                        onOpenSheetsModal = {
                            scope.launch { drawerState.close() }
                            showSheetsModal = true
                        },
                        onLogout = { authViewModel.logout() }
                    )
                }
            }
        ) {
            mainContent()
        }
    }

    // ---- Modal & Bottom Sheet Host ----

    when (val m = activeModal) {
        is ActiveModal.InspectionForm -> InspectionFormSheet(
            isRigid = m.isRigid,
            qaType = m.qaType,
            defaultDate = selectedDate,
            existingRigid = m.rigid,
            existingArtic = m.artic,
            units = codeUnits,
            backlogs = backlogs,
            midlifeList = midlifeList,
            activities = activities,
            user = currentUser,
            settings = settings,
            onFormOpenChanged = { mainViewModel.setFormModalOpen(it) },
            onProcessPhotos = { type, id, uris, count -> mainViewModel.processPickedPhotoUris(type, id, uris, count) },
            onPreviewPhoto = { list, idx -> photoPreview = list to idx },
            onSaveRigid = { rec, edit -> mainViewModel.saveDailyRigid(rec, edit) },
            onSaveArtic = { rec, edit -> mainViewModel.saveDailyArtic(rec, edit) },
            onQuickAddBacklog = { cu, src, inspId ->
                activeModal = ActiveModal.BacklogForm(null, cu, src, inspId)
            },
            onQuickAddMidlife = { cu, inspId ->
                activeModal = ActiveModal.MidlifeForm(null, cu, inspId)
            },
            onQuickAddActivity = { cu, inspId ->
                activeModal = ActiveModal.ActivityForm(null, cu, inspId)
            },
            onPrintPdf = { kind, item -> printTarget = kind to item },
            onShareWaGroup = { txt, ph -> waSharePayload = txt to ph },
            onDismiss = { activeModal = null }
        )
        is ActiveModal.BapForm -> BapFormSheet(
            existing = m.existing,
            defaultDate = selectedDate,
            units = codeUnits,
            user = currentUser,
            settings = settings,
            onFormOpenChanged = { mainViewModel.setFormModalOpen(it) },
            onProcessPhotos = { type, id, uris, count -> mainViewModel.processPickedPhotoUris(type, id, uris, count) },
            onPreviewPhoto = { list, idx -> photoPreview = list to idx },
            onSave = { rec, edit -> mainViewModel.saveBap(rec, edit) },
            onDismiss = { activeModal = null }
        )
        is ActiveModal.BacklogForm -> BacklogFormSheet(
            defaultDate = selectedDate,
            existing = m.existing,
            prefillCodeUnit = m.prefillCodeUnit,
            prefillSource = m.prefillSource,
            prefillRelatedInspectionId = m.prefillInspectionId,
            units = codeUnits,
            user = currentUser,
            settings = settings,
            onFormOpenChanged = { mainViewModel.setFormModalOpen(it) },
            onProcessPhotos = { type, id, uris, count -> mainViewModel.processPickedPhotoUris(type, id, uris, count) },
            onPreviewPhoto = { list, idx -> photoPreview = list to idx },
            onSave = { rec, edit -> mainViewModel.saveBacklog(rec, edit) },
            onDismiss = { activeModal = null }
        )
        is ActiveModal.MidlifeForm -> MidlifeFormSheet(
            defaultDate = selectedDate,
            existing = m.existing,
            prefillCodeUnit = m.prefillCodeUnit,
            prefillRelatedInspectionId = m.prefillInspectionId,
            units = codeUnits,
            user = currentUser,
            settings = settings,
            onFormOpenChanged = { mainViewModel.setFormModalOpen(it) },
            onProcessPhotos = { type, id, uris, count -> mainViewModel.processPickedPhotoUris(type, id, uris, count) },
            onPreviewPhoto = { list, idx -> photoPreview = list to idx },
            onSave = { rec, edit -> mainViewModel.saveMidlife(rec, edit) },
            onDismiss = { activeModal = null }
        )
        is ActiveModal.ActivityForm -> ActivityFormSheet(
            defaultDate = selectedDate,
            existing = m.existing,
            prefillCodeUnit = m.prefillCodeUnit,
            prefillRelatedInspectionId = m.prefillInspectionId,
            units = codeUnits,
            user = currentUser,
            settings = settings,
            onFormOpenChanged = { mainViewModel.setFormModalOpen(it) },
            onProcessPhotos = { type, id, uris, count -> mainViewModel.processPickedPhotoUris(type, id, uris, count) },
            onPreviewPhoto = { list, idx -> photoPreview = list to idx },
            onSave = { rec, edit -> mainViewModel.saveActivity(rec, edit) },
            onDismiss = { activeModal = null }
        )
        is ActiveModal.MolForm -> MolFormSheet(
            defaultDate = selectedDate,
            existing = m.existing,
            units = codeUnits,
            user = currentUser,
            settings = settings,
            onFormOpenChanged = { mainViewModel.setFormModalOpen(it) },
            onProcessPhotos = { type, id, uris, count -> mainViewModel.processPickedPhotoUris(type, id, uris, count) },
            onPreviewPhoto = { list, idx -> photoPreview = list to idx },
            onSave = { rec, edit -> mainViewModel.saveMol(rec, edit) },
            onDismiss = { activeModal = null }
        )
        is ActiveModal.BusForm -> BusFormSheet(
            defaultDate = selectedDate,
            existing = m.existing,
            units = codeUnits,
            user = currentUser,
            settings = settings,
            onFormOpenChanged = { mainViewModel.setFormModalOpen(it) },
            onProcessPhotos = { type, id, uris, count -> mainViewModel.processPickedPhotoUris(type, id, uris, count) },
            onPreviewPhoto = { list, idx -> photoPreview = list to idx },
            onSave = { rec, edit -> mainViewModel.saveBus(rec, edit) },
            onDismiss = { activeModal = null }
        )
        is ActiveModal.UnitForm -> CodeUnitFormSheet(
            existing = m.existing,
            settings = settings,
            onFormOpenChanged = { mainViewModel.setFormModalOpen(it) },
            onProcessPhotos = { type, id, uris, count -> mainViewModel.processPickedPhotoUris(type, id, uris, count) },
            onPreviewPhoto = { list, idx -> photoPreview = list to idx },
            onSave = { rec, edit -> mainViewModel.saveCodeUnit(rec, edit) },
            onDismiss = { activeModal = null }
        )
        null -> Unit
    }

    detailTarget?.let { target ->
        DetailViewSheet(
            target = target,
            backlogs = backlogs,
            activities = activities,
            midlifeList = midlifeList,
            onDismiss = { detailTarget = null },
            onPreviewPhotos = { list, idx -> photoPreview = list to idx },
            onOpenPrintPdf = { kind, item -> printTarget = kind to item },
            onOpenWaGroupShare = { txt, ph -> waSharePayload = txt to ph },
            settings = settings
        )
    }

    printTarget?.let { (kind, data) ->
        val caption = when (kind) {
            ReportEntityKind.BAP -> WhatsAppFormatter.formatBAPWhatsApp(data as BAPRecord, settings)
            ReportEntityKind.DAILY_RIGID -> WhatsAppFormatter.formatDailyRigidWhatsApp(data as DailyCheckRigid, backlogs, activities, settings, midlifeList)
            ReportEntityKind.DAILY_ARTIC -> WhatsAppFormatter.formatDailyArticWhatsApp(data as DailyCheckArtic, backlogs, activities, settings, midlifeList)
            ReportEntityKind.BACKLOG -> WhatsAppFormatter.formatBacklogWhatsApp(data as BacklogItem, settings)
            ReportEntityKind.MIDLIFE -> WhatsAppFormatter.formatMidlifeWhatsApp(data as MidlifeItem, settings)
            ReportEntityKind.ACTIVITY -> WhatsAppFormatter.formatActivityWhatsApp(data as AddActivityItem, settings)
            ReportEntityKind.MOL -> WhatsAppFormatter.formatMolWhatsApp(data as MOLRecord)
            ReportEntityKind.BUS -> WhatsAppFormatter.formatBusWhatsApp(data as BUSReportRecord, settings)
        }
        PrintReportPreviewSheet(
            kind = kind,
            data = data,
            captionText = caption,
            onGeneratePdf = { k, d -> mainViewModel.generateReportPdf(k, d, backlogs, activities, midlifeList) },
            onPrintPdf = { file, jobName -> mainViewModel.printPdfFile(context, file, jobName) },
            onSharePdf = { file, cap, preferWa -> mainViewModel.sharePdfFile(context, file, cap, preferWa) },
            onDismiss = { printTarget = null }
        )
    }

    waSharePayload?.let { (text, photos) ->
        WhatsAppGroupShareSheet(
            reportText = text,
            photoPaths = photos,
            savedGroups = waGroups,
            selectedGroupId = selectedWaGroupId,
            leaderName = groupLeaderName,
            leaderPhone = groupLeaderPhone,
            sheetUrl = sheetsConfig.spreadsheetUrl,
            settings = settings,
            onSelectGroup = { mainViewModel.selectWhatsAppGroup(it) },
            onSaveGroup = { mainViewModel.saveWhatsAppGroup(it) },
            onDeleteGroup = { mainViewModel.deleteWhatsAppGroup(it) },
            onSaveLeader = { name, phone -> mainViewModel.saveGroupLeaderContact(name, phone) },
            onSendDirect = { body, phone, ph ->
                mainViewModel.shareToWhatsAppDirect(context, body, phone, ph, activeTab.label)
            },
            onOpenGroupInvite = { url, body -> mainViewModel.openWhatsAppGroup(context, url, body) },
            onCopyText = { body -> mainViewModel.copyText("Laporan Plant 2", body) },
            onDismiss = { waSharePayload = null }
        )
    }

    planSheetModule?.let { mod ->
        InspectionPlanSheet(
            initialDate = selectedDate,
            initialModule = mod,
            units = codeUnits,
            existingPlans = inspectionPlans,
            settings = settings,
            onSavePlan = { date, m, codes -> mainViewModel.saveInspectionPlan(date, m, codes) },
            onDismiss = { planSheetModule = null }
        )
    }

    if (showSheetsModal) {
        GoogleSheetsConfigSheet(
            config = sheetsConfig,
            onTestConnection = { sid, url, name -> mainViewModel.testSheetConnection(sid, url, name) },
            onPullNow = { mainViewModel.pullFromSheets() },
            onPushNow = { mainViewModel.pushToSheets() },
            onSaveConfig = { mainViewModel.updateSheetsConfig(it) },
            onResetConfig = { mainViewModel.resetSheetsConfig() },
            onOpenSheetUrl = { url -> mainViewModel.openExternalUrl(context, url) },
            onCopyScript = { script -> mainViewModel.copyText("Apps Script Web App", script) },
            onDismiss = { showSheetsModal = false }
        )
    }

    if (showSearchDialog) {
        GlobalSearchDialog(
            initialQuery = globalSearchQuery,
            units = codeUnits,
            baps = bapList,
            rigids = dailyRigidList,
            artics = dailyArticList,
            backlogs = backlogs,
            midlifeList = midlifeList,
            activities = activities,
            mols = molList,
            busList = busList,
            onHitSelected = { hit ->
                detailTarget = when (hit) {
                    is SearchHit.UnitHit -> DetailTarget.UnitDetail(hit.item)
                    is SearchHit.BapHit -> DetailTarget.BapDetail(hit.item)
                    is SearchHit.RigidHit -> DetailTarget.RigidDetail(hit.item)
                    is SearchHit.ArticHit -> DetailTarget.ArticDetail(hit.item)
                    is SearchHit.BacklogHit -> DetailTarget.BacklogDetail(hit.item)
                    is SearchHit.MidlifeHit -> DetailTarget.MidlifeDetail(hit.item)
                    is SearchHit.ActivityHit -> DetailTarget.ActivityDetail(hit.item)
                    is SearchHit.MolHit -> DetailTarget.MolDetail(hit.item)
                    is SearchHit.BusHit -> DetailTarget.BusDetail(hit.item)
                }
            },
            onDismiss = { showSearchDialog = false }
        )
    }

    if (showProfileDialog) {
        currentUser?.let { u ->
            UserProfileDialog(
                user = u,
                authError = authError,
                onSaveProfile = { name, pass -> authViewModel.updateProfile(name, pass) },
                onSwitchToUser = { name -> authViewModel.switchToUserRole(name) },
                onLogout = { authViewModel.logout() },
                onDismiss = {
                    authViewModel.clearError()
                    showProfileDialog = false
                }
            )
        }
    }

    photoPreview?.let { (list, idx) ->
        PhotoPreviewDialog(
            photos = list,
            initialIndex = idx,
            onSaveToGallery = { path, name -> mainViewModel.savePhotoToGallery(path, name) },
            onDismiss = { photoPreview = null }
        )
    }

    deleteTarget?.let { del ->
        ConfirmDeleteDialog(
            title = del.title,
            message = del.message,
            onConfirm = del.onConfirm,
            onDismiss = { deleteTarget = null }
        )
    }
}
