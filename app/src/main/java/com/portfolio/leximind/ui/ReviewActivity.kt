package com.portfolio.leximind.ui

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import com.portfolio.leximind.LexiMindApplication
import com.portfolio.leximind.data.entity.Word
import com.portfolio.leximind.databinding.ActivityReviewBinding
import com.portfolio.leximind.databinding.ItemReviewCardBinding
import com.portfolio.leximind.ui.viewmodel.WordViewModel
import com.portfolio.leximind.ui.viewmodel.WordViewModelFactory

class ReviewActivity : AppCompatActivity() {

    private lateinit var binding: ActivityReviewBinding
    private val wordViewModel: WordViewModel by viewModels {
        WordViewModelFactory((application as LexiMindApplication).repository)
    }

    private var loadedOnce = false
    private var words: List<Word> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityReviewBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBack.setOnClickListener { finish() }
        binding.btnEmptyBack.setOnClickListener { finish() }

        val adapter = ReviewCardAdapter { word, result ->
            wordViewModel.updateReviewStatus(word, result)
            goNext()
        }
        binding.reviewPager.adapter = adapter

        binding.reviewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                updateProgress(position)
            }
        })

        wordViewModel.getWordsToReview(System.currentTimeMillis()).observe(this) { list ->
            if (loadedOnce) {
                return@observe
            }
            loadedOnce = true
            words = list
            adapter.submitList(list)
            updateEmptyState(list.isEmpty())
            updateProgress(0)
        }
    }

    private fun goNext() {
        val next = binding.reviewPager.currentItem + 1
        if (next < words.size) {
            binding.reviewPager.currentItem = next
        } else {
            Toast.makeText(this, "复习完成", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun updateProgress(position: Int) {
        val total = words.size
        if (total == 0) {
            binding.progressBar.progress = 0
            binding.progressBar.max = 1
            binding.tvProgressText.text = "0 / 0"
            return
        }
        val current = position + 1
        binding.progressBar.max = total
        binding.progressBar.progress = current
        binding.tvProgressText.text = "$current / $total"
    }

    private fun updateEmptyState(isEmpty: Boolean) {
        binding.emptyState.visibility = if (isEmpty) View.VISIBLE else View.GONE
        binding.reviewPager.visibility = if (isEmpty) View.GONE else View.VISIBLE
        binding.progressBar.visibility = if (isEmpty) View.GONE else View.VISIBLE
        binding.tvProgressText.visibility = if (isEmpty) View.GONE else View.VISIBLE
    }

    private class ReviewCardAdapter(
        private val onResult: (Word, Int) -> Unit
    ) : RecyclerView.Adapter<ReviewCardAdapter.ReviewViewHolder>() {

        private var words: List<Word> = emptyList()
        private val revealed = HashSet<Long>()

        fun submitList(newWords: List<Word>) {
            words = newWords
            revealed.clear()
            notifyDataSetChanged()
        }

        override fun onCreateViewHolder(parent: android.view.ViewGroup, viewType: Int): ReviewViewHolder {
            val binding = ItemReviewCardBinding.inflate(android.view.LayoutInflater.from(parent.context), parent, false)
            return ReviewViewHolder(binding, onResult, revealed)
        }

        override fun onBindViewHolder(holder: ReviewViewHolder, position: Int) {
            val word = words[position]
            holder.bind(word) {
                revealed.add(word.id)
                val adapterPosition = holder.bindingAdapterPosition
                if (adapterPosition != RecyclerView.NO_POSITION) {
                    notifyItemChanged(adapterPosition)
                }
            }
        }

        override fun getItemCount(): Int = words.size

        class ReviewViewHolder(
            private val binding: ItemReviewCardBinding,
            private val onResult: (Word, Int) -> Unit,
            private val revealed: MutableSet<Long>
        ) : RecyclerView.ViewHolder(binding.root) {

            fun bind(word: Word, onReveal: () -> Unit) {
                binding.tvWord.text = word.word
                binding.tvMeaning.text = formatMeaning(word)
                binding.tvExample.text = word.example ?: ""
                binding.tvMemoryTip.text = word.memoryTip ?: ""

                val isRevealed = revealed.contains(word.id)
                binding.btnReveal.visibility = if (isRevealed) View.GONE else View.VISIBLE
                binding.answerGroup.visibility = if (isRevealed) View.VISIBLE else View.GONE
                binding.llResultButtons.isEnabled = isRevealed
                setButtonsEnabled(isRevealed)

                binding.btnReveal.setOnClickListener { onReveal() }

                binding.btnHard.setOnClickListener { onResult(word, 2) }
                binding.btnModerate.setOnClickListener { onResult(word, 1) }
                binding.btnEasy.setOnClickListener { onResult(word, 0) }
            }

            private fun setButtonsEnabled(enabled: Boolean) {
                binding.btnHard.isEnabled = enabled
                binding.btnModerate.isEnabled = enabled
                binding.btnEasy.isEnabled = enabled
            }

            private fun formatMeaning(word: Word): String {
                val part = word.partOfSpeech?.trim().orEmpty()
                val meaning = word.meaning.trim()
                return if (part.isNotEmpty() && !meaning.startsWith(part)) {
                    "$part $meaning"
                } else {
                    meaning
                }
            }
        }
    }
}
