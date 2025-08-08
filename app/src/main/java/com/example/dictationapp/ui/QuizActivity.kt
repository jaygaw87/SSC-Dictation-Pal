package com.example.dictationapp.ui

import android.content.res.AssetFileDescriptor
import android.media.MediaPlayer
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.dictationapp.ads.AdManager
import com.example.dictationapp.databinding.ActivityQuizBinding
import com.example.dictationapp.db.AppDatabase
import com.example.dictationapp.db.Word
import com.example.dictationapp.repository.WordRepository
import java.io.IOException

class QuizActivity : AppCompatActivity() {

    private lateinit var binding: ActivityQuizBinding
    private var mediaPlayer: MediaPlayer? = null
    private var quizWords: List<Word> = emptyList()
    private var currentWordIndex = 0
    private var score = 0

    private val viewModel: QuizViewModel by viewModels {
        val db = AppDatabase.getInstance(applicationContext)
        val repository = WordRepository(db.wordDao())
        QuizViewModelFactory(repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityQuizBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Pre-load the interstitial ad for the end of the quiz
        AdManager.loadInterstitialAd(this)

        observeViewModel()
        setupClickListeners()

        val sharedPreferences = getSharedPreferences(StandardSelectionActivity.PREFS_NAME, MODE_PRIVATE)
        val userStandard = sharedPreferences.getInt(StandardSelectionActivity.KEY_USER_STANDARD, -1)

        if (userStandard != -1) {
            viewModel.fetchQuizWords(userStandard)
        } else {
            Toast.makeText(this, "Could not find user standard.", Toast.LENGTH_LONG).show()
            finish()
        }
    }

    private fun observeViewModel() {
        viewModel.quizWords.observe(this) { words ->
            if (words.isNotEmpty()) {
                quizWords = words
                startQuiz()
            } else {
                Toast.makeText(this, "No quiz words found.", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
        viewModel.error.observe(this) { error ->
            Toast.makeText(this, error, Toast.LENGTH_SHORT).show()
        }
    }

    private fun startQuiz() {
        currentWordIndex = 0
        score = 0
        displayCurrentWord()
    }

    private fun displayCurrentWord() {
        if (currentWordIndex < quizWords.size) {
            val word = quizWords[currentWordIndex]
            binding.tvQuizProgress.text = "Word: ${currentWordIndex + 1} / ${quizWords.size}"
            binding.etAnswer.text?.clear()
            binding.tvFeedback.visibility = View.INVISIBLE
            binding.btnSubmitAnswer.text = "Submit"
            binding.btnSubmitAnswer.setOnClickListener { checkAnswer() }
            playAudio(word.audioFileName)
        } else {
            finishQuiz()
        }
    }

    private fun setupClickListeners() {
        binding.btnPlayQuizAudio.setOnClickListener {
            if (quizWords.isNotEmpty()) {
                playAudio(quizWords[currentWordIndex].audioFileName)
            }
        }
    }

    private fun checkAnswer() {
        val userAnswer = binding.etAnswer.text.toString().trim()
        val correctAnswer = quizWords[currentWordIndex].text

        if (userAnswer.equals(correctAnswer, ignoreCase = true)) {
            score++
            binding.tvFeedback.text = "Correct!"
            binding.tvFeedback.setTextColor(resources.getColor(android.R.color.holo_green_dark, null))
        } else {
            binding.tvFeedback.text = "Incorrect. The word was: $correctAnswer"
            binding.tvFeedback.setTextColor(resources.getColor(android.R.color.holo_red_dark, null))
        }
        binding.tvFeedback.visibility = View.VISIBLE
        binding.btnSubmitAnswer.text = "Next"
        binding.btnSubmitAnswer.setOnClickListener {
            currentWordIndex++
            displayCurrentWord()
        }
    }

    private fun finishQuiz() {
        val message = "You have completed the quiz!\nYour score: $score / ${quizWords.size}"
        AlertDialog.Builder(this)
            .setTitle("Quiz Finished")
            .setMessage(message)
            .setPositiveButton("OK") { dialog, _ ->
                dialog.dismiss()
                // Show ad after the user dismisses the dialog
                AdManager.showInterstitialAd(this) {
                    // This callback is executed when the ad is dismissed.
                    finish() // Close the QuizActivity
                }
            }
            .setCancelable(false)
            .show()
    }

    private fun playAudio(fileName: String) {
        mediaPlayer?.release()
        mediaPlayer = null
        try {
            val afd: AssetFileDescriptor = assets.openFd(fileName)
            mediaPlayer = MediaPlayer().apply {
                setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                prepare()
                start()
            }
            afd.close()
        } catch (e: IOException) {
            Toast.makeText(this, "Audio file not found: $fileName", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroy() {
        mediaPlayer?.release()
        mediaPlayer = null
        super.onDestroy()
    }
}
