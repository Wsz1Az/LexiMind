package com.portfolio.leximind.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "words")
data class Word(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val word: String,
    val meaning: String,
    val partOfSpeech: String? = null,
    val phonetic: String? = null,
    val example: String? = null,
    val memoryTip: String? = null,
    val status: Int = 0, // 0: 未掌握 (Unmastered), 1: 模糊 (Familiar), 2: 已掌握 (Mastered)
    val reviewLevel: Int = 0,
    val nextReviewTime: Long = System.currentTimeMillis()
)
