package com.example.project3.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.project3.data.entities.GameProgress
import com.example.project3.data.repository.GameProgressRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

/**
 * ViewModel for game logic and state management.
 * Handles game progression, command execution, and score tracking.
 *
 * @property gameProgressRepository Repository for game progress operations
 */
class GameViewModel(
    private val gameProgressRepository: GameProgressRepository
) : ViewModel() {

    // Current game state
    private val _gameState = MutableStateFlow<GameState>(GameState.NotStarted)
    val gameState: StateFlow<GameState> = _gameState.asStateFlow()

    // Game configuration
    private val _currentLevel = MutableStateFlow(1)
    val currentLevel: StateFlow<Int> = _currentLevel.asStateFlow()

    private val _currentGameNumber = MutableStateFlow(1)
    val currentGameNumber: StateFlow<Int> = _currentGameNumber.asStateFlow()

    // Character position (for grid-based games)
    private val _characterPosition = MutableStateFlow(Pair(0, 0))
    val characterPosition: StateFlow<Pair<Int, Int>> = _characterPosition.asStateFlow()

    // Target/goal position
    private val _targetPosition = MutableStateFlow(Pair(0, 0))
    val targetPosition: StateFlow<Pair<Int, Int>> = _targetPosition.asStateFlow()

    // Commands queue (drag and drop)
    private val _commandQueue = MutableStateFlow<List<GameCommand>>(emptyList())
    val commandQueue: StateFlow<List<GameCommand>> = _commandQueue.asStateFlow()

    // Obstacles/traps positions
    private val _obstacles = MutableStateFlow<List<Pair<Int, Int>>>(emptyList())
    val obstacles: StateFlow<List<Pair<Int, Int>>> = _obstacles.asStateFlow()

    // Score and attempts
    private val _currentScore = MutableStateFlow(0)
    val currentScore: StateFlow<Int> = _currentScore.asStateFlow()

    private val _attempts = MutableStateFlow(0)
    val attempts: StateFlow<Int> = _attempts.asStateFlow()

    // Timer
    private val _timeSpent = MutableStateFlow(0)
    val timeSpent: StateFlow<Int> = _timeSpent.asStateFlow()

    // One-off UI events (win/lose dialog)
    private val _uiEvents = Channel<GameUiEvent>(Channel.BUFFERED)
    val uiEvents = _uiEvents.receiveAsFlow()

    /**
     * Initialize a new game with specific level and game number.
     */
    fun initializeGame(level: Int, gameNumber: Int) {
        _currentLevel.value = level
        _currentGameNumber.value = gameNumber
        _attempts.value = 0
        _timeSpent.value = 0
        _commandQueue.value = emptyList()

        // Set up game based on level and game number
        setupGameLayout(level, gameNumber)
        _gameState.value = GameState.Ready
    }

    /**
     * Set up the game layout based on level and game number.
     * Each level has 3 different games with increasing difficulty.
     */
    private fun setupGameLayout(level: Int, gameNumber: Int) {
        when (level) {
            1 -> setupEasyLevel(gameNumber)
            2 -> setupHardLevel(gameNumber)
        }
    }

    /**
     * Set up easy level games (Level 1).
     */
    private fun setupEasyLevel(gameNumber: Int) {
        when (gameNumber) {
            1 -> {
                // Game 1: Simple 4x4 grid, move right
                _characterPosition.value = Pair(0, 0)
                _targetPosition.value = Pair(3, 0)
                _obstacles.value = emptyList()
            }
            2 -> {
                // Game 2: 4x4 grid, move down and right
                _characterPosition.value = Pair(0, 0)
                _targetPosition.value = Pair(2, 2)
                _obstacles.value = listOf(Pair(1, 0), Pair(0, 1))
            }
            3 -> {
                // Game 3: 4x4 grid with more obstacles
                _characterPosition.value = Pair(0, 0)
                _targetPosition.value = Pair(3, 3)
                _obstacles.value = listOf(Pair(1, 1), Pair(2, 1), Pair(1, 2))
            }
        }
    }

    /**
     * Set up hard level games (Level 2).
     */
    private fun setupHardLevel(gameNumber: Int) {
        when (gameNumber) {
            1 -> {
                // Game 1: 5x5 grid with obstacles
                _characterPosition.value = Pair(0, 0)
                _targetPosition.value = Pair(4, 4)
                _obstacles.value = listOf(Pair(1, 0), Pair(2, 1), Pair(3, 2), Pair(1, 3))
            }
            2 -> {
                // Game 2: 5x5 grid, zigzag pattern
                _characterPosition.value = Pair(0, 0)
                _targetPosition.value = Pair(4, 2)
                _obstacles.value = listOf(Pair(1, 1), Pair(2, 2), Pair(3, 1), Pair(0, 3), Pair(2, 3))
            }
            3 -> {
                // Game 3: 5x5 grid, complex maze
                _characterPosition.value = Pair(0, 0)
                _targetPosition.value = Pair(4, 4)
                _obstacles.value = listOf(
                    Pair(1, 0), Pair(1, 1), Pair(1, 2),
                    Pair(3, 1), Pair(3, 2), Pair(3, 3),
                    Pair(0, 2), Pair(2, 4)
                )
            }
        }
    }

    /**
     * Add a command to the queue (drag and drop).
     */
    fun addCommand(command: GameCommand) {
        _commandQueue.value = _commandQueue.value + command
    }

    /**
     * Remove a command from the queue at a specific index.
     */
    fun removeCommand(index: Int) {
        _commandQueue.value = _commandQueue.value.filterIndexed { i, _ -> i != index }
    }

    /**
     * Clear all commands.
     */
    fun clearCommands() {
        _commandQueue.value = emptyList()
    }

    /**
     * Execute the command queue and check if the game is won.
     */
    fun executeCommands(kidId: Int) {
        if (_gameState.value is GameState.Playing) return

        _gameState.value = GameState.Playing
        _attempts.value += 1

        viewModelScope.launch {
            var currentPos = _characterPosition.value
            var hitObstacle = false

            // Execute each command
            for (command in _commandQueue.value) {
                currentPos = when (command) {
                    GameCommand.MOVE_UP -> Pair(currentPos.first, maxOf(0, currentPos.second - 1))
                    GameCommand.MOVE_DOWN -> Pair(currentPos.first, minOf(getGridSize() - 1, currentPos.second + 1))
                    GameCommand.MOVE_LEFT -> Pair(maxOf(0, currentPos.first - 1), currentPos.second)
                    GameCommand.MOVE_RIGHT -> Pair(minOf(getGridSize() - 1, currentPos.first + 1), currentPos.second)
                }

                // Update position for animation
                _characterPosition.value = currentPos

                // Check for obstacles
                if (_obstacles.value.contains(currentPos)) {
                    hitObstacle = true
                    break
                }

                // Small delay for animation
                kotlinx.coroutines.delay(500)
            }

            // Check win condition
            if (hitObstacle) {
                _gameState.value = GameState.Failed("Hit an obstacle!")
                _uiEvents.trySend(GameUiEvent.Result(false, "Hit an obstacle!"))
            } else if (currentPos == _targetPosition.value) {
                val score = calculateScore()
                _currentScore.value = score
                _gameState.value = GameState.Won(score)
                _uiEvents.trySend(GameUiEvent.Result(true, "Congratulations! Score: $score"))

                // Save progress
                saveGameProgress(kidId, true, score)
            } else {
                _gameState.value = GameState.Failed("Didn't reach the target!")
                _uiEvents.trySend(GameUiEvent.Result(false, "Didn't reach the target!"))
            }
        }
    }

    /**
     * Get grid size based on current level.
     */
    private fun getGridSize(): Int {
        return if (_currentLevel.value == 1) 4 else 5
    }

    /**
     * Calculate score based on commands used and attempts.
     */
    private fun calculateScore(): Int {
        val baseScore = 100
        val commandPenalty = _commandQueue.value.size * 5
        val attemptPenalty = (_attempts.value - 1) * 10
        return maxOf(0, baseScore - commandPenalty - attemptPenalty)
    }

    /**
     * Save game progress to database.
     */
    private fun saveGameProgress(kidId: Int, completed: Boolean, score: Int) {
        viewModelScope.launch {
            val gameProgress = GameProgress(
                kidId = kidId,
                level = _currentLevel.value,
                gameNumber = _currentGameNumber.value,
                score = score,
                completed = completed,
                attempts = _attempts.value,
                commandsUsed = _commandQueue.value.size,
                timeSpentSeconds = _timeSpent.value
            )
            gameProgressRepository.saveGameProgress(gameProgress)
        }
    }

    /**
     * Retry the current game.
     */
    fun retryGame() {
        setupGameLayout(_currentLevel.value, _currentGameNumber.value)
        _commandQueue.value = emptyList()
        _gameState.value = GameState.Ready
    }

    /**
     * Reset game state.
     */
    fun resetGame() {
        _gameState.value = GameState.NotStarted
        _commandQueue.value = emptyList()
        _currentScore.value = 0
        _attempts.value = 0
        _timeSpent.value = 0
    }
}

/**
 * Available game commands for character movement.
 */
enum class GameCommand(val displayName: String) {
    MOVE_UP("Move Up"),
    MOVE_DOWN("Move Down"),
    MOVE_LEFT("Move Left"),
    MOVE_RIGHT("Move Right")
}

/**
 * Sealed class representing different game states.
 */
sealed class GameState {
    data object NotStarted : GameState()
    data object Ready : GameState()
    data object Playing : GameState()
    data class Won(val score: Int) : GameState()
    data class Failed(val reason: String) : GameState()
}

/**
 * UI events for the game screen (one-off results).
 */
sealed class GameUiEvent {
    data class Result(val success: Boolean, val message: String) : GameUiEvent()
}
