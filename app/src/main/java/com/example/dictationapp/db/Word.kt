package com.example.dictationapp.db

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Represents a single dictation word in the database.
 *
 * @property id Unique identifier for the word.
 * @property text The dictation word itself.
 * @property meaning The definition or meaning of the word.
 * @property audioFileName The name of the .mp3 file in assets (e.g., "word_001.mp3").
 * @property standard The educational standard (grade) this word is for (1-10).
 * @property chapter The chapter or category the word belongs to.
 */
@Entity(tableName = "words")
data class Word(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val text: String,
    val meaning: String,
    val audioFileName: String,
    val standard: Int,
    val chapter: String
)
