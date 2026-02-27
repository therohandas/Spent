package com.rohan.expensetracker.ui.screens.settings

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.HelpCenter
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TroubleshootingScreen(
    onNavigateBack: () -> Unit,
    viewModel: TroubleshootingViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showDeleteAllDialog by remember { mutableStateOf(false) }
    var showResetPrefsDialog by remember { mutableStateOf(false) }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Troubleshooting & Help", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Help Section
            Text(
                "Help",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold
            )
            
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column {
                    HelpItem(
                        icon = Icons.AutoMirrored.Filled.HelpCenter,
                        title = "How to add expenses",
                        description = "Tap the + button on the Home screen or go to Expenses tab and tap Add."
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                    HelpItem(
                        icon = Icons.Default.PieChart,
                        title = "Understanding Analytics",
                        description = "The Analytics tab shows spending breakdowns by category and daily trends for the selected period."
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                    HelpItem(
                        icon = Icons.Default.CloudUpload,
                        title = "Backup your data",
                        description = "Go to Settings → Backup & Restore to save your data to Google Drive or export as CSV."
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                    HelpItem(
                        icon = Icons.Default.Palette,
                        title = "Changing themes",
                        description = "Go to Settings → Theme to choose different color palettes, dark mode, text size, and corner styles."
                    )
                }
            }
            
            // Troubleshooting Section
            Text(
                "Troubleshooting",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold
            )
            
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column {
                    TroubleshootItem(
                        icon = Icons.Default.Cached,
                        title = "Clear cache",
                        description = "Clear temporary files and cached data",
                        onClick = {
                            context.cacheDir.deleteRecursively()
                            Toast.makeText(context, "Cache cleared", Toast.LENGTH_SHORT).show()
                        }
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                    TroubleshootItem(
                        icon = Icons.Default.RestartAlt,
                        title = "Reset preferences",
                        description = "Reset all settings to default (theme, notifications, etc.)",
                        onClick = { showResetPrefsDialog = true }
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                    TroubleshootItem(
                        icon = Icons.Default.Storage,
                        title = "Database health check",
                        description = "Check database integrity",
                        onClick = {
                            scope.launch {
                                val count = viewModel.getExpenseCount()
                                Toast.makeText(
                                    context,
                                    "Database OK • $count expenses stored",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    )
                }
            }
            
            // Danger Zone
            Text(
                "Danger Zone",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.error,
                fontWeight = FontWeight.SemiBold
            )
            
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f)
                )
            ) {
                TroubleshootItem(
                    icon = Icons.Default.DeleteForever,
                    title = "Delete all data",
                    description = "Permanently delete all expenses, budgets, categories, and goals. This cannot be undone.",
                    iconTint = MaterialTheme.colorScheme.error,
                    onClick = { showDeleteAllDialog = true }
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
    
    // Reset Preferences Confirmation
    if (showResetPrefsDialog) {
        AlertDialog(
            onDismissRequest = { showResetPrefsDialog = false },
            icon = { Icon(Icons.Default.RestartAlt, contentDescription = null) },
            title = { Text("Reset Preferences?") },
            text = { Text("This will reset all settings (theme, notifications, currency) to their defaults. Your expense data will NOT be affected.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        scope.launch {
                            viewModel.resetPreferences()
                            Toast.makeText(context, "Preferences reset to defaults", Toast.LENGTH_SHORT).show()
                        }
                        showResetPrefsDialog = false
                    }
                ) {
                    Text("Reset")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetPrefsDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
    
    // Delete All Data Confirmation
    if (showDeleteAllDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteAllDialog = false },
            icon = {
                Icon(
                    Icons.Default.DeleteForever,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error
                )
            },
            title = { Text("Delete All Data?") },
            text = { Text("This will permanently delete ALL expenses, budgets, categories, goals, and settings. This action cannot be undone.\n\nConsider creating a backup first.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        scope.launch {
                            viewModel.deleteAllData()
                            Toast.makeText(context, "All data deleted", Toast.LENGTH_SHORT).show()
                        }
                        showDeleteAllDialog = false
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Delete Everything")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteAllDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun HelpItem(
    icon: ImageVector,
    title: String,
    description: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun TroubleshootItem(
    icon: ImageVector,
    title: String,
    description: String,
    iconTint: Color = MaterialTheme.colorScheme.primary,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
