package com.portfolio.leximind.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import com.portfolio.leximind.LexiMindApplication
import com.portfolio.leximind.data.entity.Word
import com.portfolio.leximind.databinding.FragmentImportBinding
import com.portfolio.leximind.ui.viewmodel.WordViewModel
import com.portfolio.leximind.ui.viewmodel.WordViewModelFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray

class ImportFragment : Fragment() {

    private var _binding: FragmentImportBinding? = null
    private val binding get() = _binding!!

    private val wordViewModel: WordViewModel by activityViewModels {
        WordViewModelFactory((requireActivity().application as LexiMindApplication).repository)
    }

    private var lastImportedIds: List<Long> = emptyList()

    private data class WordListTemplate(
        val id: String,
        val title: String,
        val description: String,
        val assetPath: String
    )

    private val templates = listOf(
        WordListTemplate("basic_200", "基础词表", "高频基础词汇", "wordlists/basic_200.json"),
        WordListTemplate("travel_120", "旅行词表", "旅行与出行常用词", "wordlists/travel_120.json"),
        WordListTemplate("tech_120", "科技词表", "常见科技术语", "wordlists/tech_120.json")
    )

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentImportBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.cardBasicTitle.text = templates[0].title
        binding.cardBasicDesc.text = templates[0].description
        binding.btnImportBasic.setOnClickListener { importTemplate(templates[0]) }

        binding.cardTravelTitle.text = templates[1].title
        binding.cardTravelDesc.text = templates[1].description
        binding.btnImportTravel.setOnClickListener { importTemplate(templates[1]) }

        binding.cardTechTitle.text = templates[2].title
        binding.cardTechDesc.text = templates[2].description
        binding.btnImportTech.setOnClickListener { importTemplate(templates[2]) }

        binding.btnUndoImport.setOnClickListener {
            undoLastImport()
        }

        updateUndoState()
    }

    private fun importTemplate(template: WordListTemplate) {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val words = withContext(Dispatchers.IO) {
                    loadTemplateWords(template.assetPath)
                }
                val insertedIds = wordViewModel.importWords(words)
                lastImportedIds = insertedIds
                updateUndoState()
                val message = if (insertedIds.isNotEmpty()) {
                    "导入成功：${insertedIds.size} 个单词"
                } else {
                    "没有可导入的新单词"
                }
                Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "导入失败", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun undoLastImport() {
        if (lastImportedIds.isEmpty()) {
            return
        }
        viewLifecycleOwner.lifecycleScope.launch {
            wordViewModel.deleteByIds(lastImportedIds)
            lastImportedIds = emptyList()
            updateUndoState()
            Toast.makeText(requireContext(), "已撤销上次导入", Toast.LENGTH_SHORT).show()
        }
    }

    private fun updateUndoState() {
        binding.btnUndoImport.isEnabled = lastImportedIds.isNotEmpty()
    }

    private fun loadTemplateWords(assetPath: String): List<Word> {
        val jsonText = requireContext().assets.open(assetPath).bufferedReader().use { it.readText() }
        val array = JSONArray(jsonText)
        val now = System.currentTimeMillis()
        val words = ArrayList<Word>(array.length())
        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            val word = obj.optString("word").trim()
            if (word.isEmpty()) {
                continue
            }
            words.add(
                Word(
                    word = word,
                    meaning = obj.optString("meaning", ""),
                    partOfSpeech = obj.optString("partOfSpeech", ""),
                    phonetic = obj.optString("phonetic", ""),
                    example = obj.optString("example", ""),
                    memoryTip = obj.optString("memoryTip", ""),
                    status = 0,
                    reviewLevel = 0,
                    nextReviewTime = now
                )
            )
        }
        return words
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
