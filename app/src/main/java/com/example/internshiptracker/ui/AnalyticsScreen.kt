package com.example.internshiptracker.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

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
    val monthCount by viewModel.applicationsThisMonthCount.collectAsState()
    val isDarkTheme by viewModel.isDarkTheme.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Search Analytics") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.toggleTheme() }) {
                        Icon(
                            imageVector = if (isDarkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                            contentDescription = "Toggle Theme"
                        )
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text("Search Progress", style = MaterialTheme.typography.headlineMedium)
            }
            
            item {
                AnalyticsItem("Total Applications", totalCount)
            }
            item {
                AnalyticsItem("Interviews Scheduled", interviewCount)
            }
            item {
                AnalyticsItem("Applications Rejected", rejectionCount)
            }
            item {
                AnalyticsItem("Offers/Selections", selectionCount)
            }
            item {
                AnalyticsItem("Applied This Month", monthCount)
            }

            item {
                Spacer(modifier = Modifier.height(16.dp))
                val conversionRate = if (totalCount > 0) (interviewCount.toFloat() / totalCount * 100) else 0f
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Success Metrics", fontWeight = FontWeight.Bold)
                        Text("Interview Rate: ${"%.1f".format(conversionRate)}%")
                    }
                }
            }
        }
    }
}

@Composable
fun AnalyticsItem(label: String, value: Int) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label)
            Text(value.toString(), fontWeight = FontWeight.Bold)
        }
    }
}
