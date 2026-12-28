@file:OptIn(ExperimentalLayoutApi::class)

package com.pama.plant2.mechanics.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.LockReset
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.size
import com.pama.plant2.mechanics.domain.constants.ChecklistsCatalog
import com.pama.plant2.mechanics.domain.model.ActiveTab
import com.pama.plant2.mechanics.domain.model.ActivityStatus
import com.pama.plant2.mechanics.domain.model.AppFontFamily
import com.pama.plant2.mechanics.domain.model.AppSettings
import com.pama.plant2.mechanics.domain.model.BacklogStatus
import com.pama.plant2.mechanics.domain.model.BapStatus
import com.pama.plant2.mechanics.domain.model.ChecklistDefinition
import com.pama.plant2.mechanics.domain.model.ChecklistFieldType
import com.pama.plant2.mechanics.domain.model.MidlifeStatus
import com.pama.plant2.mechanics.domain.model.ModuleAccessConfig
import com.pama.plant2.mechanics.domain.model.UnitStatus
import com.pama.plant2.mechanics.ui.theme.Cyan500
import com.pama.plant2.mechanics.ui.theme.Emerald500
import com.pama.plant2.mechanics.ui.theme.IndustrialAmber
import com.pama.plant2.mechanics.ui.theme.Rose500
import com.pama.plant2.mechanics.ui.theme.SkyBlue500

