package com.pama.plant2.mechanics.data.local.prefs

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.pama.plant2.mechanics.BuildConfig
import com.pama.plant2.mechanics.domain.model.AuthUser
import com.pama.plant2.mechanics.domain.model.GoogleSheetsConfig
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SecureSessionManager @Inject constructor(
    @ApplicationContext context: Context
) {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val prefs: SharedPreferences = runCatching {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
        EncryptedSharedPreferences.create(
            context,
            "plant2_secure_session_prefs",
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }.getOrElse {
        context.getSharedPreferences("plant2_secure_fallback_prefs", Context.MODE_PRIVATE)
    }

    private val _currentUser = MutableStateFlow(loadUser())
    val currentUser: StateFlow<AuthUser?> = _currentUser.asStateFlow()

    private val _sheetsConfig = MutableStateFlow(loadSheetsConfig())
    val sheetsConfig: StateFlow<GoogleSheetsConfig> = _sheetsConfig.asStateFlow()

    fun getAdminPassword(): String =
        prefs.getString(KEY_ADMIN_PASS, DEFAULT_ADMIN_PASSWORD) ?: DEFAULT_ADMIN_PASSWORD

    fun setAdminPassword(newPassword: String) {
        prefs.edit().putString(KEY_ADMIN_PASS, newPassword.trim()).apply()
    }

    fun resetAdminPassword() {
        prefs.edit().putString(KEY_ADMIN_PASS, DEFAULT_ADMIN_PASSWORD).apply()
    }

    fun saveUser(user: AuthUser?) {
        if (user == null) {
            prefs.edit().remove(KEY_CURRENT_USER).apply()
        } else {
            prefs.edit().putString(KEY_CURRENT_USER, json.encodeToString(user)).apply()
        }
        _currentUser.value = user
    }

    private fun loadUser(): AuthUser? {
        val raw = prefs.getString(KEY_CURRENT_USER, null) ?: return null
        return runCatching { json.decodeFromString<AuthUser>(raw) }.getOrNull()
    }

    fun saveSheetsConfig(config: GoogleSheetsConfig) {
        prefs.edit().putString(KEY_SHEETS_CONFIG, json.encodeToString(config)).apply()
        _sheetsConfig.value = config
    }

    fun resetSheetsConfig(): GoogleSheetsConfig {
        val defaultCfg = buildDefaultSheetsConfig()
        prefs.edit().remove(KEY_SHEETS_CONFIG).apply()
        _sheetsConfig.value = defaultCfg
        return defaultCfg
    }

    fun updateLastSyncedAt(isoTime: String) {
        val updated = _sheetsConfig.value.copy(lastSyncedAt = isoTime)
        saveSheetsConfig(updated)
    }

    private fun loadSheetsConfig(): GoogleSheetsConfig {
        val raw = prefs.getString(KEY_SHEETS_CONFIG, null) ?: return buildDefaultSheetsConfig()
        return runCatching { json.decodeFromString<GoogleSheetsConfig>(raw) }
            .getOrDefault(buildDefaultSheetsConfig())
    }

    fun getDefaultSheetsConfig(): GoogleSheetsConfig = buildDefaultSheetsConfig()

    private fun buildDefaultSheetsConfig(): GoogleSheetsConfig {
        val sheetId = BuildConfig.DEFAULT_SHEET_ID
        val webAppUrl = BuildConfig.DEFAULT_WEBAPP_URL
        val sheetName = BuildConfig.DEFAULT_SHEET_NAME
        return GoogleSheetsConfig(
            spreadsheetId = sheetId,
            spreadsheetUrl = "https://docs.google.com/spreadsheets/d/$sheetId/edit",
            spreadsheetName = sheetName,
            webAppUrl = webAppUrl,
            isDefault = true
        )
    }

    companion object {
        private const val KEY_ADMIN_PASS = "fleetcheck_admin_pass"
        private const val KEY_CURRENT_USER = "fleetcheck_current_user"
        private const val KEY_SHEETS_CONFIG = "fleetcheck_sheets_config"
        const val DEFAULT_ADMIN_PASSWORD = "mtbu2026"
    }
}
