package com.example.dictationapp.db

import androidx.room.Dao
import androidx.room.Query

/**
 * Data Access Object (DAO) for the Word entity.
 * Defines the database interactions for fetching words.
 */
@Dao
interface WordDao {

    /**
     * Fetches a random list of 7 words for a given educational standard for the daily dictation.
     * @param standard The user's selected standard (1-10).
     * @return A list of Word objects.
     */
    @Query("SELECT * FROM words WHERE standard = :standard ORDER BY RANDOM() LIMIT 7")
    suspend fun getDailyWords(standard: Int): List<Word>

    /**
     * Fetches a random list of 15 words for a given educational standard for the weekend quiz.
     * @param standard The user's selected standard (1-10).
     * @return A list of Word objects.
     */
    @Query("SELECT * FROM words WHERE standard = :standard ORDER BY RANDOM() LIMIT 15")
    suspend fun getQuizWords(standard: Int): List<Word>
}
