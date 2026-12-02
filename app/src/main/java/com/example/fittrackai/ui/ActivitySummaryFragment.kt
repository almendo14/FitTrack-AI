package com.example.fittrackai.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.fittrackai.R
import com.example.fittrackai.databinding.FragmentActivitySummaryBinding

class ActivitySummaryFragment : Fragment() {
    private var _binding: FragmentActivitySummaryBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentActivitySummaryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val steps = arguments?.getInt("steps", 3420) ?: 3420
        val duration = arguments?.getString("duration") ?: "24:15 min"
        val distance = arguments?.getString("distance") ?: "2.60 km"
        val calories = arguments?.getInt("calories", 180) ?: 180

        binding.tvSummarySteps.text = "$steps"
        binding.tvSummaryDuration.text = duration
        binding.tvSummaryDistance.text = distance
        binding.tvSummaryCalories.text = "$calories kcal"

        binding.btnViewAiAnalysis.setOnClickListener {
            findNavController().navigate(R.id.aiCoachFragment)
        }

        binding.btnBackToDashboard.setOnClickListener {
            findNavController().navigate(R.id.dashboardFragment)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
