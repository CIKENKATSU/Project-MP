package com.kelompok.healthtrack.ui.activity

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kelompok.healthtrack.data.model.Activity
import com.kelompok.healthtrack.viewmodel.DashboardViewModel
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActivityScreen(viewModel: DashboardViewModel) {
    var type by remember { mutableStateOf("Jalan") }
    var expanded by remember { mutableStateOf(false) }
    var isTracking by remember { mutableStateOf(false) }
    var startedAtMillis by remember { mutableStateOf(0L) }
    var elapsedSeconds by remember { mutableStateOf(0L) }
    var startSteps by remember { mutableStateOf(0) }

    val currentSteps by viewModel.todaySteps.collectAsState()
    val activityList by viewModel.activities.collectAsState()
    val activityTypes = listOf("Jalan", "Lari", "Bersepeda", "Renang", "Gym", "Yoga")
    val durationMinutes = (elapsedSeconds / 60).toInt().coerceAtLeast(if (isTracking && elapsedSeconds > 0) 1 else 0)
    val sessionSteps = (currentSteps - startSteps).coerceAtLeast(0)
    val estimatedCalories = estimateCalories(type, durationMinutes, sessionSteps)

    LaunchedEffect(isTracking, startedAtMillis) {
        while (isTracking) {
            elapsedSeconds = ((System.currentTimeMillis() - startedAtMillis) / 1000).coerceAtLeast(0)
            delay(1000)
        }
    }

    Column(Modifier.fillMaxSize().padding(24.dp)) {
        Text(
            text = "Lacak Aktivitas",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Monitor pergerakan Anda secara real-time",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(Modifier.padding(20.dp)) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = type,
                        onValueChange = {},
                        readOnly = true,
                        enabled = !isTracking,
                        label = { Text("Jenis Aktivitas") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) }
                    )
                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        activityTypes.forEach { selection ->
                            DropdownMenuItem(
                                text = { Text(selection) },
                                onClick = {
                                    type = selection
                                    expanded = false
                                }
                            )
                        }
                    }
                    if (!isTracking) {
                        Box(Modifier.matchParentSize().clickable { expanded = true })
                    }
                }

                Spacer(Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    AutoStatCard("Durasi", formatDuration(elapsedSeconds), Modifier.weight(1f))
                    AutoStatCard("Estimasi Kalori", "$estimatedCalories kcal", Modifier.weight(1f))
                }

                Spacer(Modifier.height(12.dp))

                AutoStatCard(
                    title = "Langkah Sesi",
                    value = "$sessionSteps langkah",
                    modifier = Modifier.fillMaxWidth()
                )

                Button(
                    onClick = {
                        if (isTracking) {
                            val finalDuration = (elapsedSeconds / 60).toInt().coerceAtLeast(1)
                            val finalSteps = (currentSteps - startSteps).coerceAtLeast(0)
                            viewModel.addActivity(
                                Activity(
                                    id = System.currentTimeMillis().toString(),
                                    type = type,
                                    duration = finalDuration,
                                    calories = estimateCalories(type, finalDuration, finalSteps),
                                    steps = finalSteps,
                                    date = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                                )
                            )
                            isTracking = false
                            elapsedSeconds = 0
                        } else {
                            startSteps = currentSteps
                            startedAtMillis = System.currentTimeMillis()
                            elapsedSeconds = 0
                            isTracking = true
                        }
                    },
                    modifier = Modifier.fillMaxWidth().padding(top = 20.dp).height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isTracking) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                    )
                ) {
                    Icon(
                        imageVector = if (isTracking) Icons.Default.Stop else Icons.Default.PlayArrow,
                        contentDescription = null
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        if (isTracking) "Selesai & Simpan" else "Mulai Lacak",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
        }

        Spacer(Modifier.height(32.dp))
        Text(
            text = "Riwayat Aktivitas",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(12.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            items(activityList) { item ->
                ActivityItem(item, onDelete = { viewModel.removeActivity(item) })
            }
        }
    }
}

@Composable
fun AutoStatCard(title: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(4.dp))
            Text(value, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}

@Composable
fun ActivityItem(activity: Activity, onDelete: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(getEmoji(activity.type), fontSize = 24.sp)
            }
            
            Spacer(Modifier.width(16.dp))
            
            Column(Modifier.weight(1f)) {
                Text(
                    text = activity.type,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${activity.duration} menit • ${activity.calories} kcal • ${activity.steps ?: 0} langkah",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(
                onClick = onDelete,
                colors = IconButtonDefaults.iconButtonColors(contentColor = MaterialTheme.colorScheme.error.copy(alpha = 0.5f))
            ) {
                Icon(Icons.Default.Delete, contentDescription = "Hapus")
            }
        }
    }
}

fun estimateCalories(type: String, durationMinutes: Int, steps: Int): Int {
    val perMinute = when (type) {
        "Lari" -> 10
        "Bersepeda" -> 8
        "Renang" -> 9
        "Gym" -> 7
        "Yoga" -> 4
        else -> 5
    }
    val stepBonus = steps / 35
    return (durationMinutes * perMinute + stepBonus).coerceAtLeast(0)
}

fun formatDuration(seconds: Long): String {
    val minutes = seconds / 60
    val remainingSeconds = seconds % 60
    return "%02d:%02d".format(minutes, remainingSeconds)
}

fun getEmoji(type: String) = when (type) {
    "Lari" -> "🏃"
    "Bersepeda" -> "🚴"
    "Renang" -> "🏊"
    "Gym" -> "🏋️"
    "Yoga" -> "🧘"
    "Jalan" -> "🚶"
    else -> "💪"
}
