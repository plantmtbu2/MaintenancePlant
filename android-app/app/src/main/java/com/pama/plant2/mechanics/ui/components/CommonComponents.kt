@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package com.pama.plant2.mechanics.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.FolderCopy
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.TabletMac
import androidx.compose.material.icons.filled.DesktopWindows
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.pama.plant2.mechanics.domain.model.ActiveTab
import com.pama.plant2.mechanics.domain.model.AddActivityItem
import com.pama.plant2.mechanics.domain.model.AppSettings
import com.pama.plant2.mechanics.domain.model.AuthUser
import com.pama.plant2.mechanics.domain.model.BAPRecord
import com.pama.plant2.mechanics.domain.model.BUSReportRecord
import com.pama.plant2.mechanics.domain.model.BacklogItem
import com.pama.plant2.mechanics.domain.model.CodeUnit
import com.pama.plant2.mechanics.domain.model.DailyCheckArtic
import com.pama.plant2.mechanics.domain.model.DailyCheckRigid
import com.pama.plant2.mechanics.domain.model.MOLRecord
import com.pama.plant2.mechanics.domain.model.MidlifeItem
import com.pama.plant2.mechanics.domain.model.ScreenLayoutMode
import com.pama.plant2.mechanics.domain.model.SyncStatus
import com.pama.plant2.mechanics.domain.model.UserRole
import com.pama.plant2.mechanics.domain.usecase.DateTimeAndFilterUseCases
import com.pama.plant2.mechanics.ui.theme.Cyan500
import com.pama.plant2.mechanics.ui.theme.Emerald500
import com.pama.plant2.mechanics.ui.theme.IndustrialAmber
import com.pama.plant2.mechanics.ui.theme.Rose500
import com.pama.plant2.mechanics.ui.theme.SkyBlue500
import com.pama.plant2.mechanics.ui.theme.Violet500
import com.pama.plant2.mechanics.viewmodel.ToastMessage
import java.time.LocalDate

fun tabIcon(tab: ActiveTab): ImageVector = when (tab) {
    ActiveTab.DASHBOARD -> Icons.Default.Dashboard
    ActiveTab.DAILY_RIGID, ActiveTab.QA1_RIGID, ActiveTab.QA7_RIGID -> Icons.Default.DirectionsBus
    ActiveTab.DAILY_ARTIC, ActiveTab.QA1_ARTIC, ActiveTab.QA7_ARTIC -> Icons.Default.Engineering
    ActiveTab.BAP -> Icons.Default.ReportProblem
    ActiveTab.BACKLOG -> Icons.Default.Inventory2
    ActiveTab.MIDLIFE -> Icons.Default.Assignment
    ActiveTab.ACTIVITIES -> Icons.Default.Build
    ActiveTab.MOL -> Icons.Default.ListAlt
    ActiveTab.BUS -> Icons.Default.FactCheck
    ActiveTab.UNITS -> Icons.Default.FolderCopy
    ActiveTab.SETTINGS -> Icons.Default.Settings
}

