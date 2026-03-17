package com.example.internshiptracker.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
fun ApplicationsListScreen(
    viewModel: InternshipViewModel,
    onNavigateToDetail: (Long) -> Unit,
    onNavigateToAdd: () -> Unit
) {
    val applications by viewModel.allApplications.collectAsState()
    val isDarkTheme by viewModel.isDarkTheme.collectAsState()

    val darkNavyBg = Color(0xFF0F172A)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Applications", color = if (isDarkTheme) Color.White else Color.Unspecified) },
                actions = {
                    IconButton(onClick = { viewModel.toggleTheme() }) {
                        Icon(
                            imageVector = if (isDarkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                            contentDescription = "Toggle Theme",
                            tint = if (isDarkTheme) Color.White else Color.Unspecified
                        )
                    }
                },
                colors = if (isDarkTheme) TopAppBarDefaults.topAppBarColors(containerColor = darkNavyBg) else TopAppBarDefaults.topAppBarColors()
            )
        },
        containerColor = if (isDarkTheme) darkNavyBg else MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavigateToAdd,
                containerColor = if (isDarkTheme) Color(0xFF8B5CF6) else MaterialTheme.colorScheme.primaryContainer,
                contentColor = if (isDarkTheme) Color.White else MaterialTheme.colorScheme.onPrimaryContainer
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Application")
            }
        }
    ) { padding ->
        if (applications.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text(
                    "No applications yet. Add your first one!",
                    color = if (isDarkTheme) Color.Gray else Color.Unspecified
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(applications) { appWithCompany ->
                    ApplicationItem(
                        appWithCompany = appWithCompany,
                        isDarkTheme = isDarkTheme,
                        onClick = { onNavigateToDetail(appWithCompany.application.applicationId) },
                        onDelete = { viewModel.deleteApplication(appWithCompany.application) }
                    )
                }
            }
        }
    }
}

@Composable
fun ApplicationItem(
    appWithCompany: ApplicationWithCompany,
    isDarkTheme: Boolean,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val dateFormatter = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
    val cardBg = if (isDarkTheme) Color(0xFF1E293B) else MaterialTheme.colorScheme.surface
    val textColor = if (isDarkTheme) Color.White else MaterialTheme.colorScheme.onSurface
    val mutedTextColor = if (isDarkTheme) Color(0xFF94A3B8) else Color.Gray

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isDarkTheme) 0.dp else 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Avatar
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(
                            brush = Brush.linearGradient(
                                colors = listOf(Color(0xFF8B5CF6), Color(0xFFC084FC))
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = appWithCompany.company.companyName.take(1).uppercase(),
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                // Info
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = appWithCompany.company.companyName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = textColor
                    )
                    Text(
                        text = appWithCompany.company.role,
                        style = MaterialTheme.typography.bodyMedium,
                        color = mutedTextColor
                    )
                }

                // Status Badge
                StatusBadge(appWithCompany.application.status)
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Inline Tags
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.CalendarMonth,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp),
                    tint = mutedTextColor
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = dateFormatter.format(Date(appWithCompany.application.appliedDate)),
                    fontSize = 12.sp,
                    color = mutedTextColor
                )
                Spacer(modifier = Modifier.width(16.dp))
                Icon(
                    Icons.Default.LocationOn,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp),
                    tint = mutedTextColor
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = appWithCompany.company.location,
                    fontSize = 12.sp,
                    color = mutedTextColor
                )
            }

            // Follow-up & Delete
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    appWithCompany.application.followUpDate?.let { date ->
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.Notifications,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp),
                                tint = Color(0xFFF97316)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Follow up: ${dateFormatter.format(Date(date))}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFF97316)
                            )
                        }
                    }
                }

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "Delete",
                        modifier = Modifier.size(20.dp),
                        tint = Color(0xFFEF4444)
                    )
                }
            }
        }
    }
}

@Composable
fun StatusBadge(status: String) {
    val (bgColor, contentColor) = when (status) {
        "Applied" -> Color(0xFFEDE9FE) to Color(0xFF7C3AED)
        "Interview" -> Color(0xFFFEF9C3) to Color(0xFFA16207)
        "Rejected" -> Color(0xFFFEE2E2) to Color(0xFFDC2626)
        "Selected" -> Color(0xFFDCFCE7) to Color(0xFF16A34A)
        else -> Color(0xFFF1F5F9) to Color(0xFF475569)
    }
    Surface(
        color = bgColor,
        contentColor = contentColor,
        shape = RoundedCornerShape(12.dp)
    ) {
        Text(
            text = status,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold
        )
    }
}
