package com.rohan.expensetracker.ui.screens.home

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.rohan.expensetracker.domain.model.Expense
import com.rohan.expensetracker.ui.components.ExpenseCard
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onAddExpenseClick: () -> Unit,
    onExpenseClick: (Long) -> Unit,
    onViewAllExpensesClick: () -> Unit,
    onScanBarcodeClick: () -> Unit = {},
    onGoalsClick: () -> Unit = {},
    onSubscriptionsClick: () -> Unit = {},
    onBillSplitterClick: () -> Unit = {},
    onUpcomingClick: () -> Unit = {},
    onNetWorthClick: () -> Unit = {},
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    
    // Wire budget exceeded notification
    LaunchedEffect(Unit) {
        viewModel.budgetExceededCallback = { periodLabel, budget ->
            com.rohan.expensetracker.notification.BudgetNotificationHelper
                .showBudgetExceededNotification(context, periodLabel, budget, uiState.currency)
        }
    }
    
    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddExpenseClick,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Expense")
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Header
            item {
                GreetingHeader(streak = uiState.streak)
            }
            
            // Spending Summary
            item {
                SpendingSummarySection(
                    todaySpent = uiState.totalSpentToday,
                    weekSpent = uiState.totalSpentThisWeek,
                    monthSpent = uiState.totalSpentThisMonth,
                    currency = uiState.currency
                )
            }
            
            // Budget Progress
            if (uiState.dailyBudget != null || uiState.monthlyBudget != null || uiState.weeklyBudget != null) {
                item {
                    BudgetProgressSection(
                        dailyBudget = uiState.dailyBudget,
                        monthlyBudget = uiState.monthlyBudget,
                        weeklyBudget = uiState.weeklyBudget,
                        currency = uiState.currency
                    )
                }
            }
            
            // Insights
            if (uiState.insights.isNotEmpty()) {
                item {
                    InsightsSection(insights = uiState.insights)
                }
            }
            
            // Quick Actions
            item {
                QuickActionsGrid(
                    onGoalsClick = onGoalsClick,
                    onSubscriptionsClick = onSubscriptionsClick,
                    onBillSplitterClick = onBillSplitterClick,
                    onUpcomingClick = onUpcomingClick,
                    onNetWorthClick = onNetWorthClick,
                    onScanClick = onScanBarcodeClick
                )
            }
            
            
            
            // Recent Expenses Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Recent",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    TextButton(onClick = onViewAllExpensesClick) {
                        Text("View All")
                        Spacer(Modifier.width(4.dp))
                        Icon(
                            Icons.Default.KeyboardArrowRight,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
            
            // Recent Expenses List
            if (uiState.recentExpenses.isEmpty() && !uiState.isLoading) {
                item {
                    EmptyExpensesCard(onAddClick = onAddExpenseClick)
                }
            } else {
                items(uiState.recentExpenses) { expense ->
                    ExpenseCard(
                        expense = expense,
                        currency = uiState.currency,
                        onClick = { onExpenseClick(expense.id) }
                    )
                }
            }
        }
    }
}

// ─── Greeting ──────────────────────────────────────────────

@Composable
private fun GreetingHeader(streak: Int) {
    val greeting = remember {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        when {
            hour < 12 -> "Good Morning"
            hour < 17 -> "Good Afternoon"
            else -> "Good Evening"
        }
    }
    val today = remember {
        SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()).format(Date())
    }
    
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = greeting,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = today,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        
        if (streak > 0) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.tertiaryContainer
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        Icons.Default.LocalFireDepartment,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "$streak",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                }
            }
        }
    }
}

// ─── Spending Summary ──────────────────────────────────────

@Composable
private fun SpendingSummarySection(
    todaySpent: Double,
    weekSpent: Double,
    monthSpent: Double,
    currency: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Main card — month total
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
            ) {
                Text(
                    text = "This Month",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "$currency${String.format("%,.2f", monthSpent)}",
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
        
        // Today + Week row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SpendingCard(
                modifier = Modifier.weight(1f),
                label = "Today",
                amount = todaySpent,
                currency = currency
            )
            SpendingCard(
                modifier = Modifier.weight(1f),
                label = "This Week",
                amount = weekSpent,
                currency = currency
            )
        }
    }
}

