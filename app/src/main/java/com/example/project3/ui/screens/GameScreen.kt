package com.example.project3.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.project3.data.entities.User
import com.example.project3.ui.theme.*
import com.example.project3.utils.BackgroundMusicManager
import com.example.project3.viewmodels.GameCommand
import com.example.project3.viewmodels.GameState
import com.example.project3.viewmodels.GameViewModel
import kotlin.math.roundToInt

/**
 * Game Screen - Main game play screen with drag-and-drop command interface.
 * Displays a grid-based game where users program a character to reach a target.
 *
 * @param level Game difficulty level
 * @param gameNumber Game number within the level
 * @param currentUser Currently logged in user (kid)
 * @param gameViewModel ViewModel for game logic
 * @param onNavigateBack Callback to go back
 * @param onGameComplete Callback when game is completed
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameScreen(
    level: Int,
    gameNumber: Int,
    currentUser: User,
    gameViewModel: GameViewModel,
    onNavigateBack: () -> Unit,
    onGameComplete: () -> Unit
) {
    val gameState by gameViewModel.gameState.collectAsStateWithLifecycle()
    val characterPosition by gameViewModel.characterPosition.collectAsStateWithLifecycle()
    val targetPosition by gameViewModel.targetPosition.collectAsStateWithLifecycle()
    val obstacles by gameViewModel.obstacles.collectAsStateWithLifecycle()
    val commandQueue by gameViewModel.commandQueue.collectAsStateWithLifecycle()
    val currentScore by gameViewModel.currentScore.collectAsStateWithLifecycle()
    val attempts by gameViewModel.attempts.collectAsStateWithLifecycle()

    var dialogState by remember { mutableStateOf<GameResultDialog?>(null) }

    // Background music manager
    val context = LocalContext.current
    val musicManager = remember { BackgroundMusicManager(context) }

    // Clean up music when screen is disposed
    DisposableEffect(Unit) {
        onDispose {
            musicManager.release()
        }
    }

    // Control music based on game state
    LaunchedEffect(gameState) {
        when (gameState) {
            is GameState.Playing -> {
                musicManager.startMusic()
            }
            is GameState.Won, is GameState.Failed -> {
                musicManager.stopMusic()
            }
            else -> {
                // Do nothing for NotStarted and Ready states
            }
        }
    }

    // Initialize game when screen loads
    LaunchedEffect(level, gameNumber) {
        gameViewModel.initializeGame(level, gameNumber)
    }

    // Handle one-off UI events for results
    LaunchedEffect(Unit) {
        gameViewModel.uiEvents.collect { event ->
            if (event is com.example.project3.viewmodels.GameUiEvent.Result) {
                dialogState = GameResultDialog(
                    success = event.success,
                    message = event.message
                )
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Level $level - Game $gameNumber",
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Attempts: $attempts",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = {
                        gameViewModel.resetGame()
                        onNavigateBack()
                    }) {
                        Icon(Icons.Default.ArrowBack, "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = PrimaryBlue,
                    titleContentColor = TextOnPrimary,
                    navigationIconContentColor = TextOnPrimary
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(BackgroundLight)
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
                .padding(top = 12.dp, bottom = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Instructions
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SecondaryYellow.copy(alpha = 0.2f))
            ) {
                Text(
                    text = "Drag commands to guide the character 🤖 to the target 🎯! Avoid obstacles ❌",
                    modifier = Modifier.padding(8.dp),
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Game Grid
            GameGrid(
                characterPosition = characterPosition,
                targetPosition = targetPosition,
                obstacles = obstacles,
                gridSize = if (level == 1) 4 else 5,
                isDarkTheme = isSystemInDarkTheme(),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.50f)
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Command Queue
            CommandQueueDisplay(
                commands = commandQueue,
                onRemoveCommand = { index -> gameViewModel.removeCommand(index) },
                onClearAll = { gameViewModel.clearCommands() },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.12f)
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Available Commands (Drag Source)
            CommandPalette(
                onCommandDragged = { command -> gameViewModel.addCommand(command) },
                modifier = Modifier.weight(0.20f)
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Control Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = { gameViewModel.executeCommands(currentUser.id) },
                    modifier = Modifier.weight(1f).height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SecondaryGreen),
                    enabled = gameState !is GameState.Playing && commandQueue.isNotEmpty()
                ) {
                    Icon(Icons.Default.PlayArrow, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Run", fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = {
                        gameViewModel.retryGame()
                    },
                    modifier = Modifier.weight(1f).height(48.dp),
                    enabled = gameState !is GameState.Playing
                ) {
                    Icon(Icons.Default.Refresh, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Reset")
                }
            }
        }
    }

    // Result Dialog
    dialogState?.let { result ->
        AlertDialog(
            onDismissRequest = { dialogState = null },
            icon = {
                Icon(
                    imageVector = if (result.success) Icons.Default.CheckCircle else Icons.Default.Error,
                    contentDescription = null,
                    tint = if (result.success) SuccessGreen else ErrorRed,
                    modifier = Modifier.size(48.dp)
                )
            },
            title = {
                Text(
                    text = if (result.success) "Correct!" else "Incorrect",
                    fontWeight = FontWeight.Bold
                )
            },
            text = { Text(result.message) },
            confirmButton = {
                Button(
                    onClick = {
                        dialogState = null
                        if (result.success) {
                            gameViewModel.resetGame()
                            onGameComplete()
                        } else {
                            gameViewModel.retryGame()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (result.success) SuccessGreen else SecondaryYellow
                    )
                ) {
                    Text(if (result.success) "Next Game" else "Try Again")
                }
            },
            dismissButton = if (!result.success) {
                {
                    TextButton(onClick = { dialogState = null }) {
                        Text("Close")
                    }
                }
            } else null
        )
    }
}

private data class GameResultDialog(
    val success: Boolean,
    val message: String
)

/**
 * Game grid displaying the character, target, and obstacles.
 */
