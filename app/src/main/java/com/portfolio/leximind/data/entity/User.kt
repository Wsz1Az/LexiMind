package com.portfolio.leximind.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val username: String,
    val dailyGoal: Int = 20,
    val totalWords: Int = 0,
    val streakDays: Int = 0
)
