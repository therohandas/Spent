package com.rohan.expensetracker.ui.screens.upcoming

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpcomingScreen(
    onNavigateBack: () -> Unit,
    viewModel: UpcomingViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Upcoming Transactions", fontWeight = FontWeight.Bold)
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        if (uiState.isLoading) {
            Box(
                modifier = Modifier.fillMaxSize().padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else if (uiState.upcomingItems.isEmpty() && uiState.overdueItems.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        modifier = Modifier.size(80.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Default.EventNote,
                                contentDescription = null,
                                modifier = Modifier.size(36.dp),
                                tint = MaterialTheme.colorScheme.tertiary
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(20.dp))
                    Text(
                        "No Upcoming Transactions",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Mark expenses as recurring\nto see them here",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(vertical = 16.dp)
            ) {
                // Overdue section
                if (uiState.overdueItems.isNotEmpty()) {
                    item {
                        SectionHeader(
                            title = "Overdue",
                            count = uiState.overdueItems.size,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                    items(uiState.overdueItems, key = { it.id }) { item ->
                        UpcomingCard(
                            item = item,
                            currency = uiState.currency,
                            onMarkPaid = { viewModel.markAsPaid(item.id) }
                        )
                    }
                }

                // Upcoming section
                if (uiState.upcomingItems.isNotEmpty()) {
                    item {
                        SectionHeader(
                            title = "Coming Up",
                            count = uiState.upcomingItems.size,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    items(uiState.upcomingItems, key = { it.id }) { item ->
                        UpcomingCard(
                            item = item,
                            currency = uiState.currency,
                            onMarkPaid = { viewModel.markAsPaid(item.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String, count: Int, color: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(vertical = 4.dp)
    ) {
        Text(
            title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = color
        )
        Spacer(modifier = Modifier.width(8.dp))
        Surface(
            shape = CircleShape,
            color = color.copy(alpha = 0.15f),
            modifier = Modifier.size(24.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    "$count",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = color
                )
            }
        }
    }
}

@Composable
private fun UpcomingCard(
    item: UpcomingItem,
    currency: String,
    onMarkPaid: () -> Unit
) {
    val dateFormat = remember { SimpleDateFormat("d MMM", Locale.getDefault()) }
    val daysUntil = remember(item.nextDueDate) {
        val diff = item.nextDueDate - System.currentTimeMillis()
        TimeUnit.MILLISECONDS.toDays(diff)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (item.isOverdue)
                MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f)
            else
                MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Frequency icon
            Surface(
                shape = CircleShape,
                color = if (item.isOverdue)
                    MaterialTheme.colorScheme.error.copy(alpha = 0.15f)
                else
                    MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        when (item.frequency) {
                            "DAILY" -> Icons.Default.Today
                            "WEEKLY" -> Icons.Default.DateRange
                            "MONTHLY" -> Icons.Default.CalendarMonth
                            "YEARLY" -> Icons.Default.Event
                            else -> Icons.Default.Repeat
                        },
                        contentDescription = null,
                        tint = if (item.isOverdue) MaterialTheme.colorScheme.error
                        else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Details
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    item.title,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    buildString {
                        append(dateFormat.format(Date(item.nextDueDate)))
                        if (item.isOverdue) {
                            append(" • ${-daysUntil}d overdue")
                        } else if (daysUntil == 0L) {
                            append(" • Today")
                        } else if (daysUntil == 1L) {
                            append(" • Tomorrow")
                        } else {
                            append(" • in ${daysUntil}d")
                        }
                        append(" • ${item.frequency.lowercase().replaceFirstChar { it.uppercase() }}")
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = if (item.isOverdue) MaterialTheme.colorScheme.error
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Amount + action
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    "$currency${String.format("%.0f", item.amount)}",
                    fontWeight = FontWeight.Bold,
                    color = if (item.isOverdue) MaterialTheme.colorScheme.error
                    else MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                FilledTonalButton(
                    onClick = onMarkPaid,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                    modifier = Modifier.height(28.dp),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Paid", fontSize = 11.sp)
                }
            }
        }
    }
}
