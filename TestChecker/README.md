# 📋 Nazorat Ishi Tekshiruvchi — Android App

## Android Studio da ochish

### Talablar
- Android Studio Hedgehog (2023.1.1) yoki yangi versiya
- JDK 17
- Android SDK 34

### Qadamlar

1. **Android Studio'ni oching**

2. **Yangi loyiha strukturasi yarating:**
   - `File → New → New Project`
   - `Empty Views Activity` tanlang
   - Package name: `com.testchecker`
   - Language: `Kotlin`
   - Minimum SDK: API 24

3. **Fayllarni ko'chiring:**
   Ushbu papkadagi barcha fayllarni mos joylarga ko'chiring:
   - `app/build.gradle` → loyiha ichidagi `app/build.gradle` ga almashtiring
   - `app/src/main/` ichidagi barcha fayllarni mos joylarga joylashtiring

4. **Alternativ: To'g'ridan import qilish**
   - `File → Open` → bu `TestChecker` papkasini tanlang
   - Android Studio avtomatik taniydi

5. **Sync qiling:**
   - `File → Sync Project with Gradle Files`

6. **Ishga tushiring:**
   - Emulator yoki haqiqiy telefon ulang
   - `▶ Run` tugmasini bosing

---

## App imkoniyatlari

### ⚙️ Test Yaratish
- Test nomi, sinf, o'tish foizi (%) kiriting
- 3 turdagi savol:
  - **So'z** — vocabulary, fill-in-the-blanks
  - **Harf** — A/B/C/D test savollari
  - **True/False/Not Given** — reading comprehension
- Har savolga alohida ball belgilash
- Savolni bosib tahrirlash mumkin

### ✏️ Javoblarni Tekshirish
- O'quvchi ism-familiyasini kiriting
- Har bir savol uchun javob kiriting yoki tanlang
- **Tekshirish** tugmasini bosing
- Natija darhol ko'rinadi (to'g'ri = yashil, xato = qizil)
- Avtomatik xotirada saqlanadi

### 📊 Natijalar
- Barcha o'quvchilar ro'yxati
- Umumiy statistika: o'rtacha ball, o'tdi/o'tmadi soni
- Har bir o'quvchi uchun batafsil ma'lumot
- Alohida yoki hammani o'chirish

---

## Savol turlari misollari

| Tur | Misol | Javob |
|-----|-------|-------|
| So'z | "A person who travels in space" | astronaut |
| Harf | "Which is correct?" | b |
| True/False | "Anna lives in Paris" | false |
| Not Given | "Leo likes music" | not given |

## Texnik tafsilotlar
- **Til:** Kotlin
- **Arxitektura:** MVVM + Repository
- **Ma'lumotlar bazasi:** Room (SQLite)
- **UI:** Material Design 3
- **Navigation:** Navigation Component
