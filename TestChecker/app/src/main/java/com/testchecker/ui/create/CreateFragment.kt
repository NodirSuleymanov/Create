package com.testchecker.ui.create

import android.os.Bundle
import android.view.*
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.testchecker.R
import com.testchecker.data.model.Question
import com.testchecker.data.model.QuestionType
import com.testchecker.databinding.FragmentCreateBinding
import com.testchecker.ui.SharedViewModel

class CreateFragment : Fragment() {
    private var _b: FragmentCreateBinding? = null
    private val b get() = _b!!
    private val vm: SharedViewModel by activityViewModels()
    private lateinit var adapter: QuestionAdapter

    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?): View {
        _b = FragmentCreateBinding.inflate(i, c, false)
        return b.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        adapter = QuestionAdapter(
            onDelete = { q -> vm.removeQuestion(q.id) },
            onEdit = { q -> showEditDialog(q) }
        )
        b.rvQuestions.layoutManager = LinearLayoutManager(requireContext())
        b.rvQuestions.adapter = adapter

        vm.questions.observe(viewLifecycleOwner) { list ->
            adapter.submitList(list.toList())
            val max = vm.maxScore()
            b.tvMaxScore.text = "Jami maksimal ball: $max"
        }

        // Test ma'lumotlarini oldingi qiymatlar bilan to'ldirish
        b.etTestName.setText(vm.testName)
        b.etClass.setText(vm.testClassName)
        b.etPassPercent.setText(vm.passPercent.toString())

        b.btnAddWord.setOnClickListener { showAddDialog(QuestionType.WORD) }
        b.btnAddLetter.setOnClickListener { showAddDialog(QuestionType.LETTER) }
        b.btnAddTf.setOnClickListener { showAddDialog(QuestionType.TRUE_FALSE) }
        b.btnClear.setOnClickListener { confirmClear() }

        b.btnSave.setOnClickListener { saveTestInfo() }
    }

    private fun saveTestInfo() {
        vm.testName = b.etTestName.text.toString().trim()
        vm.testClassName = b.etClass.text.toString().trim()
        vm.passPercent = b.etPassPercent.text.toString().toIntOrNull() ?: 60
        Toast.makeText(requireContext(), "✅ Test ma'lumotlari saqlandi", Toast.LENGTH_SHORT).show()
    }

    private fun showAddDialog(type: QuestionType) {
        val ctx = requireContext()
        val dialogView = LayoutInflater.from(ctx).inflate(R.layout.dialog_add_question, null)
        val etAnswer = dialogView.findViewById<EditText>(R.id.etAnswer)
        val etScore = dialogView.findViewById<EditText>(R.id.etScore)
        val etHint = dialogView.findViewById<EditText>(R.id.etHint)
        val spinnerTf = dialogView.findViewById<Spinner>(R.id.spinnerTf)
        val tvTitle = dialogView.findViewById<TextView>(R.id.tvDialogTitle)

        when (type) {
            QuestionType.WORD -> {
                tvTitle.text = "So'z bilan javob"
                spinnerTf.visibility = View.GONE
                etAnswer.hint = "To'g'ri javobni yozing"
            }
            QuestionType.LETTER -> {
                tvTitle.text = "Harf bilan javob (A/B/C/D)"
                spinnerTf.visibility = View.GONE
                etAnswer.hint = "a, b, c yoki d"
            }
            QuestionType.TRUE_FALSE -> {
                tvTitle.text = "True / False / Not Given"
                etAnswer.visibility = View.GONE
                spinnerTf.visibility = View.VISIBLE
                ArrayAdapter.createFromResource(
                    ctx, R.array.tf_options, android.R.layout.simple_spinner_item
                ).also { a ->
                    a.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                    spinnerTf.adapter = a
                }
            }
        }

        AlertDialog.Builder(ctx)
            .setView(dialogView)
            .setPositiveButton("Qo'shish") { _, _ ->
                val answer = if (type == QuestionType.TRUE_FALSE)
                    spinnerTf.selectedItem.toString().lowercase()
                else
                    etAnswer.text.toString().trim()
                val score = etScore.text.toString().toFloatOrNull() ?: 1f
                val hint = etHint.text.toString().trim()
                if (answer.isNotEmpty()) {
                    vm.addQuestion(type, answer, score, hint)
                } else {
                    Toast.makeText(ctx, "Javob bo'sh bo'lmasligi kerak", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Bekor") { d, _ -> d.dismiss() }
            .show()
    }

    private fun showEditDialog(q: Question) {
        val ctx = requireContext()
        val dialogView = LayoutInflater.from(ctx).inflate(R.layout.dialog_add_question, null)
        val etAnswer = dialogView.findViewById<EditText>(R.id.etAnswer)
        val etScore = dialogView.findViewById<EditText>(R.id.etScore)
        val etHint = dialogView.findViewById<EditText>(R.id.etHint)
        val spinnerTf = dialogView.findViewById<Spinner>(R.id.spinnerTf)
        val tvTitle = dialogView.findViewById<TextView>(R.id.tvDialogTitle)

        tvTitle.text = "Savolni tahrirlash"
        etScore.setText(q.score.toString())
        etHint.setText(q.hint)

        if (q.type == QuestionType.TRUE_FALSE) {
            etAnswer.visibility = View.GONE
            spinnerTf.visibility = View.VISIBLE
            ArrayAdapter.createFromResource(
                ctx, R.array.tf_options, android.R.layout.simple_spinner_item
            ).also { a ->
                a.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                spinnerTf.adapter = a
                val options = listOf("true", "false", "not given")
                spinnerTf.setSelection(options.indexOf(q.correctAnswer).coerceAtLeast(0))
            }
        } else {
            etAnswer.setText(q.correctAnswer)
        }

        AlertDialog.Builder(ctx)
            .setTitle("Tahrirlash")
            .setView(dialogView)
            .setPositiveButton("Saqlash") { _, _ ->
                val answer = if (q.type == QuestionType.TRUE_FALSE)
                    spinnerTf.selectedItem.toString().lowercase()
                else etAnswer.text.toString().trim()
                val score = etScore.text.toString().toFloatOrNull() ?: 1f
                val hint = etHint.text.toString().trim()
                if (answer.isNotEmpty()) {
                    vm.updateQuestion(q.copy(correctAnswer = answer, score = score, hint = hint))
                }
            }
            .setNegativeButton("Bekor") { d, _ -> d.dismiss() }
            .show()
    }

    private fun confirmClear() {
        AlertDialog.Builder(requireContext())
            .setTitle("Barcha savollarni o'chirish")
            .setMessage("Haqiqatan ham barcha savollarni o'chirmoqchimisiz?")
            .setPositiveButton("Ha") { _, _ -> vm.clearQuestions() }
            .setNegativeButton("Yo'q", null)
            .show()
    }

    override fun onDestroyView() { super.onDestroyView(); _b = null }
}
