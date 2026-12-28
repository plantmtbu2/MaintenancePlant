package com.pama.plant2.mechanics.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [
        CodeUnitEntity::class,
        BAPEntity::class,
        DailyCheckRigidEntity::class,
        DailyCheckArticEntity::class,
        BacklogEntity::class,
        MidlifeEntity::class,
        ActivityEntity::class,
        MOLEntity::class,
        BUSEntity::class,
        InspectionPlanEntity::class,
        UserActivityLogEntity::class,
        PhotoVaultEntity::class,
        SavedWhatsAppGroupEntity::class
    ],
    version = 2,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class Plant2Database : RoomDatabase() {
    abstract fun codeUnitDao(): CodeUnitDao
    abstract fun bapDao(): BAPDao
    abstract fun dailyRigidDao(): DailyRigidDao
    abstract fun dailyArticDao(): DailyArticDao
    abstract fun backlogDao(): BacklogDao
    abstract fun midlifeDao(): MidlifeDao
    abstract fun activityDao(): ActivityDao
    abstract fun molDao(): MOLDao
    abstract fun busDao(): BUSDao
    abstract fun inspectionPlanDao(): InspectionPlanDao
    abstract fun activityLogDao(): ActivityLogDao
    abstract fun photoVaultDao(): PhotoVaultDao
    abstract fun whatsAppGroupDao(): WhatsAppGroupDao
}
