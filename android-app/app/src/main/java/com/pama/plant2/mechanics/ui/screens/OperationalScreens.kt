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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import com.pama.plant2.mechanics.domain.constants.BusCatalog
import com.pama.plant2.mechanics.domain.model.ActivityStatus
import com.pama.plant2.mechanics.domain.model.AddActivityItem
import com.pama.plant2.mechanics.domain.model.AppSettings
import com.pama.plant2.mechanics.domain.model.BAPRecord
import com.pama.plant2.mechanics.domain.model.BUSReportRecord
import com.pama.plant2.mechanics.domain.model.BacklogItem
import com.pama.plant2.mechanics.domain.model.BacklogStatus
import com.pama.plant2.mechanics.domain.model.BapStatus
import com.pama.plant2.mechanics.domain.model.CodeUnit
import com.pama.plant2.mechanics.domain.model.MOLRecord
import com.pama.plant2.mechanics.domain.model.MidlifeItem
import com.pama.plant2.mechanics.domain.model.MidlifeStatus
import com.pama.plant2.mechanics.domain.model.UnitStatus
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

@Composable
fun BapScreen(
    selectedDate: String,
    baps: List<BAPRecord>,
    settings: AppSettings,
    canCreate: Boolean,
    canEdit: Boolean,
    canDelete: Boolean,
    canExport: Boolean,
    onDateSelected: (String) -> Unit,
    onAdd: () -> Unit,
    onEdit: (BAPRecord) -> Unit,
    onDelete: (BAPRecord) -> Unit,
    onDetail: (DetailTarget) -> Unit,
    onPdf: (ReportEntityKind, Any) -> Unit,
    onShareWa: (String, List<String>) -> Unit
) {
    var search by remember { mutableStateOf("") }
    var statusFilter by remember { mutableStateOf<BapStatus?>(null) }
    var showAllDates by remember { mutableStateOf(false) }

    val dateCounts = remember(baps) { baps.groupingBy { it.tanggal }.eachCount() }
    val filtered = remember(baps, selectedDate, search, statusFilter, showAllDates) {
        baps.filter { b ->
            (showAllDates || b.tanggal == selectedDate) &&
                (statusFilter == null || b.status == statusFilter) &&
                (search.isBlank() ||
                    b.codeUnit.contains(search, true) ||
                    b.kerusakan.contains(search, true) ||
                    b.mo.contains(search, true) ||
                    b.picMekanik.contains(search, true))
        }
    }

    OperationalScaffoldList(
        canCreate = canCreate,
        addLabel = "Tambah BAP",
        onAdd = onAdd,
        headerContent = {
            ModuleCalendarSelector(
                selectedDate = selectedDate,
                dateRecordCounts = dateCounts,
                onSelectDate = { showAllDates = false; onDateSelected(it) }
            )
            SearchAndAllToggleRow(
                search = search,
                onSearchChange = { search = it },
                placeholder = "Cari Code Unit, MO, kerusakan...",
                showAllDates = showAllDates,
                onToggleAllDates = { showAllDates = !showAllDates }
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FilterChipButton("Semua", statusFilter == null, MaterialTheme.colorScheme.primary) { statusFilter = null }
                BapStatus.entries.forEach { st ->
                    FilterChipButton(st.label, statusFilter == st, semanticStatusColor(st.label)) {
                        statusFilter = if (statusFilter == st) null else st
                    }
                }
            }
        },
        isEmpty = filtered.isEmpty(),
        emptyText = "Belum ada data BAP untuk filter saat ini."
    ) {
        items(filtered, key = { it.id }) { item ->
            val photos = item.photoUrls.ifEmpty { listOfNotNull(item.photoUrl) }.filter { it.isNotBlank() }
            OperationalRecordCard(
                title = "${item.codeUnit} • ${item.id}",
                subtitle = "${item.tanggal} ${item.jam} • HM ${item.hm} • MO: ${item.mo.ifBlank { "-" }}",
                body = item.kerusakan,
                meta = "Lokasi: ${item.lokasiPekerjaan.ifBlank { "-" }} • PIC: ${item.picMekanik.ifBlank { "-" }} • Foto: ${photos.size}",
                statusText = item.status.label,
                canEdit = canEdit,
                canDelete = canDelete,
                canExport = canExport,
                onClick = { onDetail(DetailTarget.BapDetail(item)) },
                onEdit = { onEdit(item) },
                onDelete = { onDelete(item) },
                onPdf = { onPdf(ReportEntityKind.BAP, item) },
                onShareWa = { onShareWa(WhatsAppFormatter.formatBAPWhatsApp(item, settings), photos) }
            )
        }
    }
}

