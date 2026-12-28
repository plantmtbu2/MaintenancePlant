package com.pama.plant2.mechanics.data.local.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CodeUnitDao {
    @Query("SELECT * FROM code_units ORDER BY codeUnit ASC")
    fun observeAll(): Flow<List<CodeUnitEntity>>

    @Query("SELECT * FROM code_units ORDER BY codeUnit ASC")
    suspend fun getAll(): List<CodeUnitEntity>

    @Query("SELECT * FROM code_units WHERE UPPER(codeUnit) = UPPER(:code) LIMIT 1")
    suspend fun findByCode(code: String): CodeUnitEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<CodeUnitEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: CodeUnitEntity)

    @Query("DELETE FROM code_units WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM code_units")
    suspend fun deleteAll()
}

@Dao
interface BAPDao {
    @Query("SELECT * FROM bap_records ORDER BY tanggal DESC, createdAt DESC")
    fun observeAll(): Flow<List<BAPEntity>>

    @Query("SELECT * FROM bap_records ORDER BY tanggal DESC, createdAt DESC")
    suspend fun getAll(): List<BAPEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<BAPEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: BAPEntity)

    @Query("DELETE FROM bap_records WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM bap_records WHERE UPPER(codeUnit) = UPPER(:codeUnit)")
    suspend fun deleteByCodeUnit(codeUnit: String)

    @Query("DELETE FROM bap_records")
    suspend fun deleteAll()
}

@Dao
interface DailyRigidDao {
    @Query("SELECT * FROM daily_rigid ORDER BY tanggal DESC, createdAt DESC")
    fun observeAll(): Flow<List<DailyCheckRigidEntity>>

    @Query("SELECT * FROM daily_rigid ORDER BY tanggal DESC, createdAt DESC")
    suspend fun getAll(): List<DailyCheckRigidEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<DailyCheckRigidEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: DailyCheckRigidEntity)

    @Query("DELETE FROM daily_rigid WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM daily_rigid WHERE UPPER(codeUnit) = UPPER(:codeUnit)")
    suspend fun deleteByCodeUnit(codeUnit: String)

    @Query("DELETE FROM daily_rigid")
    suspend fun deleteAll()
}

@Dao
interface DailyArticDao {
    @Query("SELECT * FROM daily_artic ORDER BY tanggal DESC, createdAt DESC")
    fun observeAll(): Flow<List<DailyCheckArticEntity>>

    @Query("SELECT * FROM daily_artic ORDER BY tanggal DESC, createdAt DESC")
    suspend fun getAll(): List<DailyCheckArticEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<DailyCheckArticEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: DailyCheckArticEntity)

    @Query("DELETE FROM daily_artic WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM daily_artic WHERE UPPER(codeUnit) = UPPER(:codeUnit)")
    suspend fun deleteByCodeUnit(codeUnit: String)

    @Query("DELETE FROM daily_artic")
    suspend fun deleteAll()
}

@Dao
interface BacklogDao {
    @Query("SELECT * FROM backlogs ORDER BY tanggalTemuan DESC, createdAt DESC")
    fun observeAll(): Flow<List<BacklogEntity>>

    @Query("SELECT * FROM backlogs ORDER BY tanggalTemuan DESC, createdAt DESC")
    suspend fun getAll(): List<BacklogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<BacklogEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: BacklogEntity)

    @Query("DELETE FROM backlogs WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM backlogs WHERE UPPER(codeUnit) = UPPER(:codeUnit)")
    suspend fun deleteByCodeUnit(codeUnit: String)

    @Query("DELETE FROM backlogs")
    suspend fun deleteAll()
}

@Dao
interface MidlifeDao {
    @Query("SELECT * FROM midlife_items ORDER BY tanggalEksekusi DESC, createdAt DESC")
    fun observeAll(): Flow<List<MidlifeEntity>>

    @Query("SELECT * FROM midlife_items ORDER BY tanggalEksekusi DESC, createdAt DESC")
    suspend fun getAll(): List<MidlifeEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<MidlifeEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: MidlifeEntity)

    @Query("DELETE FROM midlife_items WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM midlife_items WHERE UPPER(codeUnit) = UPPER(:codeUnit)")
    suspend fun deleteByCodeUnit(codeUnit: String)

    @Query("DELETE FROM midlife_items")
    suspend fun deleteAll()
}

@Dao
interface ActivityDao {
    @Query("SELECT * FROM activities ORDER BY tanggalTemuan DESC, createdAt DESC")
    fun observeAll(): Flow<List<ActivityEntity>>

