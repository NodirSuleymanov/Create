package com.testchecker.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

// Savol turlari
enum class QuestionType {
    WORD,       // So'z bilan javob
    LETTER,     // A/B/C/D
    TRUE_FALSE  // True / False / Not Given
}

// Bitta savol
data class Question(
    val id: Int,
    val type: QuestionType,
    val correctAnswer: String,  // kichik harfda saqlash
    val score: Float = 1f,
    val hint: String = ""       // Ixtiyoriy: variant matn
)

// Test shabloni (xotirada saqlanmaydi, har safar kiritiladi)
data class TestTemplate(
    val name: String,
    val className: String,
    val passPercent: Int = 60,
    val questions: List<Question>,
    val maxScore: Float = questions.sumOf { it.score.toDouble() }.toFloat()
)

// O'quvchi javobi
data class StudentAnswer(
    val questionId: Int,
    val givenAnswer: String
)

// Tekshiruv natijasi - bitta savol
data class QuestionResult(
    val question: Question,
    val givenAnswer: String,
    val isCorrect: Boolean,
    val earnedScore: Float
)

// To'liq natija - Room'da saqlanadi
@Entity(tableName = "results")
data class ResultEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val studentName: String,
    val studentClass: String,
    val testName: String,
    val earnedScore: Float,
    val maxScore: Float,
    val percentage: Int,
    val passed: Boolean,
    val totalQuestions: Int,
    val correctCount: Int,
    val breakdown: String,   // JSON sifatida saqlash
    val date: Long = System.currentTimeMillis()
)
