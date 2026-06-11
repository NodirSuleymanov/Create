package com.testchecker.ui.results

import android.os.Bundle
import android.view.*
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.testchecker.R
import com.testchecker.databinding.FragmentResultsBinding
import com.testchecker.ui.SharedViewModel

class ResultsFragment : Fragment() {
    private var _b: FragmentResultsBinding? = null
    private val b get() = _b!!
    private val vm: SharedViewModel by activityViewModels()
    private lateinit var adapter: ResultsAdapter

    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?): View {
        _b = FragmentResultsBinding.inflate(i, c, false)
        return b.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        adapter = ResultsAdapter(
            onDelete = { entity ->
                AlertDialog.Builder(requireContext())
                    .setTitle("O'chirish")
                    .setMessage("${entity.studentName} natijasini o'chirmoqchimisiz?")
                    .setPositiveButton("Ha") { _, _ -> vm.deleteResult(entity) }
                    .setNegativeButton("Yo'q", null).show()
            },
            formatDate = vm::formatDate
        )

        b.rvResults.layoutManager = LinearLayoutManager(requireContext())
        b.rvResults.adapter = adapter

        vm.allResults.observe(viewLifecycleOwner) { list ->
            adapter.submitList(list)
            b.tvEmpty.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE

            if (list.isNotEmpty()) {
                val avg = list.map { it.percentage }.average().toInt()
                val passed = list.count { it.passed }
                b.tvStats.text = "Jami: ${list.size} o'quvchi  |  O'rtacha: $avg%  |  O'tdi: $passed"
            } else {
                b.tvStats.text = ""
            }
        }

        b.btnDeleteAll.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("Hammasini o'chirish")
                .setMessage("Barcha natijalar o'chirilsinmi?")
                .setPositiveButton("Ha") { _, _ -> vm.deleteAllResults() }
                .setNegativeButton("Yo'q", null).show()
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _b = null }
}