    @Query("SELECT * FROM activities ORDER BY tanggalTemuan DESC, createdAt DESC")
    suspend fun getAll(): List<ActivityEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<ActivityEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: ActivityEntity)

    @Query("DELETE FROM activities WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM activities WHERE UPPER(codeUnit) = UPPER(:codeUnit)")
    suspend fun deleteByCodeUnit(codeUnit: String)

    @Query("DELETE FROM activities")
    suspend fun deleteAll()
}

@Dao
interface MOLDao {
    @Query("SELECT * FROM mol_records ORDER BY date DESC, createdAt DESC")
    fun observeAll(): Flow<List<MOLEntity>>

    @Query("SELECT * FROM mol_records ORDER BY date DESC, createdAt DESC")
    suspend fun getAll(): List<MOLEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<MOLEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: MOLEntity)

    @Query("DELETE FROM mol_records WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM mol_records WHERE UPPER(cn) = UPPER(:codeUnit)")
    suspend fun deleteByCodeUnit(codeUnit: String)

    @Query("DELETE FROM mol_records")
    suspend fun deleteAll()
}

@Dao
interface BUSDao {
    @Query("SELECT * FROM bus_reports ORDER BY tanggal DESC, createdAt DESC")
    fun observeAll(): Flow<List<BUSEntity>>

    @Query("SELECT * FROM bus_reports ORDER BY tanggal DESC, createdAt DESC")
    suspend fun getAll(): List<BUSEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<BUSEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: BUSEntity)

    @Query("DELETE FROM bus_reports WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM bus_reports WHERE UPPER(codeUnit) = UPPER(:codeUnit)")
    suspend fun deleteByCodeUnit(codeUnit: String)

    @Query("DELETE FROM bus_reports")
    suspend fun deleteAll()
}

@Dao
interface InspectionPlanDao {
    @Query("SELECT * FROM inspection_plans ORDER BY date DESC")
    fun observeAll(): Flow<List<InspectionPlanEntity>>

    @Query("SELECT * FROM inspection_plans ORDER BY date DESC")
    suspend fun getAll(): List<InspectionPlanEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: InspectionPlanEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<InspectionPlanEntity>)

    @Query("DELETE FROM inspection_plans WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM inspection_plans")
    suspend fun deleteAll()
}

@Dao
interface ActivityLogDao {
    @Query("SELECT * FROM user_activity_logs ORDER BY timestamp DESC LIMIT 2000")
    fun observeAll(): Flow<List<UserActivityLogEntity>>

    @Query("SELECT * FROM user_activity_logs ORDER BY timestamp DESC")
    suspend fun getAll(): List<UserActivityLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: UserActivityLogEntity)

    @Query("DELETE FROM user_activity_logs WHERE id IN (:ids)")
    suspend fun deleteByIds(ids: List<String>)

    @Query("DELETE FROM user_activity_logs WHERE sessionId IN (:sessionIds)")
    suspend fun deleteBySessionIds(sessionIds: List<String>)

    @Query("DELETE FROM user_activity_logs")
    suspend fun deleteAll()

    @Query("DELETE FROM user_activity_logs WHERE id NOT IN (SELECT id FROM user_activity_logs ORDER BY timestamp DESC LIMIT 2000)")
    suspend fun trimOldLogs()
}

@Dao
interface PhotoVaultDao {
    @Query("SELECT * FROM photo_vault WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): PhotoVaultEntity?

    @Query("SELECT * FROM photo_vault WHERE entityType = :entityType AND recordId = :recordId LIMIT 1")
    suspend fun getByRecord(entityType: String, recordId: String): PhotoVaultEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: PhotoVaultEntity)

    @Query("DELETE FROM photo_vault WHERE entityType = :entityType AND recordId = :recordId")
    suspend fun deleteByRecord(entityType: String, recordId: String)

    @Query("DELETE FROM photo_vault")
    suspend fun deleteAll()
}

@Dao
interface WhatsAppGroupDao {
    @Query("SELECT * FROM whatsapp_groups ORDER BY name ASC")
    fun observeAll(): Flow<List<SavedWhatsAppGroupEntity>>

    @Query("SELECT * FROM whatsapp_groups ORDER BY name ASC")
    suspend fun getAll(): List<SavedWhatsAppGroupEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: SavedWhatsAppGroupEntity)

    @Query("DELETE FROM whatsapp_groups WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM whatsapp_groups")
    suspend fun deleteAll()
}
