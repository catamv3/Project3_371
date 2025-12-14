package com.example.project3.data.dao

import androidx.room.*
import com.example.project3.data.entities.GameProgress
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for GameProgress entity operations.
 * Handles all database operations related to game sessions and progress tracking.
 */
@Dao
interface GameProgressDao {

    /**
     * Insert a new game progress record.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(gameProgress: GameProgress): Long

    /**
     * Update an existing game progress record.
     */
    @Update
    suspend fun update(gameProgress: GameProgress)

    /**
     * Delete a game progress record.
     */
    @Delete
    suspend fun delete(gameProgress: GameProgress)

    /**
     * Get all game progress records for a specific child.
     */
    @Query("SELECT * FROM game_progress WHERE kidId = :kidId ORDER BY timestamp DESC")
    suspend fun getProgressByKidId(kidId: Int): List<GameProgress>

    /**
     * Get all game progress records for a specific child as Flow.
     */
    @Query("SELECT * FROM game_progress WHERE kidId = :kidId ORDER BY timestamp DESC")
    fun getProgressByKidIdFlow(kidId: Int): Flow<List<GameProgress>>

    /**
     * Get progress for a specific level and game.
     */
    @Query("SELECT * FROM game_progress WHERE kidId = :kidId AND level = :level AND gameNumber = :gameNumber ORDER BY timestamp DESC")
    suspend fun getProgressByLevelAndGame(kidId: Int, level: Int, gameNumber: Int): List<GameProgress>

    /**
     * Get all completed games for a child.
     */
    @Query("SELECT * FROM game_progress WHERE kidId = :kidId AND completed = 1 ORDER BY timestamp DESC")
    suspend fun getCompletedGames(kidId: Int): List<GameProgress>

    /**
     * Get the best score for a specific game.
     */
    @Query("SELECT MAX(score) FROM game_progress WHERE kidId = :kidId AND level = :level AND gameNumber = :gameNumber")
    suspend fun getBestScore(kidId: Int, level: Int, gameNumber: Int): Int?

    /**
     * Get total number of games completed by a child.
     */
    @Query("SELECT COUNT(*) FROM game_progress WHERE kidId = :kidId AND completed = 1")
    suspend fun getTotalCompletedGames(kidId: Int): Int

    /**
     * Get total number of attempts across all games for a child.
     */
    @Query("SELECT SUM(attempts) FROM game_progress WHERE kidId = :kidId")
    suspend fun getTotalAttempts(kidId: Int): Int?

    /**
     * Get average score for a child across all completed games.
     */
    @Query("SELECT AVG(score) FROM game_progress WHERE kidId = :kidId AND completed = 1")
    suspend fun getAverageScore(kidId: Int): Double?

    /**
     * Get recent game sessions (last 10).
     */
    @Query("SELECT * FROM game_progress WHERE kidId = :kidId ORDER BY timestamp DESC LIMIT 10")
    suspend fun getRecentSessions(kidId: Int): List<GameProgress>

    /**
     * Get all progress records for all children of a parent (for parent dashboard).
     */
    @Query("""
        SELECT gp.* FROM game_progress gp
        INNER JOIN users u ON gp.kidId = u.id
        WHERE u.parentId = :parentId
        ORDER BY gp.timestamp DESC
    """)
    suspend fun getProgressForParent(parentId: Int): List<GameProgress>

    /**
     * Delete all progress for a specific kid.
     */
    @Query("DELETE FROM game_progress WHERE kidId = :kidId")
    suspend fun deleteAllProgressForKid(kidId: Int)
}