@Composable
fun BacklogScreen(
    selectedDate: String,
    backlogs: List<BacklogItem>,
    settings: AppSettings,
    canCreate: Boolean,
    canEdit: Boolean,
    canDelete: Boolean,
    canExport: Boolean,
    onDateSelected: (String) -> Unit,
    onAdd: () -> Unit,
    onEdit: (BacklogItem) -> Unit,
    onDelete: (BacklogItem) -> Unit,
    onDetail: (DetailTarget) -> Unit,
    onPdf: (ReportEntityKind, Any) -> Unit,
    onShareWa: (String, List<String>) -> Unit
) {
    var search by remember { mutableStateOf("") }
    var statusFilter by remember { mutableStateOf<BacklogStatus?>(null) }
    var showAllDates by remember { mutableStateOf(true) }

    val dateCounts = remember(backlogs) { backlogs.groupingBy { it.tanggalTemuan }.eachCount() }
    val filtered = remember(backlogs, selectedDate, search, statusFilter, showAllDates) {
        backlogs.filter { bl ->
            (showAllDates || bl.tanggalTemuan == selectedDate) &&
                (statusFilter == null || bl.status == statusFilter) &&
                (search.isBlank() ||
                    bl.codeUnit.contains(search, true) ||
                    bl.deskripsiBacklog.contains(search, true) ||
                    bl.moBacklog.contains(search, true) ||
                    bl.partNumber.contains(search, true))
        }
    }

    OperationalScaffoldList(
        canCreate = canCreate,
        addLabel = "Tambah Backlog",
        onAdd = onAdd,
        headerContent = {
            ModuleCalendarSelector(
                selectedDate = selectedDate,
                dateRecordCounts = dateCounts,
                onSelectDate = { showAllDates = false; onDateSelected(it) }
            )
            SearchAndAllToggleRow(
                search = search,
                onSearchChange = { search = it },
                placeholder = "Cari Code Unit, MO, part number...",
                showAllDates = showAllDates,
                onToggleAllDates = { showAllDates = !showAllDates }
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                FilterChipButton("Semua", statusFilter == null, MaterialTheme.colorScheme.primary) { statusFilter = null }
                BacklogStatus.entries.forEach { st ->
                    FilterChipButton(st.label, statusFilter == st, semanticStatusColor(st.label)) {
                        statusFilter = if (statusFilter == st) null else st
                    }
                }
            }
        },
        isEmpty = filtered.isEmpty(),
        emptyText = "Belum ada data Backlog untuk filter saat ini."
    ) {
        items(filtered, key = { it.id }) { item ->
            val photos = item.photoUrls.ifEmpty { listOfNotNull(item.photoUrl) }.filter { it.isNotBlank() }
            val partsSummary = item.parts.ifEmpty {
                if (item.partNumber.isNotBlank()) listOf(com.pama.plant2.mechanics.domain.model.BacklogPart("0", item.partNumber, item.deskripsiPart, item.qty)) else emptyList()
            }
            OperationalRecordCard(
                title = "${item.codeUnit} • ${item.moBacklog.ifBlank { item.id }}",
                subtitle = "${item.tanggalTemuan} • Sumber: ${item.sumberTemuan.label} • Res: ${item.nomorReservasi.ifBlank { "-" }}",
                body = item.deskripsiBacklog,
                meta = "Part: ${partsSummary.size} item • PIC: ${item.pic.ifBlank { "-" }} • Foto: ${photos.size}",
                statusText = item.status.label,
                canEdit = canEdit,
                canDelete = canDelete,
                canExport = canExport,
                onClick = { onDetail(DetailTarget.BacklogDetail(item)) },
                onEdit = { onEdit(item) },
                onDelete = { onDelete(item) },
                onPdf = { onPdf(ReportEntityKind.BACKLOG, item) },
                onShareWa = { onShareWa(WhatsAppFormatter.formatBacklogWhatsApp(item, settings), photos) }
            )
        }
    }
}

