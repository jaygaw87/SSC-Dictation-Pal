package com.example.dictationapp.ui

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.view.View
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.example.dictationapp.databinding.ActivityStandardSelectionBinding

class StandardSelectionActivity : AppCompatActivity() {

    private lateinit var binding: ActivityStandardSelectionBinding
    private lateinit var sharedPreferences: SharedPreferences

    companion object {
        const val PREFS_NAME = "DictationAppPrefs"
        const val KEY_USER_STANDARD = "user_standard"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityStandardSelectionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sharedPreferences = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

        // If a standard is already saved, skip this screen and go to MainActivity
        if (sharedPreferences.contains(KEY_USER_STANDARD)) {
            navigateToMain()
            return
        }

        setupButtonListeners()
    }

    private fun setupButtonListeners() {
        val buttons = listOf(
            binding.buttonStd1, binding.buttonStd2, binding.buttonStd3, binding.buttonStd4,
            binding.buttonStd5, binding.buttonStd6, binding.buttonStd7, binding.buttonStd8,
            binding.buttonStd9, binding.buttonStd10
        )

        buttons.forEachIndexed { index, button ->
            val standard = index + 1
            button.setOnClickListener {
                saveStandardAndNavigate(standard)
            }
        }
    }

    private fun saveStandardAndNavigate(standard: Int) {
        sharedPreferences.edit().putInt(KEY_USER_STANDARD, standard).apply()
        navigateToMain()
    }

    private fun navigateToMain() {
        val intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
        finish() // Finish this activity so the user can't navigate back to it
    }
}
