@file:OptIn(ExperimentalLayoutApi::class)

package com.pama.plant2.mechanics.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.EditCalendar
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.pama.plant2.mechanics.domain.model.ActiveTab
import com.pama.plant2.mechanics.domain.model.ActivityLogActionType
import com.pama.plant2.mechanics.domain.model.ActivityStatus
import com.pama.plant2.mechanics.domain.model.AddActivityItem
import com.pama.plant2.mechanics.domain.model.AppSettings
import com.pama.plant2.mechanics.domain.model.AuthUser
import com.pama.plant2.mechanics.domain.model.BAPRecord
import com.pama.plant2.mechanics.domain.model.BacklogItem
import com.pama.plant2.mechanics.domain.model.BacklogStatus
import com.pama.plant2.mechanics.domain.model.BapStatus
import com.pama.plant2.mechanics.domain.model.ChecklistItemStatusType
import com.pama.plant2.mechanics.domain.model.CodeUnit
import com.pama.plant2.mechanics.domain.model.DailyCheckArtic
import com.pama.plant2.mechanics.domain.model.DailyCheckRigid
import com.pama.plant2.mechanics.domain.model.InspectionPlanEntry
import com.pama.plant2.mechanics.domain.model.InspectionPlanModule
import com.pama.plant2.mechanics.domain.model.InspectionUnitStatus
import com.pama.plant2.mechanics.domain.model.MidlifeItem
import com.pama.plant2.mechanics.domain.model.MidlifeStatus
import com.pama.plant2.mechanics.domain.model.UnitStatus
import com.pama.plant2.mechanics.domain.model.UserActivityLog
import com.pama.plant2.mechanics.domain.model.UserRole
import com.pama.plant2.mechanics.domain.usecase.CalculateAchievementUseCase
import com.pama.plant2.mechanics.domain.usecase.DashboardPeriodType
import com.pama.plant2.mechanics.domain.usecase.DateTimeAndFilterUseCases
import com.pama.plant2.mechanics.domain.usecase.ModuleAchievementResult
import com.pama.plant2.mechanics.domain.usecase.ModuleAchievementWhatsAppStat
import com.pama.plant2.mechanics.domain.usecase.DashboardAchievementSummary
import com.pama.plant2.mechanics.domain.usecase.WhatsAppFormatter
import com.pama.plant2.mechanics.ui.components.StatusBadge
import com.pama.plant2.mechanics.ui.components.semanticStatusColor
import com.pama.plant2.mechanics.ui.theme.Cyan500
import com.pama.plant2.mechanics.ui.theme.Emerald500
import com.pama.plant2.mechanics.ui.theme.IndustrialAmber
import com.pama.plant2.mechanics.ui.theme.Rose500
import com.pama.plant2.mechanics.ui.theme.SkyBlue500
import java.time.LocalDate
import java.util.Locale

private val MONTH_NAMES_ID = listOf(
    "Januari", "Februari", "Maret", "April", "Mei", "Juni",
    "Juli", "Agustus", "September", "Oktober", "November", "Desember"
)