@Composable
fun MidlifeScreen(
    selectedDate: String,
    midlifeList: List<MidlifeItem>,
    settings: AppSettings,
    canCreate: Boolean,
    canEdit: Boolean,
    canDelete: Boolean,
    canExport: Boolean,
    onDateSelected: (String) -> Unit,
    onAdd: () -> Unit,
    onEdit: (MidlifeItem) -> Unit,
    onDelete: (MidlifeItem) -> Unit,
    onDetail: (DetailTarget) -> Unit,
    onPdf: (ReportEntityKind, Any) -> Unit,
    onShareWa: (String, List<String>) -> Unit
) {
    var search by remember { mutableStateOf("") }
    var statusFilter by remember { mutableStateOf<MidlifeStatus?>(null) }
    var showAllDates by remember { mutableStateOf(true) }

    val dateCounts = remember(midlifeList) {
        midlifeList.filter { it.tanggalEksekusi.isNotBlank() }.groupingBy { it.tanggalEksekusi }.eachCount()
    }
    val filtered = remember(midlifeList, selectedDate, search, statusFilter, showAllDates) {
        midlifeList.filter { ml ->
            (showAllDates || ml.tanggalEksekusi == selectedDate) &&
                (statusFilter == null || ml.status == statusFilter) &&
                (search.isBlank() ||
                    ml.codeUnit.contains(search, true) ||
                    ml.mo.contains(search, true) ||
                    ml.reservasi.contains(search, true) ||
                    ml.componentActivity.contains(search, true) ||
                    ml.pic.contains(search, true))
        }
    }

    OperationalScaffoldList(
        canCreate = canCreate,
        addLabel = "Tambah Midlife",
        onAdd = onAdd,
        headerContent = {
            ModuleCalendarSelector(
                selectedDate = selectedDate,
                dateRecordCounts = dateCounts,
                onSelectDate = { showAllDates = false; onDateSelected(it) }
            )
            SearchAndAllToggleRow(
                search = search,
                onSearchChange = { search = it },
                placeholder = "Cari Code Unit, MO, Reservasi, Component...",
                showAllDates = showAllDates,
                onToggleAllDates = { showAllDates = !showAllDates }
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                FilterChipButton("Semua", statusFilter == null, MaterialTheme.colorScheme.primary) { statusFilter = null }
                MidlifeStatus.entries.forEach { st ->
                    FilterChipButton(st.label, statusFilter == st, semanticStatusColor(st.label)) {
                        statusFilter = if (statusFilter == st) null else st
                    }
                }
            }
        },
        isEmpty = filtered.isEmpty(),
        emptyText = "Belum ada data Midlife untuk filter saat ini."
    ) {
        items(filtered, key = { it.id }) { item ->
            val photos = item.photoUrls.ifEmpty { listOfNotNull(item.photoUrl) }.filter { it.isNotBlank() }
            OperationalRecordCard(
                title = "${item.codeUnit} • ${item.mo.ifBlank { item.id }}",
                subtitle = "Eksekusi: ${item.tanggalEksekusi.ifBlank { "-" }} • Reservasi: ${item.reservasi.ifBlank { "-" }}",
                body = item.componentActivity,
                meta = "PIC: ${item.pic.ifBlank { "-" }} • Foto: ${photos.size}",
                statusText = item.status.label,
                canEdit = canEdit,
                canDelete = canDelete,
                canExport = canExport,
                onClick = { onDetail(DetailTarget.MidlifeDetail(item)) },
                onEdit = { onEdit(item) },
                onDelete = { onDelete(item) },
                onPdf = { onPdf(ReportEntityKind.MIDLIFE, item) },
                onShareWa = { onShareWa(WhatsAppFormatter.formatMidlifeWhatsApp(item, settings), photos) }
            )
        }
    }
}

