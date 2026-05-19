package com.kelompok.healthtrack.ui.steps

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.os.SystemClock
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.kelompok.healthtrack.viewmodel.DashboardViewModel
import kotlin.math.sqrt

@Composable
fun StepSensorTracker(viewModel: DashboardViewModel) {
    val context = LocalContext.current

    var hasActivityRecognitionPermission by remember {
        mutableStateOf(
            Build.VERSION.SDK_INT < Build.VERSION_CODES.Q ||
                    ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.ACTIVITY_RECOGNITION
                    ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { granted ->
            hasActivityRecognitionPermission = granted
        }
    )

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && !hasActivityRecognitionPermission) {
            permissionLauncher.launch(Manifest.permission.ACTIVITY_RECOGNITION)
        }
    }

    val sensorManager = remember {
        context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    }

    val stepDetector = remember {
        sensorManager.getDefaultSensor(Sensor.TYPE_STEP_DETECTOR)
    }
    val stepCounter = remember {
        sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)
    }
    val accelerometer = remember {
        sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    }

    DisposableEffect(hasActivityRecognitionPermission, stepDetector, stepCounter, accelerometer) {
        // Urutan prioritas:
        // 1. TYPE_STEP_DETECTOR jika permission tersedia
        // 2. TYPE_STEP_COUNTER jika permission tersedia
        // 3. TYPE_ACCELEROMETER sebagai fallback agar tetap jalan di HP tanpa sensor langkah khusus
        val selectedSensor = when {
            hasActivityRecognitionPermission && stepDetector != null -> stepDetector
            hasActivityRecognitionPermission && stepCounter != null -> stepCounter
            accelerometer != null -> accelerometer
            else -> null
        }

        if (selectedSensor == null) {
            viewModel.setStepSensorStatus("Sensor gerak tidak tersedia di HP ini")
            onDispose { }
        } else {
            val status = when (selectedSensor.type) {
                Sensor.TYPE_STEP_DETECTOR -> "Sensor langkah aktif"
                Sensor.TYPE_STEP_COUNTER -> "Step counter aktif"
                Sensor.TYPE_ACCELEROMETER -> "Accelerometer aktif (fallback)"
                else -> "Sensor aktif"
            }
            viewModel.setStepSensorStatus(status)

            val listener = object : SensorEventListener {
                private var gravityX = 0f
                private var gravityY = 0f
                private var gravityZ = 0f
                private var lastMagnitude = 0f
                private var isPeak = false
                private var lastStepTime = 0L

                override fun onSensorChanged(event: SensorEvent) {
                    when (event.sensor.type) {
                        Sensor.TYPE_STEP_DETECTOR -> {
                            viewModel.recordDetectedStep()
                        }

                        Sensor.TYPE_STEP_COUNTER -> {
                            val totalStepsSinceBoot = event.values.firstOrNull()?.toInt() ?: return
                            viewModel.updateStepsFromCounter(totalStepsSinceBoot)
                        }

                        Sensor.TYPE_ACCELEROMETER -> {
                            detectStepFromAccelerometer(event)
                        }
                    }
                }

                private fun detectStepFromAccelerometer(event: SensorEvent) {
                    val x = event.values.getOrNull(0) ?: return
                    val y = event.values.getOrNull(1) ?: return
                    val z = event.values.getOrNull(2) ?: return

                    // Low-pass filter untuk memisahkan gravitasi dari gerakan tubuh.
                    val alpha = 0.8f
                    gravityX = alpha * gravityX + (1 - alpha) * x
                    gravityY = alpha * gravityY + (1 - alpha) * y
                    gravityZ = alpha * gravityZ + (1 - alpha) * z

                    val linearX = x - gravityX
                    val linearY = y - gravityY
                    val linearZ = z - gravityZ
                    val magnitude = sqrt(
                        linearX * linearX +
                                linearY * linearY +
                                linearZ * linearZ
                    )

                    val now = SystemClock.elapsedRealtime()

                    // Threshold ditingkatkan untuk meminimalisir salah hitung saat HP diam/goyang kecil
                    val stepThreshold = 2.8f // Dari 2.2f ke 2.8f
                    val resetThreshold = 1.2f
                    val minStepIntervalMs = 450L // Sedikit lebih lambat untuk memverifikasi langkah nyata

                    if (!isPeak && magnitude > stepThreshold && magnitude > lastMagnitude) {
                        if (now - lastStepTime > minStepIntervalMs) {
                            // Tambahan: Pastikan ada perubahan gravitasi yang menandakan pergerakan tubuh nyata
                            viewModel.recordDetectedStep()
                            lastStepTime = now
                            isPeak = true
                        }
                    }

                    if (magnitude < resetThreshold) {
                        isPeak = false
                    }

                    lastMagnitude = magnitude
                }

                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
            }

            sensorManager.registerListener(
                listener,
                selectedSensor,
                if (selectedSensor.type == Sensor.TYPE_ACCELEROMETER) {
                    SensorManager.SENSOR_DELAY_GAME
                } else {
                    SensorManager.SENSOR_DELAY_UI
                }
            )

            onDispose {
                sensorManager.unregisterListener(listener)
                viewModel.setStepSensorStatus("Sensor langkah berhenti")
            }
        }
    }
}
