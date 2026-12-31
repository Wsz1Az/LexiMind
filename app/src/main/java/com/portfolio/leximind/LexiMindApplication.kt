package com.portfolio.leximind

import android.app.Application
import com.portfolio.leximind.data.AppDatabase
import com.portfolio.leximind.network.AiService
import com.portfolio.leximind.repository.WordRepository

class LexiMindApplication : Application() {
    val database by lazy { AppDatabase.getDatabase(this) }
    val aiService by lazy { AiService.create() }
    val repository by lazy { WordRepository(database.wordDao(), aiService) }
}
