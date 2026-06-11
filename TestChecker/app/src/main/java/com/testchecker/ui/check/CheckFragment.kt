package com.testchecker.ui.check

import android.os.Bundle
import android.view.*
import android.widget.*
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.testchecker.R
import com.testchecker.data.model.Question
import com.testchecker.data.model.QuestionType
import com.testchecker.databinding.FragmentCheckBinding
import com.testchecker.ui.SharedViewModel

class CheckFragment : Fragment() {
    private var _b: FragmentCheckBinding? = null
    private val b get() = _b!!
    private val vm: SharedViewModel by activityViewModels()

    // Question id -> input view
    private val inputMap = mutableMapOf<Int, View>()

    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?): View {
        _b = FragmentCheckBinding.inflate(i, c, false)
        return b.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val questions = vm.questions.value ?: emptyList()

        if (questions.isEmpty()) {
            b.tvNoTest.visibility = View.VISIBLE
            b.scrollContent.visibility = View.GONE
            return
        }
        b.tvNoTest.visibility = View.GONE
        b.scrollContent.visibility = View.VISIBLE

        b.tvTestInfo.text = "${vm.testName.ifBlank { "Test" }}  |  Maks: ${vm.maxScore()} ball"

        buildAnswerInputs(questions)

        b.btnCheck.setOnClickListener { doCheck() }
        b.btnClear.setOnClickListener { clearForm() }
    }

    private fun buildAnswerInputs(questions: List<Question>) {
        b.containerAnswers.removeAllViews()
        inputMap.clear()
        val ctx = requireContext()

        questions.forEachIndexed { idx, q ->
            val rowLayout = LinearLayout(ctx).apply {
                orientation = LinearLayout.HORIZONTAL
                setPadding(0, 8, 0, 8)
            }

            // Savol raqami
            val tvNum = TextView(ctx).apply {
                text = "${idx + 1}."
                textSize = 15f
                setTextColor(ContextCompat.getColor(ctx, R.color.colorPrimary))
                setPadding(0, 0, 12, 0)
                minWidth = 48
            }
            rowLayout.addView(tvNum)

            val inputView: View = when (q.type) {
                QuestionType.TRUE_FALSE -> {
                    Spinner(ctx).apply {
                        val opts = arrayOf("—", "True", "False", "Not Given")
                        adapter = ArrayAdapter(ctx, android.R.layout.simple_spinner_item, opts).also {
                            it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                        }
                        layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                    }
                }
                else -> {
                    EditText(ctx).apply {
                        hint = if (q.type == QuestionType.LETTER) "a / b / c / d" else "Javobni yozing"
                        textSize = 14f
                        layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                        if (q.type == QuestionType.LETTER) filters = arrayOf(android.text.InputFilter.LengthFilter(5))
                    }
                }
            }

            // Ball ko'rsatgich
            val tvScore = TextView(ctx).apply {
                text = "${q.score}b"
                textSize = 12f
                setPadding(8, 0, 0, 0)
                setTextColor(0xFF888888.toInt())
            }

            rowLayout.addView(inputView)
            rowLayout.addView(tvScore)
            b.containerAnswers.addView(rowLayout)
            inputMap[q.id] = inputView
        }
    }

    private fun doCheck() {
        val name = b.etStudentName.text.toString().trim()
        val cls = b.etStudentClass.text.toString().trim()
        if (name.isEmpty()) {
            b.etStudentName.error = "Ism kiriting"
            return
        }

        val answers = mutableMapOf<Int, String>()
        val questions = vm.questions.value ?: emptyList()
        questions.forEach { q ->
            val v = inputMap[q.id]
            val ans = when (v) {
                is Spinner -> if (v.selectedItemPosition == 0) "" else v.selectedItem.toString()
                is EditText -> v.text.toString()
                else -> ""
            }
            answers[q.id] = ans
        }

        val result = vm.checkAnswers(name, cls, answers)

        // Ranglar bilan vizual feedback
        questions.forEachIndexed { _, q ->
            val v = inputMap[q.id]
            val qResult = result.questionResults.find { it.question.id == q.id }
            val color = when {
                qResult == null -> 0xFFFFFFFF.toInt()
                qResult.givenAnswer.isEmpty() -> 0xFFFFF9C4.toInt()
                qResult.isCorrect -> 0xFFE8F5E9.toInt()
                else -> 0xFFFFEBEE.toInt()
            }
            (v?.parent as? LinearLayout)?.setBackgroundColor(color)
        }

        // Natijani saqlash va ko'rsatish
        vm.saveResult(result)
        showResultDialog(result)
    }

    private fun showResultDialog(result: com.testchecker.ui.CheckResult) {
        val ctx = requireContext()
        val icon = if (result.passed) "✅" else "❌"
        val msg = buildString {
            appendLine("$icon ${result.studentName}")
            appendLine("Ball: ${result.earnedScore}/${result.maxScore} (${result.percentage}%)")
            appendLine("To'g'ri: ${result.questionResults.count { it.isCorrect }}/${result.questionResults.size}")
            appendLine(if (result.passed) "O'TDI 🎉" else "O'TMADI 😔")
            val wrong = result.questionResults.filter { !it.isCorrect }
            if (wrong.isNotEmpty()) {
                appendLine("\nXato savollar:")
                wrong.forEach { r ->
                    val num = vm.questions.value?.indexOfFirst { it.id == r.question.id }?.plus(1) ?: "?"
                    appendLine("  #$num: berildi='${r.givenAnswer.ifEmpty { "—" }}', to'g'ri='${r.question.correctAnswer}'")
                }
            }
        }

        android.app.AlertDialog.Builder(ctx)
            .setTitle("Natija")
            .setMessage(msg)
            .setPositiveButton("Keyingisi") { _, _ -> clearForm() }
            .setNeutralButton("Natijalar") { _, _ ->
                findNavController().navigate(R.id.action_check_to_results)
            }
            .show()
    }

    private fun clearForm() {
        b.etStudentName.setText("")
        b.etStudentClass.setText("")
        inputMap.values.forEach { v ->
            when (v) {
                is EditText -> v.setText("")
                is Spinner -> v.setSelection(0)
            }
            (v.parent as? LinearLayout)?.setBackgroundColor(0x00000000)
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _b = null }
}
