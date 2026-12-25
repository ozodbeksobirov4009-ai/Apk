package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ScheduleTemplateDao {
    @Query("SELECT * FROM schedule_templates WHERE dayOfWeek = :dayOfWeek ORDER BY startMinutes ASC, sortOrder ASC")
    fun observeTemplatesForDay(dayOfWeek: Int): Flow<List<ScheduleTemplateEntity>>

    @Query("SELECT * FROM schedule_templates WHERE dayOfWeek = :dayOfWeek AND isEnabled = 1 ORDER BY startMinutes ASC, sortOrder ASC")
    suspend fun getEnabledTemplatesForDay(dayOfWeek: Int): List<ScheduleTemplateEntity>

    @Query("SELECT * FROM schedule_templates ORDER BY dayOfWeek ASC, startMinutes ASC")
    suspend fun getAllTemplatesOnce(): List<ScheduleTemplateEntity>

    @Query("SELECT COUNT(*) FROM schedule_templates")
    suspend fun getCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<ScheduleTemplateEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: ScheduleTemplateEntity): Long

    @Update
    suspend fun update(item: ScheduleTemplateEntity)

    @Query("DELETE FROM schedule_templates WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM schedule_templates")
    suspend fun clearAll()
}

@Dao
interface DayNoteDao {
    @Query("SELECT * FROM day_notes WHERE dayOfWeek = :dayOfWeek LIMIT 1")
    fun observeNoteForDay(dayOfWeek: Int): Flow<DayNoteEntity?>

    @Query("SELECT * FROM day_notes")
    suspend fun getAllNotesOnce(): List<DayNoteEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(note: DayNoteEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(notes: List<DayNoteEntity>)

    @Query("DELETE FROM day_notes")
    suspend fun clearAll()
}

@Dao
interface DailyTaskDao {
    @Query("SELECT * FROM daily_task_records WHERE dateIso = :dateIso ORDER BY startMinutes ASC, id ASC")
    fun observeTasksForDate(dateIso: String): Flow<List<DailyTaskRecordEntity>>

    @Query("SELECT * FROM daily_task_records WHERE dateIso = :dateIso ORDER BY startMinutes ASC, id ASC")
    suspend fun getTasksForDateOnce(dateIso: String): List<DailyTaskRecordEntity>

    @Query("SELECT * FROM daily_task_records WHERE dateIso BETWEEN :startIso AND :endIso ORDER BY dateIso ASC, startMinutes ASC")
    fun observeTasksInRange(startIso: String, endIso: String): Flow<List<DailyTaskRecordEntity>>

    @Query("SELECT * FROM daily_task_records WHERE dateIso BETWEEN :startIso AND :endIso ORDER BY dateIso ASC, startMinutes ASC")
    suspend fun getTasksInRangeOnce(startIso: String, endIso: String): List<DailyTaskRecordEntity>

    @Query("SELECT * FROM daily_task_records ORDER BY dateIso ASC, startMinutes ASC")
    suspend fun getAllTasksOnce(): List<DailyTaskRecordEntity>

    @Query("SELECT * FROM daily_task_records WHERE id = :id LIMIT 1")
    suspend fun getTaskById(id: Long): DailyTaskRecordEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(records: List<DailyTaskRecordEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(record: DailyTaskRecordEntity): Long

    @Update
    suspend fun update(record: DailyTaskRecordEntity)

    @Query("DELETE FROM daily_task_records WHERE dateIso = :dateIso AND templateId = :templateId AND status = 'PENDING'")
    suspend fun deletePendingByTemplate(dateIso: String, templateId: Long)

    @Query("DELETE FROM daily_task_records")
    suspend fun clearAll()
}

@Dao
interface DailySummaryDao {
    @Query("SELECT * FROM daily_summaries WHERE dateIso = :dateIso LIMIT 1")
    fun observeSummaryForDate(dateIso: String): Flow<DailySummaryEntity?>

    @Query("SELECT * FROM daily_summaries WHERE dateIso = :dateIso LIMIT 1")
    suspend fun getSummaryForDateOnce(dateIso: String): DailySummaryEntity?

