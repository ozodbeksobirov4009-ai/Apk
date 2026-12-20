package com.example.domain

import java.time.LocalDate

object QuotesAndMessages {

    val famousQuotes: List<QuoteItem> = listOf(
        QuoteItem("Bilim takrorlash va mustahkamlash bilan qalbga muhrlanadi; intizom esa bilimning qanotidir.", "Al-Xorazmiy"),
        QuoteItem("Insonning eng katta g'alabasi — o'z nafsini va vaqtini boshqara olishidir.", "Ibn Sino"),
        QuoteItem("Vaqt qilich kabidir: sen uni kesmasang, u seni kesadi. Har soatingni qadrla.", "Alisher Navoiy"),
        QuoteItem("Ilm va tartib bor joyda hech bir maqsad uzoq emas.", "Mirzo Ulug'bek"),
        QuoteItem("Azm-u qaror va qat'iy intizom bilan qilingan kichik ish ham ulkan zafar keltiradi.", "Amir Temur"),
        QuoteItem("Bugun ekkan intizom urug'ing — ertangi shonli hosilingdir.", "Jaloliddin Rumiy"),
        QuoteItem("Har bir kun — yangi sahifa. Uni kechiktirmasdan ezgu amallar bilan to'ldir.", "Abu Rayhon Beruniy"),
        QuoteItem("Kichik ishlarda tartibli bo'lmagan kishi katta ishlarda muvaffaqiyatga erisholmaydi.", "Imom al-Buxoriy"),
        QuoteItem("Muvaffaqiyat tasodif emas — u har kungi kichik odatlarning yig'indisidir.", "Xalq hikmati"),
        QuoteItem("Charchaganingda to'xtama, vazifangni tugatganingda dam ol.", "Intizom qoidasi")
    )

    fun quoteForDate(date: LocalDate): QuoteItem {
        val index = (date.dayOfYear % famousQuotes.size).coerceIn(0, famousQuotes.lastIndex)
        return famousQuotes[index]
    }

    private val wakeUpMessages = listOf(
        "07:30! Yangi kun, yangi imkoniyatlar. Tur!",
        "Erta turganga — baraka. Bugun sen g'olibsan!",
        "To'shak — dushman. Tur va o'zingni isbotla!",
        "Tonggi bir soat — kunduzgi uch soatdan qimmat. Qani, boshladik!",
        "G'oliblar hali hamma uxlab yotganda uyg'onadi. Olg'a!",
        "Bugungi intizom — ertangi muvaffaqiyat kaliti. Uyg'on!"
    )

    private val schoolAndLessonsMessages = listOf(
        "Har bir dars — kelajak avlodga va o'zingga sarmoya. Vaqtida boring!",
        "Bugungi darslarda diqqatni jamlang — bilim kuch beradi!",
        "Maktab va dars vaqti! Tayyorlaning va faol bo'ling.",
        "Ilm olish har bir daqiqani qadrlashdan boshlanadi. Olg'a!",
        "Chalg'ituvchi narsalarni chetga suring — dars vaqti keldi!",
        "Maqsad sari yana bir qadam: darslarni a'lo darajada o'tkazing!"
    )

    private val tutorMessages = listOf(
        "O'quvchilarga bilim ulashish — bu sharaf. Bugun ularga eng yaxshi darsni bering!",
        "Repititorda bugun yangi mavzu. Talabalaringiz sizga ishonadi — ularni xafa qilmang!",
        "Repititor vaqti yaqinlashmoqda! Tayyorgarlikni tekshiring va vaqtida boring.",
        "Bilim berish ham, olish ham mas'uliyatdir. Bugun 100% kuch bilan ishlang!",
        "Har bir darsda sifat va tartib — sizning obro'yingiz. Vaqtida boshlang!",
        "O'z sohangizning ustasi bo'ling: bugungi mashg'ulotni yuqori saviyada o'tkazing!"
    )

    private val prayerMessages = listOf(
        "Namoz — qalb tinchligi. Vaqtida ado eting, bu sizning kuchingiz!",
        "Alloh bilan bo'lgan aloqa — eng katta boylik. Namozga shoshiling!",
        "Namozni kechiktirmang — u sizni kun bo'yi qo'llab-quvvatlaydi.",
        "Ruhiy quvvat va xotirjamlik vaqti. Namozni mukammal ado eting!",
        "Kunlik tashvishlardan bir lahza to'xtab, Yaratgan bilan bog'laning.",
        "Eng buyuk intizom — vaqtida o'qilgan namozdir. Barakali bo'lsin!"
    )

    private val studyMessages = listOf(
        "Bilim — bu qurol. Bugun 1 soat takrorlash — ertaga 10 ball ortiq!",
        "Takrorlash — o'rganishning onasi. 23:00 da boshlang!",
        "Sen bugun o'zingga sarmoya kiritasan. Boshladik!",
        "Bugun takrorlagan mavzu ertaga seni boshqalardan bir qadam oldinga olib chiqadi.",
        "Uyqudan oldingi sokin takrorlash xotirani mustahkamlaydi. Fokusni yoq!",
        "Oxirgi kuch bilan bugungi bilimni muhrlab qo'y!"
    )

    private val homeworkMessages = listOf(
        "Uy ishini kechiktirma — hozir bajarsang, kechqurun xotirjam bo'lasan!",
        "Mustaqil mashq — haqiqiy mahorat kaliti. Vazifani boshla!",
        "Qiyin tuyulgan topshiriqdan boshla, qolgani oson ketadi.",
        "Bugungi uy ishi ertangi ishonchli javobing demakdir!",
        "Telefonni chetga qo'y va 60 daqiqa chalg'imasdan ishla!",
        "Intizomli odam uy ishini ertaga qoldirmaydi. Qani ketdik!"
    )

