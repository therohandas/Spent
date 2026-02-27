package com.rohan.expensetracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.unit.dp
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController

import com.rohan.expensetracker.data.preferences.DarkModeSetting
import com.rohan.expensetracker.data.preferences.CornerStyle
import com.rohan.expensetracker.data.preferences.FontScale
import com.rohan.expensetracker.data.preferences.CardStyle
import com.rohan.expensetracker.data.preferences.LayoutDensity
import com.rohan.expensetracker.data.preferences.UserPreferences
import com.rohan.expensetracker.data.preferences.ThemePresets
import com.rohan.expensetracker.ui.navigation.NavGraph
import com.rohan.expensetracker.ui.navigation.Screen
import com.rohan.expensetracker.ui.theme.DesignConfig
import com.rohan.expensetracker.ui.theme.ExpenseTrackerTheme
import com.rohan.expensetracker.ui.theme.ProvideDesignConfig
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var userPreferences: UserPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        
        enableEdgeToEdge()
        
        // Check first launch flag (only used for initial redirect, NOT for startDestination)
        val isFirstLaunch = try {
            runBlocking { userPreferences.isFirstLaunch.first() }
        } catch (e: Exception) {
            false
        }
        
        // Initial theme config
        val initialConfig = try {
            runBlocking { userPreferences.themeConfig.first() }
        } catch (e: Exception) {
            ThemePresets.OCEAN_MIST
        }
        
        setContent {
            // Collect theme settings
            val themeConfig by userPreferences.themeConfig.collectAsState(initial = initialConfig)
            val darkModeSetting by userPreferences.darkModeSetting.collectAsState(initial = DarkModeSetting.SYSTEM)
            val amoledDark by userPreferences.isAmoledDark.collectAsState(initial = false)
            
            // Collect design settings
            val fontScale by userPreferences.fontScale.collectAsState(initial = FontScale.MEDIUM)
            val cornerStyle by userPreferences.cornerStyle.collectAsState(initial = CornerStyle.ROUNDED)
            
            val designConfig = remember(fontScale, cornerStyle) {
                DesignConfig.fromPreferences(
                    fontScale = fontScale,
                    cornerStyle = cornerStyle,
                    layoutDensity = LayoutDensity.COMFORTABLE,
                    cardStyle = CardStyle.ELEVATED,
                    animationsEnabled = true,
                    hapticEnabled = true
                )
            }
            
            ExpenseTrackerTheme(
                themeConfig = themeConfig,
                darkModeSetting = darkModeSetting,
                amoledDark = amoledDark,
                designConfig = designConfig
            ) {
                MainScreen(isFirstLaunch = isFirstLaunch)
            }
        }
    }
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(isFirstLaunch: Boolean) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    
    // Determine start destination based on first launch
    val startDestination = if (isFirstLaunch) Screen.Welcome.route else Screen.Home.route
    
    // Bottom nav is shown on the 4 main tabs
    val bottomNavRoutes = remember { Screen.bottomNavItems.mapNotNull { it?.route }.toSet() }
    val showBottomNav = currentRoute in bottomNavRoutes
    
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (showBottomNav) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 0.dp
                ) {
                    Screen.bottomNavItems.forEach { screen ->
                        if (screen == null) return@forEach
                        val isSelected = currentRoute == screen.route
                        
                        NavigationBarItem(
                            selected = isSelected,
                            onClick = {
                                if (currentRoute != screen.route) {
                                    navController.navigate(screen.route) {
                                        popUpTo(Screen.Home.route) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = if (isSelected) screen.selectedIcon!! else screen.unselectedIcon!!,
                                    contentDescription = screen.title
                                )
                            },
                            label = {
                                Text(
                                    screen.title,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (isSelected) androidx.compose.ui.text.font.FontWeight.Bold
                                        else androidx.compose.ui.text.font.FontWeight.Normal
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer
                            )
                        )
                    }
                }
            }
        }
    ) { paddingValues ->
        NavGraph(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        )
    }
}
