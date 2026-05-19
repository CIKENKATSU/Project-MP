package com.kelompok.healthtrack.ui.sleep

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kelompok.healthtrack.data.model.SleepRecord
import com.kelompok.healthtrack.viewmodel.DashboardViewModel
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SleepScreen(viewModel: DashboardViewModel) {
    var bedtime by remember { mutableStateOf("22:00") }
    var wakeTime by remember { mutableStateOf("06:00") }
    var quality by remember { mutableStateOf(3f) }
    
    var showBedtimePicker by remember { mutableStateOf(false) }
    var showWakeTimePicker by remember { mutableStateOf(false) }
    
    val sleepList by viewModel.sleepList.collectAsState()

    if (showBedtimePicker) {
        val timePickerState = rememberTimePickerState(
            initialHour = bedtime.split(":")[0].toInt(),
            initialMinute = bedtime.split(":")[1].toInt()
        )
        AlertDialog(
            onDismissRequest = { showBedtimePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    bedtime = String.format("%02d:%02d", timePickerState.hour, timePickerState.minute)
                    showBedtimePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showBedtimePicker = false }) { Text("Batal") }
            },
            text = { TimePicker(state = timePickerState) }
        )
    }

    if (showWakeTimePicker) {
        val timePickerState = rememberTimePickerState(
            initialHour = wakeTime.split(":")[0].toInt(),
            initialMinute = wakeTime.split(":")[1].toInt()
        )
        AlertDialog(
            onDismissRequest = { showWakeTimePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    wakeTime = String.format("%02d:%02d", timePickerState.hour, timePickerState.minute)
                    showWakeTimePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showWakeTimePicker = false }) { Text("Batal") }
            },
            text = { TimePicker(state = timePickerState) }
        )
    }

    Column(Modifier.fillMaxSize().padding(24.dp)) {
        Text(
            text = "Kualitas Tidur",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Pantau pola istirahat Anda",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        
        Card(
            Modifier.fillMaxWidth().padding(vertical = 24.dp),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(Modifier.padding(24.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(
                        Modifier
                            .weight(1f)
                            .clickable { showBedtimePicker = true }
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                            .padding(16.dp)
                    ) {
                        Text("Mulai Tidur", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(bedtime, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.width(16.dp))
                    Column(
                        Modifier
                            .weight(1f)
                            .clickable { showWakeTimePicker = true }
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                            .padding(16.dp)
                    ) {
                        Text("Bangun", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(wakeTime, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    }
                }
                
                Spacer(Modifier.height(24.dp))
                Text("Kualitas Tidur: ${quality.toInt()} Bintang", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                Slider(
                    value = quality,
                    onValueChange = { quality = it },
                    valueRange = 1f..5f,
                    steps = 3,
                    colors = SliderDefaults.colors(
                        thumbColor = MaterialTheme.colorScheme.primary,
                        activeTrackColor = MaterialTheme.colorScheme.primary,
                        inactiveTrackColor = MaterialTheme.colorScheme.primaryContainer
                    )
                )

                Spacer(Modifier.height(20.dp))
                Button(
                    onClick = {
                        val bedH = bedtime.split(":")[0].toInt()
                        val bedM = bedtime.split(":")[1].toInt()
                        val wakeH = wakeTime.split(":")[0].toInt()
                        val wakeM = wakeTime.split(":")[1].toInt()
                        
                        var diffMinutes = (wakeH * 60 + wakeM) - (bedH * 60 + bedM)
                        if (diffMinutes < 0) diffMinutes += 24 * 60
                        
                        val duration = diffMinutes / 60f
                        
                        viewModel.addSleepRecord(SleepRecord(
                            id = System.currentTimeMillis().toString(),
                            bedtime = bedtime,
                            wakeTime = wakeTime,
                            duration = duration,
                            quality = quality.toInt(),
                            date = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(java.util.Date())
                        ))
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text("Simpan Data Tidur", style = MaterialTheme.typography.titleMedium)
                }
            }
        }

        Text("Riwayat Tidur", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            items(sleepList) { record ->
                SleepItem(record, onDelete = { viewModel.removeSleepRecord(record) })
            }
        }
    }
}

@Composable
fun SleepItem(record: SleepRecord, onDelete: () -> Unit) {
    val statusColor = when {
        record.duration >= 7 -> MaterialTheme.colorScheme.primary
        record.duration >= 6 -> MaterialTheme.colorScheme.tertiary
        else -> MaterialTheme.colorScheme.error
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(48.dp)
                    .background(statusColor.copy(alpha = 0.1f), shape = CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Delete, // Placeholder icon, actually I want a sleep icon
                    contentDescription = null,
                    tint = statusColor,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text("${record.duration} Jam Tidur", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("${record.bedtime} - ${record.wakeTime}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row {
                    repeat(record.quality) {
                        Text("⭐", fontSize = 12.sp)
                    }
                }
            }
            IconButton(
                onClick = onDelete,
                colors = IconButtonDefaults.iconButtonColors(contentColor = MaterialTheme.colorScheme.error.copy(alpha = 0.5f))
            ) {
                Icon(Icons.Default.Delete, contentDescription = null)
            }
        }
    }
}