    private val mealMessages = listOf(
        "Ovqat — tanaga quvvat. 20–40 daqiqa va davom etamiz!",
        "To'g'ri ovqat — to'g'ri fikr. Sog'lom va shoshmasdan ovqatlaning!",
        "Tana kuchini tiklash vaqti. Bir stakan suv ichishni ham unutmang!",
        "Sog'lom tana — kuchli intizom poydevori. Yoqimli ishtaha!",
        "Ovqatlanishda ham me'yor va tartib bo'lsin!",
        "Kechki quvvatni tiklab, keyingi vazifalarga tayyorlaning!"
    )

    private val reportMessages = listOf(
        "Kun tugadi. O'zingga halol bo'l — bugun qanday o'tdi?",
        "Bugungi hisobot — ertangi g'alabaning poydevori.",
        "O'zingni bahola. O'sish shu yerdan boshlanadi.",
        "📝 Kunlik hisobot vaqti keldi! Natijalarni yozib qo'y.",
        "Bugun nimalar o'xshadi va ertaga nimani kuchaytiramiz? Hisobotni to'ldir!",
        "O'zini tahlil qilgan inson har kuni kuchayib boradi. 3 daqiqa ajrat!"
    )

    private val sundayMessages = listOf(
        "Bugun dam olish kuni, lekin intizom dam olmaydi. Takrorlash vaqti!",
        "Yakshanba — haftalik tahlil kuni. Reja tuzamiz!",
        "Dam olish ham tartib bilan. Bugun o'zingni yangi haftaga tayyorlaysan!",
        "Yakshanba takrorlashi +25 ball! Bilimlarni mustahkamla.",
        "Haftalik natijalarni sarhisob qilib, yangi maqsadlar belgilaymiz!",
        "Kitob o'qish va oilaviy iliqlik — bugungi eng go'zal tartib!"
    )

    private val penaltyMessages = listOf(
        "Vaqt o'tdi. Bu -%d ball. Ertaga yaxshiroq bo'l!",
        "Intizom — bu tanlov. Bugun tanlov noto'g'ri bo'ldi (-%d ball).",
        "Xafa bo'lmang — o'rganing. Keyingi vazifada o'rningizni to'ldiring (-%d ball)!",
        "Kechikish (-%d ball) — ogohlantirish qo'ng'irog'i. Hozir harakatga o'ting!",
        "Yo'qotilgan vaqtni faqat keyingi vazifani vaqtida bajarish bilan qoplash mumkin (-%d ball).",
        "Qoidani buzish og'riqli (-%d ball), lekin to'xtab qolish undan ham yomon. Davom et!"
    )

    private val waterMessages = listOf(
        "💧 Suv ichish vaqti! Bir stakan toza suv miyani faollashtiradi.",
        "💧 Tana suvsiz charchaydi. Hozir 1 stakan suv ichib oling!",
        "💧 Energiya va diqqat uchun suv ichishni unutmang!",
        "💧 Sog'lom intizom — bir qultum suvdan boshlanadi. Ol! ",
        "💧 Charchoqni sezdingizmi? Balki suv ichish vaqti kelgandir!"
    )

    private val genericMessages = listOf(
        "Vazifa vaqti keldi! Diqqatni jamlang va bajaring.",
        "Rejaga sodiq qolish — kuchli xarakter belgisi. Boshladik!",
        "Har bir bajarilgan vazifa sizni yuqori darajaga olib chiqadi!",
        "Vaqtni boshqargan inson hayotini boshqaradi. Olg'a!",
        "Kichik qadamlar katta g'alabalarga yetaklaydi. Harakat qiling!"
    )

    fun messagesForCategory(category: TaskCategory, isSunday: Boolean = false): List<String> {
        if (isSunday && category == TaskCategory.SUNDAY_REVIEW) return sundayMessages
        return when (category) {
            TaskCategory.WAKE_UP -> wakeUpMessages
            TaskCategory.SCHOOL, TaskCategory.LESSONS -> schoolAndLessonsMessages
            TaskCategory.TUTOR, TaskCategory.HOME_RETURN -> tutorMessages
            TaskCategory.PRAYER -> prayerMessages
            TaskCategory.STUDY -> studyMessages
            TaskCategory.HOMEWORK -> homeworkMessages
            TaskCategory.MEAL -> mealMessages
            TaskCategory.REPORT -> reportMessages
            TaskCategory.SUNDAY_REVIEW -> sundayMessages
            TaskCategory.CUSTOM -> genericMessages
        }
    }

    fun pickNonRepeatingMessage(
        pool: List<String>,
        lastIndex: Int?
    ): Pair<String, Int> {
        if (pool.isEmpty()) return "" to 0
        if (pool.size == 1) return pool.first() to 0
        val availableIndices = pool.indices.filter { it != lastIndex }
        val chosenIndex = availableIndices.random()
        return pool[chosenIndex] to chosenIndex
    }

    fun pickPenaltyMessage(penaltyPoints: Int, lastIndex: Int?): Pair<String, Int> {
        val (template, idx) = pickNonRepeatingMessage(penaltyMessages, lastIndex)
        return String.format(template, penaltyPoints) to idx
    }

    fun pickWaterMessage(lastIndex: Int?): Pair<String, Int> {
        return pickNonRepeatingMessage(waterMessages, lastIndex)
    }
}
