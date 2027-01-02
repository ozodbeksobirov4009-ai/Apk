package com.example.domain

enum class TaskCategory(val displayNameUz: String) {
    WAKE_UP("Uyg'onish"),
    SCHOOL("Maktab"),
    LESSONS("Darslar"),
    TUTOR("Repititor"),
    HOME_RETURN("Uyga qaytish"),
    MEAL("Ovqatlanish"),
    HOMEWORK("Uy ishi"),
    PRAYER("Namoz"),
    STUDY("Dars / takrorlash"),
    REPORT("Hisobot"),
    SUNDAY_REVIEW("Yakshanba takrorlash"),
    CUSTOM("Boshqa vazifa")
}

enum class TaskStatus(val labelUz: String) {
    PENDING("Kutayapti"),
    COMPLETED_ON_TIME("Vaqtida bajarildi"),
    COMPLETED_LATE("Kechikib bajarildi"),
    SKIPPED("O'tkazib yuborildi")
}

enum class MoodType(val emoji: String, val labelUz: String) {
    TERRIBLE("😞", "Juda og'ir"),
    NEUTRAL("😐", "O'rtacha"),
    GOOD("🙂", "Yaxshi"),
    HAPPY("😊", "Xursand"),
    AMAZING("🤩", "A'lo")
}

enum class ThemePreference(val labelUz: String) {
    SYSTEM("Tizim"),
    LIGHT("Yorug'"),
    DARK("Tungi"),
    WINTER_LIGHT("Qishki Tong"),
    WINTER_DARK("Qishki Tun")
}

enum class TaskFilter(val labelUz: String) {
    ALL("Barchasi"),
    PENDING("Kutayapti"),
    DONE("Bajarildi"),
    MISSED("Kech/O'tkazildi")
}

enum class SelfControlType(
    val titleUz: String,
    val emoji: String,
    val pointsDelta: Int,
    val isPositive: Boolean
) {
    PHONE_AWAY("Telefonni chetga qo'ydim", "📵", 5, true),
    BEAT_LAZINESS("Yalqovlikni yengdim", "❄️", 5, true),
    DISTRACTED("Chalg'ib qoldim", "⚠️", -10, false),
    SKIP_REASON("Sababli o'tkazish", "📝", 0, false),
    YOUTUBE_VIOLATION("YouTube qoidabuzarligi", "🚫", -30, false),
    ADULT_SITE_VIOLATION("18+ sayt qoidabuzarligi", "🔞", -50, false)
}

enum class SoundPreference(val labelUz: String) {
    CHIME("Ohangli signal"),
    BELL("Qo'ng'iroq"),
    SYSTEM("Tizim ovozi"),
    SILENT("Ovozsiz")
}

enum class StatsPeriod(val labelUz: String) {
    DAILY("Kunlik"),
    WEEKLY("Haftalik"),
    MONTHLY("Oylik"),
    YEARLY("Yillik")
}

enum class DisciplineLevel(
    val titleUz: String,
    val badgeEmoji: String,
    val minPoints: Int,
    val nextLevelPoints: Int?
) {
    BEGINNER("Yangi boshlovchi", "🥉", 0, 500),
    DISCIPLINED("Intizomli", "🥈", 500, 1500),
    IRON_WILLED("Temir irodali", "🥇", 1500, 3000),
    CHAMPION("Chempion", "🏆", 3000, 5000),
    LEGENDARY("Afsonaviy", "👑", 5000, null)
}

data class BadgeDefinition(
    val id: String,
    val titleUz: String,
    val descriptionUz: String,
    val emoji: String
)

