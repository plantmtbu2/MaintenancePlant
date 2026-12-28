@file:OptIn(ExperimentalLayoutApi::class)

package com.pama.plant2.mechanics.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EditCalendar
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.PlaylistAdd
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.pama.plant2.mechanics.data.util.ReportEntityKind
import com.pama.plant2.mechanics.domain.model.ActiveTab
import com.pama.plant2.mechanics.domain.model.AddActivityItem
import com.pama.plant2.mechanics.domain.model.AppSettings
import com.pama.plant2.mechanics.domain.model.BacklogItem
import com.pama.plant2.mechanics.domain.model.BacklogSource
import com.pama.plant2.mechanics.domain.model.ChecklistItemStatus
import com.pama.plant2.mechanics.domain.model.ChecklistItemStatusType
import com.pama.plant2.mechanics.domain.model.DailyCheckArtic
import com.pama.plant2.mechanics.domain.model.DailyCheckRigid
import com.pama.plant2.mechanics.domain.model.InspectionPlanEntry
import com.pama.plant2.mechanics.domain.model.InspectionPlanModule
import com.pama.plant2.mechanics.domain.model.InspectionUnitStatus
import com.pama.plant2.mechanics.domain.model.MidlifeItem
import com.pama.plant2.mechanics.domain.model.PlanningCategory
import com.pama.plant2.mechanics.domain.model.QAType
import com.pama.plant2.mechanics.domain.usecase.CalculateAchievementUseCase
import com.pama.plant2.mechanics.domain.usecase.DashboardPeriodType
import com.pama.plant2.mechanics.domain.usecase.WhatsAppFormatter
import com.pama.plant2.mechanics.ui.components.DetailTarget
import com.pama.plant2.mechanics.ui.components.ModuleCalendarSelector
import com.pama.plant2.mechanics.ui.components.StatusBadge
import com.pama.plant2.mechanics.ui.components.semanticStatusColor
import com.pama.plant2.mechanics.ui.theme.Cyan500
import com.pama.plant2.mechanics.ui.theme.Emerald500
import com.pama.plant2.mechanics.ui.theme.IndustrialAmber
import com.pama.plant2.mechanics.ui.theme.Rose500
import com.pama.plant2.mechanics.ui.theme.SkyBlue500
import java.util.Locale

