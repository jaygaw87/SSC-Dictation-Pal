package com.example.dictationapp.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.dictationapp.R
import com.example.dictationapp.db.Word

class WordAdapter(
    private var words: List<Word>,
    private val onPlayAudio: (Word) -> Unit,
    private val onShowHint: (Word, TextView) -> Unit
) : RecyclerView.Adapter<WordAdapter.WordViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): WordViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_word, parent, false)
        return WordViewHolder(view)
    }

    override fun onBindViewHolder(holder: WordViewHolder, position: Int) {
        val word = words[position]
        holder.bind(word)
    }

    override fun getItemCount(): Int = words.size

    fun updateWords(newWords: List<Word>) {
        words = newWords
        notifyDataSetChanged()
    }

    inner class WordViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val wordText: TextView = itemView.findViewById(R.id.tv_word)
        private val meaningText: TextView = itemView.findViewById(R.id.tv_meaning)
        private val playAudioBtn: ImageButton = itemView.findViewById(R.id.btn_play_audio)
        private val hintBtn: ImageButton = itemView.findViewById(R.id.btn_hint)

        fun bind(word: Word) {
            wordText.text = word.text
            meaningText.visibility = View.INVISIBLE // Default state
            meaningText.text = word.meaning

            playAudioBtn.setOnClickListener {
                onPlayAudio(word)
            }

            hintBtn.setOnClickListener {
                // Pass the specific TextView to be made visible
                onShowHint(word, meaningText)
            }
        }
    }
}
