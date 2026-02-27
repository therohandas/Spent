package com.rohan.expensetracker.ui.screens.goals

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rohan.expensetracker.data.local.dao.GoalDao
import com.rohan.expensetracker.data.local.entity.GoalEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class GoalsUiState(
    val goals: List<GoalEntity> = emptyList(),
    val isLoading: Boolean = true
)

@HiltViewModel
class GoalsViewModel @Inject constructor(
    private val goalDao: GoalDao
) : ViewModel() {

    private val _uiState = MutableStateFlow(GoalsUiState())
    val uiState: StateFlow<GoalsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            goalDao.getAllGoals().collect { goals ->
                _uiState.update { it.copy(goals = goals, isLoading = false) }
            }
        }
    }

    fun addGoal(name: String, targetAmount: Double, icon: String, color: Long, targetDate: Long?) {
        viewModelScope.launch {
            goalDao.insertGoal(
                GoalEntity(
                    name = name,
                    targetAmount = targetAmount,
                    icon = icon,
                    color = color,
                    targetDate = targetDate
                )
            )
        }
    }

    fun addContribution(goalId: Long, amount: Double) {
        viewModelScope.launch {
            val goal = goalDao.getGoalById(goalId) ?: return@launch
            val newSaved = goal.savedAmount + amount
            goalDao.updateGoal(
                goal.copy(
                    savedAmount = newSaved,
                    isCompleted = newSaved >= goal.targetAmount,
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
    }

    fun deleteGoal(goalId: Long) {
        viewModelScope.launch {
            goalDao.deleteGoalById(goalId)
        }
    }
}
