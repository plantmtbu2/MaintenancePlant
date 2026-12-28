@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package com.pama.plant2.mechanics.ui.components

import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import com.pama.plant2.mechanics.data.util.ReportEntityKind
import com.pama.plant2.mechanics.domain.constants.ChecklistsCatalog
import com.pama.plant2.mechanics.domain.model.AddActivityItem
import com.pama.plant2.mechanics.domain.model.AppSettings
import com.pama.plant2.mechanics.domain.model.AuthUser
import com.pama.plant2.mechanics.domain.model.BAPRecord
import com.pama.plant2.mechanics.domain.model.BacklogItem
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
import com.pama.plant2.mechanics.domain.model.MidlifeItem
import com.pama.plant2.mechanics.domain.model.MidlifeStatus
import com.pama.plant2.mechanics.domain.model.PhotoEntityType
import com.pama.plant2.mechanics.domain.model.PlanningCategory
import com.pama.plant2.mechanics.domain.model.QAType
import com.pama.plant2.mechanics.domain.model.UnitStatus
import com.pama.plant2.mechanics.domain.usecase.DateTimeAndFilterUseCases
import com.pama.plant2.mechanics.domain.usecase.WhatsAppFormatter
import com.pama.plant2.mechanics.ui.theme.Cyan500
import com.pama.plant2.mechanics.ui.theme.Emerald500
import com.pama.plant2.mechanics.ui.theme.IndustrialAmber
import com.pama.plant2.mechanics.ui.theme.Rose500
import com.pama.plant2.mechanics.ui.theme.SkyBlue500

