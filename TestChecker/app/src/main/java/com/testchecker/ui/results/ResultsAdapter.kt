package com.testchecker.ui.results

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.testchecker.data.model.ResultEntity
import com.testchecker.databinding.ItemResultBinding

class ResultsAdapter(
    private val onDelete: (ResultEntity) -> Unit,
    private val formatDate: (Long) -> String
) : ListAdapter<ResultEntity, ResultsAdapter.VH>(DIFF) {

    inner class VH(val b: ItemResultBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(ItemResultBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(h: VH, pos: Int) {
        val r = getItem(pos)
        h.b.tvName.text = r.studentName
        h.b.tvClass.text = r.studentClass.ifBlank { "" }
        h.b.tvScore.text = "${r.earnedScore}/${r.maxScore}"
        h.b.tvPercent.text = "${r.percentage}%"
        h.b.tvStatus.text = if (r.passed) "✅ O'tdi" else "❌ O'tmadi"
        h.b.tvDate.text = formatDate(r.date)
        h.b.tvTestName.text = r.testName
        h.b.tvCorrect.text = "To'g'ri: ${r.correctCount}/${r.totalQuestions}"

        val bgColor = if (r.passed) 0xFFE8F5E9.toInt() else 0xFFFFEBEE.toInt()
        h.b.root.setCardBackgroundColor(bgColor)

        h.b.btnDelete.setOnClickListener { onDelete(r) }
    }

    companion object {
        val DIFF = object : DiffUtil.ItemCallback<ResultEntity>() {
            override fun areItemsTheSame(a: ResultEntity, b: ResultEntity) = a.id == b.id
            override fun areContentsTheSame(a: ResultEntity, b: ResultEntity) = a == b
        }
    }
}
