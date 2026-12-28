@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package com.pama.plant2.mechanics.ui.components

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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.pama.plant2.mechanics.data.remote.SheetConnectionStatus
import com.pama.plant2.mechanics.data.util.ReportEntityKind
import com.pama.plant2.mechanics.domain.constants.BusCatalog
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
import com.pama.plant2.mechanics.domain.model.SavedWhatsAppGroup
import com.pama.plant2.mechanics.domain.usecase.DateTimeAndFilterUseCases
import com.pama.plant2.mechanics.domain.usecase.WhatsAppFormatter
import com.pama.plant2.mechanics.ui.theme.Cyan500
import com.pama.plant2.mechanics.ui.theme.Emerald500
import com.pama.plant2.mechanics.ui.theme.IndustrialAmber
import com.pama.plant2.mechanics.ui.theme.Rose500
import com.pama.plant2.mechanics.ui.theme.SkyBlue500
import kotlinx.coroutines.launch
import java.io.File
import java.util.UUID

sealed class DetailTarget {
    data class UnitDetail(val item: CodeUnit) : DetailTarget()
    data class BapDetail(val item: BAPRecord) : DetailTarget()
    data class RigidDetail(val item: DailyCheckRigid) : DetailTarget()
    data class ArticDetail(val item: DailyCheckArtic) : DetailTarget()
    data class BacklogDetail(val item: BacklogItem) : DetailTarget()
    data class MidlifeDetail(val item: MidlifeItem) : DetailTarget()
    data class ActivityDetail(val item: AddActivityItem) : DetailTarget()
    data class MolDetail(val item: MOLRecord) : DetailTarget()
    data class BusDetail(val item: BUSReportRecord) : DetailTarget()
}