@Composable
fun InspectionFormSheet(
    isRigid: Boolean,
    qaType: QAType,
    defaultDate: String,
    existingRigid: DailyCheckRigid? = null,
    existingArtic: DailyCheckArtic? = null,
    units: List<CodeUnit>,
    backlogs: List<BacklogItem> = emptyList(),
    midlifeList: List<MidlifeItem> = emptyList(),
    activities: List<AddActivityItem> = emptyList(),
    user: AuthUser?,
    settings: AppSettings,
    onFormOpenChanged: (Boolean) -> Unit,
    onProcessPhotos: suspend (PhotoEntityType, String, List<Uri>, Int) -> List<String>,
    onPreviewPhoto: (List<String>, Int) -> Unit,
    onSaveRigid: (DailyCheckRigid, isEdit: Boolean) -> Unit,
    onSaveArtic: (DailyCheckArtic, isEdit: Boolean) -> Unit,
    onQuickAddBacklog: ((codeUnit: String, source: BacklogSource, inspectionId: String) -> Unit)? = null,
    onQuickAddMidlife: ((codeUnit: String, inspectionId: String) -> Unit)? = null,
    onQuickAddActivity: ((codeUnit: String, inspectionId: String) -> Unit)? = null,
    onPrintPdf: ((ReportEntityKind, Any) -> Unit)? = null,
    onShareWaGroup: ((String, List<String>) -> Unit)? = null,
    onDismiss: () -> Unit
) {
    DisposableEffect(Unit) {
        onFormOpenChanged(true)
        onDispose { onFormOpenChanged(false) }
    }

    val isEdit = existingRigid != null || existingArtic != null
    val recordId = remember {
        existingRigid?.id ?: existingArtic?.id ?: buildString {
            val prefix = when (qaType) {
                QAType.QA1_PRE -> "QA1"
                QAType.QA7_FINAL -> "QA7"
                QAType.DAILY_INSPECTION -> "DAILY"
            }
            append("$prefix-${if (isRigid) "RGD" else "ART"}-${System.currentTimeMillis().toString().takeLast(6)}")
        }
    }

    var codeUnit by remember { mutableStateOf(existingRigid?.codeUnit ?: existingArtic?.codeUnit.orEmpty()) }
    var egi by remember { mutableStateOf(existingRigid?.egi ?: existingArtic?.egi.orEmpty()) }
    var tanggal by remember { mutableStateOf(existingRigid?.tanggal ?: existingArtic?.tanggal ?: defaultDate) }
    var status by remember {
        mutableStateOf(existingRigid?.status ?: existingArtic?.status ?: InspectionUnitStatus.RUNNING)
    }
    var planningCategory by remember {
        mutableStateOf(existingRigid?.planningCategory ?: existingArtic?.planningCategory ?: PlanningCategory.PLANNED)
    }
    var startTime by remember {
        mutableStateOf(existingRigid?.startTime ?: existingArtic?.startTime ?: settings.inspection.defaultStartTime)
    }
    var finishTime by remember {
        mutableStateOf(existingRigid?.finishTime ?: existingArtic?.finishTime ?: DateTimeAndFilterUseCases.nowHHMM())
    }
    var manualTotalJam by remember {
        mutableStateOf(
            existingRigid?.totalJam
                ?: existingArtic?.totalJam
                ?: DateTimeAndFilterUseCases.calculateDurationLabel(
                    existingRigid?.startTime ?: existingArtic?.startTime ?: settings.inspection.defaultStartTime,
                    existingRigid?.finishTime ?: existingArtic?.finishTime ?: DateTimeAndFilterUseCases.nowHHMM()
                )
        )
    }
    var hmUnitStr by remember {
        val initialHm = existingRigid?.hmUnit ?: existingArtic?.hmUnit ?: 0.0
        mutableStateOf(if (initialHm > 0) initialHm.toString().removeSuffix(".0") else "")
    }
    var picMekanik by remember {
        mutableStateOf(existingRigid?.picMekanik ?: existingArtic?.picMekanik ?: user?.displayName.orEmpty())
    }
    var validator by remember {
        mutableStateOf(existingRigid?.divalidasiOleh ?: existingArtic?.divalidasiOleh ?: settings.inspection.defaultValidatorName)
    }
    var temuan by remember {
        mutableStateOf(existingRigid?.temuanDeviasi ?: existingArtic?.temuanDeviasi.orEmpty())
    }
    var photos by remember {
        val initP = existingRigid?.photoUrls?.ifEmpty { listOfNotNull(existingRigid.photoUrl) }
            ?: existingArtic?.photoUrls?.ifEmpty { listOfNotNull(existingArtic.photoUrl) }
            ?: emptyList()
        mutableStateOf(initP)
    }

    val checklistDefs = remember(isRigid, settings) {
        val raw = if (isRigid) settings.inspection.rigidChecklist else settings.inspection.articChecklist
        val active = raw.filter { it.enabled }
        active.ifEmpty {
            if (isRigid) ChecklistsCatalog.DEFAULT_RIGID_CHECKLIST else ChecklistsCatalog.DEFAULT_ARTIC_CHECKLIST
        }
    }

    val itemStates = remember {
        val existingList = existingRigid?.items ?: existingArtic?.items ?: emptyList()
        mutableStateListOf<ChecklistItemStatus>().apply {
            checklistDefs.forEach { def ->
                val found = existingList.firstOrNull { it.id == def.id || it.name == def.name }
                add(
                    found ?: ChecklistItemStatus(
                        id = def.id,
                        name = def.name,
                        status = ChecklistItemStatusType.OK,
                        value = def.defaultVal.orEmpty(),
                        unit = def.unit,
                        remark = ""
                    )
                )
            }
        }
    }

    var errorText by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 640.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${if (isEdit) "Edit" else "Input"} ${qaType.label} (${if (isRigid) "Rigid" else "Artic"})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text("ID: $recordId", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, contentDescription = "Tutup") }
            }

            CodeUnitSelectorField(
                value = codeUnit,
                units = units,
                filterPredicate = { u ->
                    if (isRigid) DateTimeAndFilterUseCases.isRigidUnitCode(u.codeUnit, settings)
                    else DateTimeAndFilterUseCases.isArticUnitCode(u.codeUnit, settings)
                },
                onSelectUnit = { match, typed ->
                    codeUnit = typed
                    if (match != null) {
                        if (match.egi.isNotBlank()) egi = match.egi
                        if (match.currentHm > 0 && hmUnitStr.isBlank()) {
                            hmUnitStr = match.currentHm.toString().removeSuffix(".0")
                        }
                    }
                }
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = egi,
                    onValueChange = { egi = it.uppercase() },
                    label = { Text("EGI") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = hmUnitStr,
                    onValueChange = { hmUnitStr = it.filter { ch -> ch.isDigit() || ch == '.' } },
                    label = { Text("HM Unit (Wajib KPI)") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = tanggal,
                    onValueChange = { tanggal = it },
                    label = { Text("Tanggal (YYYY-MM-DD)") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = startTime,
                    onValueChange = { startTime = it },
                    label = { Text("Start") },
                    singleLine = true,
                    modifier = Modifier.weight(0.6f)
                )
                OutlinedTextField(
                    value = finishTime,
                    onValueChange = { finishTime = it },
                    label = { Text("Finish") },
                    singleLine = true,
                    modifier = Modifier.weight(0.6f)
                )
            }

            val computedDuration = remember(startTime, finishTime) {
                DateTimeAndFilterUseCases.calculateDurationLabel(startTime, finishTime)
            }
            if (settings.inspection.autoCalculateDuration) {
                Text(
                    "Durasi Otomatis: $computedDuration",
                    style = MaterialTheme.typography.labelSmall,
                    color = Cyan500
                )
            } else {
                OutlinedTextField(
                    value = manualTotalJam,
                    onValueChange = { manualTotalJam = it },
                    label = { Text("Total Jam Inspeksi (Manual)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Text("Kategori Plan & Status Unit", style = MaterialTheme.typography.labelMedium)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                PlanningCategory.entries.forEach { cat ->
                    val sel = cat == planningCategory
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (sel) IndustrialAmber else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.clickable { planningCategory = cat }
                    ) {
                        Text(cat.label, color = if (sel) Color.Black else MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                    }
                }
                InspectionUnitStatus.entries.forEach { st ->
                    val sel = st == status
                    val c = semanticStatusColor(st.label)
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (sel) c else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.clickable { status = st }
                    ) {
                        Text(st.label, color = if (sel) Color.White else MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = picMekanik,
                    onValueChange = { picMekanik = it },
                    label = { Text("PIC Mekanik") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = validator,
                    onValueChange = { validator = it },
                    label = { Text("Divalidasi Oleh") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            HorizontalDivider()

            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text("Checklist (${itemStates.size} Item)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                TextButton(onClick = {
                    for (i in itemStates.indices) {
                        itemStates[i] = itemStates[i].copy(status = ChecklistItemStatusType.OK)
                    }
                }) {
                    Text("Set Semua OK", color = Emerald500)
                }
            }

            itemStates.forEachIndexed { idx, item ->
                val def = checklistDefs.getOrNull(idx)
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(item.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            ChecklistItemStatusType.entries.forEach { st ->
                                val sel = item.status == st
                                val c = semanticStatusColor(st.label)
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = if (sel) c else MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, if (sel) c else MaterialTheme.colorScheme.outline),
                                    modifier = Modifier.clickable {
                                        itemStates[idx] = item.copy(status = st)
                                    }
                                ) {
                                    Text(
                                        st.label,
                                        color = if (sel) Color.White else MaterialTheme.colorScheme.onSurface,
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                        if (def?.type == ChecklistFieldType.MEASUREMENT) {
                            OutlinedTextField(
                                value = item.value.orEmpty(),
                                onValueChange = { v -> itemStates[idx] = item.copy(value = v) },
                                label = { Text("Nilai (${def.unit.orEmpty()}) • ${def.placeholder.orEmpty()}") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        if (item.status == ChecklistItemStatusType.DEFECT || item.status == ChecklistItemStatusType.MONITOR || !item.remark.isNullOrBlank()) {
                            OutlinedTextField(
                                value = item.remark.orEmpty(),
                                onValueChange = { r -> itemStates[idx] = item.copy(remark = r) },
                                label = { Text("Catatan / Remark") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            OutlinedTextField(
                value = temuan,
                onValueChange = { temuan = it },
                label = { Text("Ringkasan Temuan / Deviasi Tambahan") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )

            PhotoUploaderSection(
                photos = photos,
                maxPhotos = settings.system.maxPhotoUpload,
                entityType = if (isRigid) PhotoEntityType.DAILY_RIGID else PhotoEntityType.DAILY_ARTIC,
                recordId = recordId,
                onProcessUris = onProcessPhotos,
                onPhotosChanged = { photos = it },
                onPreviewPhoto = onPreviewPhoto
            )

            val cleanUnit = codeUnit.trim().uppercase()
            val linkedUnitBacklogs = remember(backlogs, cleanUnit) {
                if (cleanUnit.isBlank()) emptyList() else backlogs.filter { it.codeUnit.equals(cleanUnit, ignoreCase = true) }
            }
            val linkedUnitMidlife = remember(midlifeList, cleanUnit) {
                if (cleanUnit.isBlank()) emptyList() else midlifeList.filter { it.codeUnit.equals(cleanUnit, ignoreCase = true) }
            }
            val linkedUnitActivities = remember(activities, cleanUnit) {
                if (cleanUnit.isBlank()) emptyList() else activities.filter { it.codeUnit.equals(cleanUnit, ignoreCase = true) }
            }
            val activeBacklogCount = linkedUnitBacklogs.count { it.status != BacklogStatus.CLOSED }
            val activeMidlifeCount = linkedUnitMidlife.count { it.status != MidlifeStatus.CLOSED }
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

            if (cleanUnit.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            "Rekap & Tambah Cepat Unit $cleanUnit",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            StatusBadge("Backlog Aktif: $activeBacklogCount", Rose500)
                            StatusBadge("Midlife Aktif: $activeMidlifeCount", Cyan500)
                            StatusBadge("Add Activity: ${linkedUnitActivities.size}", Emerald500)
                        }
                        if (onQuickAddBacklog != null || onQuickAddMidlife != null || onQuickAddActivity != null) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                                if (onQuickAddBacklog != null) {
                                    OutlinedButton(
                                        onClick = { onQuickAddBacklog(cleanUnit, quickBacklogSource, recordId) },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Text("Backlog", style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                                if (onQuickAddMidlife != null) {
                                    OutlinedButton(
                                        onClick = { onQuickAddMidlife(cleanUnit, recordId) },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Text("Midlife", style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                                if (onQuickAddActivity != null) {
                                    OutlinedButton(
                                        onClick = { onQuickAddActivity(cleanUnit, recordId) },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Text("Activity", style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (!errorText.isNullOrBlank()) {
                Text(errorText.orEmpty(), color = Rose500, style = MaterialTheme.typography.bodySmall)
            }

            if (isEdit && (onPrintPdf != null || onShareWaGroup != null)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    if (onPrintPdf != null) {
                        OutlinedButton(
                            onClick = {
                                if (isRigid && existingRigid != null) onPrintPdf(ReportEntityKind.DAILY_RIGID, existingRigid)
                                else if (!isRigid && existingArtic != null) onPrintPdf(ReportEntityKind.DAILY_ARTIC, existingArtic)
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("PDF")
                        }
                    }
                    if (onShareWaGroup != null) {
                        Button(
                            onClick = {
                                if (isRigid && existingRigid != null) {
                                    val txt = WhatsAppFormatter.formatDailyRigidWhatsApp(existingRigid, backlogs, activities, settings, midlifeList)
                                    val ph = (existingRigid.photoUrls.ifEmpty { listOfNotNull(existingRigid.photoUrl) } +
                                        WhatsAppFormatter.getUnitBacklogAndActivityPhotos(existingRigid.codeUnit, backlogs, activities, midlifeList)).distinct()
                                    onShareWaGroup(txt, ph)
                                } else if (!isRigid && existingArtic != null) {
                                    val txt = WhatsAppFormatter.formatDailyArticWhatsApp(existingArtic, backlogs, activities, settings, midlifeList)
                                    val ph = (existingArtic.photoUrls.ifEmpty { listOfNotNull(existingArtic.photoUrl) } +
                                        WhatsAppFormatter.getUnitBacklogAndActivityPhotos(existingArtic.codeUnit, backlogs, activities, midlifeList)).distinct()
                                    onShareWaGroup(txt, ph)
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Emerald500),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Share WA")
                        }
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) { Text("Batal") }
                Button(
                    onClick = {
                        if (codeUnit.isBlank()) {
                            errorText = "Code Unit wajib diisi."
                            return@Button
                        }
                        if (settings.inspection.requireValidator && validator.isBlank()) {
                            errorText = "Nama validator wajib diisi sesuai pengaturan."
                            return@Button
                        }
                        val hmVal = hmUnitStr.toDoubleOrNull() ?: 0.0
                        val duration = if (settings.inspection.autoCalculateDuration) {
                            DateTimeAndFilterUseCases.calculateDurationLabel(startTime, finishTime)
                        } else {
                            manualTotalJam.trim().ifBlank { DateTimeAndFilterUseCases.calculateDurationLabel(startTime, finishTime) }
                        }
                        if (isRigid) {
                            onSaveRigid(
                                DailyCheckRigid(
                                    id = recordId,
                                    qaType = qaType,
                                    planningCategory = planningCategory,
                                    codeUnit = cleanUnit,
                                    egi = egi.trim(),
                                    tanggal = DateTimeAndFilterUseCases.formatDateForInput(tanggal),
                                    status = status,
                                    startTime = startTime,
                                    finishTime = finishTime,
                                    totalJam = duration,
                                    hmUnit = hmVal,
                                    picMekanik = picMekanik.trim(),
                                    divalidasiOleh = validator.trim(),
                                    items = itemStates.toList(),
                                    temuanDeviasi = temuan.trim().ifBlank { null },
                                    jumlahBacklog = activeBacklogCount,
                                    jumlahAktivitas = linkedUnitActivities.size,
                                    photoUrl = photos.firstOrNull(),
                                    photoUrls = photos,
                                    createdAt = existingRigid?.createdAt ?: java.time.Instant.now().toString()
                                ),
                                isEdit
                            )
                        } else {
                            onSaveArtic(
                                DailyCheckArtic(
                                    id = recordId,
                                    qaType = qaType,
                                    planningCategory = planningCategory,
                                    codeUnit = cleanUnit,
                                    egi = egi.trim(),
                                    tanggal = DateTimeAndFilterUseCases.formatDateForInput(tanggal),
                                    status = status,
                                    startTime = startTime,
                                    finishTime = finishTime,
                                    totalJam = duration,
                                    hmUnit = hmVal,
                                    picMekanik = picMekanik.trim(),
                                    divalidasiOleh = validator.trim(),
                                    items = itemStates.toList(),
                                    temuanDeviasi = temuan.trim().ifBlank { null },
                                    jumlahBacklog = activeBacklogCount,
                                    jumlahAktivitas = linkedUnitActivities.size,
                                    photoUrl = photos.firstOrNull(),
                                    photoUrls = photos,
                                    createdAt = existingArtic?.createdAt ?: java.time.Instant.now().toString()
                                ),
                                isEdit
                            )
                        }
                        onDismiss()
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Simpan Inspeksi")
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
fun BapFormSheet(
    existing: BAPRecord? = null,
    defaultDate: String,
    units: List<CodeUnit>,
    user: AuthUser?,
    settings: AppSettings,
    onFormOpenChanged: (Boolean) -> Unit,
    onProcessPhotos: suspend (PhotoEntityType, String, List<Uri>, Int) -> List<String>,
    onPreviewPhoto: (List<String>, Int) -> Unit,
    onSave: (BAPRecord, isEdit: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    DisposableEffect(Unit) {
        onFormOpenChanged(true)
        onDispose { onFormOpenChanged(false) }
    }

    val isEdit = existing != null
    val recordId = remember { existing?.id ?: "BAP-${System.currentTimeMillis().toString().takeLast(6)}" }
    var codeUnit by remember { mutableStateOf(existing?.codeUnit.orEmpty()) }
    var hmStr by remember { mutableStateOf(if ((existing?.hm ?: 0.0) > 0) existing!!.hm.toString().removeSuffix(".0") else "") }
    var mo by remember { mutableStateOf(existing?.mo.orEmpty()) }
    var lokasi by remember { mutableStateOf(existing?.lokasiPekerjaan ?: settings.unit.defaultLocations.firstOrNull().orEmpty()) }
    var estimasi by remember { mutableStateOf(existing?.estimasiPekerjaan ?: "4 Jam") }
    var tanggal by remember { mutableStateOf(existing?.tanggal ?: defaultDate) }
    var jam by remember { mutableStateOf(existing?.jam ?: DateTimeAndFilterUseCases.nowHHMM()) }
    var pic by remember { mutableStateOf(existing?.picMekanik ?: user?.displayName.orEmpty()) }
    var kerusakan by remember { mutableStateOf(existing?.kerusakan.orEmpty()) }
    var catatan by remember { mutableStateOf(existing?.catatanTambahan.orEmpty()) }
    var status by remember { mutableStateOf(existing?.status ?: settings.operational.defaultBapStatus) }
    var photos by remember { mutableStateOf(existing?.photoUrls?.ifEmpty { listOfNotNull(existing.photoUrl) } ?: emptyList()) }
    var err by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 640.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(if (isEdit) "Edit BAP ($recordId)" else "Input BAP Kerusakan Unit", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            CodeUnitSelectorField(
                value = codeUnit,
                units = units,
                onSelectUnit = { match, typed ->
                    codeUnit = typed
                    if (match != null && hmStr.isBlank() && match.currentHm > 0) {
                        hmStr = match.currentHm.toString().removeSuffix(".0")
                    }
                    if (match != null && match.lokasiPit.isNotBlank()) lokasi = match.lokasiPit
                }
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = hmStr, onValueChange = { hmStr = it.filter { c -> c.isDigit() || c == '.' } }, label = { Text("HM") }, singleLine = true, modifier = Modifier.weight(1f))
                OutlinedTextField(value = mo, onValueChange = { mo = it }, label = { Text("No. MO / WO") }, singleLine = true, modifier = Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = lokasi, onValueChange = { lokasi = it }, label = { Text("Lokasi Pekerjaan") }, singleLine = true, modifier = Modifier.weight(1f))
                OutlinedTextField(value = estimasi, onValueChange = { estimasi = it }, label = { Text("Estimasi Pekerjaan") }, singleLine = true, modifier = Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = tanggal, onValueChange = { tanggal = it }, label = { Text("Tanggal") }, singleLine = true, modifier = Modifier.weight(1f))
                OutlinedTextField(value = jam, onValueChange = { jam = it }, label = { Text("Jam") }, singleLine = true, modifier = Modifier.weight(0.7f))
            }
            OutlinedTextField(value = pic, onValueChange = { pic = it }, label = { Text("PIC Mekanik") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = kerusakan, onValueChange = { kerusakan = it }, label = { Text("Deskripsi Kerusakan *") }, minLines = 3, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = catatan, onValueChange = { catatan = it }, label = { Text("Catatan Tambahan") }, minLines = 2, modifier = Modifier.fillMaxWidth())

            Text("Status BAP", style = MaterialTheme.typography.labelMedium)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                BapStatus.entries.forEach { st ->
                    val sel = st == status
                    val c = semanticStatusColor(st.label)
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (sel) c else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.clickable { status = st }
                    ) {
                        Text(st.label, color = if (sel) Color.White else MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                    }
                }
            }

            PhotoUploaderSection(
                photos = photos,
                maxPhotos = settings.system.maxPhotoUpload,
                entityType = PhotoEntityType.BAP,
                recordId = recordId,
                onProcessUris = onProcessPhotos,
                onPhotosChanged = { photos = it },
                onPreviewPhoto = onPreviewPhoto
            )

            if (!err.isNullOrBlank()) Text(err.orEmpty(), color = Rose500, style = MaterialTheme.typography.bodySmall)

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) { Text("Batal") }
                Button(
                    onClick = {
                        if (codeUnit.isBlank() || kerusakan.isBlank()) {
                            err = "Code Unit dan Deskripsi Kerusakan wajib diisi."
                            return@Button
                        }
                        if (settings.operational.requireBapMo && mo.isBlank()) {
                            err = "Nomor MO wajib diisi sesuai pengaturan."
                            return@Button
                        }
                        onSave(
                            BAPRecord(
                                id = recordId,
                                codeUnit = codeUnit.trim().uppercase(),
                                hm = hmStr.toDoubleOrNull() ?: 0.0,
                                kerusakan = kerusakan.trim(),
                                estimasiPekerjaan = estimasi.trim(),
                                lokasiPekerjaan = lokasi.trim(),
                                mo = mo.trim(),
                                tanggal = DateTimeAndFilterUseCases.formatDateForInput(tanggal),
                                jam = jam.trim(),
                                picMekanik = pic.trim(),
                                status = status,
                                catatanTambahan = catatan.trim().ifBlank { null },
                                photoUrl = photos.firstOrNull(),
                                photoUrls = photos,
                                createdAt = existing?.createdAt ?: java.time.Instant.now().toString()
                            ),
                            isEdit
                        )
                        onDismiss()
                    },
                    modifier = Modifier.weight(1f)
                ) { Text("Simpan BAP") }
            }
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
fun CodeUnitFormSheet(
    existing: CodeUnit? = null,
    settings: AppSettings,
    onFormOpenChanged: (Boolean) -> Unit,
    onProcessPhotos: suspend (PhotoEntityType, String, List<Uri>, Int) -> List<String>,
    onPreviewPhoto: (List<String>, Int) -> Unit,
    onSave: (CodeUnit, isEdit: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    DisposableEffect(Unit) {
        onFormOpenChanged(true)
        onDispose { onFormOpenChanged(false) }
    }

    val isEdit = existing != null
    val recordId = remember { existing?.id ?: "CU-${System.currentTimeMillis().toString().takeLast(6)}" }
    var codeUnit by remember { mutableStateOf(existing?.codeUnit.orEmpty()) }
    var egi by remember { mutableStateOf(existing?.egi.orEmpty()) }
    var tipeAlat by remember { mutableStateOf(existing?.tipeAlat ?: "Rigid Dump Truck") }
    var brand by remember { mutableStateOf(existing?.brand ?: "Caterpillar") }
    var lokasiPit by remember { mutableStateOf(existing?.lokasiPit ?: settings.unit.defaultLocations.firstOrNull() ?: "PIT Area") }
    var hmStr by remember { mutableStateOf(if ((existing?.currentHm ?: 0.0) > 0) existing!!.currentHm.toString().removeSuffix(".0") else "0") }
    var status by remember { mutableStateOf(existing?.statusUnit ?: settings.operational.defaultUnitStatus) }
    var photos by remember { mutableStateOf(existing?.photoUrls?.ifEmpty { listOfNotNull(existing.photoUrl) } ?: emptyList()) }
    var err by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 620.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(if (isEdit) "Edit Master Unit ($codeUnit)" else "Tambah Master Code Unit", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            OutlinedTextField(value = codeUnit, onValueChange = { codeUnit = it.uppercase() }, label = { Text("Code Unit (Mis. DT-201, GR-05) *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = egi, onValueChange = { egi = it.uppercase() }, label = { Text("EGI / Model") }, singleLine = true, modifier = Modifier.weight(1f))
                OutlinedTextField(value = brand, onValueChange = { brand = it }, label = { Text("Brand") }, singleLine = true, modifier = Modifier.weight(1f))
            }
            OutlinedTextField(value = tipeAlat, onValueChange = { tipeAlat = it }, label = { Text("Tipe Alat") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = lokasiPit, onValueChange = { lokasiPit = it }, label = { Text("Lokasi PIT") }, singleLine = true, modifier = Modifier.weight(1f))
                OutlinedTextField(value = hmStr, onValueChange = { hmStr = it.filter { c -> c.isDigit() || c == '.' } }, label = { Text("Current HM") }, singleLine = true, modifier = Modifier.weight(0.7f))
            }

            Text("Status Unit", style = MaterialTheme.typography.labelMedium)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                UnitStatus.entries.forEach { st ->
                    val sel = st == status
                    val c = semanticStatusColor(st.label)
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (sel) c else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.clickable { status = st }
                    ) {
                        Text(st.label, color = if (sel) Color.White else MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                    }
                }
            }

            PhotoUploaderSection(
                photos = photos,
                maxPhotos = settings.system.maxPhotoUpload,
                entityType = PhotoEntityType.UNITS,
                recordId = recordId,
                onProcessUris = onProcessPhotos,
                onPhotosChanged = { photos = it },
                onPreviewPhoto = onPreviewPhoto
            )

            if (!err.isNullOrBlank()) Text(err.orEmpty(), color = Rose500, style = MaterialTheme.typography.bodySmall)

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) { Text("Batal") }
                Button(
                    onClick = {
                        if (codeUnit.isBlank()) {
                            err = "Code Unit wajib diisi."
                            return@Button
                        }
                        onSave(
                            CodeUnit(
                                id = recordId,
                                codeUnit = codeUnit.trim().uppercase(),
                                egi = egi.trim(),
                                tipeAlat = tipeAlat.trim(),
                                brand = brand.trim(),
                                lokasiPit = lokasiPit.trim(),
                                currentHm = hmStr.toDoubleOrNull() ?: 0.0,
                                statusUnit = status,
                                lastInspectionDate = existing?.lastInspectionDate,
                                photoUrl = photos.firstOrNull(),
                                photoUrls = photos
                            ),
                            isEdit
                        )
                        onDismiss()
                    },
                    modifier = Modifier.weight(1f)
                ) { Text("Simpan Unit") }
            }
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}