@Composable
fun InspectionListScreen(
    tab: ActiveTab,
    isRigid: Boolean,
    qaType: QAType,
    planModule: InspectionPlanModule,
    selectedDate: String,
    rigids: List<DailyCheckRigid>,
    artics: List<DailyCheckArtic>,
    backlogs: List<BacklogItem>,
    activities: List<AddActivityItem>,
    midlifeList: List<MidlifeItem> = emptyList(),
    inspectionPlans: List<InspectionPlanEntry>,
    settings: AppSettings,
    canCreate: Boolean,
    canEdit: Boolean,
    canDelete: Boolean,
    canExport: Boolean,
    onDateSelected: (String) -> Unit,
    onOpenPlanSheet: (InspectionPlanModule) -> Unit,
    onAddNew: () -> Unit,
    onEditRigid: (DailyCheckRigid) -> Unit,
    onEditArtic: (DailyCheckArtic) -> Unit,
    onDeleteRigid: (DailyCheckRigid) -> Unit,
    onDeleteArtic: (DailyCheckArtic) -> Unit,
    onViewDetail: (DetailTarget) -> Unit,
    onPrintPdf: (ReportEntityKind, Any) -> Unit,
    onShareWaGroup: (String, List<String>) -> Unit,
    onQuickAddBacklog: (codeUnit: String, source: BacklogSource, inspectionId: String) -> Unit,
    onQuickAddActivity: (codeUnit: String, inspectionId: String) -> Unit,
    onQuickAddMidlife: (codeUnit: String, inspectionId: String) -> Unit = { _, _ -> }
) {
    var search by remember { mutableStateOf("") }
    var statusFilter by remember { mutableStateOf<InspectionUnitStatus?>(null) }

    val dateCounts = remember(rigids, artics, isRigid, qaType) {
        val dates = if (isRigid) {
            rigids.filter { it.qaType == qaType }.map { it.tanggal }
        } else {
            artics.filter { it.qaType == qaType }.map { it.tanggal }
        }
        dates.groupingBy { it }.eachCount()
    }

    val normalized = remember(rigids, artics) {
        CalculateAchievementUseCase.normalizeInspections(rigids, artics)
    }

    val dayResult = remember(normalized, inspectionPlans, planModule, selectedDate) {
        CalculateAchievementUseCase.calculateModuleAchievement(
            module = planModule,
            allInspections = normalized,
            allPlans = inspectionPlans,
            periodType = DashboardPeriodType.HARIAN,
            selectedDate = selectedDate,
            selectedMonth = 1,
            selectedYear = 2026
        )
    }

    val quickBacklogSource = remember(isRigid, qaType) {
        when {
            isRigid && qaType == QAType.QA1_PRE -> BacklogSource.QA1_RIGID
            isRigid && qaType == QAType.QA7_FINAL -> BacklogSource.QA7_RIGID
            isRigid -> BacklogSource.DAILY_RIGID
            qaType == QAType.QA1_PRE -> BacklogSource.QA1_ARTIC
            qaType == QAType.QA7_FINAL -> BacklogSource.QA7_ARTIC
            else -> BacklogSource.DAILY_ARTIC
        }
    }

    val filteredRigids = remember(rigids, isRigid, qaType, selectedDate, search, statusFilter) {
        if (!isRigid) emptyList()
        else rigids.filter { r ->
            r.qaType == qaType &&
                r.tanggal == selectedDate &&
                (statusFilter == null || r.status == statusFilter) &&
                (search.isBlank() ||
                    r.codeUnit.contains(search, true) ||
                    r.picMekanik.contains(search, true) ||
                    r.temuanDeviasi.orEmpty().contains(search, true))
        }
    }

    val filteredArtics = remember(artics, isRigid, qaType, selectedDate, search, statusFilter) {
        if (isRigid) emptyList()
        else artics.filter { a ->
            a.qaType == qaType &&
                a.tanggal == selectedDate &&
                (statusFilter == null || a.status == statusFilter) &&
                (search.isBlank() ||
                    a.codeUnit.contains(search, true) ||
                    a.picMekanik.contains(search, true) ||
                    a.temuanDeviasi.orEmpty().contains(search, true))
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                ModuleCalendarSelector(
                    selectedDate = selectedDate,
                    dateRecordCounts = dateCounts,
                    onSelectDate = onDateSelected,
                    onPlanClick = { onOpenPlanSheet(planModule) }
                )
            }

            // Plan Compliance Card
            item {
                val pct = dayResult.achievementPct
                val accent = when {
                    pct >= 85.0 -> Emerald500
                    pct >= 60.0 -> IndustrialAmber
                    else -> Rose500
                }
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.4f))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "${tab.label} • Plan vs Realisasi",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "Realisasi: ${dayResult.totalRealizedCount}/${dayResult.plannedCount} (${String.format(Locale.US, "%.0f", pct)}%) • Ekstra: ${dayResult.unplannedRealizedCount}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (dayResult.pendingPlannedUnits.isNotEmpty()) {
                                Text(
                                    "Pending: ${dayResult.pendingPlannedUnits.joinToString(", ")}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Rose500,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        OutlinedButton(
                            onClick = { onOpenPlanSheet(planModule) },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Default.EditCalendar, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Plan", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }

            // Search & Status Chips
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = search,
                        onValueChange = { search = it },
                        label = { Text("Cari Code Unit, PIC, atau temuan...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (statusFilter == null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.clickable { statusFilter = null }
                        ) {
                            Text("Semua", color = if (statusFilter == null) Color.White else MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                        }
                        InspectionUnitStatus.entries.forEach { st ->
                            val sel = statusFilter == st
                            val c = semanticStatusColor(st.label)
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (sel) c else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.clickable { statusFilter = if (sel) null else st }
                            ) {
                                Text(st.label, color = if (sel) Color.White else MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                            }
                        }
                    }
                }
            }

            if (isRigid) {
                if (filteredRigids.isEmpty()) {
                    item {
                        EmptyInspectionPlaceholder(tab.label, canCreate, onAddNew)
                    }
                } else {
                    items(filteredRigids, key = { it.id }) { item ->
                        val unitMidlifeCount = midlifeList.count { it.codeUnit.equals(item.codeUnit, ignoreCase = true) }
                        InspectionRecordCard(
                            codeUnit = item.codeUnit,
                            egi = item.egi,
                            statusLabel = item.status.label,
                            planningCategory = item.planningCategory,
                            hmUnit = item.hmUnit,
                            startTime = item.startTime,
                            finishTime = item.finishTime,
                            totalJam = item.totalJam,
                            pic = item.picMekanik,
                            validator = item.divalidasiOleh,
                            items = item.items,
                            temuan = item.temuanDeviasi,
                            photoCount = item.photoUrls.ifEmpty { listOfNotNull(item.photoUrl) }.count { it.isNotBlank() },
                            midlifeCount = unitMidlifeCount,
                            canCreate = canCreate,
                            canEdit = canEdit,
                            canDelete = canDelete,
                            canExport = canExport,
                            onViewDetail = { onViewDetail(DetailTarget.RigidDetail(item)) },
                            onEdit = { onEditRigid(item) },
                            onDelete = { onDeleteRigid(item) },
                            onPdf = { onPrintPdf(ReportEntityKind.DAILY_RIGID, item) },
                            onShareWa = {
                                val text = WhatsAppFormatter.formatDailyRigidWhatsApp(item, backlogs, activities, settings, midlifeList)
                                val photos = (item.photoUrls.ifEmpty { listOfNotNull(item.photoUrl) } +
                                    WhatsAppFormatter.getUnitBacklogAndActivityPhotos(item.codeUnit, backlogs, activities, midlifeList)).distinct()
                                onShareWaGroup(text, photos)
                            },
                            onQuickBacklog = { onQuickAddBacklog(item.codeUnit, quickBacklogSource, item.id) },
                            onQuickActivity = { onQuickAddActivity(item.codeUnit, item.id) },
                            onQuickMidlife = { onQuickAddMidlife(item.codeUnit, item.id) }
                        )
                    }
                }
            } else {
                if (filteredArtics.isEmpty()) {
                    item {
                        EmptyInspectionPlaceholder(tab.label, canCreate, onAddNew)
                    }
                } else {
                    items(filteredArtics, key = { it.id }) { item ->
                        val unitMidlifeCount = midlifeList.count { it.codeUnit.equals(item.codeUnit, ignoreCase = true) }
                        InspectionRecordCard(
                            codeUnit = item.codeUnit,
                            egi = item.egi,
                            statusLabel = item.status.label,
                            planningCategory = item.planningCategory,
                            hmUnit = item.hmUnit,
                            startTime = item.startTime,
                            finishTime = item.finishTime,
                            totalJam = item.totalJam,
                            pic = item.picMekanik,
                            validator = item.divalidasiOleh,
                            items = item.items,
                            temuan = item.temuanDeviasi,
                            photoCount = item.photoUrls.ifEmpty { listOfNotNull(item.photoUrl) }.count { it.isNotBlank() },
                            midlifeCount = unitMidlifeCount,
                            canCreate = canCreate,
                            canEdit = canEdit,
                            canDelete = canDelete,
                            canExport = canExport,
                            onViewDetail = { onViewDetail(DetailTarget.ArticDetail(item)) },
                            onEdit = { onEditArtic(item) },
                            onDelete = { onDeleteArtic(item) },
                            onPdf = { onPrintPdf(ReportEntityKind.DAILY_ARTIC, item) },
                            onShareWa = {
                                val text = WhatsAppFormatter.formatDailyArticWhatsApp(item, backlogs, activities, settings, midlifeList)
                                val photos = (item.photoUrls.ifEmpty { listOfNotNull(item.photoUrl) } +
                                    WhatsAppFormatter.getUnitBacklogAndActivityPhotos(item.codeUnit, backlogs, activities, midlifeList)).distinct()
                                onShareWaGroup(text, photos)
                            },
                            onQuickBacklog = { onQuickAddBacklog(item.codeUnit, quickBacklogSource, item.id) },
                            onQuickActivity = { onQuickAddActivity(item.codeUnit, item.id) },
                            onQuickMidlife = { onQuickAddMidlife(item.codeUnit, item.id) }
                        )
                    }
                }
            }
        }

        if (canCreate) {
            FloatingActionButton(
                onClick = onAddNew,
                containerColor = IndustrialAmber,
                contentColor = Color.Black,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Inspeksi")
            }
        }
    }
}