@Composable
fun DashboardScreen(
    user: AuthUser?,
    settings: AppSettings,
    selectedDate: String,
    codeUnits: List<CodeUnit>,
    bapList: List<BAPRecord>,
    dailyRigidList: List<DailyCheckRigid>,
    dailyArticList: List<DailyCheckArtic>,
    backlogs: List<BacklogItem>,
    activities: List<AddActivityItem>,
    midlifeList: List<MidlifeItem> = emptyList(),
    inspectionPlans: List<InspectionPlanEntry>,
    activityLogs: List<UserActivityLog>,
    onDateChanged: (String) -> Unit,
    onOpenPlanSheet: (InspectionPlanModule) -> Unit,
    onShareDashboardWa: (String) -> Unit,
    onNavigateTab: (ActiveTab) -> Unit,
    onDeleteLogsByIds: (List<String>) -> Unit,
    onDeleteLogsBySessions: (List<String>) -> Unit,
    onClearAllLogs: () -> Unit,
    onExportLogsExcel: (List<UserActivityLog>) -> Unit
) {
    var periodType by remember(settings.dashboard.defaultPeriod) {
        mutableStateOf(
            DashboardPeriodType.entries.firstOrNull {
                it.name.equals(settings.dashboard.defaultPeriod, ignoreCase = true)
            } ?: DashboardPeriodType.HARIAN
        )
    }
    val today = remember { LocalDate.now() }
    var selectedMonth by remember { mutableIntStateOf(today.monthValue) }
    var selectedYear by remember { mutableIntStateOf(today.year) }
    var unitFleetFilter by remember { mutableStateOf("ALL") } // ALL, RIGID, ARTIC
    var unitSearchQuery by remember { mutableStateOf("") }
    var unitStatusFilter by remember { mutableStateOf("ALL") } // ALL, DAILY_DONE, DAILY_PENDING, QA_DONE, HAS_ISSUE

    val normalized = remember(dailyRigidList, dailyArticList) {
        CalculateAchievementUseCase.normalizeInspections(dailyRigidList, dailyArticList)
    }

    val moduleResults = remember(normalized, inspectionPlans, periodType, selectedDate, selectedMonth, selectedYear) {
        InspectionPlanModule.entries.associateWith { mod ->
            CalculateAchievementUseCase.calculateModuleAchievement(
                module = mod,
                allInspections = normalized,
                allPlans = inspectionPlans,
                periodType = periodType,
                selectedDate = selectedDate,
                selectedMonth = selectedMonth,
                selectedYear = selectedYear
            )
        }
    }

    val dailyCombined = remember(moduleResults) {
        CalculateAchievementUseCase.combineAchievementResults(
            listOfNotNull(
                moduleResults[InspectionPlanModule.DAILY_RIGID],
                moduleResults[InspectionPlanModule.DAILY_ARTIC]
            )
        )
    }

    val allPendingUnits = remember(moduleResults) {
        moduleResults.values.flatMap { res ->
            res.pendingPlannedUnits.map { u -> "${u} (${res.module.label.substringBefore(' ')})" }
        }.distinct()
    }
    val rawPendingCodes = remember(moduleResults) {
        moduleResults.values.flatMap { it.pendingPlannedUnits }.distinct()
    }

    val filteredBaps = remember(bapList, periodType, selectedDate, selectedMonth, selectedYear) {
        bapList.filter {
            CalculateAchievementUseCase.matchesDateInPeriod(
                CalculateAchievementUseCase.parseIsoDateParts(it.tanggal),
                periodType, selectedDate, selectedMonth, selectedYear
            )
        }
    }
    val filteredBacklogs = remember(backlogs, periodType, selectedDate, selectedMonth, selectedYear) {
        backlogs.filter {
            CalculateAchievementUseCase.matchesDateInPeriod(
                CalculateAchievementUseCase.parseIsoDateParts(it.tanggalTemuan),
                periodType, selectedDate, selectedMonth, selectedYear
            )
        }
    }
    val filteredMidlife = remember(midlifeList, periodType, selectedDate, selectedMonth, selectedYear) {
        midlifeList.filter {
            CalculateAchievementUseCase.matchesDateInPeriod(
                CalculateAchievementUseCase.parseIsoDateParts(it.tanggalEksekusi),
                periodType, selectedDate, selectedMonth, selectedYear
            )
        }
    }
    val filteredActivities = remember(activities, periodType, selectedDate, selectedMonth, selectedYear) {
        activities.filter {
            CalculateAchievementUseCase.matchesDateInPeriod(
                CalculateAchievementUseCase.parseIsoDateParts(it.tanggalTemuan),
                periodType, selectedDate, selectedMonth, selectedYear
            )
        }
    }

    val periodRigids = remember(dailyRigidList, periodType, selectedDate, selectedMonth, selectedYear) {
        dailyRigidList.filter {
            CalculateAchievementUseCase.matchesDateInPeriod(
                CalculateAchievementUseCase.parseIsoDateParts(it.tanggal),
                periodType, selectedDate, selectedMonth, selectedYear
            )
        }
    }
    val periodArtics = remember(dailyArticList, periodType, selectedDate, selectedMonth, selectedYear) {
        dailyArtics.filter {
            CalculateAchievementUseCase.matchesDateInPeriod(
                CalculateAchievementUseCase.parseIsoDateParts(it.tanggal),
                periodType, selectedDate, selectedMonth, selectedYear
            )
        }
    }

    val defectCount = remember(periodRigids, periodArtics) {
        periodRigids.sumOf { r -> r.items.count { it.status == ChecklistItemStatusType.DEFECT } } +
            periodArtics.sumOf { a -> a.items.count { it.status == ChecklistItemStatusType.DEFECT } }
    }

    val runningUnitsCount = remember(codeUnits, periodRigids, periodArtics) {
        if (codeUnits.isNotEmpty()) codeUnits.count { it.statusUnit == UnitStatus.READY }
        else periodRigids.count { it.status == InspectionUnitStatus.RUNNING } +
            periodArtics.count { it.status == InspectionUnitStatus.RUNNING }
    }
    val breakdownUnitsCount = remember(codeUnits) {
        codeUnits.count { it.statusUnit == UnitStatus.BREAKDOWN }
    }
    val standbyUnitsCount = remember(codeUnits) {
        codeUnits.count { it.statusUnit == UnitStatus.STANDBY || it.statusUnit == UnitStatus.MAINTENANCE }
    }

    val periodLabel = remember(periodType, selectedDate, selectedMonth, selectedYear) {
        when (periodType) {
            DashboardPeriodType.HARIAN -> DateTimeAndFilterUseCases.formatDateDDMMYYYY(selectedDate)
            DashboardPeriodType.BULANAN -> "${MONTH_NAMES_ID.getOrElse(selectedMonth - 1) { "Bulan" }} $selectedYear"
            DashboardPeriodType.TAHUNAN -> "Tahun $selectedYear"
        }
    }

    val leaderboard = remember(periodRigids, periodArtics, filteredBaps, filteredBacklogs, filteredMidlife, filteredActivities) {
        val map = linkedMapOf<String, Int>()
        periodRigids.forEach { if (it.picMekanik.isNotBlank()) map[it.picMekanik.trim()] = (map[it.picMekanik.trim()] ?: 0) + 1 }
        periodArtics.forEach { if (it.picMekanik.isNotBlank()) map[it.picMekanik.trim()] = (map[it.picMekanik.trim()] ?: 0) + 1 }
        filteredBaps.forEach { if (it.picMekanik.isNotBlank()) map[it.picMekanik.trim()] = (map[it.picMekanik.trim()] ?: 0) + 1 }
        filteredBacklogs.forEach { if (it.pic.isNotBlank()) map[it.pic.trim()] = (map[it.pic.trim()] ?: 0) + 1 }
        filteredMidlife.forEach { if (it.pic.isNotBlank()) map[it.pic.trim()] = (map[it.pic.trim()] ?: 0) + 1 }
        filteredActivities.forEach { if (it.pic.isNotBlank()) map[it.pic.trim()] = (map[it.pic.trim()] ?: 0) + 1 }
        map.entries.sortedByDescending { it.value }.take(8)
    }

    fun buildDashboardSummary(): DashboardAchievementSummary {
        fun ModuleAchievementResult?.toStat(): ModuleAchievementWhatsAppStat? = this?.let {
            ModuleAchievementWhatsAppStat(it.plannedCount, it.plannedRealizedCount, it.unplannedRealizedCount, it.totalRealizedCount, it.achievementPct)
        }
        val dR = moduleResults[InspectionPlanModule.DAILY_RIGID]
        val dA = moduleResults[InspectionPlanModule.DAILY_ARTIC]
        val q1R = moduleResults[InspectionPlanModule.QA1_RIGID]
        val q1A = moduleResults[InspectionPlanModule.QA1_ARTIC]
        val q7R = moduleResults[InspectionPlanModule.QA7_RIGID]
        val q7A = moduleResults[InspectionPlanModule.QA7_ARTIC]
        return DashboardAchievementSummary(
            periodType = periodType,
            periodLabel = periodLabel,
            totalUnits = codeUnits.size,
            inspectedUnitsCount = dailyCombined.totalRealizedCount,
            uninspectedUnitsCount = rawPendingCodes.size,
            totalInspections = moduleResults.values.sumOf { it.totalValidFormsCount },
            achievementRate = dailyCombined.achievementPct,
            dailyPlanned = dailyCombined.plannedCount,
            dailyPlannedRealized = dailyCombined.plannedRealizedCount,
            dailyUnplanned = dailyCombined.unplannedRealizedCount,
            dailyTotalRealized = dailyCombined.totalRealizedCount,
            dailyRigidStats = dR.toStat(),
            dailyArticStats = dA.toStat(),
            qa1RigidStats = q1R.toStat(),
            qa1ArticStats = q1A.toStat(),
            qa7RigidStats = q7R.toStat(),
            qa7ArticStats = q7A.toStat(),
            rigidCount = dR?.totalValidFormsCount ?: 0,
            articCount = dA?.totalValidFormsCount ?: 0,
            dailyRigidCount = dR?.totalValidFormsCount,
            dailyArticCount = dA?.totalValidFormsCount,
            qa1RigidCount = q1R?.totalValidFormsCount,
            qa1ArticCount = q1A?.totalValidFormsCount,
            qa7RigidCount = q7R?.totalValidFormsCount,
            qa7ArticCount = q7A?.totalValidFormsCount,
            bapTotal = filteredBaps.size,
            bapOpen = filteredBaps.count { it.status == BapStatus.OPEN },
            bapInProgress = filteredBaps.count { it.status == BapStatus.IN_PROGRESS },
            bapCompleted = filteredBaps.count { it.status == BapStatus.COMPLETED || it.status == BapStatus.CLOSE },
            backlogTotal = filteredBacklogs.size,
            backlogWaiting = filteredBacklogs.count { it.status == BacklogStatus.WAITING_PART },
            backlogReady = filteredBacklogs.count { it.status == BacklogStatus.READY_TO_INSTALL },
            backlogScheduled = filteredBacklogs.count { it.status == BacklogStatus.SCHEDULED },
            backlogClosed = filteredBacklogs.count { it.status == BacklogStatus.CLOSED },
            midlifeTotal = filteredMidlife.size,
            midlifeOpen = filteredMidlife.count { it.status == MidlifeStatus.OPEN },
            midlifeWaiting = filteredMidlife.count { it.status == MidlifeStatus.WAITING_PART },
            midlifeReady = filteredMidlife.count { it.status == MidlifeStatus.READY_TO_INSTALL },
            midlifeScheduled = filteredMidlife.count { it.status == MidlifeStatus.SCHEDULED },
            midlifeInProgress = filteredMidlife.count { it.status == MidlifeStatus.IN_PROGRESS },
            midlifeClosed = filteredMidlife.count { it.status == MidlifeStatus.CLOSED },
            midlifeCount = filteredMidlife.size,
            activityTotal = filteredActivities.size,
            activityDone = filteredActivities.count { it.status == ActivityStatus.DONE },
            activityClosed = filteredActivities.count { it.status == ActivityStatus.CLOSED || it.status == ActivityStatus.CLOSE },
            activityMonitoring = filteredActivities.count { it.status == ActivityStatus.MONITORING },
            activityPending = filteredActivities.count { it.status == ActivityStatus.PENDING },
            runningCount = runningUnitsCount,
            breakdownCount = breakdownUnitsCount,
            standbyCount = standbyUnitsCount,
            defectItemsCount = defectCount,
            backlogCount = filteredBacklogs.size,
            activityCount = filteredActivities.size,
            uninspectedUnitCodes = rawPendingCodes
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Filter & Period Controls + WhatsApp Share Summary
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Dashboard Pencapaian Plant 2", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                            Text("Periode: $periodLabel • HM Wajib > 0", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Button(
                            onClick = {
                                val text = WhatsAppFormatter.formatDashboardAchievementWhatsApp(buildDashboardSummary(), settings)
                                onShareDashboardWa(text)
                            },
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Share WA", style = MaterialTheme.typography.labelMedium)
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        DashboardPeriodType.entries.forEach { pt ->
                            val sel = pt == periodType
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (sel) IndustrialAmber else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { periodType = pt }
                            ) {
                                Text(
                                    pt.label,
                                    color = if (sel) Color.Black else MaterialTheme.colorScheme.onSurface,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(vertical = 8.dp),
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                            }
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        IconButton(onClick = {
                            when (periodType) {
                                DashboardPeriodType.HARIAN -> {
                                    val cur = runCatching { LocalDate.parse(selectedDate) }.getOrElse { LocalDate.now() }
                                    onDateChanged(cur.minusDays(1).toString())
                                }
                                DashboardPeriodType.BULANAN -> {
                                    if (selectedMonth == 1) { selectedMonth = 12; selectedYear-- } else selectedMonth--
                                }
                                DashboardPeriodType.TAHUNAN -> selectedYear--
                            }
                        }) {
                            Icon(Icons.Default.ChevronLeft, contentDescription = "Sebelumnya")
                        }
                        Row(
                            modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = IndustrialAmber, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(periodLabel, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        }
                        IconButton(onClick = {
                            when (periodType) {
                                DashboardPeriodType.HARIAN -> {
                                    val cur = runCatching { LocalDate.parse(selectedDate) }.getOrElse { LocalDate.now() }
                                    onDateChanged(cur.plusDays(1).toString())
                                }
                                DashboardPeriodType.BULANAN -> {
                                    if (selectedMonth == 12) { selectedMonth = 1; selectedYear++ } else selectedMonth++
                                }
                                DashboardPeriodType.TAHUNAN -> selectedYear++
                            }
                        }) {
                            Icon(Icons.Default.ChevronRight, contentDescription = "Berikutnya")
                        }
                    }
                }
            }
        }

        // 2. Hero Achievement Card
        item {
            val pct = dailyCombined.achievementPct
            val heroColor = when {
                pct >= 85.0 -> Emerald500
                pct >= 60.0 -> IndustrialAmber
                else -> Rose500
            }
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, heroColor.copy(alpha = 0.45f))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Pencapaian Daily Check (Rigid & Artic)", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                "${String.format(Locale.US, "%.1f", pct)}%",
                                style = MaterialTheme.typography.headlineLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = heroColor
                            )
                            Text(
                                "Realisasi: ${dailyCombined.totalRealizedCount}/${dailyCombined.plannedCount} Plan (Plan: ${dailyCombined.plannedRealizedCount} • Tambahan: ${dailyCombined.unplannedRealizedCount})",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = heroColor.copy(alpha = 0.14f)
                        ) {
                            Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Compliance", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    "${String.format(Locale.US, "%.0f", dailyCombined.planCompliancePct)}%",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = heroColor
                                )
                            }
                        }
                    }
                    LinearProgressIndicator(
                        progress = { (pct / 100.0).toFloat().coerceIn(0f, 1f) },
                        color = heroColor,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth().height(8.dp)
                    )
                    if (dailyCombined.excludedZeroHmCount > 0) {
                        Text(
                            "⚠️ ${dailyCombined.excludedZeroHmCount} form dikecualikan dari KPI karena HM Unit = 0",
                            style = MaterialTheme.typography.labelSmall,
                            color = IndustrialAmber
                        )
                    }
                }
            }
        }

        // 3. 6-Module Progress & Canvas Bar Chart (Planned vs Realized + Extra)
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Perbandingan Plan vs Realisasi (6 Modul)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    ModuleBarChart(results = InspectionPlanModule.entries.mapNotNull { moduleResults[it] })
                    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        LegendChip("Plan", SkyBlue500)
                        LegendChip("Realisasi Plan", Emerald500)
                        LegendChip("Tambahan (Unplanned)", IndustrialAmber)
                    }
                    HorizontalDivider()
                    InspectionPlanModule.entries.forEach { mod ->
                        val res = moduleResults[mod] ?: return@forEach
                        val c = when {
                            res.achievementPct >= 85.0 -> Emerald500
                            res.achievementPct >= 60.0 -> IndustrialAmber
                            else -> Rose500
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenPlanSheet(mod) }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(mod.label, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                                Text(
                                    "Plan: ${res.plannedCount} | Terpenuhi: ${res.plannedRealizedCount} | Ekstra: ${res.unplannedRealizedCount}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                "${String.format(Locale.US, "%.0f", res.achievementPct)}%",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = c
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(Icons.Default.EditCalendar, contentDescription = "Atur Plan", tint = Cyan500, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }

        // 4. KPI Operational Summary Grid (BAP, Backlog, Midlife, Activity)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    KpiMiniCard(
                        title = "BAP",
                        count = filteredBaps.size,
                        subtitle = "Open: ${filteredBaps.count { it.status == BapStatus.OPEN }}",
                        accent = IndustrialAmber,
                        modifier = Modifier.weight(1f).clickable { onNavigateTab(ActiveTab.BAP) }
                    )
                    KpiMiniCard(
                        title = "Backlog",
                        count = filteredBacklogs.size,
                        subtitle = "Wait: ${filteredBacklogs.count { it.status == BacklogStatus.WAITING_PART }}",
                        accent = Rose500,
                        modifier = Modifier.weight(1f).clickable { onNavigateTab(ActiveTab.BACKLOG) }
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    KpiMiniCard(
                        title = "Midlife",
                        count = filteredMidlife.size,
                        subtitle = "Open: ${filteredMidlife.count { it.status != MidlifeStatus.CLOSED }}",
                        accent = Cyan500,
                        modifier = Modifier.weight(1f).clickable { onNavigateTab(ActiveTab.MIDLIFE) }
                    )
                    KpiMiniCard(
                        title = "Activity",
                        count = filteredActivities.size,
                        subtitle = "Done: ${filteredActivities.count { it.status == ActivityStatus.DONE || it.status == ActivityStatus.CLOSED }}",
                        accent = Emerald500,
                        modifier = Modifier.weight(1f).clickable { onNavigateTab(ActiveTab.ACTIVITIES) }
                    )
                }
            }
        }

        // 5. Unit Readiness Donut + Pending Planned Units
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Text("Kesiapan Armada & Plan Pending", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        TextButton(onClick = { onOpenPlanSheet(InspectionPlanModule.DAILY_RIGID) }) {
                            Text("Atur Plan")
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        ReadinessDonut(
                            ready = runningUnitsCount,
                            breakdown = breakdownUnitsCount,
                            standby = standbyUnitsCount
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.weight(1f)) {
                            Text("Ready: $runningUnitsCount Unit", style = MaterialTheme.typography.bodySmall, color = Emerald500, fontWeight = FontWeight.Bold)
                            Text("Breakdown: $breakdownUnitsCount Unit", style = MaterialTheme.typography.bodySmall, color = Rose500, fontWeight = FontWeight.Bold)
                            Text("Standby/Service: $standbyUnitsCount Unit", style = MaterialTheme.typography.bodySmall, color = SkyBlue500, fontWeight = FontWeight.Bold)
                            Text("Defect Checklist: $defectCount Item", style = MaterialTheme.typography.bodySmall, color = IndustrialAmber, fontWeight = FontWeight.Bold)
                        }
                    }
                    if (allPendingUnits.isNotEmpty()) {
                        HorizontalDivider()
                        Text("Unit Planned Belum Terealisasi (${allPendingUnits.size})", style = MaterialTheme.typography.labelMedium, color = Rose500, fontWeight = FontWeight.Bold)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            allPendingUnits.take(24).forEach { label ->
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = Rose500.copy(alpha = 0.14f),
                                    border = BorderStroke(1.dp, Rose500.copy(alpha = 0.35f))
                                ) {
                                    Text(label, style = MaterialTheme.typography.labelSmall, color = Rose500, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        // 6. Unit Monitoring Matrix + Mechanics Leaderboard
        item {
            val filteredUnitsMatrix = remember(
                codeUnits, unitFleetFilter, unitSearchQuery, unitStatusFilter,
                periodRigids, periodArtics, filteredBaps, filteredBacklogs, filteredMidlife, settings
            ) {
                val q = unitSearchQuery.trim()
                codeUnits.filter { cu ->
                    val matchFleet = when (unitFleetFilter) {
                        "RIGID" -> DateTimeAndFilterUseCases.isRigidUnitCode(cu.codeUnit, settings)
                        "ARTIC" -> DateTimeAndFilterUseCases.isArticUnitCode(cu.codeUnit, settings)
                        else -> true
                    }
                    val matchQuery = q.isEmpty() || cu.codeUnit.contains(q, true) ||
                        cu.egi.contains(q, true) || cu.lokasiPit.contains(q, true)
                    val rigidsForUnit = periodRigids.filter { it.codeUnit.equals(cu.codeUnit, true) }
                    val articsForUnit = periodArtics.filter { it.codeUnit.equals(cu.codeUnit, true) }
                    val hasDaily = rigidsForUnit.any { it.qaType == com.pama.plant2.mechanics.domain.model.QAType.DAILY_INSPECTION } ||
                        articsForUnit.any { it.qaType == com.pama.plant2.mechanics.domain.model.QAType.DAILY_INSPECTION }
                    val hasQa = rigidsForUnit.any { it.qaType != com.pama.plant2.mechanics.domain.model.QAType.DAILY_INSPECTION } ||
                        articsForUnit.any { it.qaType != com.pama.plant2.mechanics.domain.model.QAType.DAILY_INSPECTION }
                    val hasIssue = cu.statusUnit == UnitStatus.BREAKDOWN ||
                        filteredBaps.any { it.codeUnit.equals(cu.codeUnit, true) && it.status == BapStatus.OPEN } ||
                        filteredBacklogs.any { it.codeUnit.equals(cu.codeUnit, true) && it.status != BacklogStatus.CLOSED } ||
                        filteredMidlife.any { it.codeUnit.equals(cu.codeUnit, true) && it.status != MidlifeStatus.CLOSED }
                    val matchStatus = when (unitStatusFilter) {
                        "DAILY_DONE" -> hasDaily
                        "DAILY_PENDING" -> !hasDaily
                        "QA_DONE" -> hasQa
                        "HAS_ISSUE" -> hasIssue
                        else -> true
                    }
                    matchFleet && matchQuery && matchStatus
                }
            }
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Text("Matriks Monitoring Unit (${filteredUnitsMatrix.size}/${codeUnits.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            listOf("ALL", "RIGID", "ARTIC").forEach { fl ->
                                val sel = unitFleetFilter == fl
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = if (sel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier.clickable { unitFleetFilter = fl }
                                ) {
                                    Text(
                                        fl,
                                        color = if (sel) Color.White else MaterialTheme.colorScheme.onSurface,
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                    OutlinedTextField(
                        value = unitSearchQuery,
                        onValueChange = { unitSearchQuery = it },
                        label = { Text("Cari unit / EGI / lokasi...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(
                            "ALL" to "Semua",
                            "DAILY_DONE" to "Sudah Daily",
                            "DAILY_PENDING" to "Belum Daily",
                            "QA_DONE" to "Sudah QA1/QA7",
                            "HAS_ISSUE" to "Ada Issue"
                        ).forEach { (key, lbl) ->
                            val sel = unitStatusFilter == key
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (sel) IndustrialAmber else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.clickable { unitStatusFilter = key }
                            ) {
                                Text(
                                    lbl,
                                    color = if (sel) Color.Black else MaterialTheme.colorScheme.onSurface,
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                    if (filteredUnitsMatrix.isEmpty()) {
                        Text("Belum ada data Code Unit untuk filter ini.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            filteredUnitsMatrix.forEach { cu ->
                                val rigidsForUnit = periodRigids.filter { it.codeUnit.equals(cu.codeUnit, true) }
                                val articsForUnit = periodArtics.filter { it.codeUnit.equals(cu.codeUnit, true) }
                                val dailyOk = rigidsForUnit.any { it.qaType == com.pama.plant2.mechanics.domain.model.QAType.DAILY_INSPECTION } ||
                                    articsForUnit.any { it.qaType == com.pama.plant2.mechanics.domain.model.QAType.DAILY_INSPECTION }
                                val qa1Count = rigidsForUnit.count { it.qaType == com.pama.plant2.mechanics.domain.model.QAType.QA1_PRE } +
                                    articsForUnit.count { it.qaType == com.pama.plant2.mechanics.domain.model.QAType.QA1_PRE }
                                val qa7Count = rigidsForUnit.count { it.qaType == com.pama.plant2.mechanics.domain.model.QAType.QA7_FINAL } +
                                    articsForUnit.count { it.qaType == com.pama.plant2.mechanics.domain.model.QAType.QA7_FINAL }
                                val uBl = filteredBacklogs.count { it.codeUnit.equals(cu.codeUnit, true) }
                                val uMidlife = filteredMidlife.count { it.codeUnit.equals(cu.codeUnit, true) }
                                val c = semanticStatusColor(cu.statusUnit.label)
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = c.copy(alpha = 0.12f),
                                    border = BorderStroke(1.dp, c.copy(alpha = 0.45f)),
                                    modifier = Modifier.clickable { onNavigateTab(ActiveTab.UNITS) }
                                ) {
                                    Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                                        Text(cu.codeUnit, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.ExtraBold, color = c)
                                        Text(
                                            "${if (dailyOk) "DAILY:✓" else "DAILY:-"} • QA1:$qa1Count QA7:$qa7Count",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (dailyOk) Emerald500 else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text("HM ${cu.currentHm.toInt()} • BL:$uBl ML:$uMidlife", style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                    }

                    if (leaderboard.isNotEmpty()) {
                        HorizontalDivider()
                        Text("Leaderboard Mekanik ($periodLabel)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        leaderboard.forEachIndexed { idx, entry ->
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = if (idx == 0) IndustrialAmber.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant
                                ) {
                                    Text(
                                        "#${idx + 1}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (idx == 0) IndustrialAmber else MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(entry.key, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
                                Text("${entry.value} Form", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = Cyan500)
                            }
                        }
                    }
                }
            }
        }

        // 7. Admin-Only User Activity Monitoring Panel
        if (user?.role == UserRole.ADMIN) {
            item {
                AdminActivityMonitoringPanel(
                    logs = activityLogs,
                    onDeleteLogsByIds = onDeleteLogsByIds,
                    onDeleteLogsBySessions = onDeleteLogsBySessions,
                    onClearAllLogs = onClearAllLogs,
                    onExportExcel = onExportLogsExcel
                )
            }
        }
    }
}

@Composable
private fun ModuleBarChart(results: List<ModuleAchievementResult>) {
    val maxVal = (results.maxOfOrNull { maxOf(it.plannedCount, it.totalRealizedCount) } ?: 1).coerceAtLeast(1)
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(130.dp)
        ) {
            val groupCount = results.size.coerceAtLeast(1)
            val groupWidth = size.width / groupCount
            val barWidth = (groupWidth * 0.34f).coerceAtMost(28f)
            val usableHeight = size.height - 12f

            results.forEachIndexed { idx, item ->
                val centerX = groupWidth * idx + groupWidth / 2f
                val planH = (item.plannedCount.toFloat() / maxVal) * usableHeight
                val realizedPlanH = (item.plannedRealizedCount.toFloat() / maxVal) * usableHeight
                val extraH = (item.unplannedRealizedCount.toFloat() / maxVal) * usableHeight

                // Planned Bar
                drawRect(
                    color = SkyBlue500,
                    topLeft = Offset(centerX - barWidth - 3f, size.height - planH),
                    size = Size(barWidth, planH)
                )
                // Realized Planned + Stacked Extra
                drawRect(
                    color = Emerald500,
                    topLeft = Offset(centerX + 3f, size.height - realizedPlanH),
                    size = Size(barWidth, realizedPlanH)
                )
                if (extraH > 0f) {
                    drawRect(
                        color = IndustrialAmber,
                        topLeft = Offset(centerX + 3f, size.height - realizedPlanH - extraH),
                        size = Size(barWidth, extraH)
                    )
                }
            }
        }
        Row(modifier = Modifier.fillMaxWidth()) {
            results.forEach { r ->
                Text(
                    text = r.module.key.replace("_", "\n"),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Clip,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun ReadinessDonut(ready: Int, breakdown: Int, standby: Int) {
    val total = (ready + breakdown + standby).coerceAtLeast(1)
    Box(modifier = Modifier.size(92.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = 16.dp.toPx()
            val arcSize = Size(size.width - stroke, size.height - stroke)
            val topLeft = Offset(stroke / 2f, stroke / 2f)
            var startAngle = -90f
            val slices = listOf(
                ready to Emerald500,
                breakdown to Rose500,
                standby to SkyBlue500
            )
            slices.forEach { (count, col) ->
                val sweep = (count.toFloat() / total) * 360f
                if (sweep > 0f) {
                    drawArc(
                        color = col,
                        startAngle = startAngle,
                        sweepAngle = sweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = stroke)
                    )
                    startAngle += sweep
                }
            }
        }
        Text(
            "${ready + breakdown + standby}",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

@Composable
private fun LegendChip(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Surface(shape = RoundedCornerShape(3.dp), color = color, modifier = Modifier.size(10.dp)) {}
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun KpiMiniCard(
    title: String,
    count: Int,
    subtitle: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.4f)),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("$count", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold, color = accent)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
fun AdminActivityMonitoringPanel(
    logs: List<UserActivityLog>,
    onDeleteLogsByIds: (List<String>) -> Unit,
    onDeleteLogsBySessions: (List<String>) -> Unit,
    onClearAllLogs: () -> Unit,
    onExportExcel: (List<UserActivityLog>) -> Unit
) {
    var viewMode by remember { mutableStateOf("SESSIONS") } // SESSIONS or TABLE
    var search by remember { mutableStateOf("") }
    var roleFilter by remember { mutableStateOf<UserRole?>(null) }
    var actionFilter by remember { mutableStateOf<ActivityLogActionType?>(null) }
    val selectedSessionIds = remember { mutableStateListOf<String>() }
    val selectedLogIds = remember { mutableStateListOf<String>() }

    val filteredLogs = remember(logs, search, roleFilter, actionFilter) {
        val q = search.trim()
        logs.filter { log ->
            val matchRole = roleFilter == null || log.role == roleFilter
            val matchAction = actionFilter == null || log.actionType == actionFilter
            val matchQ = q.isEmpty() ||
                log.userName.contains(q, true) ||
                log.module.contains(q, true) ||
                log.description.contains(q, true)
            matchRole && matchAction && matchQ
        }
    }

    val sessionGroups = remember(filteredLogs) {
        filteredLogs.groupBy { it.sessionId }.entries.toList()
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, IndustrialAmber.copy(alpha = 0.45f))
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Admin Audit Log & Monitoring (${filteredLogs.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold, color = IndustrialAmber)
                    Text("Pelacakan sesi login, mutasi data & ekspor laporan", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                OutlinedButton(
                    onClick = { onExportExcel(filteredLogs) },
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(".XLSX", style = MaterialTheme.typography.labelSmall)
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("SESSIONS" to "Per Sesi (${sessionGroups.size})", "TABLE" to "Semua Baris").forEach { (key, lbl) ->
                    val sel = viewMode == key
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (sel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.clickable { viewMode = key }
                    ) {
                        Text(lbl, color = if (sel) Color.White else MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                    }
                }
            }

            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                label = { Text("Cari nama mekanik, modul, atau deskripsi log...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (roleFilter == null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.clickable { roleFilter = null }
                ) {
                    Text("Semua Role", color = if (roleFilter == null) Color.White else MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                }
                UserRole.entries.forEach { role ->
                    val sel = roleFilter == role
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (sel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.clickable { roleFilter = if (sel) null else role }
                    ) {
                        Text(role.label, color = if (sel) Color.White else MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                    }
                }
                ActivityLogActionType.entries.take(7).forEach { act ->
                    val sel = actionFilter == act
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (sel) Cyan500 else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.clickable { actionFilter = if (sel) null else act }
                    ) {
                        Text(act.label, color = if (sel) Color.White else MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                if (viewMode == "SESSIONS" && selectedSessionIds.isNotEmpty()) {
                    Button(
                        onClick = {
                            onDeleteLogsBySessions(selectedSessionIds.toList())
                            selectedSessionIds.clear()
                        },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                        Text("Hapus ${selectedSessionIds.size} Sesi")
                    }
                } else if (viewMode == "TABLE" && selectedLogIds.isNotEmpty()) {
                    Button(
                        onClick = {
                            onDeleteLogsByIds(selectedLogIds.toList())
                            selectedLogIds.clear()
                        },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                        Text("Hapus ${selectedLogIds.size} Baris")
                    }
                }
                Spacer(modifier = Modifier.weight(1f))
                if (logs.isNotEmpty()) {
                    TextButton(onClick = onClearAllLogs) {
                        Text("Bersihkan Semua Log", color = Rose500)
                    }
                }
            }

            if (filteredLogs.isEmpty()) {
                Text("Belum ada log aktivitas yang cocok.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else if (viewMode == "SESSIONS") {
                sessionGroups.take(15).forEach { (sessionId, items) ->
                    val first = items.first()
                    val checked = selectedSessionIds.contains(sessionId)
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = checked,
                                onCheckedChange = { c ->
                                    if (c) selectedSessionIds.add(sessionId) else selectedSessionIds.remove(sessionId)
                                }
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${first.userName} (${first.role.label})", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                Text("Sesi $sessionId • ${items.size} aksi • ${first.tanggal} ${first.jam}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(items.take(3).joinToString(" • ") { "${it.actionType.key}:${it.module}" }, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            } else {
                filteredLogs.take(30).forEach { log ->
                    val checked = selectedLogIds.contains(log.id)
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = checked,
                                onCheckedChange = { c ->
                                    if (c) selectedLogIds.add(log.id) else selectedLogIds.remove(log.id)
                                }
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    StatusBadge(log.actionType.key)
                                    Text("${log.userName} • ${log.module}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                }
                                Text(log.description, style = MaterialTheme.typography.bodySmall)
                                Text("${log.tanggal} ${log.jam}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }
}
