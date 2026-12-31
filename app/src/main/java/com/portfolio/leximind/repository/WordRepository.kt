package com.portfolio.leximind.repository

import androidx.lifecycle.LiveData
import com.portfolio.leximind.data.dao.WordDao
import com.portfolio.leximind.data.entity.Word
import com.portfolio.leximind.network.AiMessage
import com.portfolio.leximind.network.AiRequest
import com.portfolio.leximind.network.AiResponseFormat
import com.portfolio.leximind.network.AiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

class WordRepository(
    private val wordDao: WordDao,
    private val aiService: AiService
) {
    val allWords: LiveData<List<Word>> = wordDao.getAllWords()

    suspend fun insert(word: Word): Long = withContext(Dispatchers.IO) {
        wordDao.insertWord(word)
    }

    suspend fun update(word: Word) = withContext(Dispatchers.IO) {
        wordDao.updateWord(word)
    }

    suspend fun delete(word: Word) = withContext(Dispatchers.IO) {
        wordDao.deleteWord(word)
    }

    suspend fun insertWordsDedup(words: List<Word>): List<Long> = withContext(Dispatchers.IO) {
        if (words.isEmpty()) {
            return@withContext emptyList()
        }

        val existing = wordDao.getAllWordTexts().map { it.lowercase() }.toHashSet()
        val deduped = words.filter { it.word.lowercase() !in existing }
        if (deduped.isEmpty()) {
            return@withContext emptyList()
        }
        wordDao.insertWords(deduped)
    }

    suspend fun deleteWordsByIds(ids: List<Long>) = withContext(Dispatchers.IO) {
        if (ids.isEmpty()) {
            return@withContext
        }
        wordDao.deleteWordsByIds(ids)
    }

    fun getWordsToReview(currentTime: Long): LiveData<List<Word>> {
        return wordDao.getWordsToReview(currentTime)
    }

    fun getWordsByStatus(status: Int): LiveData<List<Word>> {
        return wordDao.getWordsByStatus(status)
    }

    suspend fun analyzeWordWithAi(wordText: String): JSONObject? = withContext(Dispatchers.IO) {
        val key = com.portfolio.leximind.BuildConfig.AI_KEY
        if (key.isBlank()) return@withContext null
        val apiKey = "Bearer $key"
        val prompt = """
            Please analyze the English word "$wordText". 
            Return the result in JSON format with the following keys:
            "meaning" (All common Chinese translations, grouped by part of speech. 
                       Format example: "v. 学习；研究\nn. 书房；研究". 
                       Use standard abbreviations like n., v., adj., adv., etc. 
                       Each part of speech MUST start on a new line.),
            "phonetic" (IPA phonetic transcription),
            "example" (An English example sentence),
            "memoryTip" (A mnemonics or tip to remember this word).
            Only return the JSON object.
        """.trimIndent()

        val request = AiRequest(
            messages = listOf(
                AiMessage(role = "system", content = "You are a helpful English learning assistant. Output only JSON."),
                AiMessage(role = "user", content = prompt)
            ),
            response_format = AiResponseFormat(type = "json_object")
        )

        try {
            val response = aiService.getWordAnalysis(apiKey, request)
            val content = response.choices.firstOrNull()?.message?.content
            content?.let { JSONObject(it) }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
