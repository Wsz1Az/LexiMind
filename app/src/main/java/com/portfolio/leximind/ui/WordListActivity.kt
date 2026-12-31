package com.portfolio.leximind.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.tabs.TabLayout
import com.portfolio.leximind.LexiMindApplication
import com.portfolio.leximind.data.entity.Word
import com.portfolio.leximind.databinding.ActivityWordListBinding
import com.portfolio.leximind.databinding.ItemWordBinding
import com.portfolio.leximind.ui.viewmodel.WordViewModel
import com.portfolio.leximind.ui.viewmodel.WordViewModelFactory

class WordListActivity : AppCompatActivity() {

    private lateinit var binding: ActivityWordListBinding
    private val wordViewModel: WordViewModel by viewModels {
        WordViewModelFactory((application as LexiMindApplication).repository)
    }
    private var currentLiveData: androidx.lifecycle.LiveData<List<Word>>? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityWordListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 强力返回：明确指定回首页并清理当前页
        binding.btnBack.setOnClickListener {
            val intent = android.content.Intent(this, com.portfolio.leximind.MainActivity::class.java)
            intent.addFlags(android.content.Intent.FLAG_ACTIVITY_CLEAR_TOP or android.content.Intent.FLAG_ACTIVITY_SINGLE_TOP)
            startActivity(intent)
            finish()
        }

        val adapter = WordAdapter()
        binding.rvWords.layoutManager = LinearLayoutManager(this)
        binding.rvWords.adapter = adapter

        // Initial load for tab 0 (Unmastered)
        observeWords(0, adapter)

        binding.tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                android.util.Log.d("LexiMind", "Tab selected: ${tab?.position}")
                tab?.let { observeWords(it.position, adapter) }
            }
            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })
    }

    private fun observeWords(status: Int, adapter: WordAdapter) {
        // Remove previous observers
        currentLiveData?.removeObservers(this)
        
        // Get new LiveData and observe
        val liveData = wordViewModel.getWordsByStatus(status)
        currentLiveData = liveData
        liveData.observe(this) { words ->
            android.util.Log.d("LexiMind", "Words loaded for status $status: ${words.size}")
            adapter.submitList(words)
        }
    }

    class WordAdapter : RecyclerView.Adapter<WordAdapter.WordViewHolder>() {
        private var words: List<Word> = emptyList()

        fun submitList(newWords: List<Word>) {
            words = newWords
            notifyDataSetChanged()
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): WordViewHolder {
            val binding = ItemWordBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return WordViewHolder(binding)
        }

        override fun onBindViewHolder(holder: WordViewHolder, position: Int) {
            holder.bind(words[position])
        }

        override fun getItemCount(): Int = words.size

        class WordViewHolder(private val binding: ItemWordBinding) : RecyclerView.ViewHolder(binding.root) {
            fun bind(word: Word) {
                binding.tvWord.text = word.word
                binding.tvMeaning.text = formatMeaning(word)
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
