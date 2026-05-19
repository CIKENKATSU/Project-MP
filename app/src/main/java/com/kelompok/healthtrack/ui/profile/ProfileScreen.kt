package com.kelompok.healthtrack.ui.profile

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kelompok.healthtrack.data.model.UserProfile
import com.kelompok.healthtrack.viewmodel.DashboardViewModel
import com.kelompok.healthtrack.ui.theme.*

@Composable
fun ProfileScreen(
    user: UserProfile, 
    onLogout: () -> Unit,
    viewModel: DashboardViewModel
) {
    val activities by viewModel.activities.collectAsState()
    val caloriesIn by viewModel.totalCaloriesIn.collectAsState()
    val sleepList by viewModel.sleepList.collectAsState()
    
    val avgSleep = if(sleepList.isEmpty()) 0f else sleepList.map { it.duration }.average().toFloat()

    val gradient = Brush.verticalGradient(listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.primaryContainer))
    val bmi = if(user.height != null && user.weight != null && user.height > 0) 
        user.weight / ((user.height/100) * (user.height/100)) else 0f

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Header with gradient
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp)
                    .background(gradient),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Surface(
                        modifier = Modifier.size(110.dp),
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.2f),
                        border = BorderStroke(2.dp, Color.White.copy(alpha = 0.5f))
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                user.name.take(1).uppercase(),
                                style = MaterialTheme.typography.headlineLarge,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    Text(
                        user.name,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        user.email,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                    )
                }
            }
        }

        // Overlapping Statistics Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .offset(y = (-40).dp),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    modifier = Modifier.padding(24.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    StatBox("Aktivitas", "${activities.size}", Modifier.weight(1f))
                    VerticalDivider(modifier = Modifier.height(40.dp).padding(horizontal = 12.dp))
                    StatBox("Kalori", "$caloriesIn", Modifier.weight(1f))
                    VerticalDivider(modifier = Modifier.height(40.dp).padding(horizontal = 12.dp))
                    StatBox("Tidur", "${"%.1f".format(avgSleep)}j", Modifier.weight(1f))
                }
            }
        }

        // Settings / Data Sections
        item {
            Column(Modifier.padding(horizontal = 24.dp)) {
                Text(
                    "Informasi Personal",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                
                ProfileItemCard("Usia", "${user.age ?: "-"} Tahun")
                ProfileItemCard("Tinggi Badan", "${user.height ?: "-"} cm")
                ProfileItemCard("Berat Badan", "${user.weight ?: "-"} kg")
                ProfileItemCard("Target Kesehatan", user.goal ?: "-")
                
                Spacer(Modifier.height(24.dp))
                
                Text(
                    "Status Kesehatan",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                
                val bmiCategory = when {
                    bmi < 18.5 -> "Kurus"
                    bmi < 25.0 -> "Ideal"
                    bmi < 30.0 -> "Gemuk"
                    else -> "Obesitas"
                }
                val bmiColor = when {
                    bmi < 18.5 -> MaterialTheme.colorScheme.tertiary
                    bmi < 25.0 -> MaterialTheme.colorScheme.primary
                    bmi < 30.0 -> MaterialTheme.colorScheme.errorContainer
                    else -> MaterialTheme.colorScheme.error
                }
                
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = bmiColor.copy(alpha = 0.1f))
                ) {
                    Row(
                        modifier = Modifier.padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text("Indeks Massa Tubuh (BMI)", style = MaterialTheme.typography.labelMedium, color = bmiColor)
                            Text("${"%.1f".format(bmi)} ($bmiCategory)", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = bmiColor)
                        }
                    }
                }
            }
        }

        // Logout Button
        item {
            Spacer(Modifier.height(40.dp))
            Button(
                onClick = onLogout,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .height(60.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error.copy(alpha = 0.1f), contentColor = MaterialTheme.colorScheme.error),
                shape = RoundedCornerShape(20.dp),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Logout,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(12.dp))
                Text(
                    "Keluar dari Akun",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.height(40.dp))
        }

        item {
            WatermarkSection()
        }
    }
}

@Composable
fun WatermarkSection() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Divider(
            modifier = Modifier.width(40.dp).padding(bottom = 16.dp),
            thickness = 2.dp,
            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
        )
        Text(
            text = "Dikembangkan oleh Kelompok:",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
            fontWeight = FontWeight.Medium
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "Fikri • Risky Dwi • Rifki Nafis",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )
        Text(
            text = "HealthTrack v1.0",
            style = MaterialTheme.typography.labelSmall,
            fontSize = 10.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}

@Composable
fun StatBox(label: String, value: String, modifier: Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun ProfileItemCard(label: String, value: String) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}
