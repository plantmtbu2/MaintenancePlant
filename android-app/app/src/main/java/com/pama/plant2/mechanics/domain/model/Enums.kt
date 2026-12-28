package com.pama.plant2.mechanics.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class ActiveTab(val key: String, val label: String, val isOperational: Boolean) {
    DASHBOARD("dashboard", "Dashboard", false),
    DAILY_RIGID("daily_rigid", "Daily Rigid", true),
    DAILY_ARTIC("daily_artic", "Daily Artic", true),
    QA1_RIGID("qa1_rigid", "QA 1 Rigid", true),
    QA7_RIGID("qa7_rigid", "QA 7 Rigid", true),
    QA1_ARTIC("qa1_artic", "QA 1 Artic", true),
    QA7_ARTIC("qa7_artic", "QA 7 Artic", true),
    BAP("bap", "BAP", true),
    BACKLOG("backlog", "Backlog", true),
    MIDLIFE("midlife", "Midlife", true),
    ACTIVITIES("activities", "Add Activity", true),
    MOL("mol", "MOL", true),
    BUS("bus", "BUS", true),
    UNITS("units", "Code Unit", false),
    SETTINGS("settings", "Pengaturan", false);

    companion object {
        fun fromKey(key: String?): ActiveTab =
            entries.firstOrNull { it.key.equals(key, ignoreCase = true) } ?: DASHBOARD
    }
}

@Serializable
enum class UserRole(val key: String, val label: String) {
    ADMIN("admin", "Admin"),
    USER("user", "Mekanik / User");

    companion object {
        fun fromKey(key: String?): UserRole =
            if (key.equals("admin", ignoreCase = true)) ADMIN else USER
    }
}

@Serializable
enum class UnitStatus(val label: String) {
    READY("READY"),
    BREAKDOWN("BREAKDOWN"),
    MAINTENANCE("MAINTENANCE"),
    STANDBY("STANDBY");

    companion object {
        fun fromString(raw: String?): UnitStatus =
            entries.firstOrNull { it.name.equals(raw?.trim(), ignoreCase = true) } ?: READY
    }
}

@Serializable
enum class BapStatus(val label: String) {
    OPEN("OPEN"),
    IN_PROGRESS("IN_PROGRESS"),
    COMPLETED("COMPLETED"),
    CLOSE("CLOSE");

    companion object {
        fun fromString(raw: String?): BapStatus =
            entries.firstOrNull { it.name.equals(raw?.trim(), ignoreCase = true) } ?: OPEN
    }
}

@Serializable
enum class InspectionUnitStatus(val label: String) {
    RUNNING("RUNNING"),
    BREAKDOWN("BREAKDOWN"),
    SCHEDULED_SERVICE("SCHEDULED_SERVICE"),
    STANDBY("STANDBY");

    companion object {
        fun fromString(raw: String?): InspectionUnitStatus =
            entries.firstOrNull { it.name.equals(raw?.trim(), ignoreCase = true) } ?: RUNNING
    }
}

@Serializable
enum class QAType(val key: String, val label: String) {
    DAILY_INSPECTION("DAILY_INSPECTION", "Daily Inspection"),
    QA1_PRE("QA1_PRE", "QA 1 Pre Inspection"),
    QA7_FINAL("QA7_FINAL", "QA 7 Final Inspection");

    companion object {
        fun fromString(raw: String?): QAType =
            entries.firstOrNull { it.key.equals(raw?.trim(), ignoreCase = true) } ?: DAILY_INSPECTION
    }
}

@Serializable
enum class PlanningCategory(val key: String, val label: String) {
    PLANNED("PLANNED", "Planned (Direncanakan)"),
    UNPLANNED("UNPLANNED", "Unplanned (Tambahan)");

    companion object {
        fun fromString(raw: String?): PlanningCategory =
            if (raw.equals("PLANNED", ignoreCase = true)) PLANNED else UNPLANNED
    }
}

@Serializable
enum class ChecklistItemStatusType(val label: String) {
    OK("OK"),
    DEFECT("DEFECT"),
    MONITOR("MONITOR"),
    NA("NA");

    companion object {
        fun fromString(raw: String?): ChecklistItemStatusType =
            entries.firstOrNull { it.name.equals(raw?.trim(), ignoreCase = true) } ?: OK
    }
}

@Serializable
enum class ChecklistFieldType(val key: String) {
    STATUS("status"),
    MEASUREMENT("measurement"),
    TEXT("text");

    companion object {
        fun fromString(raw: String?): ChecklistFieldType =
            entries.firstOrNull { it.key.equals(raw?.trim(), ignoreCase = true) } ?: STATUS
    }
}

@Serializable
enum class InspectionPlanModule(val key: String, val label: String) {
    DAILY_RIGID("DAILY_RIGID", "Daily Check Rigid"),
    DAILY_ARTIC("DAILY_ARTIC", "Daily Check Artic"),
    QA1_RIGID("QA1_RIGID", "QA 1 Rigid"),
    QA7_RIGID("QA7_RIGID", "QA 7 Rigid"),
    QA1_ARTIC("QA1_ARTIC", "QA 1 Artic"),
    QA7_ARTIC("QA7_ARTIC", "QA 7 Artic");

    companion object {
        fun fromString(raw: String?): InspectionPlanModule? =
            entries.firstOrNull { it.key.equals(raw?.trim(), ignoreCase = true) }
    }
}

@Serializable
enum class BacklogStatus(val label: String) {
    WAITING_PART("WAITING_PART"),
    READY_TO_INSTALL("READY_TO_INSTALL"),
    SCHEDULED("SCHEDULED"),
    CLOSED("CLOSED");

