package com.example.project3.data.database

import androidx.room.TypeConverter
import com.example.project3.data.entities.UserType

/**
 * Type converters for Room database.
 * Converts custom types to database-compatible types and vice versa.
 */
class Converters {

    /**
     * Convert UserType enum to String for database storage.
     */
    @TypeConverter
    fun fromUserType(userType: UserType): String {
        return userType.name
    }

    /**
     * Convert String from database to UserType enum.
     */
    @TypeConverter
    fun toUserType(value: String): UserType {
        return UserType.valueOf(value)
    }
}
