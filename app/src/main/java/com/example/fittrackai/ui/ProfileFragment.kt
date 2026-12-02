package com.example.fittrackai.ui

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.fittrackai.databinding.FragmentProfileBinding
import com.google.android.material.snackbar.Snackbar

class ProfileFragment : Fragment() {
    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private var currentDailyGoal = "10,000 steps"

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.tvDailyGoalValue.text = currentDailyGoal

        binding.switchNotifications.setOnCheckedChangeListener { _, isChecked ->
            val status = if (isChecked) "Notifications Enabled" else "Notifications Disabled"
            Snackbar.make(binding.root, status, Snackbar.LENGTH_SHORT).show()
        }

        binding.tvActivityPreferences.setOnClickListener {
            val context = requireContext()
            val input = EditText(context).apply {
                hint = "Enter new daily step goal (e.g., 12,000)"
                setText(currentDailyGoal.replace(" steps", ""))
            }
            AlertDialog.Builder(context)
                .setTitle("Activity Preferences")
                .setMessage("Set your daily step goal:")
                .setView(input)
                .setPositiveButton("Save") { _, _ ->
                    val newGoal = input.text.toString().trim()
                    if (newGoal.isNotEmpty()) {
                        currentDailyGoal = "$newGoal steps"
                        binding.tvDailyGoalValue.text = currentDailyGoal
                        Toast.makeText(context, "Daily goal updated to $currentDailyGoal", Toast.LENGTH_SHORT).show()
                    }
                }
                .setNegativeButton("Cancel", null)
                .show()
        }

        binding.tvPrivacySettings.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("Privacy Settings & Data Policy")
                .setMessage("FitTrack AI values your privacy. All your fitness tracking metrics, sensor logs, and AI chat histories are processed securely and stored locally or encrypted on cloud infrastructure in compliance with strict privacy standards.")
                .setPositiveButton("Got It", null)
                .show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