    companion object {
        fun fromString(raw: String?): BacklogStatus =
            entries.firstOrNull { it.name.equals(raw?.trim(), ignoreCase = true) } ?: WAITING_PART
    }
}

@Serializable
enum class MidlifeStatus(val label: String) {
    OPEN("OPEN"),
    WAITING_PART("WAITING_PART"),
    READY_TO_INSTALL("READY_TO_INSTALL"),
    SCHEDULED("SCHEDULED"),
    IN_PROGRESS("IN_PROGRESS"),
    CLOSED("CLOSED");

    companion object {
        fun fromString(raw: String?): MidlifeStatus =
            entries.firstOrNull { it.name.equals(raw?.trim(), ignoreCase = true) } ?: OPEN
    }
}

@Serializable
enum class BacklogSource(val key: String, val label: String) {
    QA1_RIGID("QA1_RIGID", "QA 1 Rigid"),
    QA7_RIGID("QA7_RIGID", "QA 7 Rigid"),
    QA1_ARTIC("QA1_ARTIC", "QA 1 Artic"),
    QA7_ARTIC("QA7_ARTIC", "QA 7 Artic"),
    DAILY_RIGID("DAILY_RIGID", "Daily Rigid"),
    DAILY_ARTIC("DAILY_ARTIC", "Daily Artic"),
    PERIODIC_INSPECTION("PERIODIC_INSPECTION", "Periodic Inspection"),
    BREAKDOWN("BREAKDOWN", "Breakdown"),
    BREAKDOWN_SCHEDULE("BREAKDOWN SCHEDULE", "Breakdown Schedule"),
    BREAKDOWN_UNSCHEDULE("BREAKDOWN UNSCHEDULE", "Breakdown Unschedule"),
    MANUAL("MANUAL", "Manual");

    companion object {
        fun fromString(raw: String?): BacklogSource {
            val normalized = raw?.trim()?.uppercase().orEmpty()
            return entries.firstOrNull {
                it.key == normalized || it.name == normalized
            } ?: MANUAL
        }
    }
}

@Serializable
enum class ActivityStatus(val key: String, val label: String) {
    PENDING("PENDING", "PENDING"),
    DONE("DONE", "DONE"),
    MONITORING("MONITORING", "MONITORING"),
    CLOSED("CLOSED", "CLOSED"),
    OPEN("OPEN", "OPEN"),
    CLOSE("CLOSE", "CLOSE"),
    MIDLIFE("MIDLIFE", "MIDLIFE");

    companion object {
        fun fromString(raw: String?): ActivityStatus {
            val normalized = raw?.trim()?.uppercase().orEmpty()
            return entries.firstOrNull { it.key == normalized } ?: PENDING
        }

        val selectableStatuses: List<ActivityStatus> = listOf(DONE, CLOSED, MONITORING, PENDING)
    }
}

@Serializable
enum class ActivityLogActionType(val key: String, val label: String) {
    LOGIN("LOGIN", "Login"),
    LOGOUT("LOGOUT", "Logout"),
    SWITCH_PROFILE("SWITCH_PROFILE", "Ganti Profil"),
    CREATE("CREATE", "Tambah Data"),
    UPDATE("UPDATE", "Edit Data"),
    DELETE("DELETE", "Hapus Data"),
    EXPORT_WA("EXPORT_WA", "Bagikan WA"),
    EXPORT_PDF("EXPORT_PDF", "Cetak PDF"),
    SYNC_PULL("SYNC_PULL", "Tarik Sync"),
    SYNC_PUSH("SYNC_PUSH", "Kirim Sync"),
    SETTINGS("SETTINGS", "Pengaturan"),
    PLAN_UPDATE("PLAN_UPDATE", "Update Plan");

    companion object {
        fun fromString(raw: String?): ActivityLogActionType =
            entries.firstOrNull { it.key.equals(raw?.trim(), ignoreCase = true) } ?: SETTINGS
    }
}

@Serializable
enum class ScreenLayoutMode(val key: String, val label: String) {
    AUTO("auto", "Otomatis (Adaptif)"),
    MOBILE("mobile", "Mobile (<600dp)"),
    TABLET("tablet", "Tablet (600-839dp)"),
    DESKTOP("desktop", "Desktop (>=840dp)");

    companion object {
        fun fromKey(key: String?): ScreenLayoutMode =
            entries.firstOrNull { it.key.equals(key?.trim(), ignoreCase = true) } ?: AUTO
    }
}

@Serializable
enum class AppFontFamily(val key: String, val label: String) {
    INTER("inter", "Inter (Clean Sans)"),
    ROBOTO("roboto", "Roboto"),
    PLUS_JAKARTA("plus_jakarta", "Plus Jakarta Sans"),
    SPACE_GROTESK("space_grotesk", "Space Grotesk"),
    MANROPE("manrope", "Manrope"),
    OPEN_SANS("open_sans", "Open Sans"),
    LATO("lato", "Lato"),
    POPPINS("poppins", "Poppins"),
    JETBRAINS_MONO("jetbrains_mono", "JetBrains Mono");

    companion object {
        fun fromKey(key: String?): AppFontFamily =
            entries.firstOrNull { it.key.equals(key?.trim(), ignoreCase = true) } ?: INTER
    }
}

@Serializable
enum class SyncStatus {
    IDLE, SYNCING, SYNCED, OFFLINE, ERROR
}

@Serializable
enum class PhotoEntityType(val folder: String) {
    UNITS("units"),
    BAP("bap"),
    DAILY_RIGID("daily_rigid"),
    DAILY_ARTIC("daily_artic"),
    BACKLOG("backlog"),
    MIDLIFE("midlife"),
    ACTIVITIES("activities"),
    MOL("mol"),
    BUS("bus")
}
