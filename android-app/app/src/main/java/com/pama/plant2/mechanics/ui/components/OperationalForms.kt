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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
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
import com.pama.plant2.mechanics.domain.constants.BusCatalog
import com.pama.plant2.mechanics.domain.constants.BusCodeItem
import com.pama.plant2.mechanics.domain.model.ActivityStatus
import com.pama.plant2.mechanics.domain.model.AddActivityItem
import com.pama.plant2.mechanics.domain.model.AppSettings
import com.pama.plant2.mechanics.domain.model.AuthUser
import com.pama.plant2.mechanics.domain.model.BUSReportRecord
import com.pama.plant2.mechanics.domain.model.BacklogItem
import com.pama.plant2.mechanics.domain.model.BacklogPart
import com.pama.plant2.mechanics.domain.model.BacklogSource
import com.pama.plant2.mechanics.domain.model.BacklogStatus
import com.pama.plant2.mechanics.domain.model.CodeUnit
import com.pama.plant2.mechanics.domain.model.MOLPartItem
import com.pama.plant2.mechanics.domain.model.MOLRecord
import com.pama.plant2.mechanics.domain.model.MidlifeItem
import com.pama.plant2.mechanics.domain.model.MidlifeStatus
import com.pama.plant2.mechanics.domain.model.PhotoEntityType
import com.pama.plant2.mechanics.domain.usecase.DateTimeAndFilterUseCases
import com.pama.plant2.mechanics.ui.theme.Cyan500
import com.pama.plant2.mechanics.ui.theme.Rose500
import java.time.Instant
import java.util.UUID

