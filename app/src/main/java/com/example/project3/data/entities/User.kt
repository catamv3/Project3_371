package com.example.project3.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entity representing a user in the educational game app.
 * Supports both parent and kid account types with parent-child linking.
 *
 * @property id Unique identifier for the user (auto-generated)
 * @property firstName User's first name
 * @property lastName User's last name
 * @property email User's email address
 * @property username Unique username for login
 * @property password User's password (in production, this should be hashed)
 * @property userType Type of account - either PARENT or KID
 * @property parentId Reference to parent user ID (only for KID accounts)
 * @property inviteCode Unique code for parents to share with their children
 */
@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val firstName: String,
    val lastName: String,
    val email: String,
    val username: String,
    val password: String,
    val userType: UserType,
    val parentId: Int? = null,
    val inviteCode: String? = null
)

/**
 * Enum representing the two types of user accounts in the system.
 */
enum class UserType {
    PARENT,
    KID
}