@Composable
private fun SpendingCard(
    modifier: Modifier = Modifier,
    label: String,
    amount: Double,
    currency: String
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "$currency${String.format("%,.2f", amount)}",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

// ─── Budget Progress ───────────────────────────────────────

@Composable
private fun BudgetProgressSection(
    dailyBudget: com.rohan.expensetracker.domain.model.Budget?,
    monthlyBudget: com.rohan.expensetracker.domain.model.Budget?,
    weeklyBudget: com.rohan.expensetracker.domain.model.Budget?,
    currency: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Budgets",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            
            dailyBudget?.let { budget ->
                BudgetProgressBar(
                    label = "Daily",
                    spent = budget.spent,
                    limit = budget.limit,
                    currency = currency,
                    isExceeded = budget.isExceeded
                )
            }
            weeklyBudget?.let { budget ->
                BudgetProgressBar(
                    label = "Weekly",
                    spent = budget.spent,
                    limit = budget.limit,
                    currency = currency,
                    isExceeded = budget.isExceeded
                )
            }
            monthlyBudget?.let { budget ->
                BudgetProgressBar(
                    label = "Monthly",
                    spent = budget.spent,
                    limit = budget.limit,
                    currency = currency,
                    isExceeded = budget.isExceeded
                )
            }
        }
    }
}

@Composable
private fun BudgetProgressBar(
    label: String,
    spent: Double,
    limit: Double,
    currency: String,
    isExceeded: Boolean
) {
    val rawProgress = (spent / limit).coerceIn(0.0, 1.0).toFloat()
    val animatedProgress by animateFloatAsState(
        targetValue = rawProgress,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = 50f),
        label = "budgetProgress"
    )
    
    val barColor = if (isExceeded) MaterialTheme.colorScheme.error
        else MaterialTheme.colorScheme.primary
    
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = "$currency${String.format("%,.0f", spent)} / $currency${String.format("%,.0f", limit)}",
                style = MaterialTheme.typography.labelSmall,
                color = if (isExceeded) MaterialTheme.colorScheme.error 
                    else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        LinearProgressIndicator(
            progress = { animatedProgress },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = barColor,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )
        if (isExceeded) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Over by $currency${String.format("%,.0f", spent - limit)}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}

// ─── Insights ──────────────────────────────────────────────

@Composable
private fun InsightsSection(insights: List<SpendingInsight>) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "Insights",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(insights) { insight ->
                InsightChip(insight = insight)
            }
        }
    }
}

@Composable
private fun InsightChip(insight: SpendingInsight) {
    val (bgColor, icon) = when (insight.type) {
        InsightType.POSITIVE -> Pair(
            Color(0xFF4CAF50),
            Icons.AutoMirrored.Filled.TrendingDown
        )
        InsightType.NEGATIVE, InsightType.WARNING -> Pair(
            Color(0xFFFF5722),
            Icons.AutoMirrored.Filled.TrendingUp
        )
        InsightType.NEUTRAL -> Pair(
            MaterialTheme.colorScheme.primary,
            Icons.Default.Lightbulb
        )
    }
    
    Card(
        modifier = Modifier.width(220.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = bgColor.copy(alpha = 0.12f),
                    modifier = Modifier.size(28.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(icon, contentDescription = null, tint = bgColor, modifier = Modifier.size(16.dp))
                    }
                }
                Text(
                    text = insight.title,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = insight.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 16.sp
            )
        }
    }
}

// ─── Quick Actions ─────────────────────────────────────────

@Composable
private fun QuickActionsGrid(
    onGoalsClick: () -> Unit,
    onSubscriptionsClick: () -> Unit,
    onBillSplitterClick: () -> Unit,
    onUpcomingClick: () -> Unit,
    onNetWorthClick: () -> Unit,
    onScanClick: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "Quick Actions",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ActionTile(Icons.Default.Flag, "Goals", onGoalsClick, Modifier.weight(1f))
            ActionTile(Icons.Default.Repeat, "Recurring", onSubscriptionsClick, Modifier.weight(1f))
            ActionTile(Icons.Default.Groups, "Split", onBillSplitterClick, Modifier.weight(1f))
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ActionTile(Icons.Default.CalendarMonth, "Upcoming", onUpcomingClick, Modifier.weight(1f))
            ActionTile(Icons.Default.AccountBalance, "Overview", onNetWorthClick, Modifier.weight(1f))
            ActionTile(Icons.Default.QrCodeScanner, "Scan", onScanClick, Modifier.weight(1f))
        }
    }
}

@Composable
private fun ActionTile(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                icon,
                contentDescription = label,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp)
            )
            Spacer(Modifier.height(6.dp))
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

// ─── Section Card Wrapper ──────────────────────────────────

@Composable
private fun SectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 12.dp)
            )
            content()
        }
    }
}

// ─── Empty State ───────────────────────────────────────────

@Composable
private fun EmptyExpensesCard(onAddClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                Icons.Default.ReceiptLong,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(48.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "No expenses yet",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Tap + to add your first expense",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