@Composable
fun ActivitiesScreen(
    selectedDate: String,
    activities: List<AddActivityItem>,
    settings: AppSettings,
    canCreate: Boolean,
    canEdit: Boolean,
    canDelete: Boolean,
    canExport: Boolean,
    onDateSelected: (String) -> Unit,
    onAdd: () -> Unit,
    onEdit: (AddActivityItem) -> Unit,
    onDelete: (AddActivityItem) -> Unit,
    onDetail: (DetailTarget) -> Unit,
    onPdf: (ReportEntityKind, Any) -> Unit,
    onShareWa: (String, List<String>) -> Unit
) {
    var search by remember { mutableStateOf("") }
    var statusFilter by remember { mutableStateOf<ActivityStatus?>(null) }
    var showAllDates by remember { mutableStateOf(false) }

    val dateCounts = remember(activities) { activities.groupingBy { it.tanggalTemuan }.eachCount() }
    val filtered = remember(activities, selectedDate, search, statusFilter, showAllDates) {
        activities.filter { act ->
            (showAllDates || act.tanggalTemuan == selectedDate) &&
                (statusFilter == null || act.status == statusFilter) &&
                (search.isBlank() ||
                    act.codeUnit.contains(search, true) ||
                    act.deskripsiAktivitas.contains(search, true) ||
                    act.action.contains(search, true) ||
                    act.pic.contains(search, true))
        }
    }

    OperationalScaffoldList(
        canCreate = canCreate,
        addLabel = "Tambah Aktivitas",
        onAdd = onAdd,
        headerContent = {
            ModuleCalendarSelector(
                selectedDate = selectedDate,
                dateRecordCounts = dateCounts,
                onSelectDate = { showAllDates = false; onDateSelected(it) }
            )
            SearchAndAllToggleRow(
                search = search,
                onSearchChange = { search = it },
                placeholder = "Cari Code Unit, aktivitas, action...",
                showAllDates = showAllDates,
                onToggleAllDates = { showAllDates = !showAllDates }
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FilterChipButton("Semua", statusFilter == null, MaterialTheme.colorScheme.primary) { statusFilter = null }
                ActivityStatus.selectableStatuses.forEach { st ->
                    FilterChipButton(st.label, statusFilter == st, semanticStatusColor(st.key)) {
                        statusFilter = if (statusFilter == st) null else st
                    }
                }
            }
        },
        isEmpty = filtered.isEmpty(),
        emptyText = "Belum ada data Add Activity untuk filter saat ini."
    ) {
        items(filtered, key = { it.id }) { item ->
            val photos = item.photoUrls.ifEmpty { listOfNotNull(item.photoUrl) }.filter { it.isNotBlank() }
            OperationalRecordCard(
                title = "${item.codeUnit} • ${item.tanggalTemuan}",
                subtitle = "PIC: ${item.pic.ifBlank { "-" }} • Action: ${item.action.ifBlank { "-" }}",
                body = item.deskripsiAktivitas,
                meta = "Foto: ${photos.size} lampiran",
                statusText = item.status.label,
                canEdit = canEdit,
                canDelete = canDelete,
                canExport = canExport,
                onClick = { onDetail(DetailTarget.ActivityDetail(item)) },
                onEdit = { onEdit(item) },
                onDelete = { onDelete(item) },
                onPdf = { onPdf(ReportEntityKind.ACTIVITY, item) },
                onShareWa = { onShareWa(WhatsAppFormatter.formatActivityWhatsApp(item, settings), photos) }
            )
        }
    }
}

