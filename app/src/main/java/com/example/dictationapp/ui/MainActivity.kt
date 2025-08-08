package com.example.dictationapp.ui

import android.content.Intent
import android.content.res.AssetFileDescriptor
import android.media.MediaPlayer
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.dictationapp.ads.AdManager
import com.example.dictationapp.databinding.ActivityMainBinding
import com.example.dictationapp.db.AppDatabase
import com.example.dictationapp.repository.WordRepository
import com.google.android.gms.ads.AdRequest
import java.io.IOException

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var wordAdapter: WordAdapter
    private var mediaPlayer: MediaPlayer? = null

    private val viewModel: MainViewModel by viewModels {
        val db = AppDatabase.getInstance(applicationContext)
        val repository = WordRepository(db.wordDao())
        MainViewModelFactory(repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        observeViewModel()
        loadAds()

        val sharedPreferences = getSharedPreferences(StandardSelectionActivity.PREFS_NAME, MODE_PRIVATE)
        val userStandard = sharedPreferences.getInt(StandardSelectionActivity.KEY_USER_STANDARD, -1)

        if (userStandard != -1) {
            viewModel.fetchDailyWords(userStandard)
        } else {
            Toast.makeText(this, "Could not find user standard. Please restart the app.", Toast.LENGTH_LONG).show()
            // Optionally, navigate back to StandardSelectionActivity
        }

        binding.btnStartQuiz.setOnClickListener {
            AdManager.showInterstitialAd(this) {
                // This callback is executed when the ad is dismissed.
                val intent = Intent(this, QuizActivity::class.java)
                startActivity(intent)
            }
        }
    }

    private fun setupRecyclerView() {
        wordAdapter = WordAdapter(
            words = emptyList(),
            onPlayAudio = { word -> playAudio(word.audioFileName) },
            onShowHint = { word, meaningTextView ->
                AdManager.showRewardedAd(this) {
                    // This callback is executed when the user earns the reward.
                    meaningTextView.visibility = View.VISIBLE
                }
            }
        )
        binding.rvWords.apply {
            adapter = wordAdapter
            layoutManager = LinearLayoutManager(this@MainActivity)
        }
    }

    private fun observeViewModel() {
        viewModel.dailyWords.observe(this) { words ->
            wordAdapter.updateWords(words)
        }
        viewModel.error.observe(this) { error ->
            Toast.makeText(this, error, Toast.LENGTH_SHORT).show()
        }
    }

    private fun loadAds() {
        // Load Banner Ad
        val adRequest = AdRequest.Builder().build()
        binding.adViewBanner.loadAd(adRequest)

        // Pre-load Interstitial Ad
        AdManager.loadInterstitialAd(this)
        // Pre-load Rewarded Ad
        AdManager.loadRewardedAd(this)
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
            e.printStackTrace()
        }
    }

    override fun onDestroy() {
        mediaPlayer?.release()
        mediaPlayer = null
        super.onDestroy()
    }
}
