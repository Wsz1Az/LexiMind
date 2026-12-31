package com.portfolio.leximind.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "review_records")
data class ReviewRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val wordId: Long,
    val reviewDate: Long = System.currentTimeMillis(),
    val reviewResult: Int // 0: 已掌握, 1: 模糊, 2: 未掌握
)
