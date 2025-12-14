package com.example.project3.data.repository

import com.example.project3.data.dao.UserDao
import com.example.project3.data.entities.User
import com.example.project3.data.entities.UserType
import kotlinx.coroutines.flow.Flow
import java.util.UUID

/**
 * Repository class for User-related data operations.
 * Acts as a single source of truth for user data, abstracting the data layer from the ViewModel.
 *
 * @property userDao Data Access Object for user operations
 */
class UserRepository(private val userDao: UserDao) {

    /**
     * Register a new user in the database.
     * Generates an invite code for parent accounts.
     *
     * @param user The user to register
     * @return The ID of the newly created user
     */
    suspend fun registerUser(user: User): Long {
        val userWithInviteCode = if (user.userType == UserType.PARENT) {
            user.copy(inviteCode = generateInviteCode())
        } else {
            user
        }
        return userDao.insert(userWithInviteCode)
    }

    /**
     * Authenticate a user by username and password.
     *
     * @param username The username
     * @param password The password
     * @return The authenticated user or null if credentials are invalid
     */
    suspend fun authenticateUser(username: String, password: String): User? {
        val user = userDao.getUserByUsername(username)
        return if (user?.password == password) user else null
    }

    /**
     * Get a user by their ID.
     */
    suspend fun getUserById(userId: Int): User? {
        return userDao.getUserById(userId)
    }

    /**
     * Get a user by their username.
     */
    suspend fun getUserByUsername(username: String): User? {
        return userDao.getUserByUsername(username)
    }

    /**
     * Get a user by their email.
     */
    suspend fun getUserByEmail(email: String): User? {
        return userDao.getUserByEmail(email)
    }

    /**
     * Link a child account to a parent using an invite code.
     *
     * @param childUser The child user to link
     * @param inviteCode The parent's invite code
     * @return True if linking was successful, false otherwise
     */
    suspend fun linkChildToParent(childUser: User, inviteCode: String): Boolean {
        val parent = userDao.getParentByInviteCode(inviteCode)
        return if (parent != null && childUser.userType == UserType.KID) {
            userDao.update(childUser.copy(parentId = parent.id))
            true
        } else {
            false
        }
    }

    /**
     * Get all children linked to a specific parent.
     */
    suspend fun getChildrenByParentId(parentId: Int): List<User> {
        return userDao.getChildrenByParentId(parentId)
    }

    /**
     * Get all children linked to a parent as Flow for reactive updates.
     */
    fun getChildrenByParentIdFlow(parentId: Int): Flow<List<User>> {
        return userDao.getChildrenByParentIdFlow(parentId)
    }

    /**
     * Update a user's information.
     */
    suspend fun updateUser(user: User) {
        userDao.update(user)
    }

    /**
     * Check if a username already exists.
     */
    suspend fun isUsernameExists(username: String): Boolean {
        return userDao.getUserByUsername(username) != null
    }

    /**
     * Check if an email already exists.
     */
    suspend fun isEmailExists(email: String): Boolean {
        return userDao.getUserByEmail(email) != null
    }

    /**
     * Generate a unique 6-character invite code for parents.
     */
    private fun generateInviteCode(): String {
        return UUID.randomUUID().toString()
            .replace("-", "")
            .substring(0, 6)
            .uppercase()
    }
}
