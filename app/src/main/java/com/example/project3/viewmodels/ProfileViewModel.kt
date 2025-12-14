package com.example.project3.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.project3.data.entities.GameProgress
import com.example.project3.data.entities.User
import com.example.project3.data.repository.GameProgressRepository
import com.example.project3.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel for user profile and dashboard functionality.
 * Manages kid and parent dashboards, progress tracking, and child-parent linking.
 *
 * @property userRepository Repository for user operations
 * @property gameProgressRepository Repository for game progress operations
 */
class ProfileViewModel(
    private val userRepository: UserRepository,
    private val gameProgressRepository: GameProgressRepository
) : ViewModel() {

    // Kid profile state
    private val _kidProgress = MutableStateFlow<List<GameProgress>>(emptyList())
    val kidProgress: StateFlow<List<GameProgress>> = _kidProgress.asStateFlow()

    private val _linkedParent = MutableStateFlow<User?>(null)
    val linkedParent: StateFlow<User?> = _linkedParent.asStateFlow()

    // Parent profile state
    private val _linkedChildren = MutableStateFlow<List<User>>(emptyList())
    val linkedChildren: StateFlow<List<User>> = _linkedChildren.asStateFlow()

    private val _allChildrenProgress = MutableStateFlow<List<GameProgress>>(emptyList())
    val allChildrenProgress: StateFlow<List<GameProgress>> = _allChildrenProgress.asStateFlow()

    // Statistics
    private val _totalGamesCompleted = MutableStateFlow(0)
    val totalGamesCompleted: StateFlow<Int> = _totalGamesCompleted.asStateFlow()

    private val _averageScore = MutableStateFlow(0.0)
    val averageScore: StateFlow<Double> = _averageScore.asStateFlow()

    private val _level1Completion = MutableStateFlow(0)
    val level1Completion: StateFlow<Int> = _level1Completion.asStateFlow()

    private val _level2Completion = MutableStateFlow(0)
    val level2Completion: StateFlow<Int> = _level2Completion.asStateFlow()

    // Link parent state
    private val _linkParentState = MutableStateFlow<LinkParentState>(LinkParentState.Idle)
    val linkParentState: StateFlow<LinkParentState> = _linkParentState.asStateFlow()

    // Link parent UI state
    private val _linkParentDialogVisible = MutableStateFlow(false)
    val linkParentDialogVisible: StateFlow<Boolean> = _linkParentDialogVisible.asStateFlow()

    private val _linkParentInviteCode = MutableStateFlow("")
    val linkParentInviteCode: StateFlow<String> = _linkParentInviteCode.asStateFlow()

    fun showLinkParentDialog() {
        _linkParentDialogVisible.value = true
        _linkParentInviteCode.value = ""
        _linkParentState.value = LinkParentState.Idle
    }

    fun hideLinkParentDialog() {
        _linkParentDialogVisible.value = false
    }

    fun updateInviteCode(code: String) {
        _linkParentInviteCode.value = code
        if (_linkParentState.value is LinkParentState.Error) {
            _linkParentState.value = LinkParentState.Idle
        }
    }

    /**
     * Load kid dashboard data.
     */
    fun loadKidDashboard(kidId: Int) {
        viewModelScope.launch {
            // Load progress
            val progress = gameProgressRepository.getProgressByKidId(kidId)
            _kidProgress.value = progress

            // Load statistics
            _totalGamesCompleted.value = gameProgressRepository.getTotalCompletedGames(kidId)
            _averageScore.value = gameProgressRepository.getAverageScore(kidId)
            _level1Completion.value = gameProgressRepository.getLevelCompletionPercentage(kidId, 1)
            _level2Completion.value = gameProgressRepository.getLevelCompletionPercentage(kidId, 2)

            // Load linked parent
            val kid = userRepository.getUserById(kidId)
            if (kid?.parentId != null) {
                _linkedParent.value = userRepository.getUserById(kid.parentId)
            }
        }
    }

    /**
     * Load parent dashboard data.
     */
    fun loadParentDashboard(parentId: Int) {
        viewModelScope.launch {
            // Load linked children
            val children = userRepository.getChildrenByParentId(parentId)
            _linkedChildren.value = children

            // Load all children's progress
            val allProgress = gameProgressRepository.getProgressForParent(parentId)
            _allChildrenProgress.value = allProgress
        }
    }

    /**
     * Get statistics for a specific child (for parent view).
     */
    fun getChildStatistics(kidId: Int): ChildStatistics {
        val childProgress = _allChildrenProgress.value.filter { it.kidId == kidId }
        val completed = childProgress.count { it.completed }
        val avgScore = childProgress.filter { it.completed }
            .map { it.score }
            .average()
            .takeIf { !it.isNaN() } ?: 0.0

        return ChildStatistics(
            totalCompleted = completed,
            averageScore = avgScore,
            recentActivity = childProgress.take(5)
        )
    }

    /**
     * Link a child to a parent using invite code.
     */
    fun linkToParent(childUser: User, inviteCode: String = _linkParentInviteCode.value) {
        viewModelScope.launch {
            _linkParentState.value = LinkParentState.Loading

            if (inviteCode.isBlank()) {
                _linkParentState.value = LinkParentState.Error("Please enter an invite code")
                return@launch
            }

            val success = userRepository.linkChildToParent(childUser, inviteCode)
            if (success) {
                val parent = userRepository.getUserByUsername(inviteCode) // This should use getParentByInviteCode
                _linkedParent.value = parent
                _linkParentState.value = LinkParentState.Success
                _linkParentDialogVisible.value = false
                _linkParentInviteCode.value = ""
            } else {
                _linkParentState.value = LinkParentState.Error("Invalid invite code")
            }
        }
    }

    /**
     * Reset link parent state.
     */
    fun resetLinkParentState() {
        _linkParentState.value = LinkParentState.Idle
    }

    /**
     * Get best scores for all games.
     */
    suspend fun getBestScores(kidId: Int): Map<String, Int> {
        val scores = mutableMapOf<String, Int>()
        for (level in 1..2) {
            for (game in 1..3) {
                val score = gameProgressRepository.getBestScore(kidId, level, game)
                scores["L${level}G${game}"] = score
            }
        }
        return scores
    }
}

/**
 * Data class to hold child statistics for parent view.
 */
data class ChildStatistics(
    val totalCompleted: Int,
    val averageScore: Double,
    val recentActivity: List<GameProgress>
)

/**
 * Sealed class representing link parent operation states.
 */
sealed class LinkParentState {
    data object Idle : LinkParentState()
    data object Loading : LinkParentState()
    data object Success : LinkParentState()
    data class Error(val message: String) : LinkParentState()
}