@Composable
fun DetailViewSheet(
    target: DetailTarget,
    backlogs: List<BacklogItem>,
    activities: List<AddActivityItem>,
    midlifeList: List<MidlifeItem> = emptyList(),
    onDismiss: () -> Unit,
    onPreviewPhotos: (List<String>, Int) -> Unit,
    onOpenPrintPdf: ((ReportEntityKind, Any) -> Unit)? = null,
    onOpenWaGroupShare: ((String, List<String>) -> Unit)? = null,
    settings: AppSettings
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 620.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val (title, subtitle, photos, waText, printPair) = remember(target, backlogs, activities, midlifeList) {
                when (target) {
                    is DetailTarget.UnitDetail -> {
                        val u = target.item
                        val p = u.photoUrls.ifEmpty { listOfNotNull(u.photoUrl) }.filter { it.isNotBlank() }
                        Tuple5(u.codeUnit, "${u.egi} • ${u.lokasiPit}", p, "", null)
                    }
                    is DetailTarget.BapDetail -> {
                        val b = target.item
                        val p = b.photoUrls.ifEmpty { listOfNotNull(b.photoUrl) }.filter { it.isNotBlank() }
                        Tuple5("BAP ${b.codeUnit}", "No. ${b.id} • ${b.tanggal}", p, WhatsAppFormatter.formatBAPWhatsApp(b, settings), ReportEntityKind.BAP to b)
                    }
                    is DetailTarget.RigidDetail -> {
                        val r = target.item
                        val linkedP = WhatsAppFormatter.getUnitBacklogAndActivityPhotos(r.codeUnit, backlogs, activities, midlifeList)
                        val p = (r.photoUrls.ifEmpty { listOfNotNull(r.photoUrl) } + linkedP).filter { it.isNotBlank() }.distinct()
                        Tuple5("${r.qaType.label} — ${r.codeUnit}", "${r.tanggal} • HM ${r.hmUnit}", p, WhatsAppFormatter.formatDailyRigidWhatsApp(r, backlogs, activities, settings, midlifeList), ReportEntityKind.DAILY_RIGID to r)
                    }
                    is DetailTarget.ArticDetail -> {
                        val a = target.item
                        val linkedP = WhatsAppFormatter.getUnitBacklogAndActivityPhotos(a.codeUnit, backlogs, activities, midlifeList)
                        val p = (a.photoUrls.ifEmpty { listOfNotNull(a.photoUrl) } + linkedP).filter { it.isNotBlank() }.distinct()
                        Tuple5("${a.qaType.label} — ${a.codeUnit}", "${a.tanggal} • HM ${a.hmUnit}", p, WhatsAppFormatter.formatDailyArticWhatsApp(a, backlogs, activities, settings, midlifeList), ReportEntityKind.DAILY_ARTIC to a)
                    }
                    is DetailTarget.BacklogDetail -> {
                        val bl = target.item
                        val p = bl.photoUrls.ifEmpty { listOfNotNull(bl.photoUrl) }.filter { it.isNotBlank() }
                        Tuple5("Backlog ${bl.codeUnit}", "MO ${bl.moBacklog} • ${bl.tanggalTemuan}", p, WhatsAppFormatter.formatBacklogWhatsApp(bl, settings), ReportEntityKind.BACKLOG to bl)
                    }
                    is DetailTarget.MidlifeDetail -> {
                        val ml = target.item
                        val p = ml.photoUrls.ifEmpty { listOfNotNull(ml.photoUrl) }.filter { it.isNotBlank() }
                        Tuple5("Midlife ${ml.codeUnit}", "MO ${ml.mo.ifBlank { "-" }} • ${ml.tanggalEksekusi.ifBlank { "-" }}", p, WhatsAppFormatter.formatMidlifeWhatsApp(ml, settings), ReportEntityKind.MIDLIFE to ml)
                    }
                    is DetailTarget.ActivityDetail -> {
                        val act = target.item
                        val p = act.photoUrls.ifEmpty { listOfNotNull(act.photoUrl) }.filter { it.isNotBlank() }
                        Tuple5("Activity ${act.codeUnit}", "${act.tanggalTemuan} • PIC: ${act.pic}", p, WhatsAppFormatter.formatActivityWhatsApp(act, settings), ReportEntityKind.ACTIVITY to act)
                    }
                    is DetailTarget.MolDetail -> {
                        val m = target.item
                        val p = m.photoUrls.ifEmpty { listOfNotNull(m.photoUrl) }.filter { it.isNotBlank() }
                        Tuple5("MOL ${m.cn}", "${m.notifMo} • ${m.date}", p, WhatsAppFormatter.formatMolWhatsApp(m), ReportEntityKind.MOL to m)
                    }
                    is DetailTarget.BusDetail -> {
                        val b = target.item
                        val p = b.photoUrls.ifEmpty { listOfNotNull(b.photoUrl) }.filter { it.isNotBlank() }
                        Tuple5("BUS ${b.codeUnit}", "${b.majorComponentCode} ${b.majorComponentDesc} • ${b.tanggal}", p, WhatsAppFormatter.formatBusWhatsApp(b, settings), ReportEntityKind.BUS to b)
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
                    Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, contentDescription = "Tutup") }
            }

            if (printPair != null) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    if (onOpenPrintPdf != null) {
                        OutlinedButton(
                            onClick = { onOpenPrintPdf(printPair.first, printPair.second) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("PDF / Cetak")
                        }
                    }
                    if (onOpenWaGroupShare != null && waText.isNotBlank()) {
                        Button(
                            onClick = { onOpenWaGroupShare(waText, photos) },
                            colors = ButtonDefaults.buttonColors(containerColor = Emerald500),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Kirim WA")
                        }
                    }
                }
            }

            HorizontalDivider()

            when (target) {
                is DetailTarget.UnitDetail -> {
                    val u = target.item
                    DetailKeyVal("EGI", u.egi)
                    DetailKeyVal("Tipe Alat", u.tipeAlat)
                    DetailKeyVal("Brand", u.brand)
                    DetailKeyVal("Lokasi PIT", u.lokasiPit)
                    DetailKeyVal("Current HM", "${u.currentHm} Jam")
                    DetailKeyVal("Status", u.statusUnit.label)
                    DetailKeyVal("Inspeksi Terakhir", u.lastInspectionDate ?: "-")
                }
                is DetailTarget.BapDetail -> {
                    val b = target.item
                    DetailKeyVal("HM Unit", "${b.hm} Jam")
                    DetailKeyVal("MO / WO", b.mo)
                    DetailKeyVal("Lokasi", b.lokasiPekerjaan)
                    DetailKeyVal("PIC Mekanik", b.picMekanik)
                    DetailKeyVal("Status", b.status.label)
                    DetailKeyVal("Kerusakan", b.kerusakan)
                    DetailKeyVal("Estimasi", b.estimasiPekerjaan)
                    DetailKeyVal("Catatan", b.catatanTambahan ?: "-")
                }
                is DetailTarget.RigidDetail -> {
                    val r = target.item
                    DetailKeyVal("Status Unit", r.status.label)
                    DetailKeyVal("Waktu", "${r.startTime} - ${r.finishTime} (${r.totalJam})")
                    DetailKeyVal("PIC & Validator", "${r.picMekanik} / ${r.divalidasiOleh.ifBlank { "-" }}")
                    Text("Checklist (${r.items.size} Item)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    r.items.forEach { ci ->
                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(ci.name, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                            if (!ci.value.isNullOrBlank()) {
                                Text("${ci.value} ${ci.unit.orEmpty()}", style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(end = 8.dp))
                            }
                            StatusBadge(ci.status.label, semanticStatusColor(ci.status.label))
                        }
                    }
                }
                is DetailTarget.ArticDetail -> {
                    val a = target.item
                    DetailKeyVal("Status Unit", a.status.label)
                    DetailKeyVal("Waktu", "${a.startTime} - ${a.finishTime} (${a.totalJam})")
                    DetailKeyVal("PIC & Validator", "${a.picMekanik} / ${a.divalidasiOleh.ifBlank { "-" }}")
                    Text("Checklist (${a.items.size} Item)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    a.items.forEach { ci ->
                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(ci.name, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                            StatusBadge(ci.status.label, semanticStatusColor(ci.status.label))
                        }
                    }
                }
                is DetailTarget.BacklogDetail -> {
                    val bl = target.item
                    DetailKeyVal("MO / Reservasi", "${bl.moBacklog} / ${bl.nomorReservasi.ifBlank { "-" }}")
                    DetailKeyVal("Sumber", bl.sumberTemuan.label)
                    DetailKeyVal("Status", bl.status.label)
                    DetailKeyVal("PIC", bl.pic)
                    DetailKeyVal("Deskripsi", bl.deskripsiBacklog)
                    Text("Spareparts", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    val plist = bl.parts.ifEmpty {
                        listOf(com.pama.plant2.mechanics.domain.model.BacklogPart("main", bl.partNumber, bl.deskripsiPart, bl.qty))
                    }
                    plist.forEachIndexed { idx, p ->
                        Text("${idx + 1}. [${p.partNumber}] ${p.deskripsiPart} (Qty: ${p.qty})", style = MaterialTheme.typography.bodySmall)
                    }
                }
                is DetailTarget.MidlifeDetail -> {
                    val ml = target.item
                    DetailKeyVal("No. MO", ml.mo)
                    DetailKeyVal("No. Reservasi", ml.reservasi)
                    DetailKeyVal("Tanggal Eksekusi", ml.tanggalEksekusi)
                    DetailKeyVal("Status", ml.status.label)
                    DetailKeyVal("PIC Mekanik", ml.pic)
                    DetailKeyVal("Component / Activity", ml.componentActivity)
                    DetailKeyVal("Catatan Tambahan", ml.catatanTambahan)
                }
                is DetailTarget.ActivityDetail -> {
                    val act = target.item
                    DetailKeyVal("PIC", act.pic)
                    DetailKeyVal("Status", act.status.key)
                    DetailKeyVal("Aktivitas", act.deskripsiAktivitas)
                    DetailKeyVal("Action", act.action)
                }
                is DetailTarget.MolDetail -> {
                    val m = target.item
                    DetailKeyVal("HM", "${m.hm} Jam")
                    DetailKeyVal("MO Desc", m.moDescription)
                    DetailKeyVal("Originator", m.originators.joinToString(", ").ifBlank { "-" })
                    DetailKeyVal("Mechanic", m.mechanics.joinToString(", ").ifBlank { "-" })
                    Text("Part List (${m.parts.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    m.parts.forEachIndexed { idx, p ->
                        Text("${idx + 1}. ${p.partName} | PN: ${p.partNumber} | Qty: ${p.jumlah}", style = MaterialTheme.typography.bodySmall)
                    }
                }
                is DetailTarget.BusDetail -> {
                    val b = target.item
                    DetailKeyVal("WO / MO", b.woMo)
                    DetailKeyVal("Section / Sub", "${BusCatalog.formatBusCodePair(b.componentSectionCode, b.componentSectionDesc)} / ${BusCatalog.formatBusCodePair(b.subCompCode, b.subCompDesc)}")
                    DetailKeyVal("Symptom", BusCatalog.formatBusCodePair(b.symptomCode, b.symptomDesc))
                    DetailKeyVal("Actual Problem", b.actualProblemDescription)
                    DetailKeyVal("Failure / Diagnosis", "${BusCatalog.formatBusCodePair(b.failureCode, b.failureDesc)} | ${BusCatalog.formatBusCodePair(b.diagnosisCode, b.diagnosisDesc)}")
                    DetailKeyVal("Reason / Finding", "${BusCatalog.formatBusCodePair(b.reasonCode, b.reasonDesc)} | ${BusCatalog.formatBusCodePair(b.findingCode, b.findingDesc)}")
                    DetailKeyVal("Area / Action", "${BusCatalog.formatBusCodePair(b.areaCode, b.areaDesc)} | ${BusCatalog.formatBusCodePair(b.actionCode, b.actionDesc)}")
                    DetailKeyVal("Why Analysis", listOf(b.why1, b.why2, b.why3).filter { it.isNotBlank() }.joinToString(" -> ").ifBlank { "-" })
                    DetailKeyVal("Action Repair", b.actionRepair)
                }
            }

            if (photos.isNotEmpty()) {
                Text("Foto Dokumentasi (${photos.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    itemsIndexed(photos) { idx, path ->
                        AsyncImage(
                            model = if (path.startsWith("http") || path.startsWith("data:")) path else File(path),
                            contentDescription = "Foto ${idx + 1}",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(96.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onPreviewPhotos(photos, idx) }
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

private data class Tuple5<A, B, C, D, E>(val first: A, val second: B, val third: C, val fourth: D, val fifth: E)

@Composable
private fun DetailKeyVal(label: String, value: String) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value.ifBlank { "-" }, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun PrintReportPreviewSheet(
    kind: ReportEntityKind,
    data: Any,
    captionText: String,
    onGeneratePdf: suspend (ReportEntityKind, Any) -> File,
    onPrintPdf: (File, String) -> Unit,
    onSharePdf: (File, String, Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var generatedFile by remember { mutableStateOf<File?>(null) }
    var isGenerating by remember { mutableStateOf(true) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(kind, data) {
        isGenerating = true
        runCatching { onGeneratePdf(kind, data) }
            .onSuccess { generatedFile = it; errorMsg = null }
            .onFailure { errorMsg = it.message ?: "Gagal merender PDF" }
        isGenerating = false
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Ekspor PDF & Cetak Laporan (${kind.name})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

            when {
                isGenerating -> {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        CircularProgressIndicator(modifier = Modifier.size(22.dp))
                        Text("Menyusun dokumen PDF A4 resmi...")
                    }
                }
                errorMsg != null -> {
                    Text(errorMsg.orEmpty(), color = Rose500)
                }
                generatedFile != null -> {
                    val file = generatedFile!!
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Emerald500.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, Emerald500.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("PDF A4 Siap!", fontWeight = FontWeight.Bold, color = Emerald500)
                            Text("${file.name} (${file.length() / 1024} KB)", style = MaterialTheme.typography.bodySmall)
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { onPrintPdf(file, file.nameWithoutExtension) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Print OS")
                        }
                        OutlinedButton(
                            onClick = { onSharePdf(file, captionText, false) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Share Sheet")
                        }
                    }

                    Button(
                        onClick = { onSharePdf(file, captionText, true) },
                        colors = ButtonDefaults.buttonColors(containerColor = Emerald500),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Kirim PDF Langsung ke WhatsApp")
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun WhatsAppGroupShareSheet(
    reportText: String,
    photoPaths: List<String>,
    savedGroups: List<SavedWhatsAppGroup>,
    selectedGroupId: String,
    leaderName: String,
    leaderPhone: String,
    sheetUrl: String?,
    settings: AppSettings = AppSettings(),
    onSelectGroup: (String) -> Unit,
    onSaveGroup: (SavedWhatsAppGroup) -> Unit,
    onDeleteGroup: (String) -> Unit,
    onSaveLeader: (String, String) -> Unit,
    onSendDirect: (String, String, List<String>) -> Unit,
    onOpenGroupInvite: (String, String) -> Unit,
    onCopyText: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var glName by remember { mutableStateOf(leaderName) }
    var glPhone by remember { mutableStateOf(leaderPhone) }
    var includeGlHeader by remember { mutableStateOf(false) }
    var newGroupName by remember { mutableStateOf("") }
    var newGroupLink by remember { mutableStateOf("") }
    var showAddGroup by remember { mutableStateOf(false) }

    val finalPayload = remember(reportText, includeGlHeader, glName, sheetUrl, settings) {
        val base = if (includeGlHeader) {
            WhatsAppFormatter.formatGroupLeaderReportWhatsApp(reportText, glName, sheetUrl)
        } else {
            reportText
        }
        WhatsAppFormatter.applyWhatsAppSignature(base, settings)
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 620.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Bagikan Laporan ke WhatsApp", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            if (photoPaths.isNotEmpty()) {
                StatusBadge("${photoPaths.size} foto lampiran siap ikut terkirim", Emerald500)
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = glName,
                    onValueChange = { glName = it },
                    label = { Text("Nama Group Leader") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = glPhone,
                    onValueChange = { glPhone = it },
                    label = { Text("No. WA (08xx / 62xx)") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = includeGlHeader, onCheckedChange = { includeGlHeader = it })
                Text("Sertakan sapaan Yth. $glName & link Sheet", style = MaterialTheme.typography.bodySmall)
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = { onCopyText(finalPayload) },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Salin Teks")
                }
                Button(
                    onClick = {
                        onSaveLeader(glName, glPhone)
                        onSendDirect(finalPayload, glPhone, photoPaths)
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Emerald500),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Kirim WA + Foto")
                }
            }

            HorizontalDivider()

            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.Group, contentDescription = null, tint = IndustrialAmber, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Group WhatsApp Tersimpan (${savedGroups.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                TextButton(onClick = { showAddGroup = !showAddGroup }) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Text(if (showAddGroup) "Tutup" else "Tambah Group")
                }
            }

            if (showAddGroup) {
                OutlinedTextField(
                    value = newGroupName,
                    onValueChange = { newGroupName = it },
                    label = { Text("Nama Group WA") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = newGroupLink,
                    onValueChange = { newGroupLink = it },
                    label = { Text("Invite Link (chat.whatsapp.com/...)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    enabled = newGroupName.isNotBlank() && newGroupLink.isNotBlank(),
                    onClick = {
                        onSaveGroup(
                            SavedWhatsAppGroup(
                                id = "WA-${UUID.randomUUID().toString().take(6)}",
                                name = newGroupName.trim(),
                                inviteUrl = WhatsAppFormatter.normalizeWhatsAppGroupLink(newGroupLink)
                            )
                        )
                        newGroupName = ""
                        newGroupLink = ""
                        showAddGroup = false
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Simpan Group WA")
                }
            }

            savedGroups.forEach { g ->
                val isSelected = g.id == selectedGroupId
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) IndustrialAmber.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectGroup(g.id) }
                ) {
                    Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(g.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                            Text(g.inviteUrl, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        IconButton(onClick = {
                            onOpenGroupInvite(g.inviteUrl, finalPayload)
                            onDismiss()
                        }) {
                            Icon(Icons.Default.OpenInNew, contentDescription = "Buka Group", tint = Emerald500)
                        }
                        IconButton(onClick = { onDeleteGroup(g.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = Rose500)
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
fun InspectionPlanSheet(
    initialDate: String,
    initialModule: InspectionPlanModule,
    units: List<CodeUnit>,
    existingPlans: List<InspectionPlanEntry>,
    settings: AppSettings,
    onSavePlan: (date: String, module: InspectionPlanModule, codes: List<String>) -> Unit,
    onDismiss: () -> Unit
) {
    var date by remember { mutableStateOf(initialDate) }
    var module by remember { mutableStateOf(initialModule) }
    val selectedCodes = remember(date, module, existingPlans) {
        val existing = existingPlans.firstOrNull { it.date == date && it.module == module }
        mutableStateListOf<String>().apply { addAll(existing?.plannedUnitCodes ?: emptyList()) }
    }
    var manualUnit by remember { mutableStateOf("") }

    val relevantUnits = remember(units, module, settings) {
        val isRigidMod = module in listOf(
            InspectionPlanModule.DAILY_RIGID,
            InspectionPlanModule.QA1_RIGID,
            InspectionPlanModule.QA7_RIGID
        )
        units.filter { u ->
            if (isRigidMod) DateTimeAndFilterUseCases.isRigidUnitCode(u.codeUnit, settings)
            else DateTimeAndFilterUseCases.isArticUnitCode(u.codeUnit, settings)
        }.ifEmpty { units }
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 600.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Atur Plan Inspeksi Harian", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            OutlinedTextField(
                value = date,
                onValueChange = { date = it },
                label = { Text("Tanggal Plan (YYYY-MM-DD)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                InspectionPlanModule.entries.forEach { mod ->
                    val sel = mod == module
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (sel) IndustrialAmber else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.clickable { module = mod }
                    ) {
                        Text(
                            text = mod.label,
                            color = if (sel) Color.Black else MaterialTheme.colorScheme.onSurface,
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = manualUnit,
                    onValueChange = { manualUnit = it.uppercase() },
                    label = { Text("Tambah Kode Unit Manual") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Button(
                    enabled = manualUnit.isNotBlank(),
                    onClick = {
                        val code = manualUnit.trim().uppercase()
                        if (!selectedCodes.contains(code)) selectedCodes.add(code)
                        manualUnit = ""
                    }
                ) {
                    Text("Tambah")
                }
            }

            Text("Pilih dari Master Unit (${selectedCodes.size} dipilih)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                relevantUnits.forEach { u ->
                    val isChecked = selectedCodes.contains(u.codeUnit)
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (isChecked) Emerald500.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        border = BorderStroke(1.dp, if (isChecked) Emerald500 else MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.clickable {
                            if (isChecked) selectedCodes.remove(u.codeUnit) else selectedCodes.add(u.codeUnit)
                        }
                    ) {
                        Text(
                            text = if (isChecked) "✓ ${u.codeUnit}" else u.codeUnit,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isChecked) Emerald500 else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                TextButton(onClick = onDismiss, modifier = Modifier.weight(1f)) { Text("Batal") }
                Button(
                    onClick = {
                        onSavePlan(date.trim(), module, selectedCodes.toList())
                        onDismiss()
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Simpan Plan (${selectedCodes.size})")
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

private const val PLANT2_APPS_SCRIPT_TEMPLATE = """// Google Apps Script Web App - Plant 2 MTBU
const SHEET_TABS = {
  codeUnits: 'CODE_UNIT',
  bapList: 'BAP',
  dailyRigidList: 'DAILY_CHECK_RIGID',
  dailyArticList: 'DAILY_CHECK_ARTIC',
  backlogs: 'BACKLOG',
  activities: 'ADD_ACTIVITIES',
  molList: 'MOL',
  busList: 'BUS',
  midlifeList: 'Midlife'
};

function doGet(e) {
  const action = (e && e.parameter && e.parameter.action) || 'ping';
  const ss = SpreadsheetApp.getActiveSpreadsheet();
  if (action === 'ping') {
    return jsonOut({ status: 'success', sheetTitle: ss.getName(), spreadsheetId: ss.getId(), timestamp: new Date().toISOString() });
  }
  if (action === 'pullAll') {
    const data = {};
    Object.values(SHEET_TABS).forEach(function(tab) {
      const sh = ss.getSheetByName(tab);
      data[tab] = sh ? sh.getDataRange().getValues().slice(1) : [];
    });
    return jsonOut({ status: 'success', sheetTitle: ss.getName(), data: data });
  }
  return jsonOut({ status: 'error', message: 'Unknown GET action' });
}

function doPost(e) {
  const payload = JSON.parse(e.postData.contents || '{}');
  if (payload.action === 'pushAll' && payload.data) {
    const ss = SpreadsheetApp.getActiveSpreadsheet();
    Object.keys(SHEET_TABS).forEach(function(key) {
      const tab = SHEET_TABS[key];
      const rows = payload.data[key] || [];
      let sh = ss.getSheetByName(tab);
      if (!sh) sh = ss.insertSheet(tab);
      if (sh.getLastRow() > 1) sh.getRange(2, 1, sh.getLastRow() - 1, sh.getLastColumn()).clearContent();
      if (rows.length > 0) sh.getRange(2, 1, rows.length, rows[0].length).setValues(rows);
    });
    return jsonOut({ status: 'success', timestamp: new Date().toISOString() });
  }
  return jsonOut({ status: 'error', message: 'Unknown POST action' });
}

function jsonOut(obj) {
  return ContentService.createTextOutput(JSON.stringify(obj)).setMimeType(ContentService.MimeType.JSON);
}"""

private fun extractSpreadsheetId(raw: String): String {
    val trimmed = raw.trim()
    val match = Regex("/spreadsheets/d/([a-zA-Z0-9-_]+)").find(trimmed)
    return match?.groupValues?.getOrNull(1) ?: trimmed
}

@Composable
fun GoogleSheetsConfigSheet(
    config: GoogleSheetsConfig,
    onTestConnection: suspend (sheetId: String, webAppUrl: String, sheetName: String) -> SheetConnectionStatus,
    onPullNow: () -> Unit,
    onPushNow: () -> Unit,
    onSaveConfig: (GoogleSheetsConfig) -> Unit,
    onResetConfig: () -> Unit,
    onOpenSheetUrl: (String) -> Unit,
    onCopyScript: (String) -> Unit = {},
    onDismiss: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var sheetId by remember(config.spreadsheetId) { mutableStateOf(config.spreadsheetId) }
    var sheetName by remember(config.spreadsheetName) { mutableStateOf(config.spreadsheetName) }
    var webAppUrl by remember(config.webAppUrl) { mutableStateOf(config.webAppUrl.orEmpty()) }
    var testing by remember { mutableStateOf(false) }
    var connStatus by remember { mutableStateOf<SheetConnectionStatus?>(null) }
    var showScriptHelp by remember { mutableStateOf(false) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 620.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Sinkronisasi Database Google Sheets", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(
                "Sinkronisasi terakhir: ${config.lastSyncedAt ?: "Belum pernah"}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            OutlinedTextField(
                value = sheetName,
                onValueChange = { sheetName = it },
                label = { Text("Nama Spreadsheet") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = sheetId,
                onValueChange = { sheetId = extractSpreadsheetId(it) },
                label = { Text("Google Spreadsheet ID / Tempel URL Sheet") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = webAppUrl,
                onValueChange = { webAppUrl = it },
                label = { Text("Apps Script Web App URL (/exec)") },
                modifier = Modifier.fillMaxWidth()
            )

            connStatus?.let { st ->
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = (if (st.success) Emerald500 else Rose500).copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, if (st.success) Emerald500 else Rose500),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            if (st.success) Icons.Default.CheckCircle else Icons.Default.Warning,
                            contentDescription = null,
                            tint = if (st.success) Emerald500 else Rose500
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(st.message, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                            if (!st.sheetTitle.isNullOrBlank()) {
                                Text("Sheet: ${st.sheetTitle} (${st.method})", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    enabled = !testing,
                    onClick = {
                        scope.launch {
                            testing = true
                            connStatus = onTestConnection(sheetId.trim(), webAppUrl.trim(), sheetName.trim())
                            testing = false
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    if (testing) CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                    else Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Tes Koneksi")
                }

                OutlinedButton(
                    onClick = { onOpenSheetUrl("https://docs.google.com/spreadsheets/d/${sheetId.trim()}/edit") },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Buka Sheet")
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = {
                        onPullNow()
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SkyBlue500),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Tarik (Pull)")
                }
                Button(
                    onClick = {
                        onPushNow()
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Emerald500),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Kirim (Push)")
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                TextButton(onClick = onResetConfig, modifier = Modifier.weight(1f)) {
                    Text("Reset Default", color = Rose500)
                }
                Button(
                    onClick = {
                        val cleanId = extractSpreadsheetId(sheetId)
                        onSaveConfig(
                            config.copy(
                                spreadsheetId = cleanId,
                                spreadsheetName = sheetName.trim(),
                                spreadsheetUrl = "https://docs.google.com/spreadsheets/d/$cleanId/edit",
                                webAppUrl = webAppUrl.trim().ifBlank { null }
                            )
                        )
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Simpan URL")
                }
            }

            HorizontalDivider()
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text("Kode Apps Script Web App (9 Tab + Midlife)", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                TextButton(onClick = { showScriptHelp = !showScriptHelp }) {
                    Text(if (showScriptHelp) "Sembunyikan" else "Lihat Kode")
                }
            }
            if (showScriptHelp) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            PLANT2_APPS_SCRIPT_TEMPLATE,
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 14
                        )
                        OutlinedButton(
                            onClick = { onCopyScript(PLANT2_APPS_SCRIPT_TEMPLATE) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Salin Kode Apps Script")
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
