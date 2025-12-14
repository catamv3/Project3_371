package com.example.project3.data.dao

import androidx.room.*
import com.example.project3.data.entities.User
import com.example.project3.data.entities.UserType
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for User entity operations.
 * Provides methods for CRUD operations and user-specific queries.
 */
@Dao
interface UserDao {

    /**
     * Insert a new user into the database.
     * Ignores the insert if a user with the same ID already exists.
     */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(user: User): Long

    /**
     * Update an existing user's information.
     */
    @Update
    suspend fun update(user: User)

    /**
     * Delete a user from the database.
     */
    @Delete
    suspend fun delete(user: User)

    /**
     * Get a user by their unique ID.
     */
    @Query("SELECT * FROM users WHERE id = :userId")
    suspend fun getUserById(userId: Int): User?

    /**
     * Get a user by their username (for login).
     */
    @Query("SELECT * FROM users WHERE username = :username")
    suspend fun getUserByUsername(username: String): User?

    /**
     * Get a user by their email address.
     */
    @Query("SELECT * FROM users WHERE email = :email")
    suspend fun getUserByEmail(email: String): User?

    /**
     * Get a parent user by their invite code.
     */
    @Query("SELECT * FROM users WHERE inviteCode = :inviteCode AND userType = 'PARENT'")
    suspend fun getParentByInviteCode(inviteCode: String): User?

    /**
     * Get all children linked to a specific parent.
     */
    @Query("SELECT * FROM users WHERE parentId = :parentId AND userType = 'KID'")
    suspend fun getChildrenByParentId(parentId: Int): List<User>

    /**
     * Get all children linked to a specific parent as Flow for reactive updates.
     */
    @Query("SELECT * FROM users WHERE parentId = :parentId AND userType = 'KID'")
    fun getChildrenByParentIdFlow(parentId: Int): Flow<List<User>>

    /**
     * Get all users of a specific type.
     */
    @Query("SELECT * FROM users WHERE userType = :userType")
    suspend fun getUsersByType(userType: UserType): List<User>

    /**
     * Get all users in the database.
     */
    @Query("SELECT * FROM users")
    suspend fun getAllUsers(): List<User>
}