@Composable
private fun EmptyInspectionPlaceholder(
    label: String,
    canCreate: Boolean,
    onAddNew: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Belum ada data $label pada tanggal ini", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Text("Pilih tanggal lain di kalender atau catat inspeksi baru.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (canCreate) {
                Button(onClick = onAddNew) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Tambah $label")
                }
            }
        }
    }
}

@Composable
private fun InspectionRecordCard(
    codeUnit: String,
    egi: String,
    statusLabel: String,
    planningCategory: PlanningCategory,
    hmUnit: Double,
    startTime: String,
    finishTime: String,
    totalJam: String,
    pic: String,
    validator: String,
    items: List<ChecklistItemStatus>,
    temuan: String?,
    photoCount: Int,
    midlifeCount: Int = 0,
    canCreate: Boolean,
    canEdit: Boolean,
    canDelete: Boolean,
    canExport: Boolean,
    onViewDetail: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onPdf: () -> Unit,
    onShareWa: () -> Unit,
    onQuickBacklog: () -> Unit,
    onQuickActivity: () -> Unit,
    onQuickMidlife: () -> Unit = {}
) {
    val defects = items.count { it.status == ChecklistItemStatusType.DEFECT }
    val monitors = items.count { it.status == ChecklistItemStatusType.MONITOR }
    val okCount = items.count { it.status == ChecklistItemStatusType.OK }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth().clickable { onViewDetail() }
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(codeUnit, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                        if (egi.isNotBlank()) {
                            Text(egi, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Text(
                        "HM: ${if (hmUnit > 0) hmUnit.toString().removeSuffix(".0") else "0 (Non-KPI)"} • $startTime-$finishTime ($totalJam)",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (hmUnit > 0) MaterialTheme.colorScheme.onSurfaceVariant else Rose500
                    )
                }
                Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    StatusBadge(statusLabel)
                    StatusBadge(if (planningCategory == PlanningCategory.PLANNED) "PLANNED" else "UNPLANNED")
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("PIC: ${pic.ifBlank { "-" }}", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                if (validator.isNotBlank()) {
                    Text("Val: $validator", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                MiniCountTag("OK: $okCount", Emerald500)
                if (monitors > 0) MiniCountTag("MON: $monitors", IndustrialAmber)
                if (defects > 0) MiniCountTag("DEFECT: $defects", Rose500)
                if (midlifeCount > 0) MiniCountTag("ML: $midlifeCount", Cyan500)
                if (photoCount > 0) MiniCountTag("$photoCount Foto", SkyBlue500)
            }

            if (!temuan.isNullOrBlank()) {
                Text(
                    "Temuan: $temuan",
                    style = MaterialTheme.typography.bodySmall,
                    color = Rose500,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                if (canCreate) {
                    TextButton(onClick = onQuickBacklog, contentPadding = PaddingValues(horizontal = 4.dp)) {
                        Icon(Icons.Default.Build, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(2.dp))
                        Text("+BL", style = MaterialTheme.typography.labelSmall)
                    }
                    TextButton(onClick = onQuickMidlife, contentPadding = PaddingValues(horizontal = 4.dp)) {
                        Icon(Icons.Default.Assignment, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(2.dp))
                        Text("+ML", style = MaterialTheme.typography.labelSmall)
                    }
                    TextButton(onClick = onQuickActivity, contentPadding = PaddingValues(horizontal = 4.dp)) {
                        Icon(Icons.Default.PlaylistAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(2.dp))
                        Text("+ACT", style = MaterialTheme.typography.labelSmall)
                    }
                }
                Spacer(modifier = Modifier.weight(1f))
                if (canExport) {
                    IconButton(onClick = onPdf, modifier = Modifier.size(34.dp)) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = "PDF", tint = SkyBlue500, modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = onShareWa, modifier = Modifier.size(34.dp)) {
                        Icon(Icons.Default.Share, contentDescription = "Share WA", tint = Emerald500, modifier = Modifier.size(18.dp))
                    }
                }
                if (canEdit) {
                    IconButton(onClick = onEdit, modifier = Modifier.size(34.dp)) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit", tint = Cyan500, modifier = Modifier.size(18.dp))
                    }
                }
                if (canDelete) {
                    IconButton(onClick = onDelete, modifier = Modifier.size(34.dp)) {
                        Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = Rose500, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniCountTag(label: String, color: Color) {
    Surface(shape = RoundedCornerShape(6.dp), color = color.copy(alpha = 0.14f)) {
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
        )
    }
}