@Composable
fun SettingsScreen(
    settings: AppSettings,
    onSaveSettings: (AppSettings) -> Unit,
    onResetSettings: () -> Unit,
    onChangeAdminPassword: (oldPass: String, newPass: String) -> Result<Unit>,
    onResetAdminPassword: () -> Unit,
    onExportJsonBackup: () -> Unit,
    onRestoreJsonBackup: (Uri) -> Unit,
    onClearAllLocalData: () -> Unit
) {
    var draft by remember(settings) { mutableStateOf(settings) }
    var activeSection by remember { mutableIntStateOf(0) }
    var showConfirmClearData by remember { mutableStateOf(false) }

    var oldPass by remember { mutableStateOf("") }
    var newPass by remember { mutableStateOf("") }
    var passMsg by remember { mutableStateOf<String?>(null) }

    val restoreLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) onRestoreJsonBackup(uri)
    }

    val sections = listOf(
        "Modul & RBAC",
        "Inspeksi & Checklist",
        "Operasional",
        "Laporan & WA/PDF",
        "Sistem & Sync"
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, IndustrialAmber.copy(alpha = 0.45f))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Pengaturan Sistem Plant 2", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                            Text("Hak akses modul, checklist dinamis, laporan, & backup lokal", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Button(
                            onClick = { onSaveSettings(draft.copy(updatedAt = java.time.Instant.now().toString())) },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.padding(end = 4.dp))
                            Text("Simpan")
                        }
                    }

                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        sections.forEachIndexed { idx, title ->
                            val sel = activeSection == idx
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (sel) IndustrialAmber else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.clickable { activeSection = idx }
                            ) {
                                Text(
                                    title,
                                    color = if (sel) Color.Black else MaterialTheme.colorScheme.onSurface,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        when (activeSection) {
            // 0: Modul & RBAC
            0 -> {
                item {
                    val operationalTabs = ActiveTab.entries.filter { it.isOperational }
                    SettingsCard("Aktivasi Modul & Hak Akses Mekanik (RBAC)") {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedButton(onClick = {
                                val allKeys = operationalTabs.map { it.key }
                                draft = draft.copy(
                                    moduleAccess = draft.moduleAccess.copy(
                                        enabledModules = allKeys,
                                        userAllowedModules = allKeys,
                                        userCanCreate = true,
                                        userCanEdit = true,
                                        userCanExport = true,
                                        userCanSync = true,
                                        userCanViewUnits = true
                                    )
                                )
                            }) { Text("Aktifkan Semua", style = MaterialTheme.typography.labelSmall) }
                            OutlinedButton(onClick = {
                                draft = draft.copy(
                                    moduleAccess = draft.moduleAccess.copy(
                                        userCanCreate = false,
                                        userCanEdit = false,
                                        userCanDelete = false,
                                        userCanManageUnits = false
                                    )
                                )
                            }) { Text("User Read-Only", style = MaterialTheme.typography.labelSmall) }
                            OutlinedButton(onClick = {
                                draft = draft.copy(moduleAccess = draft.moduleAccess.copy(userCanDelete = false))
                            }) { Text("Kunci Delete User", style = MaterialTheme.typography.labelSmall) }
                            OutlinedButton(onClick = {
                                draft = draft.copy(moduleAccess = ModuleAccessConfig())
                            }) { Text("Reset RBAC", style = MaterialTheme.typography.labelSmall) }
                        }
                        HorizontalDivider()
                        operationalTabs.forEach { tab ->
                            val enabled = draft.moduleAccess.enabledModules.contains(tab.key)
                            val userAllowed = draft.moduleAccess.userAllowedModules.contains(tab.key)
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                Text(tab.label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("Aktif", style = MaterialTheme.typography.labelSmall)
                                    Checkbox(
                                        checked = enabled,
                                        onCheckedChange = { c ->
                                            val next = if (c) (draft.moduleAccess.enabledModules + tab.key).distinct()
                                            else draft.moduleAccess.enabledModules - tab.key
                                            draft = draft.copy(moduleAccess = draft.moduleAccess.copy(enabledModules = next))
                                        }
                                    )
                                    Text("User", style = MaterialTheme.typography.labelSmall)
                                    Checkbox(
                                        checked = userAllowed,
                                        onCheckedChange = { c ->
                                            val next = if (c) (draft.moduleAccess.userAllowedModules + tab.key).distinct()
                                            else draft.moduleAccess.userAllowedModules - tab.key
                                            draft = draft.copy(moduleAccess = draft.moduleAccess.copy(userAllowedModules = next))
                                        }
                                    )
                                }
                            }
                        }

                        HorizontalDivider()
                        Text("Izin Aksi Mekanik / User", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        SettingSwitchRow("Boleh Tambah Data (Create)", draft.moduleAccess.userCanCreate) {
                            draft = draft.copy(moduleAccess = draft.moduleAccess.copy(userCanCreate = it))
                        }
                        SettingSwitchRow("Boleh Edit Data (Edit)", draft.moduleAccess.userCanEdit) {
                            draft = draft.copy(moduleAccess = draft.moduleAccess.copy(userCanEdit = it))
                        }
                        SettingSwitchRow("Boleh Hapus Data (Delete)", draft.moduleAccess.userCanDelete) {
                            draft = draft.copy(moduleAccess = draft.moduleAccess.copy(userCanDelete = it))
                        }
                        SettingSwitchRow("Boleh Ekspor PDF / WhatsApp", draft.moduleAccess.userCanExport) {
                            draft = draft.copy(moduleAccess = draft.moduleAccess.copy(userCanExport = it))
                        }
                        SettingSwitchRow("Boleh Sync Google Sheets", draft.moduleAccess.userCanSync) {
                            draft = draft.copy(moduleAccess = draft.moduleAccess.copy(userCanSync = it))
                        }
                        SettingSwitchRow("Lihat Master Code Unit", draft.moduleAccess.userCanViewUnits) {
                            draft = draft.copy(moduleAccess = draft.moduleAccess.copy(userCanViewUnits = it))
                        }
                        SettingSwitchRow("Kelola (CRUD) Master Code Unit", draft.moduleAccess.userCanManageUnits) {
                            draft = draft.copy(moduleAccess = draft.moduleAccess.copy(userCanManageUnits = it))
                        }
                    }
                }
            }

            // 1: Inspeksi & Checklist
            1 -> {
                item {
                    SettingsCard("Prefix Armada & Parameter Inspeksi") {
                        var rigidPrefixesText by remember(draft.unit.rigidPrefixes) { mutableStateOf(draft.unit.rigidPrefixes.joinToString(", ")) }
                        var articPrefixesText by remember(draft.unit.articPrefixes) { mutableStateOf(draft.unit.articPrefixes.joinToString(", ")) }
                        OutlinedTextField(
                            value = rigidPrefixesText,
                            onValueChange = {
                                rigidPrefixesText = it
                                draft = draft.copy(unit = draft.unit.copy(rigidPrefixes = it.split(",").map { s -> s.trim().uppercase() }.filter { s -> s.isNotEmpty() }))
                            },
                            label = { Text("Prefix Armada Rigid (pisah koma)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = articPrefixesText,
                            onValueChange = {
                                articPrefixesText = it
                                draft = draft.copy(unit = draft.unit.copy(articPrefixes = it.split(",").map { s -> s.trim().uppercase() }.filter { s -> s.isNotEmpty() }))
                            },
                            label = { Text("Prefix Armada Artic (pisah koma)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = draft.inspection.defaultValidatorName,
                            onValueChange = { draft = draft.copy(inspection = draft.inspection.copy(defaultValidatorName = it)) },
                            label = { Text("Default Validator Inspeksi") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = draft.inspection.defaultStartTime,
                            onValueChange = { draft = draft.copy(inspection = draft.inspection.copy(defaultStartTime = it)) },
                            label = { Text("Jam Mulai Default (HH:MM)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        SettingSwitchRow("Wajib Isi Validator", draft.inspection.requireValidator) {
                            draft = draft.copy(inspection = draft.inspection.copy(requireValidator = it))
                        }
                        SettingSwitchRow("Hitung Durasi Jam Otomatis", draft.inspection.autoCalculateDuration) {
                            draft = draft.copy(inspection = draft.inspection.copy(autoCalculateDuration = it))
                        }

                        HorizontalDivider()
                        var newRigidName by remember { mutableStateOf("") }
                        var newRigidIsMeasure by remember { mutableStateOf(false) }
                        var newRigidUnit by remember { mutableStateOf("") }
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            Text("Checklist Rigid (${draft.inspection.rigidChecklist.count { it.enabled }}/${draft.inspection.rigidChecklist.size} aktif)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Cyan500, modifier = Modifier.weight(1f))
                            TextButton(onClick = {
                                draft = draft.copy(inspection = draft.inspection.copy(rigidChecklist = ChecklistsCatalog.DEFAULT_RIGID_CHECKLIST))
                            }) { Text("Reset Default") }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = newRigidName,
                                onValueChange = { newRigidName = it },
                                label = { Text("Item Checklist Rigid Baru") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            Button(
                                enabled = newRigidName.isNotBlank(),
                                onClick = {
                                    val idx = draft.inspection.rigidChecklist.size + 1
                                    val def = ChecklistDefinition(
                                        id = "rig_custom_${System.currentTimeMillis().toString().takeLast(5)}",
                                        name = "$idx. ${newRigidName.trim()}",
                                        type = if (newRigidIsMeasure) ChecklistFieldType.MEASUREMENT else ChecklistFieldType.STATUS,
                                        unit = newRigidUnit.trim().ifBlank { null },
                                        enabled = true
                                    )
                                    draft = draft.copy(inspection = draft.inspection.copy(rigidChecklist = draft.inspection.rigidChecklist + def))
                                    newRigidName = ""
                                    newRigidUnit = ""
                                }
                            ) { Icon(Icons.Default.Add, contentDescription = "Tambah") }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Checkbox(checked = newRigidIsMeasure, onCheckedChange = { newRigidIsMeasure = it })
                            Text("Tipe Pengukuran", style = MaterialTheme.typography.labelSmall)
                            if (newRigidIsMeasure) {
                                OutlinedTextField(
                                    value = newRigidUnit,
                                    onValueChange = { newRigidUnit = it },
                                    label = { Text("Satuan") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                        draft.inspection.rigidChecklist.forEachIndexed { idx, item ->
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                Text(item.name, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                                if (item.id.startsWith("rig_custom_")) {
                                    IconButton(
                                        onClick = {
                                            draft = draft.copy(inspection = draft.inspection.copy(rigidChecklist = draft.inspection.rigidChecklist - item))
                                        },
                                        modifier = Modifier.size(28.dp)
                                    ) { Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = Rose500, modifier = Modifier.size(16.dp)) }
                                }
                                Switch(
                                    checked = item.enabled,
                                    onCheckedChange = { c ->
                                        val next = draft.inspection.rigidChecklist.toMutableList()
                                        next[idx] = item.copy(enabled = c)
                                        draft = draft.copy(inspection = draft.inspection.copy(rigidChecklist = next))
                                    }
                                )
                            }
                        }

                        HorizontalDivider()
                        var newArticName by remember { mutableStateOf("") }
                        var newArticIsMeasure by remember { mutableStateOf(false) }
                        var newArticUnit by remember { mutableStateOf("") }
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            Text("Checklist Artic (${draft.inspection.articChecklist.count { it.enabled }}/${draft.inspection.articChecklist.size} aktif)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Cyan500, modifier = Modifier.weight(1f))
                            TextButton(onClick = {
                                draft = draft.copy(inspection = draft.inspection.copy(articChecklist = ChecklistsCatalog.DEFAULT_ARTIC_CHECKLIST))
                            }) { Text("Reset Default") }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = newArticName,
                                onValueChange = { newArticName = it },
                                label = { Text("Item Checklist Artic Baru") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            Button(
                                enabled = newArticName.isNotBlank(),
                                onClick = {
                                    val idx = draft.inspection.articChecklist.size + 1
                                    val def = ChecklistDefinition(
                                        id = "art_custom_${System.currentTimeMillis().toString().takeLast(5)}",
                                        name = "$idx. ${newArticName.trim()}",
                                        type = if (newArticIsMeasure) ChecklistFieldType.MEASUREMENT else ChecklistFieldType.STATUS,
                                        unit = newArticUnit.trim().ifBlank { null },
                                        enabled = true
                                    )
                                    draft = draft.copy(inspection = draft.inspection.copy(articChecklist = draft.inspection.articChecklist + def))
                                    newArticName = ""
                                    newArticUnit = ""
                                }
                            ) { Icon(Icons.Default.Add, contentDescription = "Tambah") }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Checkbox(checked = newArticIsMeasure, onCheckedChange = { newArticIsMeasure = it })
                            Text("Tipe Pengukuran", style = MaterialTheme.typography.labelSmall)
                            if (newArticIsMeasure) {
                                OutlinedTextField(
                                    value = newArticUnit,
                                    onValueChange = { newArticUnit = it },
                                    label = { Text("Satuan") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                        draft.inspection.articChecklist.forEachIndexed { idx, item ->
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                Text(item.name, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                                if (item.id.startsWith("art_custom_")) {
                                    IconButton(
                                        onClick = {
                                            draft = draft.copy(inspection = draft.inspection.copy(articChecklist = draft.inspection.articChecklist - item))
                                        },
                                        modifier = Modifier.size(28.dp)
                                    ) { Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = Rose500, modifier = Modifier.size(16.dp)) }
                                }
                                Switch(
                                    checked = item.enabled,
                                    onCheckedChange = { c ->
                                        val next = draft.inspection.articChecklist.toMutableList()
                                        next[idx] = item.copy(enabled = c)
                                        draft = draft.copy(inspection = draft.inspection.copy(articChecklist = next))
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // 2: Operasional
            2 -> {
                item {
                    SettingsCard("Default Status & Penomoran Operasional") {
                        Text("Default Status Unit", style = MaterialTheme.typography.labelMedium)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            UnitStatus.entries.forEach { st ->
                                val sel = draft.operational.defaultUnitStatus == st
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (sel) Emerald500 else MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier.clickable {
                                        draft = draft.copy(operational = draft.operational.copy(defaultUnitStatus = st))
                                    }
                                ) {
                                    Text(st.label, color = if (sel) Color.White else MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                                }
                            }
                        }

                        Text("Default Status BAP", style = MaterialTheme.typography.labelMedium)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            BapStatus.entries.forEach { st ->
                                val sel = draft.operational.defaultBapStatus == st
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (sel) SkyBlue500 else MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier.clickable {
                                        draft = draft.copy(operational = draft.operational.copy(defaultBapStatus = st))
                                    }
                                ) {
                                    Text(st.label, color = if (sel) Color.White else MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                                }
                            }
                        }

                        Text("Default Status Backlog", style = MaterialTheme.typography.labelMedium)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            BacklogStatus.entries.forEach { st ->
                                val sel = draft.operational.defaultBacklogStatus == st
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (sel) IndustrialAmber else MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier.clickable {
                                        draft = draft.copy(operational = draft.operational.copy(defaultBacklogStatus = st))
                                    }
                                ) {
                                    Text(st.label, color = if (sel) Color.Black else MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                                }
                            }
                        }

                        Text("Default Status Midlife", style = MaterialTheme.typography.labelMedium)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            MidlifeStatus.entries.forEach { st ->
                                val sel = draft.operational.defaultMidlifeStatus == st
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (sel) Cyan500 else MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier.clickable {
                                        draft = draft.copy(operational = draft.operational.copy(defaultMidlifeStatus = st))
                                    }
                                ) {
                                    Text(st.label, color = if (sel) Color.White else MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                                }
                            }
                        }

                        Text("Default Status Add Activity", style = MaterialTheme.typography.labelMedium)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            ActivityStatus.selectableStatuses.forEach { st ->
                                val sel = draft.operational.defaultActivityStatus == st
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (sel) Emerald500 else MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier.clickable {
                                        draft = draft.copy(operational = draft.operational.copy(defaultActivityStatus = st))
                                    }
                                ) {
                                    Text(st.label, color = if (sel) Color.White else MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                                }
                            }
                        }

                        SettingSwitchRow("Auto Prefix BCS pada MO Backlog", draft.operational.enableAutoBcsPrefix) {
                            draft = draft.copy(operational = draft.operational.copy(enableAutoBcsPrefix = it))
                        }
                        OutlinedTextField(
                            value = draft.operational.backlogAutoPrefixText,
                            onValueChange = { draft = draft.copy(operational = draft.operational.copy(backlogAutoPrefixText = it)) },
                            label = { Text("Teks Prefix Otomatis Backlog") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        SettingSwitchRow("Wajib Nomor MO pada BAP", draft.operational.requireBapMo) {
                            draft = draft.copy(operational = draft.operational.copy(requireBapMo = it))
                        }
                    }
                }
            }

            // 3: Laporan & WA/PDF
            3 -> {
                item {
                    SettingsCard("Branding Laporan PDF & Format WhatsApp") {
                        OutlinedTextField(
                            value = draft.report.companyName,
                            onValueChange = { draft = draft.copy(report = draft.report.copy(companyName = it)) },
                            label = { Text("Nama Perusahaan") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = draft.report.siteName,
                            onValueChange = { draft = draft.copy(report = draft.report.copy(siteName = it)) },
                            label = { Text("Nama Site / Plant") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = draft.report.pdfReportSubtitle,
                            onValueChange = { draft = draft.copy(report = draft.report.copy(pdfReportSubtitle = it)) },
                            label = { Text("Subjudul Header PDF") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = draft.report.footerDisclaimer,
                            onValueChange = { draft = draft.copy(report = draft.report.copy(footerDisclaimer = it)) },
                            label = { Text("Footer Disclaimer PDF") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = draft.report.whatsappHeaderNote,
                            onValueChange = { draft = draft.copy(report = draft.report.copy(whatsappHeaderNote = it)) },
                            label = { Text("Catatan Pembuka Pesan WhatsApp (Header)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = draft.report.whatsappFooterSignature,
                            onValueChange = { draft = draft.copy(report = draft.report.copy(whatsappFooterSignature = it)) },
                            label = { Text("Tanda Tangan Footer WhatsApp") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        SettingSwitchRow("Tampilkan Aksen Header pada PDF", draft.report.showCompanyLogoInPdf) {
                            draft = draft.copy(report = draft.report.copy(showCompanyLogoInPdf = it))
                        }
                        SettingSwitchRow("Tampilkan Nama Perusahaan pada PDF & WA", draft.report.showCompanyNameInPdf) {
                            draft = draft.copy(report = draft.report.copy(showCompanyNameInPdf = it))
                        }
                    }
                }
            }

            // 4: Sistem, Font, Backup & Keamanan
            4 -> {
                item {
                    SettingsCard("Tipografi, Sync, Backup JSON & Keamanan") {
                        Text("Jenis Huruf Aplikasi (${draft.system.appFont.label})", style = MaterialTheme.typography.labelMedium)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            AppFontFamily.entries.forEach { font ->
                                val sel = draft.system.appFont == font
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (sel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier.clickable {
                                        draft = draft.copy(system = draft.system.copy(appFont = font))
                                    }
                                ) {
                                    Text(font.label, color = if (sel) Color.White else MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp))
                                }
                            }
                        }

                        Text("Ukuran Font Dasar: ${draft.system.baseFontSizePx} sp", style = MaterialTheme.typography.labelMedium)
                        Slider(
                            value = draft.system.baseFontSizePx.toFloat(),
                            onValueChange = { v ->
                                draft = draft.copy(system = draft.system.copy(baseFontSizePx = v.toInt().coerceIn(12, 22)))
                            },
                            valueRange = 12f..22f,
                            steps = 9
                        )

                        Text("Interval Auto-Sync: ${draft.system.autoSyncIntervalSec} detik", style = MaterialTheme.typography.labelMedium)
                        Slider(
                            value = draft.system.autoSyncIntervalSec.toFloat(),
                            onValueChange = { v ->
                                draft = draft.copy(system = draft.system.copy(autoSyncIntervalSec = v.toInt().coerceIn(15, 300)))
                            },
                            valueRange = 15f..300f
                        )

                        SettingSwitchRow("Auto-Pull Google Sheets Saat Startup", draft.system.autoSyncOnStartup) {
                            draft = draft.copy(system = draft.system.copy(autoSyncOnStartup = it))
                        }

                        Text("Periode Default Dashboard", style = MaterialTheme.typography.labelMedium)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("HARIAN", "BULANAN", "TAHUNAN").forEach { period ->
                                val sel = draft.dashboard.defaultPeriod.equals(period, ignoreCase = true)
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (sel) IndustrialAmber else MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier.clickable {
                                        draft = draft.copy(dashboard = draft.dashboard.copy(defaultPeriod = period))
                                    }
                                ) {
                                    Text(period, color = if (sel) Color.Black else MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                                }
                            }
                        }

                        Text("Halaman Awal Default Saat Login", style = MaterialTheme.typography.labelMedium)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(
                                ActiveTab.DASHBOARD,
                                ActiveTab.DAILY_RIGID,
                                ActiveTab.DAILY_ARTIC,
                                ActiveTab.BAP,
                                ActiveTab.BACKLOG,
                                ActiveTab.MIDLIFE
                            ).forEach { tab ->
                                val sel = draft.system.defaultLandingTab == tab
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (sel) SkyBlue500 else MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier.clickable {
                                        draft = draft.copy(system = draft.system.copy(defaultLandingTab = tab))
                                    }
                                ) {
                                    Text(tab.label, color = if (sel) Color.White else MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                                }
                            }
                        }

                        HorizontalDivider()
                        Text("Ubah Password Admin", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        OutlinedTextField(
                            value = oldPass,
                            onValueChange = { oldPass = it },
                            label = { Text("Password Admin Lama") },
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = newPass,
                            onValueChange = { newPass = it },
                            label = { Text("Password Admin Baru (min. 4 karakter)") },
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (!passMsg.isNullOrBlank()) {
                            Text(passMsg.orEmpty(), style = MaterialTheme.typography.bodySmall, color = IndustrialAmber)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            Button(
                                onClick = {
                                    val res = onChangeAdminPassword(oldPass, newPass)
                                    passMsg = res.fold(
                                        onSuccess = {
                                            oldPass = ""; newPass = ""
                                            "Password Admin berhasil diubah."
                                        },
                                        onFailure = { it.message ?: "Gagal mengubah password." }
                                    )
                                },
                                modifier = Modifier.weight(1f)
                            ) { Text("Ubah Password") }
                            OutlinedButton(
                                onClick = {
                                    onResetAdminPassword()
                                    passMsg = "Password Admin di-reset ke default."
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.LockReset, contentDescription = null, modifier = Modifier.padding(end = 4.dp))
                                Text("Reset Default")
                            }
                        }

                        HorizontalDivider()
                        Text("Backup & Pemulihan Database Lokal", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(onClick = onExportJsonBackup, modifier = Modifier.weight(1f)) {
                                Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.padding(end = 4.dp))
                                Text("Backup JSON")
                            }
                            OutlinedButton(
                                onClick = { restoreLauncher.launch(arrayOf("application/json", "*/*")) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.UploadFile, contentDescription = null, modifier = Modifier.padding(end = 4.dp))
                                Text("Restore JSON")
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(onClick = onResetSettings, modifier = Modifier.weight(1f)) {
                                Icon(Icons.Default.Restore, contentDescription = null, modifier = Modifier.padding(end = 4.dp))
                                Text("Reset Pengaturan")
                            }
                            Button(
                                onClick = { showConfirmClearData = true },
                                colors = ButtonDefaults.buttonColors(containerColor = Rose500),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.DeleteForever, contentDescription = null, modifier = Modifier.padding(end = 4.dp))
                                Text("Hapus Data Lokal")
                            }
                        }
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(24.dp)) }
    }

    if (showConfirmClearData) {
        AlertDialog(
            onDismissRequest = { showConfirmClearData = false },
            title = { Text("Hapus Seluruh Data Lokal?") },
            text = { Text("Tindakan ini menghapus seluruh inspeksi, BAP, Backlog, Midlife, Activity, MOL, BUS, Plan, dan Code Unit di Room perangkat. Data di Google Sheets tidak otomatis terhapus sebelum Push.") },
            confirmButton = {
                Button(
                    onClick = {
                        showConfirmClearData = false
                        onClearAllLocalData()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Rose500)
                ) { Text("Hapus Semua") }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmClearData = false }) { Text("Batal") }
            }
        )
    }
}

@Composable
private fun SettingsCard(
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold, color = IndustrialAmber)
            content()
        }
    }
}

@Composable
private fun SettingSwitchRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
