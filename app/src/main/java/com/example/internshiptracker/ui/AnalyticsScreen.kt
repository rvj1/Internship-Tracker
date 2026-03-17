package com.example.internshiptracker.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.internshiptracker.data.ApplicationWithCompany
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalyticsScreen(
    viewModel: InternshipViewModel,
    onNavigateBack: () -> Unit
) {
    val totalCount by viewModel.totalApplicationsCount.collectAsState()
    val interviewCount by viewModel.interviewsCount.collectAsState()
    val rejectionCount by viewModel.rejectionsCount.collectAsState()
    val selectionCount by viewModel.selectionsCount.collectAsState()
    val allApplications by viewModel.allApplications.collectAsState()
    val isDarkTheme by viewModel.isDarkTheme.collectAsState()

    val darkNavy = Color(0xFF0F172A)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Search Analytics", color = if (isDarkTheme) Color.White else Color.Unspecified) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack, 
                            contentDescription = "Back",
                            tint = if (isDarkTheme) Color.White else Color.Unspecified
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.toggleTheme() }) {
                        Icon(
                            imageVector = if (isDarkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                            contentDescription = "Toggle Theme",
                            tint = if (isDarkTheme) Color.White else Color.Unspecified
                        )
                    }
                },
                colors = if (isDarkTheme) TopAppBarDefaults.topAppBarColors(containerColor = darkNavy) else TopAppBarDefaults.topAppBarColors()
            )
        },
        containerColor = if (isDarkTheme) darkNavy else MaterialTheme.colorScheme.background
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(
                    "Search Progress", 
                    style = MaterialTheme.typography.headlineMedium,
                    color = if (isDarkTheme) Color.White else Color.Unspecified
                )
            }
            
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        StatGridCard(
                            label = "TOTAL",
                            value = totalCount.toString(),
                            emoji = "📝",
                            backgroundColor = Color(0xFFEDE9FE),
                            contentColor = Color(0xFF6D28D9),
                            modifier = Modifier.weight(1f)
                        )
                        StatGridCard(
                            label = "INTERVIEWS",
                            value = interviewCount.toString(),
                            emoji = "🤝",
                            backgroundColor = Color(0xFFFEF9C3),
                            contentColor = Color(0xFFA16207),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        StatGridCard(
                            label = "SELECTED",
                            value = selectionCount.toString(),
                            emoji = "🎉",
                            backgroundColor = Color(0xFFDCFCE7),
                            contentColor = Color(0xFF15803D),
                            modifier = Modifier.weight(1f)
                        )
                        StatGridCard(
                            label = "REJECTED",
                            value = rejectionCount.toString(),
                            emoji = "❌",
                            backgroundColor = Color(0xFFFEE2E2),
                            contentColor = Color(0xFFB91C1C),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            item {
                MonthlyBarChartCard(isDarkTheme, allApplications)
            }

            item {
                val interviewRate = if (totalCount > 0) (interviewCount.toFloat() / totalCount) else 0f
                val selectionRate = if (totalCount > 0) (selectionCount.toFloat() / totalCount) else 0f
                val rejectionRate = if (totalCount > 0) (rejectionCount.toFloat() / totalCount) else 0f

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isDarkTheme) Color(0xFF1E293B) else Color(0xFFF8FAFC)
                    ),
                    shape = RoundedCornerShape(24.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        ProgressRow(
                            label = "Applied → Interview",
                            percentage = (interviewRate * 100).toInt(),
                            color = Color(0xFF8B5CF6) // Purple
                        )
                        ProgressRow(
                            label = "Applied → Selected",
                            percentage = (selectionRate * 100).toInt(),
                            color = Color(0xFF10B981) // Green
                        )
                        ProgressRow(
                            label = "Rejection Rate",
                            percentage = (rejectionRate * 100).toInt(),
                            color = Color(0xFFEF4444) // Red
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MonthlyBarChartCard(isDarkTheme: Boolean, applications: List<ApplicationWithCompany>) {
    val monthlyData = remember(applications) {
        val calendar = Calendar.getInstance()
        val currentMonth = calendar.get(Calendar.MONTH)
        val currentYear = calendar.get(Calendar.YEAR)
        
        val last6Months = (0..5).reversed().map { i ->
            val cal = Calendar.getInstance()
            cal.add(Calendar.MONTH, -i)
            val monthName = SimpleDateFormat("MMM", Locale.getDefault()).format(cal.time)
            val key = "${cal.get(Calendar.YEAR)}-${cal.get(Calendar.MONTH)}"
            monthName to key
        }

        last6Months.map { (name, key) ->
            val count = applications.count { app ->
                calendar.timeInMillis = app.application.appliedDate
                val appKey = "${calendar.get(Calendar.YEAR)}-${calendar.get(Calendar.MONTH)}"
                appKey == key
            }
            name to count
        }
    }

    val maxValue = monthlyData.maxOf { it.second }.coerceAtLeast(1)

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (isDarkTheme) Color(0xFF1E293B) else Color(0xFFF8FAFC)
        ),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Applications per Month",
                style = MaterialTheme.typography.titleMedium,
                color = if (isDarkTheme) Color.White else Color.Black,
                fontWeight = FontWeight.Bold
            )
            
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                monthlyData.forEach { (month, count) ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = count.toString(),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isDarkTheme) Color.White else Color.Black
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.6f)
                                .fillMaxHeight(if (maxValue > 0) count.toFloat() / maxValue else 0f)
                                .background(
                                    brush = Brush.verticalGradient(
                                        colors = listOf(Color(0xFF8B5CF6), Color(0xFFC084FC))
                                    ),
                                    shape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp)
                                )
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = month,
                            fontSize = 10.sp,
                            color = Color.Gray,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ProgressRow(label: String, percentage: Int, color: Color) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Gray,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = "$percentage%",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
                color = color
            )
        }
        LinearProgressIndicator(
            progress = { percentage.toFloat() / 100f },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp),
            color = color,
            trackColor = Color.DarkGray.copy(alpha = 0.2f),
            strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
        )
    }
}

@Composable
fun StatGridCard(
    label: String,
    value: String,
    emoji: String,
    backgroundColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.aspectRatio(1f),
        color = backgroundColor,
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(text = emoji, fontSize = 24.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                fontSize = 32.sp,
                fontWeight = FontWeight.ExtraBold,
                color = contentColor
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = contentColor.copy(alpha = 0.7f)
            )
        }
    }
}
