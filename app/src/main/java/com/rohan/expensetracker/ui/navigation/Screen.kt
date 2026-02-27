package com.rohan.expensetracker.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Receipt
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(
    val route: String,
    val title: String,
    val selectedIcon: ImageVector? = null,
    val unselectedIcon: ImageVector? = null
) {
    // Bottom Nav Destinations
    object Home : Screen(
        route = "home",
        title = "Home",
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home
    )
    
    object Expenses : Screen(
        route = "expenses",
        title = "Expenses",
        selectedIcon = Icons.Filled.Receipt,
        unselectedIcon = Icons.Outlined.Receipt
    )
    
    object Analytics : Screen(
        route = "analytics",
        title = "Analytics",
        selectedIcon = Icons.Filled.Analytics,
        unselectedIcon = Icons.Outlined.Analytics
    )
    
    object Settings : Screen(
        route = "settings",
        title = "Settings",
        selectedIcon = Icons.Filled.Settings,
        unselectedIcon = Icons.Outlined.Settings
    )
    
    // Other Destinations
    object Welcome : Screen(route = "welcome", title = "Welcome")
    object ThemeSelection : Screen(route = "theme_selection", title = "Choose Theme")
    object AddExpense : Screen(route = "add_expense", title = "Add Expense")
    object EditExpense : Screen(route = "edit_expense/{expenseId}", title = "Edit Expense") {
        fun createRoute(expenseId: Long) = "edit_expense/$expenseId"
    }
    object ManageCategories : Screen(route = "manage_categories", title = "Categories")
    object ManageBudgets : Screen(route = "manage_budgets", title = "Budgets")
    object Backup : Screen(route = "backup", title = "Backup")
    object NotificationSettings : Screen(route = "notification_settings", title = "Notifications")
    object CloudSync : Screen(route = "cloud_sync", title = "Cloud Sync")
    object ThemeSettings : Screen(route = "theme_settings", title = "Appearance")
    object NotificationPermission : Screen(route = "notification_permission", title = "Notifications")
    object BarcodeScanner : Screen(route = "barcode_scanner", title = "Scan Barcode")
    object Goals : Screen(route = "goals", title = "Goals")
    object AddGoal : Screen(route = "add_goal", title = "Add Goal")
    object EditGoal : Screen(route = "edit_goal/{goalId}", title = "Edit Goal") {
        fun createRoute(goalId: Long) = "edit_goal/$goalId"
    }
    object Subscriptions : Screen(route = "subscriptions", title = "Subscriptions")
    object BillSplitter : Screen(route = "bill_splitter", title = "Bill Splitter")
    object UpcomingTransactions : Screen(route = "upcoming_transactions", title = "Upcoming")
    object NetWorth : Screen(route = "net_worth", title = "Net Worth")
    object Troubleshooting : Screen(route = "troubleshooting", title = "Troubleshooting")
    
    companion object {
        val bottomNavItems = listOf(Home, Expenses, Analytics, Settings)
    }
}
