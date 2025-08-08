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
 * ViewModel for the MainActivity.
 * It fetches daily words from the repository and exposes them to the UI.
 */
class MainViewModel(private val repository: WordRepository) : ViewModel() {

    private val _dailyWords = MutableLiveData<List<Word>>()
    val dailyWords: LiveData<List<Word>> = _dailyWords

    private val _error = MutableLiveData<String>()
    val error: LiveData<String> = _error

    /**
     * Fetches the daily words for the given standard.
     */
    fun fetchDailyWords(standard: Int) {
        viewModelScope.launch {
            try {
                val words = repository.getDailyWords(standard)
                _dailyWords.postValue(words)
            } catch (e: Exception) {
                _error.postValue("Failed to load words: ${e.message}")
            }
        }
    }
}

/**
 * Factory for creating a MainViewModel with a WordRepository dependency.
 */
class MainViewModelFactory(private val repository: WordRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MainViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
