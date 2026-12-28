package com.pama.plant2.mechanics.data.local.db

import androidx.room.TypeConverter
import com.pama.plant2.mechanics.domain.model.BacklogPart
import com.pama.plant2.mechanics.domain.model.ChecklistItemStatus
import com.pama.plant2.mechanics.domain.model.MOLPartItem
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class Converters {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    @TypeConverter
    fun fromStringList(value: List<String>?): String =
        json.encodeToString(value ?: emptyList())

    @TypeConverter
    fun toStringList(value: String?): List<String> =
        if (value.isNullOrBlank()) emptyList()
        else runCatching { json.decodeFromString<List<String>>(value) }.getOrDefault(emptyList())

    @TypeConverter
    fun fromChecklistItems(value: List<ChecklistItemStatus>?): String =
        json.encodeToString(value ?: emptyList())

    @TypeConverter
    fun toChecklistItems(value: String?): List<ChecklistItemStatus> =
        if (value.isNullOrBlank()) emptyList()
        else runCatching { json.decodeFromString<List<ChecklistItemStatus>>(value) }.getOrDefault(emptyList())

    @TypeConverter
    fun fromBacklogParts(value: List<BacklogPart>?): String =
        json.encodeToString(value ?: emptyList())

    @TypeConverter
    fun toBacklogParts(value: String?): List<BacklogPart> =
        if (value.isNullOrBlank()) emptyList()
        else runCatching { json.decodeFromString<List<BacklogPart>>(value) }.getOrDefault(emptyList())

    @TypeConverter
    fun fromMolParts(value: List<MOLPartItem>?): String =
        json.encodeToString(value ?: emptyList())

    @TypeConverter
    fun toMolParts(value: String?): List<MOLPartItem> =
        if (value.isNullOrBlank()) emptyList()
        else runCatching { json.decodeFromString<List<MOLPartItem>>(value) }.getOrDefault(emptyList())
}
