package com.example.project3.data.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Entity representing a single game session/progress record.
 * Tracks performance metrics for each game played by a child.
 *
 * @property id Unique identifier for this game session
 * @property kidId Foreign key reference to the child user who played
 * @property level Difficulty level (1 = Easy, 2 = Hard)
 * @property gameNumber Game number within the level (1-3)
 * @property score Points earned in this game session
 * @property completed Whether the game was successfully completed
 * @property attempts Number of attempts taken before completion
 * @property timestamp Unix timestamp when the game was played
 * @property commandsUsed Number of commands used to solve the puzzle
 * @property timeSpentSeconds Time spent on the game in seconds
 */
@Entity(
    tableName = "game_progress",
    foreignKeys = [
        ForeignKey(
            entity = User::class,
            parentColumns = ["id"],
            childColumns = ["kidId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["kidId"])]
)
data class GameProgress(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val kidId: Int,
    val level: Int,
    val gameNumber: Int,
    val score: Int = 0,
    val completed: Boolean = false,
    val attempts: Int = 1,
    val timestamp: Long = System.currentTimeMillis(),
    val commandsUsed: Int = 0,
    val timeSpentSeconds: Int = 0
)
