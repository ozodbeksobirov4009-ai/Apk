# INTIZOM — Shaxsiy Intizom va Kunlik Tartib Nazorati Ilovasi

**INTIZOM** — foydalanuvchining kunlik tartibini boshqarish, vazifalarni o'z vaqtida bajarishni nazorat qilish, ball va jarima tizimi orqali o'zini tarbiyalash, hamda chuqur statistika va hisobotlar bilan o'sishni kuzatish uchun yaratilgan to'liq offline Android ilovasi (Kotlin + Jetpack Compose + Material 3 + Room SQLite).

## Asosiy imkoniyatlar

- **Bosh sahifa (Home):**
  - Jonli sana, soat va keyingi vazifagacha bo'lgan teskari hisob (countdown).
  - Dumaloq progress-ring va kunlik jamg'arilgan ballar.
  - Ertalabki **"Bugungi maqsad"** kartochkasi, suv ichish kuzatuvchisi va **Fokus rejimi**.
  - Al-Xorazmiy, Ibn Sino, Alisher Navoiy, Mirzo Ulug'bek, Amir Temur va boshqa allomalarning kunlik iqtiboslari.
- **Kunlik tartib (Tartib):**
  - Dushanbadan Shanbagacha standart kunlik jadval (`07:30` Uyg'onishdan `24:00` Kunlik hisobotgacha).
  - **Yakshanba maxsus rejimi:** maktab va repititorsiz — takrorlash (+25 ball), haftalik tahlil, kitob o'qish va oilaviy vaqt.
  - Har bir vazifani tahrirlash, qo'shish, o'chirish, yoqish/o'chirish va kunlik izoh qoldirish.
- **Ball va jarima tizimi:**
  - Vaqtida bajarilgan vazifalar uchun `+5` dan `+25` ballgacha mukofot.
  - Kechikish jarimalari: 1–5 daq (`-5`), 6–15 daq (`-10`), 16–30 daq (`-20`), 30+ daq yoki o'tkazib yuborish (`-30`).
  - Bonuslar: kunlik 100% (`+50`), haftalik 100% (`+150`), oylik 90%+ (`+500`), 7 kunlik mukammal streak (`OLTIN NISHON 🏅`).
  - 5 ta daraja: *Yangi boshlovchi 🥉 → Intizomli 🥈 → Temir irodali 🥇 → Chempion 🏆 → Afsonaviy 👑*.
- **Statistika va Oylik Hisobot:**
  - Kunlik, haftalik, oylik va yillik tahlillar.
  - Ustunli, chiziqli va doiraviy diagrammalar.
  - Oylik hisobotni **PDF** va **PNG rasm** sifatida eksport qilish va ulashish.
- **Kunlik hisobot (24:00):**
  - 4 ta refleksiya savoli va emoji kayfiyat tanlash (`😞 😐 🙂 😊 🤩`).
- **Bildirishnomalar, Fokus rejimi, 30 kunlik sinov va Widget:**
  - Vazifadan 5 daqiqa oldin, boshlanish vaqtida, kechikishda, 24:00 hisobotida va suv ichishda takrorlanmaydigan motivatsion matnlar.
  - Offline JSON zaxira nusxa (export/restore), Light/Dark rejim, tovush va haptic feedback.
  - Bosh ekran uchun **INTIZOM Widget**.

## Loyiha tuzilishi

```text
app/src/main/java/com/example/
├── data/
│   ├── local/ (Room Entities, DAOs, AppDatabase, UserPreferencesDataStore)
│   └── IntizomRepository.kt
├── domain/
│   ├── Models.kt
│   ├── ScoringEngine.kt
│   └── QuotesAndMessages.kt
├── notifications/
│   ├── NotificationHelper.kt
│   ├── ReminderScheduler.kt
│   ├── ReminderReceiver.kt
│   └── BootReceiver.kt
├── ui/
│   ├── components/CommonComponents.kt
│   ├── screens/ (Home, Schedule, Statistics, DailyReport, Profile, Settings, FocusMode, Challenge)
│   ├── theme/ (Color, Type, Theme)
│   └── IntizomViewModel.kt
├── utils/ (ReportExporter, SoundAndHapticHelper)
├── widget/IntizomWidgetProvider.kt
├── IntizomApplication.kt
└── MainActivity.kt
```

## APK yig'ish (Build) ko'rsatmalari

```bash
# Debug APK yaratish
gradle :app:assembleDebug

# Release APK yaratish
gradle :app:assembleRelease

# Unit testlarni ishga tushirish
gradle :app:testDebugUnitTest
```
Tayyor APK fayli `app/build/outputs/apk/debug/` yoki `app/build/outputs/apk/release/` papkasida hosil bo'ladi.