@Composable
private fun GameGrid(
    characterPosition: Pair<Int, Int>,
    targetPosition: Pair<Int, Int>,
    obstacles: List<Pair<Int, Int>>,
    gridSize: Int,
    isDarkTheme: Boolean,
    modifier: Modifier = Modifier
) {
    // Animation for character movement
    val animatedX by animateIntAsState(
        targetValue = characterPosition.first,
        animationSpec = tween(durationMillis = 400, easing = LinearEasing),
        label = "x"
    )
    val animatedY by animateIntAsState(
        targetValue = characterPosition.second,
        animationSpec = tween(durationMillis = 400, easing = LinearEasing),
        label = "y"
    )

    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = if (isDarkTheme) GridBackgroundDark else GridBackground
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            for (y in 0 until gridSize) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = if (y < gridSize - 1) 8.dp else 0.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    for (x in 0 until gridSize) {
                        GridCell(
                            isCharacter = x == animatedX && y == animatedY,
                            isTarget = x == targetPosition.first && y == targetPosition.second,
                            isObstacle = obstacles.contains(Pair(x, y)),
                            isDarkTheme = isDarkTheme,
                            modifier = Modifier.weight(1f).aspectRatio(1f)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Individual grid cell.
 */
@Composable
private fun GridCell(
    isCharacter: Boolean,
    isTarget: Boolean,
    isObstacle: Boolean,
    isDarkTheme: Boolean,
    modifier: Modifier = Modifier
) {
    val scale by animateFloatAsState(
        targetValue = if (isCharacter) 1.1f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "scale"
    )

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(
                when {
                    isCharacter -> if (isDarkTheme) CharacterColorDark else CharacterColor
                    isTarget -> if (isDarkTheme) TargetColorDark else TargetColor
                    isObstacle -> if (isDarkTheme) ObstacleColorDark else ObstacleColor
                    else -> if (isDarkTheme) PathColorDark else PathColor
                }
            )
            .scale(scale)
            .border(
                width = 1.dp,
                color = if (isDarkTheme) Color.Gray.copy(alpha = 0.5f) else Color.Gray.copy(alpha = 0.3f),
                shape = RoundedCornerShape(8.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        when {
            isCharacter -> Text("🤖", style = MaterialTheme.typography.headlineSmall)
            isTarget -> Text("🎯", style = MaterialTheme.typography.headlineSmall)
            isObstacle -> Text("❌", style = MaterialTheme.typography.headlineSmall)
        }
    }
}

/**
 * Display of queued commands.
 */
@Composable
private fun CommandQueueDisplay(
    commands: List<GameCommand>,
    onRemoveCommand: (Int) -> Unit,
    onClearAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = SurfaceLight)
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Commands (${commands.size})",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
                if (commands.isNotEmpty()) {
                    TextButton(onClick = onClearAll) {
                        Text("Clear All")
                    }
                }
            }

            if (commands.isEmpty()) {
                Text(
                    text = "Drag commands here to build your program",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            } else {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(top = 8.dp)
                ) {
                    itemsIndexed(commands) { index, command ->
                        CommandChip(
                            command = command,
                            index = index + 1,
                            onRemove = { onRemoveCommand(index) }
                        )
                    }
                }
            }
        }
    }
}

/**
 * Palette of available commands to drag.
 */
@Composable
private fun CommandPalette(
    onCommandDragged: (GameCommand) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = SurfaceLight)
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
            Text(
                text = "Available Commands",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GameCommand.values().forEach { command ->
                    DraggableCommandButton(
                        command = command,
                        onClick = { onCommandDragged(command) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

/**
 * Command chip in the queue.
 */
@Composable
private fun CommandChip(
    command: GameCommand,
    index: Int,
    onRemove: () -> Unit
) {
    FilterChip(
        selected = true,
        onClick = onRemove,
        label = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("$index. ${getCommandIcon(command)}")
            }
        },
        trailingIcon = {
            Icon(Icons.Default.Close, "Remove", modifier = Modifier.size(16.dp))
        }
    )
}

/**
 * Draggable command button.
 */
@Composable
private fun DraggableCommandButton(
    command: GameCommand,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(56.dp),
        colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlueLight),
        shape = RoundedCornerShape(12.dp),
        contentPadding = PaddingValues(4.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = getCommandIcon(command),
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = getCommandShortName(command),
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}

private fun getCommandIcon(command: GameCommand): String {
    return when (command) {
        GameCommand.MOVE_UP -> "⬆️"
        GameCommand.MOVE_DOWN -> "⬇️"
        GameCommand.MOVE_LEFT -> "⬅️"
        GameCommand.MOVE_RIGHT -> "➡️"
    }
}

private fun getCommandShortName(command: GameCommand): String {
    return when (command) {
        GameCommand.MOVE_UP -> "Up"
        GameCommand.MOVE_DOWN -> "Down"
        GameCommand.MOVE_LEFT -> "Left"
        GameCommand.MOVE_RIGHT -> "Right"
    }
}
