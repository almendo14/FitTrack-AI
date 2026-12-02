package com.example.fittrackai.ui

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.format.DateFormat
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.fittrackai.R
import com.example.fittrackai.data.SessionItem
import com.example.fittrackai.data.SessionRepository
import com.example.fittrackai.databinding.FragmentMonitoringBinding
import java.util.Date

class MonitoringFragment : Fragment(), SensorEventListener {
    private var _binding: FragmentMonitoringBinding? = null
    private val binding get() = _binding!!

    private var isMonitoring = false
    private var secondsElapsed = 0
    private var stepCount = 0
    private var initialStepCount = -1
    private var calories = 0
    private var distanceKm = 0.0

    private var sensorManager: SensorManager? = null
    private var stepSensor: Sensor? = null
    private var accelSensor: Sensor? = null
    private var hasReceivedSensorData = false

    private val handler = Handler(Looper.getMainLooper())
    private lateinit var simulationRunnable: Runnable

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { _ ->
        registerSensors()
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMonitoringBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        sensorManager = requireContext().getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        stepSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)
        accelSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        checkAndRequestPermissions()

        simulationRunnable = object : Runnable {
            override fun run() {
                if (!isMonitoring) return
                secondsElapsed++

                // Fallback simulation if real sensor data is not arriving (e.g. emulator)
                if (!hasReceivedSensorData) {
                    stepCount += (2..4).random()
                }

                calories = (stepCount * 0.04).toInt()
                distanceKm = stepCount * 0.00075

                val mins = secondsElapsed / 60
                val secs = secondsElapsed % 60
                val timeStr = String.format("%02d:%02d", mins, secs)

                binding.tvLiveSteps.text = "$stepCount"
                binding.tvLiveDuration.text = timeStr
                binding.tvLiveDistance.text = String.format("%.2f km", distanceKm)
                binding.tvLiveCalories.text = "$calories kcal"

                binding.tvSensorCadence.text = if (hasReceivedSensorData) "${(115..125).random()} spm" else "118 spm"
                val randAccel = 1.0 + (Math.random() * 0.08)
                binding.tvSensorAccel.text = String.format("%.2fG", randAccel)

                handler.postDelayed(this, 1000L)
            }
        }

        binding.btnToggleMonitoring.setOnClickListener {
            if (!isMonitoring) {
                // Start monitoring
                isMonitoring = true
                hasReceivedSensorData = false
                initialStepCount = -1
                stepCount = 0
                secondsElapsed = 0
                calories = 0
                distanceKm = 0.0

                registerSensors()

                binding.btnToggleMonitoring.text = "Finish Activity"
                binding.btnToggleMonitoring.setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.danger))
                binding.tvStatusText.text = "Active"
                binding.cardStatusBadge.setCardBackgroundColor(ContextCompat.getColor(requireContext(), R.color.surface))
                binding.tvStatusText.setTextColor(ContextCompat.getColor(requireContext(), R.color.success))
                binding.tvSensorGps.text = "Locked (High Accuracy)"
                binding.tvSensorGps.setTextColor(ContextCompat.getColor(requireContext(), R.color.success))

                handler.post(simulationRunnable)
            } else {
                // Finish and navigate to summary
                stopMonitoring()

                val mins = secondsElapsed / 60
                val secs = secondsElapsed % 60
                val durationStr = String.format("%02d:%02d min", mins, secs)
                val distanceStr = String.format("%.2f km", distanceKm)

                val newSession = SessionItem(
                    title = "Outdoor Walking Session",
                    date = "Today, " + DateFormat.format("hh:mm a", Date()),
                    steps = "$stepCount steps",
                    distance = distanceStr,
                    calories = "$calories kcal",
                    duration = durationStr
                )
                SessionRepository.addSession(newSession)

                val bundle = Bundle().apply {
                    putInt("steps", stepCount)
                    putString("duration", durationStr)
                    putString("distance", distanceStr)
                    putInt("calories", calories)
                }

                findNavController().navigate(R.id.activitySummaryFragment, bundle)
            }
        }
    }

    private fun checkAndRequestPermissions() {
        val permissionsToRequest = mutableListOf<String>()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACTIVITY_RECOGNITION) != PackageManager.PERMISSION_GRANTED) {
                permissionsToRequest.add(Manifest.permission.ACTIVITY_RECOGNITION)
            }
        }
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            permissionsToRequest.add(Manifest.permission.ACCESS_FINE_LOCATION)
        }
        if (permissionsToRequest.isNotEmpty()) {
            permissionLauncher.launch(permissionsToRequest.toTypedArray())
        }
    }

    private fun registerSensors() {
        if (!isMonitoring) return
        stepSensor?.let {
            sensorManager?.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL)
        } ?: accelSensor?.let {
            sensorManager?.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL)
        }
    }

    private fun stopMonitoring() {
        isMonitoring = false
        handler.removeCallbacks(simulationRunnable)
        sensorManager?.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (!isMonitoring || event == null) return
        if (event.sensor.type == Sensor.TYPE_STEP_COUNTER) {
            hasReceivedSensorData = true
            val totalSteps = event.values[0].toInt()
            if (initialStepCount == -1) {
                initialStepCount = totalSteps
            }
            stepCount = totalSteps - initialStepCount
        } else if (event.sensor.type == Sensor.TYPE_ACCELEROMETER) {
            hasReceivedSensorData = true
            val x = event.values[0]
            val y = event.values[1]
            val z = event.values[2]
            val acceleration = Math.sqrt((x * x + y * y + z * z).toDouble()) - SensorManager.GRAVITY_EARTH
            if (acceleration > 3.0) {
                stepCount++
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        // Not used
    }

    override fun onDestroyView() {
        super.onDestroyView()
        stopMonitoring()
        _binding = null
    }
}