@Composable
fun StatusBadge(
    text: String,
    color: Color = semanticStatusColor(text),
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(6.dp),
        color = color.copy(alpha = 0.16f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.45f))
    ) {
        Text(
            text = text,
            color = color,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

fun semanticStatusColor(status: String): Color = when (status.trim().uppercase()) {
    "READY", "RUNNING", "DONE", "COMPLETED", "CLOSED", "CLOSE", "OK" -> Emerald500
    "BREAKDOWN", "OPEN", "DEFECT", "WAITING_PART" -> Rose500
    "IN_PROGRESS", "SCHEDULED", "SCHEDULED_SERVICE", "MONITOR", "MONITORING", "READY_TO_INSTALL" -> IndustrialAmber
    "MAINTENANCE", "STANDBY", "PENDING", "MIDLIFE" -> SkyBlue500
    else -> Violet500
}

@Composable
fun ToastBanner(toast: ToastMessage?, onDismiss: () -> Unit) {
    AnimatedVisibility(
        visible = toast != null,
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        toast?.let { msg ->
            val bg = if (msg.isError) Rose500 else Emerald500
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                shape = RoundedCornerShape(10.dp),
                color = bg,
                shadowElevation = 6.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (msg.isError) Icons.Default.ErrorOutline else Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = msg.text,
                        color = Color.White,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onDismiss, modifier = Modifier.size(24.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Tutup", tint = Color.White, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun Plant2TopBar(
    activeTab: ActiveTab,
    user: AuthUser?,
    isDark: Boolean,
    layoutMode: ScreenLayoutMode,
    syncStatus: SyncStatus,
    showMenuButton: Boolean,
    onOpenDrawer: () -> Unit,
    onToggleTheme: () -> Unit,
    onCycleLayoutMode: (ScreenLayoutMode) -> Unit,
    onOpenSearch: () -> Unit,
    onOpenSheetsModal: () -> Unit,
    onQuickSync: () -> Unit,
    onOpenProfile: () -> Unit
) {
    var layoutMenuExpanded by remember { mutableStateOf(false) }

    TopAppBar(
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = MaterialTheme.colorScheme.onSurface
        ),
        navigationIcon = {
            if (showMenuButton) {
                IconButton(onClick = onOpenDrawer) {
                    Icon(Icons.Default.Menu, contentDescription = "Menu")
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = IndustrialAmber.copy(alpha = 0.16f),
                    modifier = Modifier.padding(start = 12.dp).size(30.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Build,
                            contentDescription = "Plant 2 MTBU",
                            tint = IndustrialAmber,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        },
        title = {
            Column {
                Text(
                    text = activeTab.label,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = user?.let { "${it.displayName} (${it.role.label})" } ?: "Plant 2 MTBU",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        },
        actions = {
            IconButton(onClick = onOpenSearch) {
                Icon(Icons.Default.Search, contentDescription = "Cari Global")
            }

            IconButton(onClick = onOpenSheetsModal) {
                val (syncIcon, syncTint) = when (syncStatus) {
                    SyncStatus.SYNCING -> Icons.Default.CloudSync to IndustrialAmber
                    SyncStatus.SYNCED -> Icons.Default.CloudDone to Emerald500
                    SyncStatus.ERROR, SyncStatus.OFFLINE -> Icons.Default.CloudOff to Rose500
                    SyncStatus.IDLE -> Icons.Default.TableChart to Cyan500
                }
                Icon(syncIcon, contentDescription = "Google Sheets", tint = syncTint)
            }

            IconButton(onClick = onQuickSync) {
                Icon(Icons.Default.Sync, contentDescription = "Sinkronisasi")
            }

            Box {
                IconButton(onClick = { layoutMenuExpanded = true }) {
                    val icon = when (layoutMode) {
                        ScreenLayoutMode.MOBILE -> Icons.Default.PhoneAndroid
                        ScreenLayoutMode.TABLET -> Icons.Default.TabletMac
                        ScreenLayoutMode.DESKTOP -> Icons.Default.DesktopWindows
                        ScreenLayoutMode.AUTO -> Icons.Default.TabletMac
                    }
                    Icon(icon, contentDescription = "Mode Layar")
                }
                DropdownMenu(
                    expanded = layoutMenuExpanded,
                    onDismissRequest = { layoutMenuExpanded = false }
                ) {
                    ScreenLayoutMode.entries.forEach { mode ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = if (mode == layoutMode) "✓ ${mode.label}" else mode.label,
                                    fontWeight = if (mode == layoutMode) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            onClick = {
                                layoutMenuExpanded = false
                                onCycleLayoutMode(mode)
                            }
                        )
                    }
                }
            }

            IconButton(onClick = onToggleTheme) {
                Icon(
                    imageVector = if (isDark) Icons.Default.LightMode else Icons.Default.DarkMode,
                    contentDescription = "Ubah Tema",
                    tint = IndustrialAmber
                )
            }

            IconButton(onClick = onOpenProfile) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "Profil",
                    tint = if (user?.role == UserRole.ADMIN) IndustrialAmber else SkyBlue500
                )
            }
        }
    )
}

@Composable
fun Plant2Sidebar(
    activeTab: ActiveTab,
    user: AuthUser?,
    settings: AppSettings,
    counts: Map<ActiveTab, Int>,
    onSelectTab: (ActiveTab) -> Unit,
    onOpenSheetsModal: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isAdmin = user?.role == UserRole.ADMIN
    val allowedTabs = ActiveTab.entries.filter { tab ->
        when (tab) {
            ActiveTab.SETTINGS -> isAdmin
            ActiveTab.DASHBOARD -> true
            ActiveTab.UNITS -> isAdmin || settings.moduleAccess.userCanViewUnits
            else -> settings.moduleAccess.enabledModules.contains(tab.key) &&
                (isAdmin || settings.moduleAccess.userAllowedModules.contains(tab.key))
        }
    }

    Column(
        modifier = modifier
            .fillMaxHeight()
            .width(268.dp)
            .background(MaterialTheme.colorScheme.surface)
            .padding(vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = IndustrialAmber.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, IndustrialAmber.copy(alpha = 0.45f)),
                modifier = Modifier.size(38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Build,
                        contentDescription = "Plant 2 MTBU",
                        tint = IndustrialAmber,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = "PLANT 2 MTBU",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = IndustrialAmber
                )
                Text(
                    text = "The Mechanic's System",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            items(allowedTabs) { tab ->
                val selected = tab == activeTab
                val count = counts[tab] ?: 0
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (selected) IndustrialAmber.copy(alpha = 0.16f) else Color.Transparent,
                    border = if (selected) BorderStroke(1.dp, IndustrialAmber.copy(alpha = 0.5f)) else null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onSelectTab(tab) }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = tabIcon(tab),
                            contentDescription = null,
                            tint = if (selected) IndustrialAmber else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) IndustrialAmber else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        if (count > 0) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Text(
                                    text = count.toString(),
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

        OutlinedButton(
            onClick = onOpenSheetsModal,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp)
        ) {
            Icon(Icons.Default.TableChart, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Konfigurasi Google Sheet")
        }

        Spacer(modifier = Modifier.height(6.dp))

        TextButton(
            onClick = onLogout,
            colors = ButtonDefaults.textButtonColors(contentColor = Rose500),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp)
        ) {
            Icon(Icons.Default.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Keluar Sesi")
        }
    }
}

@Composable
fun Plant2BottomNav(
    activeTab: ActiveTab,
    onSelectTab: (ActiveTab) -> Unit,
    onOpenDrawer: () -> Unit
) {
    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
        val items = listOf(
            ActiveTab.DASHBOARD to "Dashboard",
            ActiveTab.DAILY_RIGID to "Rigid",
            ActiveTab.DAILY_ARTIC to "Artic",
            ActiveTab.BACKLOG to "Backlog"
        )
        items.forEach { (tab, label) ->
            NavigationBarItem(
                selected = activeTab == tab,
                onClick = { onSelectTab(tab) },
                icon = { Icon(tabIcon(tab), contentDescription = label) },
                label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) }
            )
        }
        NavigationBarItem(
            selected = activeTab !in items.map { it.first },
            onClick = onOpenDrawer,
            icon = { Icon(Icons.Default.Menu, contentDescription = "Lainnya") },
            label = { Text("Menu") }
        )
    }
}

@Composable
fun ModuleCalendarSelector(
    selectedDate: String,
    dateRecordCounts: Map<String, Int>,
    onSelectDate: (String) -> Unit,
    onPlanClick: (() -> Unit)? = null
) {
    val parsedSelected = remember(selectedDate) {
        runCatching { LocalDate.parse(DateTimeAndFilterUseCases.formatDateForInput(selectedDate)) }
            .getOrElse { LocalDate.now() }
    }
    var anchorMonth by remember(parsedSelected) { mutableStateOf(parsedSelected.withDayOfMonth(1)) }
    val daysInMonth = anchorMonth.lengthOfMonth()

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = IndustrialAmber, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "${anchorMonth.month.name.lowercase().replaceFirstChar { it.uppercase() }} ${anchorMonth.year}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                if (onPlanClick != null) {
                    TextButton(onClick = onPlanClick, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)) {
                        Text("Atur Plan", style = MaterialTheme.typography.labelMedium, color = IndustrialAmber)
                    }
                }
                IconButton(onClick = { anchorMonth = anchorMonth.minusMonths(1) }, modifier = Modifier.size(30.dp)) {
                    Icon(Icons.Default.ChevronLeft, contentDescription = "Bulan Lalu")
                }
                IconButton(onClick = { anchorMonth = anchorMonth.plusMonths(1) }, modifier = Modifier.size(30.dp)) {
                    Icon(Icons.Default.ChevronRight, contentDescription = "Bulan Depan")
                }
                TextButton(
                    onClick = {
                        val today = LocalDate.now()
                        anchorMonth = today.withDayOfMonth(1)
                        onSelectDate(today.toString())
                    },
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text("Hari Ini", style = MaterialTheme.typography.labelSmall)
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                for (d in 1..daysInMonth) {
                    val date = anchorMonth.withDayOfMonth(d)
                    val iso = date.toString()
                    val isSelected = iso == parsedSelected.toString()
                    val count = dateRecordCounts[iso] ?: 0
                    val isToday = iso == LocalDate.now().toString()
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = when {
                            isSelected -> IndustrialAmber
                            isToday -> SkyBlue500.copy(alpha = 0.14f)
                            else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                        },
                        border = if (isToday && !isSelected) BorderStroke(1.dp, SkyBlue500) else null,
                        modifier = Modifier
                            .width(46.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onSelectDate(iso) }
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(vertical = 6.dp)
                        ) {
                            Text(
                                text = date.dayOfWeek.name.take(3),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isSelected) Color.Black else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 9.sp
                            )
                            Text(
                                text = d.toString(),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.Black else MaterialTheme.colorScheme.onSurface
                            )
                            if (count > 0) {
                                Box(
                                    modifier = Modifier
                                        .padding(top = 2.dp)
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(if (isSelected) Color.Black else Emerald500)
                                )
                            } else {
                                Spacer(modifier = Modifier.height(8.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CodeUnitSelectorField(
    value: String,
    units: List<CodeUnit>,
    label: String = "Code Unit",
    filterPredicate: (CodeUnit) -> Boolean = { true },
    onSelectUnit: (CodeUnit?, String) -> Unit
) {
    var showSheet by remember { mutableStateOf(false) }

    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(4.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = value,
                onValueChange = { typed ->
                    val match = units.firstOrNull { it.codeUnit.equals(typed.trim(), ignoreCase = true) }
                    onSelectUnit(match, typed.uppercase())
                },
                placeholder = { Text("Ketik / pilih unit...") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            OutlinedButton(onClick = { showSheet = true }) {
                Text("Pilih Unit")
            }
        }
    }

    if (showSheet) {
        CodeUnitSelectorSheet(
            units = units.filter(filterPredicate),
            onDismiss = { showSheet = false },
            onSelect = { unit ->
                onSelectUnit(unit, unit.codeUnit)
                showSheet = false
            }
        )
    }
}

@Composable
fun CodeUnitSelectorSheet(
    units: List<CodeUnit>,
    onDismiss: () -> Unit,
    onSelect: (CodeUnit) -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(units, query) {
        if (query.isBlank()) units
        else units.filter {
            it.codeUnit.contains(query, true) ||
                it.egi.contains(query, true) ||
                it.lokasiPit.contains(query, true)
        }
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 520.dp)
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Text("Pilih Master Code Unit (${filtered.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                placeholder = { Text("Cari code unit, EGI, atau lokasi...") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(filtered, key = { it.id }) { u ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelect(u) },
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(u.codeUnit, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(
                                    "${u.egi.ifBlank { "-" }} • ${u.lokasiPit} • HM ${u.currentHm}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            StatusBadge(u.statusUnit.label, semanticStatusColor(u.statusUnit.label))
                        }
                    }
                }
                item { Spacer(modifier = Modifier.height(20.dp)) }
            }
        }
    }
}

@Composable
fun ConfirmDeleteDialog(
    title: String,
    message: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Default.DeleteForever, contentDescription = null, tint = Rose500) },
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = { Text(message) },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm()
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = Rose500)
            ) {
                Text("Hapus", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}

@Composable
fun UserProfileDialog(
    user: AuthUser,
    authError: String?,
    onSaveProfile: (newName: String, switchAdminPass: String?) -> Boolean,
    onSwitchToUser: (newName: String) -> Unit,
    onLogout: () -> Unit,
    onDismiss: () -> Unit
) {
    var displayName by remember { mutableStateOf(user.displayName) }
    var showAdminSwitch by remember { mutableStateOf(false) }
    var adminPassword by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = IndustrialAmber)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Profil Pengguna Aktif", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }

                StatusBadge(
                    text = "Role: ${user.role.label} • Sesi ${user.sessionId}",
                    color = if (user.role == UserRole.ADMIN) IndustrialAmber else SkyBlue500
                )

                OutlinedTextField(
                    value = displayName,
                    onValueChange = { displayName = it },
                    label = { Text("Nama Tampilan / PIC") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                if (user.role == UserRole.USER) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TextButton(onClick = { showAdminSwitch = !showAdminSwitch }) {
                            Text(if (showAdminSwitch) "Batal Masuk Admin" else "Naikkan Akses ke Admin")
                        }
                    }
                    if (showAdminSwitch) {
                        OutlinedTextField(
                            value = adminPassword,
                            onValueChange = { adminPassword = it },
                            label = { Text("Password Admin") },
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                } else {
                    OutlinedButton(
                        onClick = {
                            onSwitchToUser(displayName)
                            onDismiss()
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Turunkan Peran ke Mekanik / User")
                    }
                }

                if (!authError.isNullOrBlank()) {
                    Text(authError, color = Rose500, style = MaterialTheme.typography.bodySmall)
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    TextButton(
                        onClick = {
                            onLogout()
                            onDismiss()
                        },
                        colors = ButtonDefaults.textButtonColors(contentColor = Rose500)
                    ) {
                        Icon(Icons.Default.Logout, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Logout")
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(onClick = onDismiss) { Text("Tutup") }
                        Button(onClick = {
                            val ok = onSaveProfile(displayName, if (showAdminSwitch) adminPassword else null)
                            if (ok) onDismiss()
                        }) {
                            Text("Simpan")
                        }
                    }
                }
            }
        }
    }
}

sealed class SearchHit {
    data class UnitHit(val item: CodeUnit) : SearchHit()
    data class BapHit(val item: BAPRecord) : SearchHit()
    data class RigidHit(val item: DailyCheckRigid) : SearchHit()
    data class ArticHit(val item: DailyCheckArtic) : SearchHit()
    data class BacklogHit(val item: BacklogItem) : SearchHit()
    data class MidlifeHit(val item: MidlifeItem) : SearchHit()
    data class ActivityHit(val item: AddActivityItem) : SearchHit()
    data class MolHit(val item: MOLRecord) : SearchHit()
    data class BusHit(val item: BUSReportRecord) : SearchHit()
}

@Composable
fun GlobalSearchDialog(
    initialQuery: String,
    units: List<CodeUnit>,
    baps: List<BAPRecord>,
    rigids: List<DailyCheckRigid>,
    artics: List<DailyCheckArtic>,
    backlogs: List<BacklogItem>,
    midlifeList: List<MidlifeItem> = emptyList(),
    activities: List<AddActivityItem>,
    mols: List<MOLRecord>,
    busList: List<BUSReportRecord>,
    onHitSelected: (SearchHit) -> Unit,
    onDismiss: () -> Unit
) {
    var query by remember { mutableStateOf(initialQuery) }
    val hits = remember(query, units, baps, rigids, artics, backlogs, midlifeList, activities, mols, busList) {
        val q = query.trim()
        if (q.length < 2) emptyList()
        else buildList {
            units.filter { it.codeUnit.contains(q, true) || it.egi.contains(q, true) || it.lokasiPit.contains(q, true) }
                .take(8).forEach { add(SearchHit.UnitHit(it)) }
            rigids.filter { it.codeUnit.contains(q, true) || it.picMekanik.contains(q, true) || it.tanggal.contains(q, true) }
                .take(8).forEach { add(SearchHit.RigidHit(it)) }
            artics.filter { it.codeUnit.contains(q, true) || it.picMekanik.contains(q, true) || it.tanggal.contains(q, true) }
                .take(8).forEach { add(SearchHit.ArticHit(it)) }
            backlogs.filter { it.codeUnit.contains(q, true) || it.deskripsiBacklog.contains(q, true) || it.moBacklog.contains(q, true) }
                .take(8).forEach { add(SearchHit.BacklogHit(it)) }
            midlifeList.filter { it.codeUnit.contains(q, true) || it.mo.contains(q, true) || it.reservasi.contains(q, true) || it.componentActivity.contains(q, true) || it.pic.contains(q, true) }
                .take(8).forEach { add(SearchHit.MidlifeHit(it)) }
            activities.filter { it.codeUnit.contains(q, true) || it.deskripsiAktivitas.contains(q, true) || it.pic.contains(q, true) }
                .take(8).forEach { add(SearchHit.ActivityHit(it)) }
            baps.filter { it.codeUnit.contains(q, true) || it.kerusakan.contains(q, true) || it.mo.contains(q, true) }
                .take(8).forEach { add(SearchHit.BapHit(it)) }
            mols.filter { it.cn.contains(q, true) || it.notifMo.contains(q, true) || it.moDescription.contains(q, true) }
                .take(8).forEach { add(SearchHit.MolHit(it)) }
            busList.filter { it.codeUnit.contains(q, true) || it.majorComponentDesc.contains(q, true) || it.actualProblemDescription.contains(q, true) }
                .take(8).forEach { add(SearchHit.BusHit(it)) }
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 560.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Pencarian Global Plant 2", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, contentDescription = "Tutup") }
                }
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    placeholder = { Text("Ketik Code Unit, MO, PIC, Sparepart...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
                if (query.trim().length < 2) {
                    Text(
                        "Masukkan minimal 2 karakter untuk mencari di semua modul.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else if (hits.isEmpty()) {
                    Text("Tidak ditemukan hasil untuk \"$query\".", style = MaterialTheme.typography.bodySmall)
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(hits) { hit ->
                            val (tag, title, sub) = when (hit) {
                                is SearchHit.UnitHit -> Triple("CODE UNIT", hit.item.codeUnit, "${hit.item.egi} • ${hit.item.lokasiPit}")
                                is SearchHit.BapHit -> Triple("BAP", "${hit.item.codeUnit} (${hit.item.id})", hit.item.kerusakan)
                                is SearchHit.RigidHit -> Triple(hit.item.qaType.label, hit.item.codeUnit, "${hit.item.tanggal} • PIC: ${hit.item.picMekanik}")
                                is SearchHit.ArticHit -> Triple(hit.item.qaType.label, hit.item.codeUnit, "${hit.item.tanggal} • PIC: ${hit.item.picMekanik}")
                                is SearchHit.BacklogHit -> Triple("BACKLOG", hit.item.codeUnit, hit.item.deskripsiBacklog)
                                is SearchHit.MidlifeHit -> Triple("MIDLIFE", "${hit.item.codeUnit} (${hit.item.mo.ifBlank { hit.item.id }})", hit.item.componentActivity)
                                is SearchHit.ActivityHit -> Triple("ACTIVITY", hit.item.codeUnit, hit.item.deskripsiAktivitas)
                                is SearchHit.MolHit -> Triple("MOL", hit.item.cn, "${hit.item.notifMo} • ${hit.item.moDescription}")
                                is SearchHit.BusHit -> Triple("BUS", hit.item.codeUnit, "${hit.item.majorComponentCode} ${hit.item.majorComponentDesc}")
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onHitSelected(hit)
                                        onDismiss()
                                    }
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    StatusBadge(tag, IndustrialAmber)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text(sub, style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
