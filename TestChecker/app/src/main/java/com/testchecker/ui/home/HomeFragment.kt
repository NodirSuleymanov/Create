package com.testchecker.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.testchecker.R
import com.testchecker.databinding.FragmentHomeBinding
import com.testchecker.ui.SharedViewModel

class HomeFragment : Fragment() {
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private val vm: SharedViewModel by activityViewModels()

    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?): View {
        _binding = FragmentHomeBinding.inflate(i, c, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        vm.questions.observe(viewLifecycleOwner) { list ->
            val count = list.size
            val max = vm.maxScore()
            binding.tvStatus.text = if (count == 0)
                "Test hali yaratilmagan"
            else
                "✅ $count ta savol  |  Jami: $max ball"
            binding.btnCheck.isEnabled = count > 0
        }

        binding.btnCreate.setOnClickListener {
            findNavController().navigate(R.id.action_home_to_create)
        }
        binding.btnCheck.setOnClickListener {
            findNavController().navigate(R.id.action_home_to_check)
        }
        binding.btnResults.setOnClickListener {
            findNavController().navigate(R.id.action_home_to_results)
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
