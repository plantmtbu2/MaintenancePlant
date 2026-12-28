package com.pama.plant2.mechanics.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.pama.plant2.mechanics.domain.model.SyncStatus
import com.pama.plant2.mechanics.ui.theme.Cyan500
import com.pama.plant2.mechanics.ui.theme.Emerald500
import com.pama.plant2.mechanics.ui.theme.IndustrialAmber
import com.pama.plant2.mechanics.ui.theme.Rose500
import com.pama.plant2.mechanics.ui.theme.SkyBlue500

@Composable
fun LoginScreen(
    isDark: Boolean,
    syncStatus: SyncStatus,
    authError: String?,
    onToggleTheme: () -> Unit,
    onClearError: () -> Unit,
    onLoginUser: (String) -> Unit,
    onLoginAdmin: (password: String, displayName: String) -> Unit
) {
    var selectedMode by remember { mutableStateOf(0) } // 0 = Mekanik/User, 1 = Admin
    var mechanicName by remember { mutableStateOf("") }
    var adminPassword by remember { mutableStateOf("") }
    var adminDisplayName by remember { mutableStateOf("Administrator Plant 2") }
    var showPassword by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = if (isDark) {
                        listOf(
                            MaterialTheme.colorScheme.background,
                            MaterialTheme.colorScheme.surface
                        )
                    } else {
                        listOf(
                            MaterialTheme.colorScheme.background,
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
                        )
                    }
                )
            )
            .padding(16.dp)
    ) {
        IconButton(
            onClick = onToggleTheme,
            modifier = Modifier.align(Alignment.TopEnd)
        ) {
            Icon(
                imageVector = if (isDark) Icons.Default.LightMode else Icons.Default.DarkMode,
                contentDescription = "Ubah Tema",
                tint = IndustrialAmber
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                modifier = Modifier.widthIn(max = 440.dp).fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = IndustrialAmber.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, IndustrialAmber.copy(alpha = 0.45f)),
                        modifier = Modifier.size(68.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Build,
                                contentDescription = "Plant 2 MTBU",
                                tint = IndustrialAmber,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "THE MECHANIC'S",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = IndustrialAmber
                        )
                        Text(
                            text = "Aplikasi Plant 2 — Distrik MTBU",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Offline-First Heavy Equipment Maintenance & Inspection",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp))
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf(
                            0 to ("Mekanik / User" to Icons.Default.Build),
                            1 to ("Admin Plant 2" to Icons.Default.AdminPanelSettings)
                        ).forEach { (idx, pair) ->
                            val (label, icon) = pair
                            val sel = selectedMode == idx
                            Surface(
                                shape = RoundedCornerShape(9.dp),
                                color = if (sel) MaterialTheme.colorScheme.primary else Color.Transparent,
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable {
                                        selectedMode = idx
                                        onClearError()
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(vertical = 10.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        icon,
                                        contentDescription = null,
                                        tint = if (sel) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        label,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (sel) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    if (selectedMode == 0) {
                        OutlinedTextField(
                            value = mechanicName,
                            onValueChange = {
                                mechanicName = it
                                if (!authError.isNullOrBlank()) onClearError()
                            },
                            label = { Text("Nama Mekanik / Inspector *") },
                            placeholder = { Text("Contoh: Budi Santoso") },
                            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = { onLoginUser(mechanicName) }),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = { onLoginUser(mechanicName) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Text("Masuk Sebagai Mekanik / User", fontWeight = FontWeight.Bold)
                        }
                    } else {
                        OutlinedTextField(
                            value = adminDisplayName,
                            onValueChange = { adminDisplayName = it },
                            label = { Text("Nama Tampilan Admin") },
                            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = adminPassword,
                            onValueChange = {
                                adminPassword = it
                                if (!authError.isNullOrBlank()) onClearError()
                            },
                            label = { Text("Password Admin *") },
                            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                            trailingIcon = {
                                IconButton(onClick = { showPassword = !showPassword }) {
                                    Icon(
                                        if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                        contentDescription = "Tampilkan Password"
                                    )
                                }
                            },
                            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Password,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = { onLoginAdmin(adminPassword, adminDisplayName) }
                            ),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = { onLoginAdmin(adminPassword, adminDisplayName) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Text("Masuk Sebagai Admin", fontWeight = FontWeight.Bold)
                        }
                    }

                    if (!authError.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Rose500.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, Rose500.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = authError,
                                color = Rose500,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(10.dp),
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    val (syncText, syncColor) = when (syncStatus) {
                        SyncStatus.SYNCED -> "Google Sheets Terhubung & Tersinkron" to Emerald500
                        SyncStatus.SYNCING -> "Menyinkronkan data Google Sheets..." to IndustrialAmber
                        SyncStatus.OFFLINE, SyncStatus.ERROR -> "Mode Offline-First (Lokal Room Siap)" to SkyBlue500
                        SyncStatus.IDLE -> "Siap Offline-First • Sinkronisasi Otomatis" to Cyan500
                    }
                    Text(
                        text = syncText,
                        style = MaterialTheme.typography.labelSmall,
                        color = syncColor,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}