    @Query("SELECT * FROM daily_summaries ORDER BY dateIso DESC")
    fun observeAllSummaries(): Flow<List<DailySummaryEntity>>

    @Query("SELECT * FROM daily_summaries ORDER BY dateIso ASC")
    suspend fun getAllSummariesOnce(): List<DailySummaryEntity>

    @Query("SELECT * FROM daily_summaries WHERE dateIso BETWEEN :startIso AND :endIso ORDER BY dateIso ASC")
    fun observeSummariesInRange(startIso: String, endIso: String): Flow<List<DailySummaryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(summary: DailySummaryEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(summaries: List<DailySummaryEntity>)

    @Query("DELETE FROM daily_summaries")
    suspend fun clearAll()
}

@Dao
interface DailyReportDao {
    @Query("SELECT * FROM daily_reports ORDER BY dateIso DESC")
    fun observeAllReports(): Flow<List<DailyReportEntity>>

    @Query("SELECT * FROM daily_reports WHERE dateIso = :dateIso LIMIT 1")
    fun observeReportForDate(dateIso: String): Flow<DailyReportEntity?>

    @Query("SELECT * FROM daily_reports ORDER BY dateIso DESC")
    suspend fun getAllReportsOnce(): List<DailyReportEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(report: DailyReportEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(reports: List<DailyReportEntity>)

    @Query("DELETE FROM daily_reports")
    suspend fun clearAll()
}

@Dao
interface BadgeAndBonusDao {
    @Query("SELECT * FROM earned_badges ORDER BY unlockedAtMillis DESC")
    fun observeBadges(): Flow<List<EarnedBadgeEntity>>

    @Query("SELECT * FROM earned_badges")
    suspend fun getBadgesOnce(): List<EarnedBadgeEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertBadge(badge: EarnedBadgeEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllBadges(badges: List<EarnedBadgeEntity>)

    @Query("SELECT * FROM bonus_history ORDER BY awardedAtMillis DESC")
    fun observeBonuses(): Flow<List<BonusHistoryEntity>>

    @Query("SELECT * FROM bonus_history WHERE bonusType = :bonusType AND periodKey = :periodKey LIMIT 1")
    suspend fun getBonusForPeriod(bonusType: String, periodKey: String): BonusHistoryEntity?

    @Query("SELECT COALESCE(SUM(points), 0) FROM bonus_history")
    fun observeTotalBonusPoints(): Flow<Int>

    @Query("SELECT COALESCE(SUM(points), 0) FROM bonus_history")
    suspend fun getTotalBonusPointsOnce(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBonus(bonus: BonusHistoryEntity)

    @Query("SELECT * FROM bonus_history")
    suspend fun getAllBonusesOnce(): List<BonusHistoryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllBonuses(bonuses: List<BonusHistoryEntity>)

    @Query("DELETE FROM earned_badges")
    suspend fun clearBadges()

    @Query("DELETE FROM bonus_history")
    suspend fun clearBonuses()
}

@Dao
interface SelfControlDao {
    @Query("SELECT * FROM self_control_logs ORDER BY createdAtMillis DESC")
    fun observeAllLogs(): Flow<List<SelfControlLogEntity>>

    @Query("SELECT * FROM self_control_logs WHERE dateIso = :dateIso ORDER BY createdAtMillis DESC")
    fun observeLogsForDate(dateIso: String): Flow<List<SelfControlLogEntity>>

    @Query("SELECT COALESCE(SUM(pointsDelta), 0) FROM self_control_logs")
    fun observeTotalDelta(): Flow<Int>

    @Query("SELECT COALESCE(SUM(pointsDelta), 0) FROM self_control_logs")
    suspend fun getTotalDeltaOnce(): Int

    @Query("SELECT * FROM self_control_logs ORDER BY createdAtMillis DESC")
    suspend fun getAllLogsOnce(): List<SelfControlLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(log: SelfControlLogEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(logs: List<SelfControlLogEntity>)

    @Query("DELETE FROM self_control_logs")
    suspend fun clearAll()
}
