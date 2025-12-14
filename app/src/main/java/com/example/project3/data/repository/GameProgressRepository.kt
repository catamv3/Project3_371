package com.example.project3.data.repository

import com.example.project3.data.dao.GameProgressDao
import com.example.project3.data.entities.GameProgress
import kotlinx.coroutines.flow.Flow

/**
 * Repository class for GameProgress-related data operations.
 * Provides an abstraction layer between the ViewModel and data sources.
 *
 * @property gameProgressDao Data Access Object for game progress operations
 */
class GameProgressRepository(private val gameProgressDao: GameProgressDao) {

    /**
     * Save a new game session to the database.
     *
     * @param gameProgress The game progress to save
     * @return The ID of the newly created record
     */
    suspend fun saveGameProgress(gameProgress: GameProgress): Long {
        return gameProgressDao.insert(gameProgress)
    }

    /**
     * Update an existing game progress record.
     */
    suspend fun updateGameProgress(gameProgress: GameProgress) {
        gameProgressDao.update(gameProgress)
    }

    /**
     * Get all game progress records for a specific child.
     */
    suspend fun getProgressByKidId(kidId: Int): List<GameProgress> {
        return gameProgressDao.getProgressByKidId(kidId)
    }

    /**
     * Get game progress as Flow for reactive updates.
     */
    fun getProgressByKidIdFlow(kidId: Int): Flow<List<GameProgress>> {
        return gameProgressDao.getProgressByKidIdFlow(kidId)
    }

    /**
     * Get progress for a specific level and game.
     */
    suspend fun getProgressByLevelAndGame(
        kidId: Int,
        level: Int,
        gameNumber: Int
    ): List<GameProgress> {
        return gameProgressDao.getProgressByLevelAndGame(kidId, level, gameNumber)
    }

    /**
     * Get all completed games for a child.
     */
    suspend fun getCompletedGames(kidId: Int): List<GameProgress> {
        return gameProgressDao.getCompletedGames(kidId)
    }

    /**
     * Get the best score for a specific game.
     */
    suspend fun getBestScore(kidId: Int, level: Int, gameNumber: Int): Int {
        return gameProgressDao.getBestScore(kidId, level, gameNumber) ?: 0
    }

    /**
     * Get total number of games completed by a child.
     */
    suspend fun getTotalCompletedGames(kidId: Int): Int {
        return gameProgressDao.getTotalCompletedGames(kidId)
    }

    /**
     * Get total number of attempts across all games.
     */
    suspend fun getTotalAttempts(kidId: Int): Int {
        return gameProgressDao.getTotalAttempts(kidId) ?: 0
    }

    /**
     * Get average score across all completed games.
     */
    suspend fun getAverageScore(kidId: Int): Double {
        return gameProgressDao.getAverageScore(kidId) ?: 0.0
    }

    /**
     * Get recent game sessions (last 10).
     */
    suspend fun getRecentSessions(kidId: Int): List<GameProgress> {
        return gameProgressDao.getRecentSessions(kidId)
    }

    /**
     * Get all progress records for all children of a parent.
     * Used for parent dashboard to view all their children's progress.
     */
    suspend fun getProgressForParent(parentId: Int): List<GameProgress> {
        return gameProgressDao.getProgressForParent(parentId)
    }

    /**
     * Delete all progress for a specific kid.
     */
    suspend fun deleteAllProgressForKid(kidId: Int) {
        gameProgressDao.deleteAllProgressForKid(kidId)
    }

    /**
     * Calculate completion percentage for a specific level.
     * Each level has 3 games, so 100% = all 3 games completed.
     */
    suspend fun getLevelCompletionPercentage(kidId: Int, level: Int): Int {
        val completedGames = gameProgressDao.getCompletedGames(kidId)
            .filter { it.level == level }
            .distinctBy { it.gameNumber }
            .size
        return (completedGames * 100) / 3
    }
}