@Composable
fun MolScreen(
    selectedDate: String,
    molList: List<MOLRecord>,
    canCreate: Boolean,
    canEdit: Boolean,
    canDelete: Boolean,
    canExport: Boolean,
    onDateSelected: (String) -> Unit,
    onAdd: () -> Unit,
    onEdit: (MOLRecord) -> Unit,
    onDelete: (MOLRecord) -> Unit,
    onDetail: (DetailTarget) -> Unit,
    onPdf: (ReportEntityKind, Any) -> Unit,
    onShareWa: (String, List<String>) -> Unit
) {
    var search by remember { mutableStateOf("") }
    var showAllDates by remember { mutableStateOf(true) }

    val dateCounts = remember(molList) { molList.groupingBy { it.date }.eachCount() }
    val filtered = remember(molList, selectedDate, search, showAllDates) {
        molList.filter { m ->
            (showAllDates || m.date == selectedDate) &&
                (search.isBlank() ||
                    m.cn.contains(search, true) ||
                    m.notifMo.contains(search, true) ||
                    m.moDescription.contains(search, true) ||
                    m.mechanics.any { it.contains(search, true) })
        }
    }

    OperationalScaffoldList(
        canCreate = canCreate,
        addLabel = "Tambah MOL",
        onAdd = onAdd,
        headerContent = {
            ModuleCalendarSelector(
                selectedDate = selectedDate,
                dateRecordCounts = dateCounts,
                onSelectDate = { showAllDates = false; onDateSelected(it) }
            )
            SearchAndAllToggleRow(
                search = search,
                onSearchChange = { search = it },
                placeholder = "Cari CN Unit, Notif/MO, deskripsi...",
                showAllDates = showAllDates,
                onToggleAllDates = { showAllDates = !showAllDates }
            )
        },
        isEmpty = filtered.isEmpty(),
        emptyText = "Belum ada data Mechanic Order List (MOL)."
    ) {
        items(filtered, key = { it.id }) { item ->
            val photos = item.photoUrls.ifEmpty { listOfNotNull(item.photoUrl) }.filter { it.isNotBlank() }
            OperationalRecordCard(
                title = "${item.cn} • MO: ${item.notifMo.ifBlank { "-" }}",
                subtitle = "${item.date} • HM ${item.hm} • ${item.parts.size} Part",
                body = item.moDescription,
                meta = "Mekanik: ${item.mechanics.joinToString(", ").ifBlank { "-" }}",
                statusText = "${item.parts.size} PART",
                statusColor = Cyan500,
                canEdit = canEdit,
                canDelete = canDelete,
                canExport = canExport,
                onClick = { onDetail(DetailTarget.MolDetail(item)) },
                onEdit = { onEdit(item) },
                onDelete = { onDelete(item) },
                onPdf = { onPdf(ReportEntityKind.MOL, item) },
                onShareWa = { onShareWa(WhatsAppFormatter.formatMolWhatsApp(item), photos) }
            )
        }
    }
}

