package com.example.dictationapp.repository

import com.example.dictationapp.db.Word
import com.example.dictationapp.db.WordDao

/**
 * Repository for fetching words from the data source.
 * This class abstracts the data source (Room database) from the ViewModels.
 *
 * @param wordDao The Data Access Object for words.
 */
class WordRepository(private val wordDao: WordDao) {

    /**
     * Fetches the list of daily words for a given standard.
     *
     * @param standard The user's selected standard.
     * @return A list of daily words.
     */
    suspend fun getDailyWords(standard: Int): List<Word> {
        return wordDao.getDailyWords(standard)
    }

    /**
     * Fetches the list of quiz words for a given standard.
     *
     * @param standard The user's selected standard.
     * @return A list of quiz words.
     */
    suspend fun getQuizWords(standard: Int): List<Word> {
        return wordDao.getQuizWords(standard)
    }
}
