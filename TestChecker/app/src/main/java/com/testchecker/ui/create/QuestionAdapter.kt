package com.testchecker.ui.create

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.testchecker.data.model.Question
import com.testchecker.data.model.QuestionType
import com.testchecker.databinding.ItemQuestionBinding

class QuestionAdapter(
    private val onDelete: (Question) -> Unit,
    private val onEdit: (Question) -> Unit
) : ListAdapter<Question, QuestionAdapter.VH>(DIFF) {

    inner class VH(val b: ItemQuestionBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(ItemQuestionBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(h: VH, pos: Int) {
        val q = getItem(pos)
        h.b.tvQNumber.text = "${pos + 1}."
        h.b.tvAnswer.text = "Javob: ${q.correctAnswer}"
        h.b.tvScore.text = "${q.score} ball"
        h.b.tvType.text = when (q.type) {
            QuestionType.WORD -> "So'z"
            QuestionType.LETTER -> "Harf"
            QuestionType.TRUE_FALSE -> "T/F/NG"
        }
        val bgColor = when (q.type) {
            QuestionType.WORD -> 0xFFE3F2FD.toInt()
            QuestionType.LETTER -> 0xFFFFF9C4.toInt()
            QuestionType.TRUE_FALSE -> 0xFFE8F5E9.toInt()
        }
        h.b.tvType.setBackgroundColor(bgColor)
        h.b.btnDelete.setOnClickListener { onDelete(q) }
        h.b.root.setOnClickListener { onEdit(q) }
    }

    companion object {
        val DIFF = object : DiffUtil.ItemCallback<Question>() {
            override fun areItemsTheSame(a: Question, b: Question) = a.id == b.id
            override fun areContentsTheSame(a: Question, b: Question) = a == b
        }
    }
}
