package com.example.fittrackai.ui

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.fittrackai.R
import com.example.fittrackai.data.SessionRepository
import com.example.fittrackai.databinding.FragmentHistoryBinding

class HistoryFragment : Fragment() {
    private var _binding: FragmentHistoryBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHistoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.rvHistorySessions.layoutManager = LinearLayoutManager(requireContext())

        loadFilter("Weekly")

        binding.btnFilterDaily.setOnClickListener { loadFilter("Daily") }
        binding.btnFilterWeekly.setOnClickListener { loadFilter("Weekly") }
        binding.btnFilterMonthly.setOnClickListener { loadFilter("Monthly") }
    }

    private fun loadFilter(filter: String) {
        val primaryColor = ContextCompat.getColor(requireContext(), R.color.primary)
        val inactiveBg = ContextCompat.getColor(requireContext(), R.color.surface)
        val textPrimary = Color.parseColor("#0F172A")

        binding.btnFilterDaily.setBackgroundColor(if (filter == "Daily") primaryColor else inactiveBg)
        binding.btnFilterDaily.setTextColor(if (filter == "Daily") Color.WHITE else textPrimary)

        binding.btnFilterWeekly.setBackgroundColor(if (filter == "Weekly") primaryColor else inactiveBg)
        binding.btnFilterWeekly.setTextColor(if (filter == "Weekly") Color.WHITE else textPrimary)

        binding.btnFilterMonthly.setBackgroundColor(if (filter == "Monthly") primaryColor else inactiveBg)
        binding.btnFilterMonthly.setTextColor(if (filter == "Monthly") Color.WHITE else textPrimary)

        when (filter) {
            "Daily" -> {
                val dailyList = SessionRepository.getDailySessions()
                binding.tvOverviewSteps.text = "8,420"
                binding.tvOverviewDistance.text = "6.2 km"
                binding.rvHistorySessions.adapter = HistoryAdapter(dailyList)
            }
            "Weekly" -> {
                val weeklyList = SessionRepository.getWeeklySessions()
                binding.tvOverviewSteps.text = "59,210"
                binding.tvOverviewDistance.text = "42.8 km"
                binding.rvHistorySessions.adapter = HistoryAdapter(weeklyList)
            }
            "Monthly" -> {
                val monthlyList = SessionRepository.getMonthlySessions()
                binding.tvOverviewSteps.text = "245,100"
                binding.tvOverviewDistance.text = "178.5 km"
                binding.rvHistorySessions.adapter = HistoryAdapter(monthlyList)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
