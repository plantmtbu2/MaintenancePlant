package com.pama.plant2.mechanics.data.local.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.pama.plant2.mechanics.domain.model.AppSettings
import com.pama.plant2.mechanics.domain.model.ScreenLayoutMode
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

private val Context.plant2DataStore: DataStore<Preferences> by preferencesDataStore(name = "plant2_settings_prefs")

@Singleton
class SettingsDataStore @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private object Keys {
        val APP_SETTINGS_JSON = stringPreferencesKey("app_settings_json")
        val IS_DARK_THEME = booleanPreferencesKey("is_dark_theme")
        val SCREEN_LAYOUT_MODE = stringPreferencesKey("screen_layout_mode")
        val GROUP_LEADER_PHONE = stringPreferencesKey("group_leader_phone")
        val GROUP_LEADER_NAME = stringPreferencesKey("group_leader_name")
        val SELECTED_WA_GROUP_ID = stringPreferencesKey("selected_wa_group_id")
    }

    private fun scrubCompanyBranding(settings: AppSettings): AppSettings {
        val cleanName = if (settings.report.companyName.contains("pama", ignoreCase = true)) {
            "PLANT 2 MTBU"
        } else {
            settings.report.companyName
        }
        return if (cleanName != settings.report.companyName) {
            settings.copy(report = settings.report.copy(companyName = cleanName))
        } else settings
    }

    val appSettingsFlow: Flow<AppSettings> = context.plant2DataStore.data.map { prefs ->
        val raw = prefs[Keys.APP_SETTINGS_JSON]
        if (raw.isNullOrBlank()) AppSettings()
        else scrubCompanyBranding(runCatching { json.decodeFromString<AppSettings>(raw) }.getOrDefault(AppSettings()))
    }

    val isDarkThemeFlow: Flow<Boolean> = context.plant2DataStore.data.map { prefs ->
        prefs[Keys.IS_DARK_THEME] ?: true
    }

    val screenLayoutModeFlow: Flow<ScreenLayoutMode> = context.plant2DataStore.data.map { prefs ->
        ScreenLayoutMode.fromKey(prefs[Keys.SCREEN_LAYOUT_MODE])
    }

    val groupLeaderPhoneFlow: Flow<String> = context.plant2DataStore.data.map { prefs ->
        prefs[Keys.GROUP_LEADER_PHONE] ?: ""
    }

    val groupLeaderNameFlow: Flow<String> = context.plant2DataStore.data.map { prefs ->
        prefs[Keys.GROUP_LEADER_NAME] ?: "Group Leader"
    }

    val selectedWaGroupIdFlow: Flow<String> = context.plant2DataStore.data.map { prefs ->
        prefs[Keys.SELECTED_WA_GROUP_ID] ?: ""
    }

    suspend fun getSettings(): AppSettings = appSettingsFlow.first()

    suspend fun saveSettings(settings: AppSettings) {
        val scrubbed = scrubCompanyBranding(settings)
        val normalized = scrubbed.copy(
            system = scrubbed.system.copy(
                baseFontSizePx = scrubbed.system.baseFontSizePx.coerceIn(12, 22),
                maxPhotoUpload = scrubbed.system.maxPhotoUpload.coerceIn(1, 20),
                imageCompressionQuality = scrubbed.system.imageCompressionQuality.coerceIn(0.3, 0.95),
                imageMaxDimensionPx = scrubbed.system.imageMaxDimensionPx.coerceIn(480, 1600)
            ),
            updatedAt = java.time.Instant.now().toString()
        )
        context.plant2DataStore.edit { prefs ->
            prefs[Keys.APP_SETTINGS_JSON] = json.encodeToString(normalized)
        }
    }

    suspend fun resetSettings(): AppSettings {
        val defaults = AppSettings(updatedAt = java.time.Instant.now().toString())
        context.plant2DataStore.edit { prefs ->
            prefs.remove(Keys.APP_SETTINGS_JSON)
        }
        return defaults
    }

    suspend fun setDarkTheme(isDark: Boolean) {
        context.plant2DataStore.edit { prefs ->
            prefs[Keys.IS_DARK_THEME] = isDark
        }
    }

    suspend fun setScreenLayoutMode(mode: ScreenLayoutMode) {
        context.plant2DataStore.edit { prefs ->
            prefs[Keys.SCREEN_LAYOUT_MODE] = mode.key
        }
    }

    suspend fun saveGroupLeaderContact(name: String, phone: String) {
        context.plant2DataStore.edit { prefs ->
            prefs[Keys.GROUP_LEADER_NAME] = name
            prefs[Keys.GROUP_LEADER_PHONE] = phone
        }
    }

    suspend fun setSelectedWaGroupId(id: String) {
        context.plant2DataStore.edit { prefs ->
            prefs[Keys.SELECTED_WA_GROUP_ID] = id
        }
    }
}