@Composable
fun BusScreen(
    selectedDate: String,
    busList: List<BUSReportRecord>,
    settings: AppSettings,
    canCreate: Boolean,
    canEdit: Boolean,
    canDelete: Boolean,
    canExport: Boolean,
    onDateSelected: (String) -> Unit,
    onAdd: () -> Unit,
    onEdit: (BUSReportRecord) -> Unit,
    onDelete: (BUSReportRecord) -> Unit,
    onDetail: (DetailTarget) -> Unit,
    onPdf: (ReportEntityKind, Any) -> Unit,
    onShareWa: (String, List<String>) -> Unit
) {
    var search by remember { mutableStateOf("") }
    var showAllDates by remember { mutableStateOf(true) }

    val dateCounts = remember(busList) { busList.groupingBy { it.tanggal }.eachCount() }
    val filtered = remember(busList, selectedDate, search, showAllDates) {
        busList.filter { b ->
            (showAllDates || b.tanggal == selectedDate) &&
                (search.isBlank() ||
                    b.codeUnit.contains(search, true) ||
                    b.majorComponentDesc.contains(search, true) ||
                    b.actualProblemDescription.contains(search, true) ||
                    b.woMo.contains(search, true))
        }
    }

    OperationalScaffoldList(
        canCreate = canCreate,
        addLabel = "Buat BUS",
        onAdd = onAdd,
        headerContent = {
            ModuleCalendarSelector(
                selectedDate = selectedDate,
                dateRecordCounts = dateCounts,
                onSelectDate = { showAllDates = false; onDateSelected(it) }
            )
            SearchAndAllToggleRow(
                search = search,
                onSearchChange = { search = it },
                placeholder = "Cari Code Unit, komponen, problem...",
                showAllDates = showAllDates,
                onToggleAllDates = { showAllDates = !showAllDates }
            )
        },
        isEmpty = filtered.isEmpty(),
        emptyText = "Belum ada laporan Breakdown Update Sheet (BUS)."
    ) {
        items(filtered, key = { it.id }) { item ->
            val photos = item.photoUrls.ifEmpty { listOfNotNull(item.photoUrl) }.filter { it.isNotBlank() }
            val compPair = BusCatalog.formatBusCodePair(item.majorComponentCode, item.majorComponentDesc)
            OperationalRecordCard(
                title = "${item.codeUnit} • ${compPair.ifBlank { item.id }}",
                subtitle = "${item.tanggal} • HM ${item.hm} • WO: ${item.woMo.ifBlank { "-" }}",
                body = item.actualProblemDescription.ifBlank { item.receivedProblemDescription },
                meta = "Action: ${BusCatalog.formatBusCodePair(item.actionCode, item.actionDesc).ifBlank { item.actionRepair }} • Berulang: ${item.problemBerulang}",
                statusText = if (item.problemBerulang == "YA") "BERULANG" else "RFU ${item.rfuTime.ifBlank { "-" }}",
                statusColor = if (item.problemBerulang == "YA") Rose500 else Emerald500,
                canEdit = canEdit,
                canDelete = canDelete,
                canExport = canExport,
                onClick = { onDetail(DetailTarget.BusDetail(item)) },
                onEdit = { onEdit(item) },
                onDelete = { onDelete(item) },
                onPdf = { onPdf(ReportEntityKind.BUS, item) },
                onShareWa = { onShareWa(WhatsAppFormatter.formatBusWhatsApp(item, settings), photos) }
            )
        }
    }
}