@Composable
fun BacklogFormSheet(
    defaultDate: String,
    existing: BacklogItem? = null,
    prefillCodeUnit: String = "",
    prefillSource: BacklogSource = BacklogSource.MANUAL,
    prefillRelatedInspectionId: String? = null,
    units: List<CodeUnit>,
    user: AuthUser?,
    settings: AppSettings,
    onFormOpenChanged: (Boolean) -> Unit,
    onProcessPhotos: suspend (PhotoEntityType, String, List<Uri>, Int) -> List<String>,
    onPreviewPhoto: (List<String>, Int) -> Unit,
    onSave: (BacklogItem, isEdit: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    DisposableEffect(Unit) {
        onFormOpenChanged(true)
        onDispose { onFormOpenChanged(false) }
    }

    val isEdit = existing != null
    val recordId = remember { existing?.id ?: "BL-${System.currentTimeMillis().toString().takeLast(6)}" }
    val autoPrefix = remember(settings.operational) {
        if (settings.operational.enableAutoBcsPrefix && settings.operational.backlogAutoPrefixText.isNotBlank()) {
            settings.operational.backlogAutoPrefixText.trim()
        } else ""
    }

    var codeUnit by remember { mutableStateOf(existing?.codeUnit ?: prefillCodeUnit) }
    var moBacklog by remember {
        mutableStateOf(
            existing?.moBacklog ?: if (autoPrefix.isNotBlank()) "$autoPrefix " else ""
        )
    }
    var nomorReservasi by remember { mutableStateOf(existing?.nomorReservasi.orEmpty()) }
    var deskripsiBacklog by remember { mutableStateOf(existing?.deskripsiBacklog.orEmpty()) }
    var sumberTemuan by remember { mutableStateOf(existing?.sumberTemuan ?: prefillSource) }
    var status by remember { mutableStateOf(existing?.status ?: settings.operational.defaultBacklogStatus) }
    var tanggalTemuan by remember { mutableStateOf(existing?.tanggalTemuan ?: defaultDate) }
    var pic by remember { mutableStateOf(existing?.pic ?: user?.displayName.orEmpty()) }
    var photos by remember { mutableStateOf(existing?.photoUrls?.ifEmpty { listOfNotNull(existing.photoUrl) } ?: emptyList()) }
    var err by remember { mutableStateOf<String?>(null) }

    val partRows = remember {
        val initial = existing?.parts?.ifEmpty {
            if (existing.partNumber.isNotBlank() || existing.deskripsiPart.isNotBlank()) {
                listOf(BacklogPart("bp-0", existing.partNumber, existing.deskripsiPart, existing.qty.ifBlank { "1" }))
            } else {
                listOf(BacklogPart(UUID.randomUUID().toString().take(8), "", "", "1"))
            }
        } ?: listOf(BacklogPart(UUID.randomUUID().toString().take(8), "", "", "1"))
        mutableStateListOf(*initial.toTypedArray())
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 650.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text(
                    if (isEdit) "Edit Backlog ($codeUnit)" else "Tambah Temuan Backlog",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, contentDescription = "Tutup") }
            }

            CodeUnitSelectorField(
                value = codeUnit,
                units = units,
                onSelectUnit = { _, typed -> codeUnit = typed }
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = moBacklog,
                    onValueChange = { moBacklog = it },
                    label = { Text("No. MO / BCS") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = nomorReservasi,
                    onValueChange = { nomorReservasi = it },
                    label = { Text("No. Reservasi") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = tanggalTemuan,
                    onValueChange = { tanggalTemuan = it },
                    label = { Text("Tanggal Temuan") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = pic,
                    onValueChange = { pic = it },
                    label = { Text("PIC Mekanik") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            OutlinedTextField(
                value = deskripsiBacklog,
                onValueChange = { deskripsiBacklog = it },
                label = { Text("Deskripsi Backlog / Kerusakan *") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )

            Text("Sumber Temuan", style = MaterialTheme.typography.labelMedium)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                BacklogSource.entries.forEach { src ->
                    val sel = src == sumberTemuan
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (sel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.clickable { sumberTemuan = src }
                    ) {
                        Text(
                            src.label,
                            color = if (sel) Color.White else MaterialTheme.colorScheme.onSurface,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            Text("Status Backlog", style = MaterialTheme.typography.labelMedium)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                BacklogStatus.entries.forEach { st ->
                    val sel = st == status
                    val c = semanticStatusColor(st.label)
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (sel) c else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.clickable { status = st }
                    ) {
                        Text(
                            st.label,
                            color = if (sel) Color.White else MaterialTheme.colorScheme.onSurface,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            HorizontalDivider()
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text("Kebutuhan Sparepart (${partRows.size})", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                TextButton(onClick = {
                    partRows.add(BacklogPart(UUID.randomUUID().toString().take(8), "", "", "1"))
                }) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Text("Tambah Part")
                }
            }

            partRows.forEachIndexed { idx, part ->
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Part #${idx + 1}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f))
                            if (partRows.size > 1) {
                                IconButton(
                                    onClick = { partRows.removeAt(idx) },
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = "Hapus Part", tint = Rose500, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedTextField(
                                value = part.partNumber,
                                onValueChange = { partRows[idx] = part.copy(partNumber = it) },
                                label = { Text("Part Number") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = part.qty,
                                onValueChange = { partRows[idx] = part.copy(qty = it) },
                                label = { Text("Qty") },
                                singleLine = true,
                                modifier = Modifier.weight(0.45f)
                            )
                        }
                        OutlinedTextField(
                            value = part.deskripsiPart,
                            onValueChange = { partRows[idx] = part.copy(deskripsiPart = it) },
                            label = { Text("Deskripsi Part") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            PhotoUploaderSection(
                photos = photos,
                maxPhotos = settings.system.maxPhotoUpload,
                entityType = PhotoEntityType.BACKLOG,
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
                        if (codeUnit.isBlank() || deskripsiBacklog.isBlank()) {
                            err = "Code Unit dan Deskripsi Backlog wajib diisi."
                            return@Button
                        }
                        val validParts = partRows.filter {
                            it.partNumber.isNotBlank() || it.deskripsiPart.isNotBlank()
                        }
                        val firstPart = validParts.firstOrNull()
                        onSave(
                            BacklogItem(
                                id = recordId,
                                codeUnit = codeUnit.trim().uppercase(),
                                moBacklog = moBacklog.trim(),
                                nomorReservasi = nomorReservasi.trim(),
                                deskripsiBacklog = deskripsiBacklog.trim(),
                                parts = validParts,
                                partNumber = firstPart?.partNumber.orEmpty(),
                                deskripsiPart = firstPart?.deskripsiPart.orEmpty(),
                                qty = firstPart?.qty.orEmpty().ifBlank { "1" },
                                sumberTemuan = sumberTemuan,
                                status = status,
                                tanggalTemuan = DateTimeAndFilterUseCases.formatDateForInput(tanggalTemuan),
                                pic = pic.trim(),
                                relatedInspectionId = existing?.relatedInspectionId ?: prefillRelatedInspectionId,
                                photoUrl = photos.firstOrNull(),
                                photoUrls = photos,
                                createdAt = existing?.createdAt ?: Instant.now().toString()
                            ),
                            isEdit
                        )
                        onDismiss()
                    },
                    modifier = Modifier.weight(1f)
                ) { Text("Simpan Backlog") }
            }
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
fun MidlifeFormSheet(
    defaultDate: String,
    existing: MidlifeItem? = null,
    prefillCodeUnit: String = "",
    prefillRelatedInspectionId: String? = null,
    units: List<CodeUnit>,
    user: AuthUser?,
    settings: AppSettings,
    onFormOpenChanged: (Boolean) -> Unit,
    onProcessPhotos: suspend (PhotoEntityType, String, List<Uri>, Int) -> List<String>,
    onPreviewPhoto: (List<String>, Int) -> Unit,
    onSave: (MidlifeItem, isEdit: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    DisposableEffect(Unit) {
        onFormOpenChanged(true)
        onDispose { onFormOpenChanged(false) }
    }

    val isEdit = existing != null
    val recordId = remember { existing?.id ?: "ML-${System.currentTimeMillis().toString().takeLast(6)}" }
    var codeUnit by remember { mutableStateOf(existing?.codeUnit ?: prefillCodeUnit) }
    var mo by remember { mutableStateOf(existing?.mo.orEmpty()) }
    var reservasi by remember { mutableStateOf(existing?.reservasi.orEmpty()) }
    var tanggalEksekusi by remember { mutableStateOf(existing?.tanggalEksekusi ?: defaultDate) }
    var pic by remember { mutableStateOf(existing?.pic ?: user?.displayName.orEmpty()) }
    var componentActivity by remember { mutableStateOf(existing?.componentActivity.orEmpty()) }
    var status by remember { mutableStateOf(existing?.status ?: settings.operational.defaultMidlifeStatus) }
    var catatanTambahan by remember { mutableStateOf(existing?.catatanTambahan.orEmpty()) }
    var photos by remember { mutableStateOf(existing?.photoUrls?.ifEmpty { listOfNotNull(existing.photoUrl) } ?: emptyList()) }
    var err by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 650.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text(
                    if (isEdit) "Edit Midlife ($codeUnit)" else "Tambah Monitoring Midlife",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, contentDescription = "Tutup") }
            }

            CodeUnitSelectorField(
                value = codeUnit,
                units = units,
                onSelectUnit = { _, typed -> codeUnit = typed }
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = mo,
                    onValueChange = { mo = it },
                    label = { Text("MO") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = reservasi,
                    onValueChange = { reservasi = it },
                    label = { Text("Reservasi") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = tanggalEksekusi,
                    onValueChange = { tanggalEksekusi = it },
                    label = { Text("Tanggal Eksekusi") },
                    placeholder = { Text("YYYY-MM-DD") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = pic,
                    onValueChange = { pic = it },
                    label = { Text("PIC Mekanik") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            OutlinedTextField(
                value = componentActivity,
                onValueChange = { componentActivity = it },
                label = { Text("Component / Activity *") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )

            Text("Status Midlife", style = MaterialTheme.typography.labelMedium)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                MidlifeStatus.entries.forEach { st ->
                    val sel = st == status
                    val c = semanticStatusColor(st.label)
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (sel) c else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.clickable { status = st }
                    ) {
                        Text(
                            st.label,
                            color = if (sel) Color.White else MaterialTheme.colorScheme.onSurface,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            OutlinedTextField(
                value = catatanTambahan,
                onValueChange = { catatanTambahan = it },
                label = { Text("Catatan Tambahan") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )

            PhotoUploaderSection(
                photos = photos,
                maxPhotos = settings.system.maxPhotoUpload,
                entityType = PhotoEntityType.MIDLIFE,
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
                        if (codeUnit.isBlank() || componentActivity.isBlank()) {
                            err = "Code Unit dan Component / Activity wajib diisi."
                            return@Button
                        }
                        val cleanDate = tanggalEksekusi.trim()
                        onSave(
                            MidlifeItem(
                                id = recordId,
                                codeUnit = codeUnit.trim().uppercase(),
                                mo = mo.trim(),
                                reservasi = reservasi.trim(),
                                componentActivity = componentActivity.trim(),
                                status = status,
                                tanggalEksekusi = if (cleanDate.isNotBlank()) DateTimeAndFilterUseCases.formatDateForInput(cleanDate) else "",
                                pic = pic.trim(),
                                catatanTambahan = catatanTambahan.trim(),
                                relatedInspectionId = existing?.relatedInspectionId ?: prefillRelatedInspectionId,
                                photoUrl = photos.firstOrNull(),
                                photoUrls = photos,
                                createdAt = existing?.createdAt ?: Instant.now().toString()
                            ),
                            isEdit
                        )
                        onDismiss()
                    },
                    modifier = Modifier.weight(1f)
                ) { Text("Simpan Midlife") }
            }
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
fun ActivityFormSheet(
    defaultDate: String,
    existing: AddActivityItem? = null,
    prefillCodeUnit: String = "",
    prefillRelatedInspectionId: String? = null,
    units: List<CodeUnit>,
    user: AuthUser?,
    settings: AppSettings,
    onFormOpenChanged: (Boolean) -> Unit,
    onProcessPhotos: suspend (PhotoEntityType, String, List<Uri>, Int) -> List<String>,
    onPreviewPhoto: (List<String>, Int) -> Unit,
    onSave: (AddActivityItem, isEdit: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    DisposableEffect(Unit) {
        onFormOpenChanged(true)
        onDispose { onFormOpenChanged(false) }
    }

    val isEdit = existing != null
    val recordId = remember { existing?.id ?: "ACT-${System.currentTimeMillis().toString().takeLast(6)}" }
    var codeUnit by remember { mutableStateOf(existing?.codeUnit ?: prefillCodeUnit) }
    var tanggal by remember { mutableStateOf(existing?.tanggalTemuan ?: defaultDate) }
    var pic by remember { mutableStateOf(existing?.pic ?: user?.displayName.orEmpty()) }
    var deskripsiAktivitas by remember { mutableStateOf(existing?.deskripsiAktivitas.orEmpty()) }
    var action by remember { mutableStateOf(existing?.action.orEmpty()) }
    var status by remember { mutableStateOf(existing?.status ?: settings.operational.defaultActivityStatus) }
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
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text(
                    if (isEdit) "Edit Add Activity ($codeUnit)" else "Tambah Add Activity",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, contentDescription = "Tutup") }
            }

            CodeUnitSelectorField(
                value = codeUnit,
                units = units,
                onSelectUnit = { _, typed -> codeUnit = typed }
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = tanggal,
                    onValueChange = { tanggal = it },
                    label = { Text("Tanggal") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = pic,
                    onValueChange = { pic = it },
                    label = { Text("PIC Mekanik") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            OutlinedTextField(
                value = deskripsiAktivitas,
                onValueChange = { deskripsiAktivitas = it },
                label = { Text("Deskripsi Temuan / Aktivitas *") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = action,
                onValueChange = { action = it },
                label = { Text("Action / Tindakan Mekanik") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )

            Text("Status Aktivitas", style = MaterialTheme.typography.labelMedium)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                ActivityStatus.selectableStatuses.forEach { st ->
                    val sel = st == status
                    val c = semanticStatusColor(st.key)
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (sel) c else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.clickable { status = st }
                    ) {
                        Text(
                            st.label,
                            color = if (sel) Color.White else MaterialTheme.colorScheme.onSurface,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            PhotoUploaderSection(
                photos = photos,
                maxPhotos = settings.system.maxPhotoUpload,
                entityType = PhotoEntityType.ACTIVITIES,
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
                        if (codeUnit.isBlank() || deskripsiAktivitas.isBlank()) {
                            err = "Code Unit dan Deskripsi Aktivitas wajib diisi."
                            return@Button
                        }
                        onSave(
                            AddActivityItem(
                                id = recordId,
                                codeUnit = codeUnit.trim().uppercase(),
                                deskripsiAktivitas = deskripsiAktivitas.trim(),
                                action = action.trim(),
                                status = status,
                                tanggalTemuan = DateTimeAndFilterUseCases.formatDateForInput(tanggal),
                                pic = pic.trim(),
                                relatedInspectionId = existing?.relatedInspectionId ?: prefillRelatedInspectionId,
                                photoUrl = photos.firstOrNull(),
                                photoUrls = photos,
                                createdAt = existing?.createdAt ?: Instant.now().toString()
                            ),
                            isEdit
                        )
                        onDismiss()
                    },
                    modifier = Modifier.weight(1f)
                ) { Text("Simpan Aktivitas") }
            }
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
fun MolFormSheet(
    defaultDate: String,
    existing: MOLRecord? = null,
    units: List<CodeUnit>,
    user: AuthUser?,
    settings: AppSettings,
    onFormOpenChanged: (Boolean) -> Unit,
    onProcessPhotos: suspend (PhotoEntityType, String, List<Uri>, Int) -> List<String>,
    onPreviewPhoto: (List<String>, Int) -> Unit,
    onSave: (MOLRecord, isEdit: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    DisposableEffect(Unit) {
        onFormOpenChanged(true)
        onDispose { onFormOpenChanged(false) }
    }

    val isEdit = existing != null
    val recordId = remember { existing?.id ?: "MOL-${System.currentTimeMillis().toString().takeLast(6)}" }
    var cn by remember { mutableStateOf(existing?.cn.orEmpty()) }
    var hmStr by remember {
        val h = existing?.hm ?: 0.0
        mutableStateOf(if (h > 0) h.toString().removeSuffix(".0") else "")
    }
    var date by remember { mutableStateOf(existing?.date ?: defaultDate) }
    var notifMo by remember { mutableStateOf(existing?.notifMo.orEmpty()) }
    var moDescription by remember { mutableStateOf(existing?.moDescription.orEmpty()) }
    var photos by remember { mutableStateOf(existing?.photoUrls?.ifEmpty { listOfNotNull(existing.photoUrl) } ?: emptyList()) }
    var err by remember { mutableStateOf<String?>(null) }

    val originators = remember {
        val init = existing?.originators?.ifEmpty { listOf(user?.displayName.orEmpty()) }
            ?: listOf(user?.displayName.orEmpty())
        mutableStateListOf(*init.toTypedArray())
    }
    val mechanics = remember {
        val init = existing?.mechanics?.ifEmpty { listOf(user?.displayName.orEmpty()) }
            ?: listOf(user?.displayName.orEmpty())
        mutableStateListOf(*init.toTypedArray())
    }
    val partRows = remember {
        val init = existing?.parts?.ifEmpty {
            listOf(MOLPartItem(UUID.randomUUID().toString().take(8), "", "", "1"))
        } ?: listOf(MOLPartItem(UUID.randomUUID().toString().take(8), "", "", "1"))
        mutableStateListOf(*init.toTypedArray())
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 660.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text(
                    if (isEdit) "Edit MOL ($cn)" else "Tambah Mechanic Order List (MOL)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, contentDescription = "Tutup") }
            }

            CodeUnitSelectorField(
                value = cn,
                units = units,
                label = "CN / Code Unit *",
                onSelectUnit = { match, typed ->
                    cn = typed
                    if (match != null && hmStr.isBlank() && match.currentHm > 0) {
                        hmStr = match.currentHm.toString().removeSuffix(".0")
                    }
                }
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = hmStr,
                    onValueChange = { hmStr = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text("HM") },
                    singleLine = true,
                    modifier = Modifier.weight(0.8f)
                )
                OutlinedTextField(
                    value = date,
                    onValueChange = { date = it },
                    label = { Text("Date") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            OutlinedTextField(
                value = notifMo,
                onValueChange = { notifMo = it },
                label = { Text("No. Notif / MO") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = moDescription,
                onValueChange = { moDescription = it },
                label = { Text("MO Description / Pekerjaan *") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )

            HorizontalDivider()
            DynamicStringListEditor(
                title = "Originator",
                labelPrefix = "Originator",
                items = originators
            )
            DynamicStringListEditor(
                title = "Mekanik Pelaksana",
                labelPrefix = "Mekanik",
                items = mechanics
            )

            HorizontalDivider()
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text("Daftar Kebutuhan Part (${partRows.size})", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                TextButton(onClick = {
                    partRows.add(MOLPartItem(UUID.randomUUID().toString().take(8), "", "", "1"))
                }) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Text("Tambah Part")
                }
            }

            partRows.forEachIndexed { idx, part ->
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Part #${idx + 1}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f))
                            if (partRows.size > 1) {
                                IconButton(
                                    onClick = { partRows.removeAt(idx) },
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = Rose500, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                        OutlinedTextField(
                            value = part.partName,
                            onValueChange = { partRows[idx] = part.copy(partName = it) },
                            label = { Text("Part Name") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedTextField(
                                value = part.partNumber,
                                onValueChange = { partRows[idx] = part.copy(partNumber = it) },
                                label = { Text("Part Number") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = part.jumlah,
                                onValueChange = { partRows[idx] = part.copy(jumlah = it) },
                                label = { Text("Jumlah") },
                                singleLine = true,
                                modifier = Modifier.weight(0.5f)
                            )
                        }
                    }
                }
            }

            PhotoUploaderSection(
                photos = photos,
                maxPhotos = settings.system.maxPhotoUpload,
                entityType = PhotoEntityType.MOL,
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
                        if (cn.isBlank() || moDescription.isBlank()) {
                            err = "CN Unit dan MO Description wajib diisi."
                            return@Button
                        }
                        onSave(
                            MOLRecord(
                                id = recordId,
                                cn = cn.trim().uppercase(),
                                hm = hmStr.toDoubleOrNull() ?: 0.0,
                                date = DateTimeAndFilterUseCases.formatDateForInput(date),
                                notifMo = notifMo.trim(),
                                moDescription = moDescription.trim(),
                                originators = originators.map { it.trim() }.filter { it.isNotBlank() },
                                mechanics = mechanics.map { it.trim() }.filter { it.isNotBlank() },
                                parts = partRows.filter { it.partName.isNotBlank() || it.partNumber.isNotBlank() },
                                photoUrl = photos.firstOrNull(),
                                photoUrls = photos,
                                createdAt = existing?.createdAt ?: Instant.now().toString()
                            ),
                            isEdit
                        )
                        onDismiss()
                    },
                    modifier = Modifier.weight(1f)
                ) { Text("Simpan MOL") }
            }
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
private fun DynamicStringListEditor(
    title: String,
    labelPrefix: String,
    items: MutableList<String>
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Text("$title (${items.size})", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            TextButton(onClick = { items.add("") }) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Text("Tambah")
            }
        }
        items.forEachIndexed { idx, value ->
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(
                    value = value,
                    onValueChange = { items[idx] = it },
                    label = { Text("$labelPrefix ${idx + 1}") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                if (items.size > 1) {
                    IconButton(onClick = { items.removeAt(idx) }) {
                        Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = Rose500)
                    }
                }
            }
        }
    }
}

@Composable
fun BusFormSheet(
    defaultDate: String,
    existing: BUSReportRecord? = null,
    units: List<CodeUnit>,
    user: AuthUser?,
    settings: AppSettings,
    onFormOpenChanged: (Boolean) -> Unit,
    onProcessPhotos: suspend (PhotoEntityType, String, List<Uri>, Int) -> List<String>,
    onPreviewPhoto: (List<String>, Int) -> Unit,
    onSave: (BUSReportRecord, isEdit: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    DisposableEffect(Unit) {
        onFormOpenChanged(true)
        onDispose { onFormOpenChanged(false) }
    }

    val isEdit = existing != null
    val recordId = remember { existing?.id ?: "BUS-${System.currentTimeMillis().toString().takeLast(6)}" }
    var codeUnit by remember { mutableStateOf(existing?.codeUnit.orEmpty()) }
    var hmStr by remember {
        val h = existing?.hm ?: 0.0
        mutableStateOf(if (h > 0) h.toString().removeSuffix(".0") else "")
    }
    var tanggal by remember { mutableStateOf(existing?.tanggal ?: defaultDate) }
    var woMo by remember { mutableStateOf(existing?.woMo.orEmpty()) }
    var picMekanik by remember { mutableStateOf(existing?.picMekanik ?: user?.displayName.orEmpty()) }

    var majorCode by remember { mutableStateOf(existing?.majorComponentCode.orEmpty()) }
    var majorDesc by remember { mutableStateOf(existing?.majorComponentDesc.orEmpty()) }
    var sectionCode by remember { mutableStateOf(existing?.componentSectionCode.orEmpty()) }
    var sectionDesc by remember { mutableStateOf(existing?.componentSectionDesc.orEmpty()) }
    var subCompCode by remember { mutableStateOf(existing?.subCompCode.orEmpty()) }
    var subCompDesc by remember { mutableStateOf(existing?.subCompDesc.orEmpty()) }
    var symptomCode by remember { mutableStateOf(existing?.symptomCode.orEmpty()) }
    var symptomDesc by remember { mutableStateOf(existing?.symptomDesc.orEmpty()) }

    var receivedProblem by remember { mutableStateOf(existing?.receivedProblemDescription.orEmpty()) }
    var actualProblem by remember { mutableStateOf(existing?.actualProblemDescription.orEmpty()) }
    var operatorNote by remember { mutableStateOf(existing?.operatorNote.orEmpty()) }
    var problemBerulang by remember { mutableStateOf(existing?.problemBerulang ?: "TIDAK") }
    var why1 by remember { mutableStateOf(existing?.why1.orEmpty()) }
    var why2 by remember { mutableStateOf(existing?.why2.orEmpty()) }
    var why3 by remember { mutableStateOf(existing?.why3.orEmpty()) }
    var actionRepair by remember { mutableStateOf(existing?.actionRepair.orEmpty()) }
    var partCausing by remember { mutableStateOf(existing?.partNumberCausingFailure.orEmpty()) }

    var failureCode by remember { mutableStateOf(existing?.failureCode.orEmpty()) }
    var failureDesc by remember { mutableStateOf(existing?.failureDesc.orEmpty()) }
    var diagnosisCode by remember { mutableStateOf(existing?.diagnosisCode.orEmpty()) }
    var diagnosisDesc by remember { mutableStateOf(existing?.diagnosisDesc.orEmpty()) }
    var reasonCode by remember { mutableStateOf(existing?.reasonCode.orEmpty()) }
    var reasonDesc by remember { mutableStateOf(existing?.reasonDesc.orEmpty()) }
    var findingCode by remember { mutableStateOf(existing?.findingCode.orEmpty()) }
    var findingDesc by remember { mutableStateOf(existing?.findingDesc.orEmpty()) }
    var areaCode by remember { mutableStateOf(existing?.areaCode.orEmpty()) }
    var areaDesc by remember { mutableStateOf(existing?.areaDesc.orEmpty()) }
    var actionCode by remember { mutableStateOf(existing?.actionCode.orEmpty()) }
    var actionDesc by remember { mutableStateOf(existing?.actionDesc.orEmpty()) }
    var specialCode by remember { mutableStateOf(existing?.specialInstructionCode.orEmpty()) }
    var specialDesc by remember { mutableStateOf(existing?.specialInstructionDesc.orEmpty()) }

    var rfuDate by remember { mutableStateOf(existing?.rfuDate ?: defaultDate) }
    var rfuTime by remember { mutableStateOf(existing?.rfuTime ?: DateTimeAndFilterUseCases.nowHHMM()) }
    var catatanTambahan by remember { mutableStateOf(existing?.catatanTambahan.orEmpty()) }
    var photos by remember { mutableStateOf(existing?.photoUrls?.ifEmpty { listOfNotNull(existing.photoUrl) } ?: emptyList()) }
    var err by remember { mutableStateOf<String?>(null) }

    val selectedMajor = remember(majorCode) {
        BusCatalog.BUS_MAJOR_COMPONENTS.firstOrNull { it.code == majorCode }
    }
    val selectedSection = remember(selectedMajor, sectionCode) {
        selectedMajor?.sections?.firstOrNull { it.code == sectionCode }
    }
    val majorItems = remember {
        BusCatalog.BUS_MAJOR_COMPONENTS.map { BusCodeItem(it.code, it.description) }
    }
    val sectionItems = remember(selectedMajor) {
        selectedMajor?.sections?.map { BusCodeItem(it.code, it.description) } ?: emptyList()
    }
    val subCompItems = remember(selectedSection) {
        selectedSection?.subComponents ?: emptyList()
    }
    val symptomItems = remember(selectedMajor) {
        selectedMajor?.symptoms ?: emptyList()
    }
    val reasonItems = remember(diagnosisCode) {
        if (diagnosisCode.isBlank()) BusCatalog.BUS_ALL_REASON_CODES
        else BusCatalog.BUS_REASON_CODES_BY_DIAGNOSIS.firstOrNull { it.diagnosisCode == diagnosisCode }?.reasons
            ?: BusCatalog.BUS_ALL_REASON_CODES
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 680.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text(
                    if (isEdit) "Edit Laporan BUS ($codeUnit)" else "Buat Breakdown Update Sheet (BUS)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, contentDescription = "Tutup") }
            }

            CodeUnitSelectorField(
                value = codeUnit,
                units = units,
                onSelectUnit = { match, typed ->
                    codeUnit = typed
                    if (match != null && hmStr.isBlank() && match.currentHm > 0) {
                        hmStr = match.currentHm.toString().removeSuffix(".0")
                    }
                }
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = hmStr,
                    onValueChange = { hmStr = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text("HM Unit") },
                    singleLine = true,
                    modifier = Modifier.weight(0.75f)
                )
                OutlinedTextField(
                    value = tanggal,
                    onValueChange = { tanggal = it },
                    label = { Text("Tanggal") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = woMo,
                    onValueChange = { woMo = it },
                    label = { Text("WO / MO") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = picMekanik,
                    onValueChange = { picMekanik = it },
                    label = { Text("PIC Mekanik") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            HorizontalDivider()
            Text("Klasifikasi Komponen & Symptom", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Cyan500)

            BusCodePickerField(
                label = "Major Component *",
                selectedCode = majorCode,
                selectedDesc = majorDesc,
                options = majorItems,
                onSelect = { item ->
                    majorCode = item.code
                    majorDesc = item.description
                    sectionCode = ""; sectionDesc = ""
                    subCompCode = ""; subCompDesc = ""
                    symptomCode = ""; symptomDesc = ""
                }
            )
            BusCodePickerField(
                label = "Component Section",
                selectedCode = sectionCode,
                selectedDesc = sectionDesc,
                options = sectionItems,
                enabled = majorItems.isNotEmpty() && sectionItems.isNotEmpty(),
                onSelect = { item ->
                    sectionCode = item.code
                    sectionDesc = item.description
                    subCompCode = ""; subCompDesc = ""
                    if (selectedMajor?.isPeriodicalService == true) {
                        subCompCode = item.code
                        subCompDesc = item.description
                        symptomCode = item.code
                        symptomDesc = item.description
                    }
                }
            )
            BusCodePickerField(
                label = "Sub Component",
                selectedCode = subCompCode,
                selectedDesc = subCompDesc,
                options = subCompItems,
                enabled = subCompItems.isNotEmpty(),
                onSelect = { item ->
                    subCompCode = item.code
                    subCompDesc = item.description
                }
            )
            BusCodePickerField(
                label = "Symptom Code",
                selectedCode = symptomCode,
                selectedDesc = symptomDesc,
                options = symptomItems,
                enabled = symptomItems.isNotEmpty(),
                onSelect = { item ->
                    symptomCode = item.code
                    symptomDesc = item.description
                }
            )

            HorizontalDivider()
            Text("Analisis Masalah & 3-Why", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Cyan500)

            OutlinedTextField(
                value = receivedProblem,
                onValueChange = { receivedProblem = it },
                label = { Text("Laporan Problem Awal (Received) *") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = actualProblem,
                onValueChange = { actualProblem = it },
                label = { Text("Problem Aktual (Actual Inspection)") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = operatorNote,
                onValueChange = { operatorNote = it },
                label = { Text("Catatan Operator") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Problem Berulang?", style = MaterialTheme.typography.labelMedium, modifier = Modifier.weight(1f))
                listOf("TIDAK", "YA").forEach { opt ->
                    val sel = problemBerulang == opt
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (sel) (if (opt == "YA") Rose500 else MaterialTheme.colorScheme.primary) else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.clickable { problemBerulang = opt }
                    ) {
                        Text(opt, color = if (sel) Color.White else MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
                    }
                }
            }

            OutlinedTextField(value = why1, onValueChange = { why1 = it }, label = { Text("Why 1") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = why2, onValueChange = { why2 = it }, label = { Text("Why 2") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = why3, onValueChange = { why3 = it }, label = { Text("Why 3 (Root Cause)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = actionRepair, onValueChange = { actionRepair = it }, label = { Text("Action Repair / Tindakan") }, minLines = 2, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = partCausing, onValueChange = { partCausing = it }, label = { Text("Part Number Causing Failure") }, singleLine = true, modifier = Modifier.fillMaxWidth())

            HorizontalDivider()
            Text("Kode Klasifikasi Failure & Repair", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Cyan500)

            BusCodePickerField("Failure Code", failureCode, failureDesc, BusCatalog.BUS_FAILURE_CODES) {
                failureCode = it.code; failureDesc = it.description
            }
            BusCodePickerField("Diagnosis Code", diagnosisCode, diagnosisDesc, BusCatalog.BUS_DIAGNOSIS_CODES) {
                diagnosisCode = it.code; diagnosisDesc = it.description
                reasonCode = ""; reasonDesc = ""
            }
            BusCodePickerField("Reason Code", reasonCode, reasonDesc, reasonItems) {
                reasonCode = it.code; reasonDesc = it.description
            }
            BusCodePickerField("Finding Code", findingCode, findingDesc, BusCatalog.BUS_FINDING_CODES) {
                findingCode = it.code; findingDesc = it.description
            }
            BusCodePickerField("Area Code", areaCode, areaDesc, BusCatalog.BUS_AREA_CODES) {
                areaCode = it.code; areaDesc = it.description
            }
            BusCodePickerField("Action Code", actionCode, actionDesc, BusCatalog.BUS_ACTION_CODES) {
                actionCode = it.code; actionDesc = it.description
            }
            BusCodePickerField("Special Instruction", specialCode, specialDesc, BusCatalog.BUS_SPECIAL_INSTRUCTIONS) {
                specialCode = it.code; specialDesc = it.description
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = rfuDate,
                    onValueChange = { rfuDate = it },
                    label = { Text("RFU Date") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = rfuTime,
                    onValueChange = { rfuTime = it },
                    label = { Text("RFU Time") },
                    singleLine = true,
                    modifier = Modifier.weight(0.75f)
                )
            }

            OutlinedTextField(
                value = catatanTambahan,
                onValueChange = { catatanTambahan = it },
                label = { Text("Catatan Tambahan") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )

            PhotoUploaderSection(
                photos = photos,
                maxPhotos = settings.system.maxPhotoUpload,
                entityType = PhotoEntityType.BUS,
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
                        if (codeUnit.isBlank() || (receivedProblem.isBlank() && actualProblem.isBlank())) {
                            err = "Code Unit dan Deskripsi Problem wajib diisi."
                            return@Button
                        }
                        onSave(
                            BUSReportRecord(
                                id = recordId,
                                codeUnit = codeUnit.trim().uppercase(),
                                hm = hmStr.toDoubleOrNull() ?: 0.0,
                                tanggal = DateTimeAndFilterUseCases.formatDateForInput(tanggal),
                                woMo = woMo.trim(),
                                picMekanik = picMekanik.trim(),
                                majorComponentCode = majorCode,
                                majorComponentDesc = majorDesc,
                                componentSectionCode = sectionCode,
                                componentSectionDesc = sectionDesc,
                                subCompCode = subCompCode,
                                subCompDesc = subCompDesc,
                                symptomCode = symptomCode,
                                symptomDesc = symptomDesc,
                                receivedProblemDescription = receivedProblem.trim(),
                                actualProblemDescription = actualProblem.trim(),
                                operatorNote = operatorNote.trim(),
                                problemBerulang = problemBerulang,
                                why1 = why1.trim(),
                                why2 = why2.trim(),
                                why3 = why3.trim(),
                                actionRepair = actionRepair.trim(),
                                partNumberCausingFailure = partCausing.trim(),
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
                                specialInstructionCode = specialCode,
                                specialInstructionDesc = specialDesc,
                                rfuDate = DateTimeAndFilterUseCases.formatDateForInput(rfuDate),
                                rfuTime = rfuTime.trim(),
                                catatanTambahan = catatanTambahan.trim(),
                                photoUrl = photos.firstOrNull(),
                                photoUrls = photos,
                                createdAt = existing?.createdAt ?: Instant.now().toString()
                            ),
                            isEdit
                        )
                        onDismiss()
                    },
                    modifier = Modifier.weight(1f)
                ) { Text("Simpan BUS") }
            }
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
private fun BusCodePickerField(
    label: String,
    selectedCode: String,
    selectedDesc: String,
    options: List<BusCodeItem>,
    enabled: Boolean = true,
    onSelect: (BusCodeItem) -> Unit
) {
    var openPicker by remember { mutableStateOf(false) }
    val displayValue = BusCatalog.formatBusCodePair(selectedCode, selectedDesc)

    androidx.compose.foundation.layout.Box(modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = displayValue,
            onValueChange = {},
            readOnly = true,
            enabled = enabled,
            label = { Text(label) },
            placeholder = { Text("Pilih $label") },
            trailingIcon = {
                Icon(Icons.Default.ArrowDropDown, contentDescription = "Pilih")
            },
            modifier = Modifier.fillMaxWidth()
        )
        androidx.compose.foundation.layout.Box(
            modifier = Modifier
                .matchParentSize()
                .clickable(enabled = enabled) { openPicker = true }
        )
    }

    if (openPicker) {
        var search by remember { mutableStateOf("") }
        val filtered = remember(search, options) {
            val q = search.trim()
            if (q.isEmpty()) options
            else options.filter {
                it.code.contains(q, ignoreCase = true) || it.description.contains(q, ignoreCase = true)
            }
        }
        ModalBottomSheet(onDismissRequest = { openPicker = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 520.dp)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Pilih $label", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    label = { Text("Cari kode atau deskripsi...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                LazyColumn(
                    modifier = Modifier.heightIn(max = 360.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(filtered, key = { "${it.code}-${it.description}" }) { item ->
                        val isSel = item.code == selectedCode && item.code.isNotBlank()
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSel) MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSelect(item)
                                    openPicker = false
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
                                ) {
                                    Text(
                                        item.code,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                                Text(item.description, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}
