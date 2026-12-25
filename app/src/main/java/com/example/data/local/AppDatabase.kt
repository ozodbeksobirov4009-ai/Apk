package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.domain.TaskCategory

@Database(
    entities = [
        ScheduleTemplateEntity::class,
        DayNoteEntity::class,
        DailyTaskRecordEntity::class,
        DailySummaryEntity::class,
        DailyReportEntity::class,
        EarnedBadgeEntity::class,
        BonusHistoryEntity::class,
        SelfControlLogEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun scheduleTemplateDao(): ScheduleTemplateDao
    abstract fun dayNoteDao(): DayNoteDao
    abstract fun dailyTaskDao(): DailyTaskDao
    abstract fun dailySummaryDao(): DailySummaryDao
    abstract fun dailyReportDao(): DailyReportDao
    abstract fun badgeAndBonusDao(): BadgeAndBonusDao
    abstract fun selfControlDao(): SelfControlDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `self_control_logs` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `dateIso` TEXT NOT NULL,
                        `type` TEXT NOT NULL,
                        `note` TEXT NOT NULL,
                        `pointsDelta` INTEGER NOT NULL,
                        `createdAtMillis` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_self_control_logs_dateIso` ON `self_control_logs` (`dateIso`)"
                )
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "intizom_database.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}

object SeedScheduleFactory {

    fun buildDefaultTemplates(): List<ScheduleTemplateEntity> {
        val list = mutableListOf<ScheduleTemplateEntity>()
        // Monday (1) to Saturday (6)
        for (day in 1..6) {
            list += listOf(
                ScheduleTemplateEntity(
                    dayOfWeek = day,
                    title = "Uyg'onish",
                    startMinutes = 7 * 60 + 30,
                    endMinutes = 7 * 60 + 30,
                    basePoints = 10,
                    category = TaskCategory.WAKE_UP.name,
                    sortOrder = 1
                ),
                ScheduleTemplateEntity(
                    dayOfWeek = day,
                    title = "Maktabga borish",
                    startMinutes = 8 * 60,
                    endMinutes = 8 * 60,
                    basePoints = 5,
                    category = TaskCategory.SCHOOL.name,
                    sortOrder = 2
                ),
                ScheduleTemplateEntity(
                    dayOfWeek = day,
                    title = "Darslar",
                    startMinutes = 8 * 60 + 45,
                    endMinutes = 11 * 60 + 30,
                    basePoints = 10,
                    category = TaskCategory.LESSONS.name,
                    sortOrder = 3
                ),
                ScheduleTemplateEntity(
                    dayOfWeek = day,
                    title = "Repititorga borish",
                    startMinutes = 12 * 60,
                    endMinutes = 12 * 60,
                    basePoints = 5,
                    category = TaskCategory.TUTOR.name,
                    sortOrder = 4
                ),
                ScheduleTemplateEntity(
                    dayOfWeek = day,
                    title = "Repititor (o'qish)",
                    startMinutes = 12 * 60,
                    endMinutes = 18 * 60,
                    basePoints = 15,
                    category = TaskCategory.TUTOR.name,
                    sortOrder = 5
                ),
                ScheduleTemplateEntity(
                    dayOfWeek = day,
                    title = "Repititordan chiqish",
                    startMinutes = 18 * 60,
                    endMinutes = 18 * 60,
                    basePoints = 5,
                    category = TaskCategory.TUTOR.name,
                    sortOrder = 6
                ),
                ScheduleTemplateEntity(
                    dayOfWeek = day,
                    title = "Uyga qaytish",
                    startMinutes = 19 * 60,
                    endMinutes = 19 * 60,
                    basePoints = 5,
                    category = TaskCategory.HOME_RETURN.name,
                    sortOrder = 7
                ),
                ScheduleTemplateEntity(
                    dayOfWeek = day,
                    title = "Ovqatlanish",
                    startMinutes = 19 * 60 + 20,
                    endMinutes = 20 * 60,
                    basePoints = 5,
                    category = TaskCategory.MEAL.name,
                    sortOrder = 8
                ),
                ScheduleTemplateEntity(
                    dayOfWeek = day,
                    title = "Uy ishi",
                    startMinutes = 20 * 60,
                    endMinutes = 21 * 60,
                    basePoints = 10,
                    category = TaskCategory.HOMEWORK.name,
                    sortOrder = 9
                ),
                ScheduleTemplateEntity(
                    dayOfWeek = day,
                    title = "Namoz",
                    startMinutes = 21 * 60 + 20,
                    endMinutes = 23 * 60,
                    basePoints = 20,
                    category = TaskCategory.PRAYER.name,
                    sortOrder = 10
                ),
                ScheduleTemplateEntity(
                    dayOfWeek = day,
                    title = "Dars / takrorlash",
                    startMinutes = 23 * 60,
                    endMinutes = 24 * 60,
                    basePoints = 15,
                    category = TaskCategory.STUDY.name,
                    sortOrder = 11
                ),
                ScheduleTemplateEntity(
                    dayOfWeek = day,
                    title = "Kunlik hisobot berish",
                    startMinutes = 24 * 60,
                    endMinutes = 24 * 60,
                    basePoints = 10,
                    category = TaskCategory.REPORT.name,
                    sortOrder = 12
                )
            )
        }

        // Sunday (7) — No school, no tutor; repetition, weekly review, planning, reading, family, disciplined rest
        list += listOf(
            ScheduleTemplateEntity(
                dayOfWeek = 7,
                title = "Uyg'onish",
                startMinutes = 7 * 60 + 30,
                endMinutes = 7 * 60 + 30,
                basePoints = 10,
                category = TaskCategory.WAKE_UP.name,
                sortOrder = 1
            ),
            ScheduleTemplateEntity(
                dayOfWeek = 7,
                title = "Takrorlash vazifalari (Asosiy fanlar)",
                startMinutes = 8 * 60 + 30,
                endMinutes = 10 * 60,
                basePoints = 25,
                category = TaskCategory.SUNDAY_REVIEW.name,
                sortOrder = 2
            ),
            ScheduleTemplateEntity(
                dayOfWeek = 7,
                title = "Kitob o'qish va shaxsiy rivojlanish",
                startMinutes = 10 * 60 + 30,
                endMinutes = 12 * 60,
                basePoints = 15,
                category = TaskCategory.STUDY.name,
                sortOrder = 3
            ),
            ScheduleTemplateEntity(
                dayOfWeek = 7,
                title = "Oilaviy vaqt va tushlik",
                startMinutes = 12 * 60 + 30,
                endMinutes = 14 * 60 + 30,
                basePoints = 10,
                category = TaskCategory.MEAL.name,
                sortOrder = 4
            ),
            ScheduleTemplateEntity(
                dayOfWeek = 7,
                title = "Chuqur takrorlash (Repetition)",
                startMinutes = 15 * 60,
                endMinutes = 17 * 60,
                basePoints = 25,
                category = TaskCategory.SUNDAY_REVIEW.name,
                sortOrder = 5
            ),
            ScheduleTemplateEntity(
                dayOfWeek = 7,
                title = "Tartibli dam olish",
                startMinutes = 17 * 60 + 30,
                endMinutes = 19 * 60 + 30,
                basePoints = 10,
                category = TaskCategory.CUSTOM.name,
                sortOrder = 6
            ),
            ScheduleTemplateEntity(
                dayOfWeek = 7,
                title = "Haftalik tahlil va kelgusi haftaga reja",
                startMinutes = 20 * 60,
                endMinutes = 21 * 60,
                basePoints = 20,
                category = TaskCategory.SUNDAY_REVIEW.name,
                sortOrder = 7
            ),
            ScheduleTemplateEntity(
                dayOfWeek = 7,
                title = "Namoz",
                startMinutes = 21 * 60 + 20,
                endMinutes = 23 * 60,
                basePoints = 20,
                category = TaskCategory.PRAYER.name,
                sortOrder = 8
            ),
            ScheduleTemplateEntity(
                dayOfWeek = 7,
                title = "Kunlik hisobot berish",
                startMinutes = 24 * 60,
                endMinutes = 24 * 60,
                basePoints = 10,
                category = TaskCategory.REPORT.name,
                sortOrder = 9
            )
        )
        return list
    }

    fun buildDefaultDayNotes(): List<DayNoteEntity> = listOf(
        DayNoteEntity(1, "Haftaning kuchli boshlanishi — har bir daqiqa hisobda!"),
        DayNoteEntity(2, "Barqaror sur'atni saqlab qolamiz."),
        DayNoteEntity(3, "Hafta o'rtasi — chalg'ishga yo'l yo'q."),
        DayNoteEntity(4, "Chuqur diqqat va sifatli takrorlash kuni."),
        DayNoteEntity(5, "Muborak Juma — ruhiy va ilmiy yuksalish."),
        DayNoteEntity(6, "Hafta yakunini chiroyli natija bilan yopamiz."),
        DayNoteEntity(7, "Yakshanba: maktab va repititor yo'q — takrorlash, tahlil, kitob va oila!")
    )
}