@Composable
fun UnitsScreen(
    units: List<CodeUnit>,
    canManage: Boolean,
    onAdd: () -> Unit,
    onEdit: (CodeUnit) -> Unit,
    onDelete: (CodeUnit) -> Unit,
    onDetail: (DetailTarget) -> Unit
) {
    var search by remember { mutableStateOf("") }
    var statusFilter by remember { mutableStateOf<UnitStatus?>(null) }

    val filtered = remember(units, search, statusFilter) {
        units.filter { u ->
            (statusFilter == null || u.statusUnit == statusFilter) &&
                (search.isBlank() ||
                    u.codeUnit.contains(search, true) ||
                    u.egi.contains(search, true) ||
                    u.lokasiPit.contains(search, true) ||
                    u.brand.contains(search, true))
        }
    }

    OperationalScaffoldList(
        canCreate = canManage,
        addLabel = "Tambah Unit",
        onAdd = onAdd,
        headerContent = {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                label = { Text("Cari Code Unit, EGI, brand, lokasi PIT...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FilterChipButton("Semua (${units.size})", statusFilter == null, MaterialTheme.colorScheme.primary) { statusFilter = null }
                UnitStatus.entries.forEach { st ->
                    FilterChipButton(st.label, statusFilter == st, semanticStatusColor(st.label)) {
                        statusFilter = if (statusFilter == st) null else st
                    }
                }
            }
        },
        isEmpty = filtered.isEmpty(),
        emptyText = "Belum ada data Master Code Unit."
    ) {
        items(filtered, key = { it.id }) { unit ->
            val photos = unit.photoUrls.ifEmpty { listOfNotNull(unit.photoUrl) }.filter { it.isNotBlank() }
            OperationalRecordCard(
                title = "${unit.codeUnit} (${unit.egi.ifBlank { "-" }})",
                subtitle = "${unit.brand} • ${unit.tipeAlat} • Lokasi: ${unit.lokasiPit.ifBlank { "-" }}",
                body = "Current HM: ${unit.currentHm.toString().removeSuffix(".0")} Jam",
                meta = "Terakhir Inspeksi: ${unit.lastInspectionDate ?: "Belum"} • Foto: ${photos.size}",
                statusText = unit.statusUnit.label,
                canEdit = canManage,
                canDelete = canManage,
                canExport = false,
                onClick = { onDetail(DetailTarget.UnitDetail(unit)) },
                onEdit = { onEdit(unit) },
                onDelete = { onDelete(unit) },
                onPdf = {},
                onShareWa = {}
            )
        }
    }
}

@Composable
private fun OperationalScaffoldList(
    canCreate: Boolean,
    addLabel: String,
    onAdd: () -> Unit,
    headerContent: @Composable () -> Unit,
    isEmpty: Boolean,
    emptyText: String,
    itemsContent: androidx.compose.foundation.lazy.LazyListScope.() -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    headerContent()
                }
            }
            if (isEmpty) {
                item {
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
                            Text(emptyText, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            if (canCreate) {
                                Button(onClick = onAdd) {
                                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(addLabel)
                                }
                            }
                        }
                    }
                }
            } else {
                itemsContent()
            }
        }
        if (canCreate) {
            FloatingActionButton(
                onClick = onAdd,
                containerColor = IndustrialAmber,
                contentColor = Color.Black,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = addLabel)
            }
        }
    }
}

@Composable
private fun SearchAndAllToggleRow(
    search: String,
    onSearchChange: (String) -> Unit,
    placeholder: String,
    showAllDates: Boolean,
    onToggleAllDates: () -> Unit
) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        OutlinedTextField(
            value = search,
            onValueChange = onSearchChange,
            label = { Text(placeholder) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            singleLine = true,
            modifier = Modifier.weight(1f)
        )
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = if (showAllDates) IndustrialAmber else MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.clickable { onToggleAllDates() }
        ) {
            Text(
                if (showAllDates) "Semua Tgl" else "Tgl Ini",
                color = if (showAllDates) Color.Black else MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp)
            )
        }
    }
}

@Composable
private fun FilterChipButton(
    label: String,
    selected: Boolean,
    color: Color,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = if (selected) color else MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.clickable { onClick() }
    ) {
        Text(
            label,
            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        )
    }
}

@Composable
private fun OperationalRecordCard(
    title: String,
    subtitle: String,
    body: String,
    meta: String,
    statusText: String,
    statusColor: Color = semanticStatusColor(statusText),
    canEdit: Boolean,
    canDelete: Boolean,
    canExport: Boolean,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onPdf: () -> Unit,
    onShareWa: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth().clickable { onClick() }
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold)
                    Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                StatusBadge(statusText, statusColor)
            }
            if (body.isNotBlank()) {
                Text(body, style = MaterialTheme.typography.bodySmall, maxLines = 3, overflow = TextOverflow.Ellipsis)
            }
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text(meta, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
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
