package com.portfolio.leximind.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.*;
import com.portfolio.leximind.data.entity.Word;
import java.util.List;

@Dao
public interface WordDao {
    @Query("SELECT * FROM words ORDER BY id DESC")
    LiveData<List<Word>> getAllWords();

    @Query("SELECT * FROM words WHERE status = :status ORDER BY id DESC")
    LiveData<List<Word>> getWordsByStatus(int status);

    @Query("SELECT * FROM words WHERE id = :id")
    Word getWordById(long id);

    @Query("SELECT word FROM words")
    List<String> getAllWordTexts();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insertWord(Word word);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    List<Long> insertWords(List<Word> words);

    @Query("DELETE FROM words WHERE id IN (:ids)")
    void deleteWordsByIds(List<Long> ids);

    @Update
    void updateWord(Word word);

    @Delete
    void deleteWord(Word word);

    @Query("SELECT * FROM words WHERE nextReviewTime <= :currentTime")
    LiveData<List<Word>> getWordsToReview(long currentTime);
}
