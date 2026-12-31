package com.portfolio.leximind.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import com.google.android.material.tabs.TabLayout
import com.portfolio.leximind.LexiMindApplication
import com.portfolio.leximind.R
import com.portfolio.leximind.data.entity.Word
import com.portfolio.leximind.databinding.FragmentWordListBinding
import com.portfolio.leximind.databinding.ItemWordBinding
import com.portfolio.leximind.ui.viewmodel.WordViewModel
import com.portfolio.leximind.ui.viewmodel.WordViewModelFactory

class WordListFragment : Fragment() {

    private var _binding: FragmentWordListBinding? = null
    private val binding get() = _binding!!
    
    private val wordViewModel: WordViewModel by activityViewModels {
        WordViewModelFactory((requireActivity().application as LexiMindApplication).repository)
    }
    private var currentLiveData: androidx.lifecycle.LiveData<List<Word>>? = null


    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentWordListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val adapter = WordAdapter { word ->
            // 点击单词：1. 选中该词 2. 滑动到首页卡片
            wordViewModel.selectWord(word)
            requireActivity().findViewById<ViewPager2>(R.id.viewPager)?.currentItem = 0
        }
        binding.rvWords.layoutManager = LinearLayoutManager(requireContext())
        binding.rvWords.adapter = adapter

        observeWords(0, adapter)

        binding.tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                tab?.let { observeWords(it.position, adapter) }
            }
            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })
    }

    private fun observeWords(status: Int, adapter: WordAdapter) {
        currentLiveData?.removeObservers(viewLifecycleOwner)
        val liveData = wordViewModel.getWordsByStatus(status)
        currentLiveData = liveData
        liveData.observe(viewLifecycleOwner) { words ->
            adapter.submitList(words)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    class WordAdapter(private val onWordClick: (Word) -> Unit) : RecyclerView.Adapter<WordAdapter.WordViewHolder>() {
        private var words: List<Word> = emptyList()

        fun submitList(newWords: List<Word>) {
            words = newWords
            notifyDataSetChanged()
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): WordViewHolder {
            val binding = ItemWordBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return WordViewHolder(binding, onWordClick)
        }

        override fun onBindViewHolder(holder: WordViewHolder, position: Int) {
            holder.bind(words[position])
        }

        override fun getItemCount(): Int = words.size

        class WordViewHolder(private val binding: ItemWordBinding, private val onWordClick: (Word) -> Unit) : RecyclerView.ViewHolder(binding.root) {
            fun bind(word: Word) {
                binding.tvWord.text = word.word
                binding.tvMeaning.text = formatMeaning(word)
                binding.root.setOnClickListener { onWordClick(word) }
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
