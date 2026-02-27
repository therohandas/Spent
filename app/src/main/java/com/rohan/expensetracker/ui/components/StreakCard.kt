package com.rohan.expensetracker.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun StreakCard(
    currentStreak: Int,
    longestStreak: Int,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "streak")
    
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )
    
    val streakColor = when {
        currentStreak >= 30 -> Color(0xFFFFD700) // Gold
        currentStreak >= 14 -> Color(0xFFFF6B35) // Orange-red
        currentStreak >= 7 -> Color(0xFFFF5722) // Orange
        currentStreak >= 3 -> Color(0xFFFFA726) // Light orange
        else -> MaterialTheme.colorScheme.primary
    }
    
    val gradientColors = when {
        currentStreak >= 30 -> listOf(Color(0xFFFFD700), Color(0xFFFFA000))
        currentStreak >= 14 -> listOf(Color(0xFFFF6B35), Color(0xFFFF5722))
        currentStreak >= 7 -> listOf(Color(0xFFFF5722), Color(0xFFE64A19))
        currentStreak >= 3 -> listOf(Color(0xFFFFA726), Color(0xFFFF9800))
        else -> listOf(
            MaterialTheme.colorScheme.primaryContainer,
            MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
        )
    }
    
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.Transparent
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.horizontalGradient(gradientColors)
                )
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Streak Icon with animation
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .scale(if (currentStreak > 0) scale else 1f)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    if (currentStreak >= 30) {
                        Icon(
                            Icons.Default.EmojiEvents,
                            contentDescription = null,
                            modifier = Modifier.size(36.dp),
                            tint = Color.White
                        )
                    } else {
                        Icon(
                            Icons.Default.LocalFireDepartment,
                            contentDescription = null,
                            modifier = Modifier.size(36.dp),
                            tint = Color.White
                        )
                    }
                }
                
                Spacer(modifier = Modifier.width(16.dp))
                
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (currentStreak == 0) "Start Your Streak!" else "🔥 $currentStreak Day Streak!",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    
                    Spacer(modifier = Modifier.height(4.dp))
                    
                    Text(
                        text = getStreakMessage(currentStreak),
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                    
                    if (longestStreak > 0 && longestStreak != currentStreak) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Best: $longestStreak days",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.7f)
                        )
                    }
                }
                
                // Streak badge
                if (currentStreak >= 7) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = getStreakBadge(currentStreak),
                            fontSize = 32.sp
                        )
                        Text(
                            text = getStreakLevel(currentStreak),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }
                }
            }
        }
    }
}

private fun getStreakMessage(streak: Int): String {
    return when {
        streak == 0 -> "Stay under budget today to begin!"
        streak == 1 -> "Great start! Keep it going!"
        streak < 7 -> "You're building momentum!"
        streak < 14 -> "Amazing discipline! 🎯"
        streak < 30 -> "You're unstoppable! 💪"
        else -> "LEGENDARY status achieved! 👑"
    }
}

private fun getStreakBadge(streak: Int): String {
    return when {
        streak >= 30 -> "🏆"
        streak >= 21 -> "👑"
        streak >= 14 -> "⭐"
        streak >= 7 -> "🔥"
        else -> ""
    }
}

private fun getStreakLevel(streak: Int): String {
    return when {
        streak >= 30 -> "Legend"
        streak >= 21 -> "Master"
        streak >= 14 -> "Expert"
        streak >= 7 -> "Pro"
        else -> ""
    }
}
