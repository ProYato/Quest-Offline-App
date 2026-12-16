package com.offlinequest.app.core.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.TypeConverter
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

class Converters {
    @TypeConverter fun fromQuestCategory(v: QuestCategory) = v.name
    @TypeConverter fun toQuestCategory(v: String) = QuestCategory.valueOf(v)
    @TypeConverter fun fromQuestFrequency(v: QuestFrequency) = v.name
    @TypeConverter fun toQuestFrequency(v: String) = QuestFrequency.valueOf(v)
    @TypeConverter fun fromVerificationType(v: QuestVerificationType) = v.name
    @TypeConverter fun toVerificationType(v: String) = QuestVerificationType.valueOf(v)
    @TypeConverter fun fromRestrictionProfile(v: RestrictionProfile) = v.name
    @TypeConverter fun toRestrictionProfile(v: String) = RestrictionProfile.valueOf(v)
}

@Dao
interface QuestDao {
    @Query("SELECT * FROM quests ORDER BY isCompleted ASC, id ASC")
    fun observeAllQuests(): Flow<List<QuestEntity>>

    @Query("SELECT * FROM quests")
    suspend fun getAllQuestsOnce(): List<QuestEntity>

    @Query("SELECT * FROM quests WHERE id = :id")
    suspend fun getQuestById(id: Long): QuestEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(quests: List<QuestEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(quest: QuestEntity): Long

    @Update
    suspend fun update(quest: QuestEntity)

    @Delete
    suspend fun delete(quest: QuestEntity)

    @Query("UPDATE quests SET isCompleted = 0, currentProgress = 0 WHERE frequency = 'DAILY' AND lastCompletedEpochDay < :todayEpochDay")
    suspend fun resetDailyQuestsIfNeeded(todayEpochDay: Long)

    @Query("DELETE FROM quests")
    suspend fun deleteAll()
}

@Dao
interface FocusSessionDao {
    @Query("SELECT * FROM focus_sessions ORDER BY startedAtMillis DESC")
    fun observeAllSessions(): Flow<List<FocusSessionEntity>>

    @Query("SELECT * FROM focus_sessions ORDER BY startedAtMillis DESC")
    suspend fun getAllOnce(): List<FocusSessionEntity>

    @Insert
    suspend fun insert(session: FocusSessionEntity): Long

    @Update
    suspend fun update(session: FocusSessionEntity)

    @Query("DELETE FROM focus_sessions")
    suspend fun deleteAll()
}

@Dao
interface ScheduleDao {
    @Query("SELECT * FROM schedules ORDER BY id ASC")
    fun observeAllSchedules(): Flow<List<ScheduleEntity>>

    @Query("SELECT * FROM schedules WHERE isEnabled = 1")
    suspend fun getEnabledSchedulesOnce(): List<ScheduleEntity>

    @Query("SELECT * FROM schedules")
    suspend fun getAllOnce(): List<ScheduleEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(schedules: List<ScheduleEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(schedule: ScheduleEntity): Long

    @Update
    suspend fun update(schedule: ScheduleEntity)

    @Delete
    suspend fun delete(schedule: ScheduleEntity)

    @Query("DELETE FROM schedules")
    suspend fun deleteAll()
}

@Dao
interface PhotoProofDao {
    @Query("SELECT * FROM photo_proofs ORDER BY capturedAtMillis DESC")
    fun observeAllPhotos(): Flow<List<PhotoProofEntity>>

    @Query("SELECT * FROM photo_proofs ORDER BY capturedAtMillis DESC")
    suspend fun getAllOnce(): List<PhotoProofEntity>

    @Insert
    suspend fun insert(photo: PhotoProofEntity): Long

    @Delete
    suspend fun delete(photo: PhotoProofEntity)

    @Query("DELETE FROM photo_proofs")
    suspend fun deleteAll()
}

@Dao
interface HabitatDao {
    @Query("SELECT * FROM habitat_items ORDER BY priceCoins ASC")
    fun observeAllItems(): Flow<List<HabitatItemEntity>>

    @Query("SELECT * FROM habitat_items")
    suspend fun getAllOnce(): List<HabitatItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<HabitatItemEntity>)

    @Update
    suspend fun update(item: HabitatItemEntity)

    @Query("DELETE FROM habitat_items")
    suspend fun deleteAll()
}

@Dao
interface AppBudgetDao {
    @Query("SELECT * FROM app_budgets ORDER BY appName ASC")
    fun observeAllBudgets(): Flow<List<AppBudgetEntity>>

    @Query("SELECT * FROM app_budgets WHERE isEnabled = 1")
    suspend fun getEnabledOnce(): List<AppBudgetEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(budget: AppBudgetEntity)

    @Delete
    suspend fun delete(budget: AppBudgetEntity)

    @Query("DELETE FROM app_budgets")
    suspend fun deleteAll()
}

@Dao
interface NoteDao {
    @Query("SELECT * FROM notes ORDER BY isPinned DESC, updatedAtMillis DESC")
    fun observeAllNotes(): Flow<List<NoteEntity>>

    @Query("SELECT * FROM notes")
    suspend fun getAllOnce(): List<NoteEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(note: NoteEntity): Long

    @Delete
    suspend fun delete(note: NoteEntity)

    @Query("DELETE FROM notes")
    suspend fun deleteAll()
}

@Dao
interface RoutineTaskDao {
    @Query("SELECT * FROM routine_tasks ORDER BY hour ASC, minute ASC")
    fun observeAllRoutines(): Flow<List<RoutineTaskEntity>>

    @Query("SELECT * FROM routine_tasks")
    suspend fun getAllOnce(): List<RoutineTaskEntity>

    @Query("SELECT * FROM routine_tasks WHERE id = :id")
    suspend fun getById(id: Long): RoutineTaskEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(task: RoutineTaskEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(tasks: List<RoutineTaskEntity>)

    @Delete
    suspend fun delete(task: RoutineTaskEntity)

    @Query("UPDATE routine_tasks SET isCompletedToday = 0 WHERE lastCompletedEpochDay < :todayEpochDay")
    suspend fun resetDailyRoutinesIfNeeded(todayEpochDay: Long)

    @Query("DELETE FROM routine_tasks")
    suspend fun deleteAll()
}

@Dao
interface ChatMessageDao {
    @Query("SELECT * FROM chat_messages ORDER BY timestampMillis ASC")
    fun observeAllMessages(): Flow<List<ChatMessageEntity>>

    @Insert
    suspend fun insert(message: ChatMessageEntity): Long

    @Query("DELETE FROM chat_messages")
    suspend fun deleteAll()
}

@Dao
interface BlockedWebsiteDao {
    @Query("SELECT * FROM blocked_websites ORDER BY id ASC")
    fun observeAllWebsites(): Flow<List<BlockedWebsiteEntity>>

    @Query("SELECT * FROM blocked_websites WHERE isEnabled = 1")
    suspend fun getEnabledOnce(): List<BlockedWebsiteEntity>

    @Query("SELECT * FROM blocked_websites")
    suspend fun getAllOnce(): List<BlockedWebsiteEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(site: BlockedWebsiteEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(sites: List<BlockedWebsiteEntity>)

    @Delete
    suspend fun delete(site: BlockedWebsiteEntity)

    @Query("DELETE FROM blocked_websites")
    suspend fun deleteAll()
}
