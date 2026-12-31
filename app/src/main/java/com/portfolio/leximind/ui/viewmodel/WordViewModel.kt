package com.portfolio.leximind.ui.viewmodel

import androidx.lifecycle.*
import com.portfolio.leximind.data.entity.Word
import com.portfolio.leximind.repository.WordRepository
import kotlinx.coroutines.launch

class WordViewModel(private val repository: WordRepository) : ViewModel() {
    val allWords: LiveData<List<Word>> = repository.allWords

    private val _selectedWord = MutableLiveData<Word?>()
    val selectedWord: LiveData<Word?> = _selectedWord

    fun selectWord(word: Word?) {
        _selectedWord.value = word
    }

    fun insert(word: Word) = viewModelScope.launch {
        val id = repository.insert(word)
        // Trigger AI analysis (simulated for now)
        analyzeWord(id, word.word)
    }

    private fun analyzeWord(id: Long, wordText: String) = viewModelScope.launch {
        val json = repository.analyzeWordWithAi(wordText)
        if (json != null) {
            val analyzedWord = Word(
                id = id,
                word = wordText,
                meaning = json.optString("meaning", "No meaning found"),
                partOfSpeech = json.optString("partOfSpeech", ""),
                phonetic = json.optString("phonetic", ""),
                example = json.optString("example", ""),
                memoryTip = json.optString("memoryTip", "")
            )
            repository.update(analyzedWord)
        } else {
            // Handle error, maybe update with "Analysis failed"
            val errorWord = Word(
                id = id,
                word = wordText,
                meaning = "AI Analysis failed. Check your network.",
                phonetic = ""
            )
            repository.update(errorWord)
        }
    }

    fun updateReviewStatus(word: Word, result: Int) = viewModelScope.launch {
        // result: 0: 已掌握, 1: 模糊, 2: 未掌握 (matching button order in UI)
        val newStatus = when (result) {
            0 -> 2 // 已掌握
            1 -> 1 // 模糊
            else -> 0 // 未掌握
        }

        val newLevel = when (result) {
            0 -> word.reviewLevel + 1 // Easy
            1 -> word.reviewLevel // Moderate
            else -> 0 // Hard
        }
        
        val intervals = listOf(5, 30, 720, 1440, 2880, 5760, 11520)
        val nextInterval = if (newLevel < intervals.size) intervals[newLevel] else intervals.last() * 2
        
        val updatedWord = word.copy(
            status = newStatus,
            reviewLevel = newLevel,
            nextReviewTime = System.currentTimeMillis() + nextInterval * 60 * 1000
        )
        repository.update(updatedWord)
    }

    fun getWordsByStatus(status: Int): LiveData<List<Word>> {
        return repository.getWordsByStatus(status)
    }

    fun getWordsToReview(currentTime: Long): LiveData<List<Word>> {
        return repository.getWordsToReview(currentTime)
    }

    fun delete(word: Word) = viewModelScope.launch {
        repository.delete(word)
    }

    suspend fun importWords(words: List<Word>): List<Long> {
        return repository.insertWordsDedup(words)
    }

    suspend fun deleteByIds(ids: List<Long>) {
        repository.deleteWordsByIds(ids)
    }
}

class WordViewModelFactory(private val repository: WordRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(WordViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return WordViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
