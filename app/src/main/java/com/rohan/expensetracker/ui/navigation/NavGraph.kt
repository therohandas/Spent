package com.rohan.expensetracker.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.rohan.expensetracker.ui.screens.analytics.AnalyticsScreen
import com.rohan.expensetracker.ui.screens.billsplitter.BillSplitterScreen
import com.rohan.expensetracker.ui.screens.expense.AddEditExpenseScreen
import com.rohan.expensetracker.ui.screens.expense.ExpensesScreen
import com.rohan.expensetracker.ui.screens.goals.GoalsScreen
import com.rohan.expensetracker.ui.screens.home.HomeScreen
import com.rohan.expensetracker.ui.screens.networth.NetWorthScreen
import com.rohan.expensetracker.ui.screens.onboarding.NotificationPermissionScreen
import com.rohan.expensetracker.ui.screens.onboarding.ThemeSelectionScreen
import com.rohan.expensetracker.ui.screens.scanner.BarcodeScannerScreen
import com.rohan.expensetracker.ui.screens.settings.BackupScreen
import com.rohan.expensetracker.ui.screens.settings.ManageBudgetsScreen
import com.rohan.expensetracker.ui.screens.settings.ManageCategoriesScreen
import com.rohan.expensetracker.ui.screens.settings.NotificationSettingsScreen
import com.rohan.expensetracker.ui.screens.settings.SettingsScreen
import com.rohan.expensetracker.ui.screens.settings.ThemeSettingsScreen
import com.rohan.expensetracker.ui.screens.settings.TroubleshootingScreen
import com.rohan.expensetracker.ui.screens.subscriptions.SubscriptionsScreen
import com.rohan.expensetracker.ui.screens.upcoming.UpcomingScreen
import com.rohan.expensetracker.ui.screens.onboarding.WelcomeScreen

@Composable
fun NavGraph(
    navController: NavHostController,
    startDestination: String,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        // Welcome (Onboarding intro)
        composable(Screen.Welcome.route) {
            WelcomeScreen(
                onContinue = {
                    navController.navigate(Screen.ThemeSelection.route) {
                        popUpTo(Screen.Welcome.route) { inclusive = true }
                    }
                }
            )
        }
        
        // Theme Selection (Onboarding)
        composable(Screen.ThemeSelection.route) {
            ThemeSelectionScreen(
                onThemeSelected = {
                    navController.navigate(Screen.NotificationPermission.route) {
                        popUpTo(Screen.ThemeSelection.route) { inclusive = true }
                    }
                }
            )
        }
        
        // Notification Permission (Onboarding — after theme)
        composable(Screen.NotificationPermission.route) {
            NotificationPermissionScreen(
                onContinue = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.NotificationPermission.route) { inclusive = true }
                    }
                }
            )
        }
        
        // Home
        composable(Screen.Home.route) {
            HomeScreen(
                onAddExpenseClick = {
                    navController.navigate(Screen.AddExpense.route)
                },
                onExpenseClick = { expenseId ->
                    navController.navigate(Screen.EditExpense.createRoute(expenseId))
                },
                onViewAllExpensesClick = {
                    navController.navigate(Screen.Expenses.route)
                },
                onScanBarcodeClick = {
                    navController.navigate(Screen.BarcodeScanner.route)
                },
                onGoalsClick = {
                    navController.navigate(Screen.Goals.route)
                },
                onSubscriptionsClick = {
                    navController.navigate(Screen.Subscriptions.route)
                },
                onBillSplitterClick = {
                    navController.navigate(Screen.BillSplitter.route)
                },
                onUpcomingClick = {
                    navController.navigate(Screen.UpcomingTransactions.route)
                },
                onNetWorthClick = {
                    navController.navigate(Screen.NetWorth.route)
                }
            )
        }
        
        // Expenses List
        composable(Screen.Expenses.route) {
            ExpensesScreen(
                onAddExpenseClick = {
                    navController.navigate(Screen.AddExpense.route)
                },
                onExpenseClick = { expenseId ->
                    navController.navigate(Screen.EditExpense.createRoute(expenseId))
                }
            )
        }
        
        // Analytics
        composable(Screen.Analytics.route) {
            AnalyticsScreen()
        }
        
        // Settings
        composable(Screen.Settings.route) {
            SettingsScreen(
                onNavigateToCategories = {
                    navController.navigate(Screen.ManageCategories.route)
                },
                onNavigateToBudgets = {
                    navController.navigate(Screen.ManageBudgets.route)
                },
                onNavigateToBackup = {
                    navController.navigate(Screen.Backup.route)
                },
                onNavigateToNotifications = {
                    navController.navigate(Screen.NotificationSettings.route)
                },
                onNavigateToThemeSelection = {
                    navController.navigate(Screen.ThemeSelection.route)
                },
                onNavigateToThemeSettings = {
                    navController.navigate(Screen.ThemeSettings.route)
                },
                onNavigateToTroubleshooting = {
                    navController.navigate(Screen.Troubleshooting.route)
                }
            )
        }
        
        // Add Expense
        composable(Screen.AddExpense.route) {
            AddEditExpenseScreen(
                expenseId = null,
                onNavigateBack = { navController.popBackStack() }
            )
        }
        
        // Edit Expense
        composable(
            route = Screen.EditExpense.route,
            arguments = listOf(
                navArgument("expenseId") { type = NavType.LongType }
            )
        ) { backStackEntry ->
            val expenseId = backStackEntry.arguments?.getLong("expenseId")
            AddEditExpenseScreen(
                expenseId = expenseId,
                onNavigateBack = { navController.popBackStack() }
            )
        }
        
        // Manage Categories
        composable(Screen.ManageCategories.route) {
            ManageCategoriesScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
        
        // Manage Budgets
        composable(Screen.ManageBudgets.route) {
            ManageBudgetsScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
        
        // Backup
        composable(Screen.Backup.route) {
            BackupScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
        
        // Notification Settings
        composable(Screen.NotificationSettings.route) {
            NotificationSettingsScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
        
        // Theme Settings
        composable(Screen.ThemeSettings.route) {
            ThemeSettingsScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
        
        // Barcode Scanner
        composable(Screen.BarcodeScanner.route) {
            BarcodeScannerScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
        
        // Savings Goals
        composable(Screen.Goals.route) {
            GoalsScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
        
        // Subscriptions
        composable(Screen.Subscriptions.route) {
            SubscriptionsScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
        
        // Bill Splitter
        composable(Screen.BillSplitter.route) {
            BillSplitterScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
        
        // Upcoming Transactions
        composable(Screen.UpcomingTransactions.route) {
            UpcomingScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
        
        // Net Worth
        composable(Screen.NetWorth.route) {
            NetWorthScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
        
        // Troubleshooting & Help
        composable(Screen.Troubleshooting.route) {
            TroubleshootingScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