object AppBadges {
    val GOLDEN_BADGE = BadgeDefinition(
        id = "golden_7_day",
        titleUz = "Oltin Nishon",
        descriptionUz = "7 kun ketma-ket 100% mukammal intizom",
        emoji = "🏅"
    )
    val FIRST_DAY = BadgeDefinition(
        id = "first_perfect_day",
        titleUz = "Birinchi Qadam",
        descriptionUz = "Birinchi kunni 100% vazifa bilan yakunlash",
        emoji = "🌟"
    )
    val PRAYER_GUARDIAN = BadgeDefinition(
        id = "prayer_guardian",
        titleUz = "Ruhiy Qadriyat",
        descriptionUz = "7 kun davomida Namoz vazifasini o'z vaqtida bajarish",
        emoji = "🕌"
    )
    val EARLY_BIRD = BadgeDefinition(
        id = "early_bird",
        titleUz = "Erta Turuvchi",
        descriptionUz = "7 marta 07:30 da vaqtida uyg'onish",
        emoji = "🌅"
    )
    val CHALLENGE_30 = BadgeDefinition(
        id = "challenge_30",
        titleUz = "30 Kunlik G'olib",
        descriptionUz = "30 kunlik intizom sinovini muvaffaqiyatli tugatish",
        emoji = "🔥"
    )
    val LEVEL_CHAMPION = BadgeDefinition(
        id = "level_champion",
        titleUz = "Chempion Darajasi",
        descriptionUz = "3000+ umumiy intizom ballini yig'ish",
        emoji = "🏆"
    )
    val LEVEL_LEGEND = BadgeDefinition(
        id = "level_legend",
        titleUz = "Afsonaviy Iroda",
        descriptionUz = "5000+ umumiy intizom ballini zabt etish",
        emoji = "👑"
    )
    val WEEKLY_MASTER = BadgeDefinition(
        id = "weekly_100",
        titleUz = "Hafta Qahramoni",
        descriptionUz = "Haftalik 100% intizom va +150 bonus olish",
        emoji = "⚡"
    )

    val IRON_FOCUS = BadgeDefinition(
        id = "iron_focus",
        titleUz = "Fokus Ustasi",
        descriptionUz = "5 marta to'liq Fokus sessiyasini tugatish",
        emoji = "🎯"
    )
    val SELF_CONTROL = BadgeDefinition(
        id = "self_control_10",
        titleUz = "Nafs Ustidan G'alaba",
        descriptionUz = "10 marta chalg'ishni yengish (+5 ball)",
        emoji = "🛡️"
    )

    val allBadges = listOf(
        FIRST_DAY,
        GOLDEN_BADGE,
        EARLY_BIRD,
        PRAYER_GUARDIAN,
        WEEKLY_MASTER,
        CHALLENGE_30,
        IRON_FOCUS,
        SELF_CONTROL,
        LEVEL_CHAMPION,
        LEVEL_LEGEND
    )
}

data class QuoteItem(
    val text: String,
    val author: String
)

data class MonthlyReportSummary(
    val monthLabel: String,
    val totalPoints: Int,
    val averageDailyPoints: Double,
    val disciplinePercent: Int,
    val bestDayLabel: String,
    val bestDayPoints: Int,
    val worstDayLabel: String,
    val worstDayPoints: Int,
    val mostSkippedTask: String,
    val bestCompletedTask: String,
    val currentStreak: Int,
    val levelStart: DisciplineLevel,
    val levelEnd: DisciplineLevel,
    val completedCount: Int,
    val lateCount: Int,
    val skippedCount: Int
)

fun formatMinutes(minutes: Int): String {
    if (minutes >= 1440) return "24:00"
    val clamped = minutes.coerceIn(0, 1439)
    val h = clamped / 60
    val m = clamped % 60
    return String.format("%02d:%02d", h, m)
}

fun formatTimeRange(startMinutes: Int, endMinutes: Int): String {
    return if (endMinutes > startMinutes) {
        "${formatMinutes(startMinutes)}–${formatMinutes(endMinutes)}"
    } else {
        formatMinutes(startMinutes)
    }
}

fun dayOfWeekNameUz(dayOfWeek: Int): String = when (dayOfWeek) {
    1 -> "Dushanba"
    2 -> "Seshanba"
    3 -> "Chorshanba"
    4 -> "Payshanba"
    5 -> "Juma"
    6 -> "Shanba"
    7 -> "Yakshanba"
    else -> "Kun"
}

fun dayOfWeekShortUz(dayOfWeek: Int): String = when (dayOfWeek) {
    1 -> "Du"
    2 -> "Se"
    3 -> "Ch"
    4 -> "Pa"
    5 -> "Ju"
    6 -> "Sh"
    7 -> "Ya"
    else -> ""
}
