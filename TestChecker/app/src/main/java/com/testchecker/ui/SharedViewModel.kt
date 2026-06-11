package com.testchecker.ui

import android.app.Application
import androidx.lifecycle.*
import com.testchecker.data.db.ResultRepository
import com.testchecker.data.model.*
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.*

class SharedViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = ResultRepository(application)

    // --- Test setup ---
    private val _questions = MutableLiveData<MutableList<Question>>(mutableListOf())
    val questions: LiveData<MutableList<Question>> = _questions

    var testName = ""
    var testClassName = ""
    var passPercent = 60

    private var qIdCounter = 1

    fun addQuestion(type: QuestionType, answer: String, score: Float, hint: String = "") {
        val list = _questions.value ?: mutableListOf()
        list.add(Question(qIdCounter++, type, answer.trim().lowercase(), score, hint))
        _questions.value = list
    }

    fun removeQuestion(id: Int) {
        val list = _questions.value ?: return
        list.removeAll { it.id == id }
        _questions.value = list
    }

    fun updateQuestion(updated: Question) {
        val list = _questions.value ?: return
        val idx = list.indexOfFirst { it.id == updated.id }
        if (idx >= 0) list[idx] = updated.copy(correctAnswer = updated.correctAnswer.trim().lowercase())
        _questions.value = list
    }

    fun clearQuestions() {
        _questions.value = mutableListOf()
        qIdCounter = 1
    }

    fun maxScore(): Float = _questions.value?.sumOf { it.score.toDouble() }?.toFloat() ?: 0f

    // --- Checking ---
    fun checkAnswers(
        studentName: String,
        studentClass: String,
        answers: Map<Int, String>
    ): CheckResult {
        val qs = _questions.value ?: emptyList()
        val results = qs.map { q ->
            val given = answers[q.id]?.trim()?.lowercase() ?: ""
            val correct = given.isNotEmpty() && given == q.correctAnswer
            QuestionResult(q, given, correct, if (correct) q.score else 0f)
        }
        val earned = results.sumOf { it.earnedScore.toDouble() }.toFloat()
        val max = maxScore()
        val pct = if (max > 0) ((earned / max) * 100).toInt() else 0
        val passed = pct >= passPercent

        return CheckResult(studentName, studentClass, results, earned, max, pct, passed)
    }

    fun saveResult(checkResult: CheckResult) = viewModelScope.launch {
        val breakdown = buildBreakdownJson(checkResult.questionResults)
        repo.insert(
            ResultEntity(
                studentName = checkResult.studentName,
                studentClass = checkResult.studentClass,
                testName = testName.ifBlank { "Test" },
                earnedScore = checkResult.earnedScore,
                maxScore = checkResult.maxScore,
                percentage = checkResult.percentage,
                passed = checkResult.passed,
                totalQuestions = checkResult.questionResults.size,
                correctCount = checkResult.questionResults.count { it.isCorrect },
                breakdown = breakdown
            )
        )
    }

    private fun buildBreakdownJson(results: List<QuestionResult>): String {
        val arr = JSONArray()
        results.forEach { r ->
            arr.put(JSONObject().apply {
                put("q", r.question.id)
                put("given", r.givenAnswer)
                put("correct", r.question.correctAnswer)
                put("ok", r.isCorrect)
                put("score", r.earnedScore)
            })
        }
        return arr.toString()
    }

    // --- Saved results ---
    val allResults = repo.allResults

    fun deleteResult(entity: ResultEntity) = viewModelScope.launch { repo.delete(entity) }
    fun deleteAllResults() = viewModelScope.launch { repo.deleteAll() }

    fun formatDate(millis: Long): String =
        SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(Date(millis))
}

data class CheckResult(
    val studentName: String,
    val studentClass: String,
    val questionResults: List<QuestionResult>,
    val earnedScore: Float,
    val maxScore: Float,
    val percentage: Int,
    val passed: Boolean
)
