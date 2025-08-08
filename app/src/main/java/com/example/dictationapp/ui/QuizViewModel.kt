package com.example.dictationapp.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.dictationapp.db.Word
import com.example.dictationapp.repository.WordRepository
import kotlinx.coroutines.launch

/**
 * ViewModel for the QuizActivity.
 * It fetches quiz words from the repository and exposes them to the UI.
 */
class QuizViewModel(private val repository: WordRepository) : ViewModel() {

    private val _quizWords = MutableLiveData<List<Word>>()
    val quizWords: LiveData<List<Word>> = _quizWords

    private val _error = MutableLiveData<String>()
    val error: LiveData<String> = _error

    /**
     * Fetches the quiz words for the given standard.
     */
    fun fetchQuizWords(standard: Int) {
        viewModelScope.launch {
            try {
                val words = repository.getQuizWords(standard)
                _quizWords.postValue(words)
            } catch (e: Exception) {
                _error.postValue("Failed to load quiz words: ${e.message}")
            }
        }
    }
}

/**
 * Factory for creating a QuizViewModel with a WordRepository dependency.
 */
class QuizViewModelFactory(private val repository: WordRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(QuizViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return QuizViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
