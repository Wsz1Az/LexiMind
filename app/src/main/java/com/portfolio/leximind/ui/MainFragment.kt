package com.portfolio.leximind.ui

import android.content.Context
import android.content.Intent
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.portfolio.leximind.LexiMindApplication
import com.portfolio.leximind.data.entity.Word
import com.portfolio.leximind.databinding.FragmentMainBinding
import com.portfolio.leximind.ui.viewmodel.WordViewModel
import com.portfolio.leximind.ui.viewmodel.WordViewModelFactory
import kotlin.math.sqrt
import kotlin.random.Random

class MainFragment : Fragment() {

    private var _binding: FragmentMainBinding? = null
    private val binding get() = _binding!!

    private var currentWord: Word? = null
    private var reviewCandidates: List<Word> = emptyList()

    private var sensorManager: SensorManager? = null
    private var accelerometer: Sensor? = null
    private var lastShakeTime: Long = 0L
    private var accel = 0f
    private var currentAccel = SensorManager.GRAVITY_EARTH
    private var lastAccel = SensorManager.GRAVITY_EARTH
    
    private val wordViewModel: WordViewModel by activityViewModels {
        WordViewModelFactory((requireActivity().application as LexiMindApplication).repository)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentMainBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        sensorManager = requireContext().getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        accelerometer = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        // 优先显示被选中的单词
        wordViewModel.selectedWord.observe(viewLifecycleOwner) { word ->
            if (word != null) {
                currentWord = word
                updateUi(word)
            }
        }

        // 如果没有选中的，默认显示列表第一个；并维护可摇一摇的候选词
        wordViewModel.allWords.observe(viewLifecycleOwner) { words ->
            reviewCandidates = words.filter { it.status == 0 || it.status == 1 }
            if (words.isNotEmpty() && wordViewModel.selectedWord.value == null) {
                currentWord = words[0]
                updateUi(words[0])
            } else if (words.isEmpty()) {
                binding.tvWord.text = "请点击 + 添加单词"
                binding.tvMeaning.text = ""
            }
        }

        binding.btnEasy.setOnClickListener {
            currentWord?.let { wordViewModel.updateReviewStatus(it, 0) }
        }
        binding.btnModerate.setOnClickListener {
            currentWord?.let { wordViewModel.updateReviewStatus(it, 1) }
        }
        binding.btnHard.setOnClickListener {
            currentWord?.let { wordViewModel.updateReviewStatus(it, 2) }
        }

        binding.fabAdd.setOnClickListener {
            showAddWordDialog()
        }

        binding.btnDelete.setOnClickListener {
            currentWord?.let { word ->
                androidx.appcompat.app.AlertDialog.Builder(requireContext())
                    .setTitle("删除单词")
                    .setMessage("确定要删除 \"${word.word}\" 吗？")
                    .setPositiveButton("删除") { _, _ ->
                        wordViewModel.delete(word)
                        wordViewModel.selectWord(null) 
                    }
                    .setNegativeButton("取消", null)
                    .show()
            }
        }

        binding.btnReview.setOnClickListener {
            startActivity(Intent(requireContext(), ReviewActivity::class.java))
        }
    }

    private val shakeListener = object : SensorEventListener {
        override fun onSensorChanged(event: SensorEvent) {
            val x = event.values[0]
            val y = event.values[1]
            val z = event.values[2]
            lastAccel = currentAccel
            currentAccel = sqrt(x * x + y * y + z * z)
            val delta = currentAccel - lastAccel
            accel = accel * 0.9f + delta
            
            val now = System.currentTimeMillis()
            if (accel > 12 && now - lastShakeTime > 1000) {
                lastShakeTime = now
                pickRandomReviewWord()
            }
        }

        override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
    }

    private fun pickRandomReviewWord() {
        if (reviewCandidates.isEmpty()) {
            Toast.makeText(requireContext(), "暂无未掌握或模糊的单词", Toast.LENGTH_SHORT).show()
            return
        }

        val selected = if (reviewCandidates.size == 1) {
            reviewCandidates[0]
        } else {
            val filtered = reviewCandidates.filter { it.id != currentWord?.id }
            if (filtered.isNotEmpty()) filtered[Random.nextInt(filtered.size)] else reviewCandidates[0]
        }

        currentWord = selected
        wordViewModel.selectWord(selected)
        updateUi(selected)

        // 震动反馈
        try {
            val vibrator = requireContext().getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            if (vibrator?.hasVibrator() == true) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator.vibrate(VibrationEffect.createOneShot(100, VibrationEffect.DEFAULT_AMPLITUDE))
                } else {
                    @Suppress("DEPRECATION")
                    vibrator.vibrate(100)
                }
            }
        } catch (e: Exception) {}
        Toast.makeText(requireContext(), "摇一摇：随机切换单词", Toast.LENGTH_SHORT).show()
    }

    private fun updateUi(word: Word) {
        binding.tvWord.text = word.word
        binding.tvMeaning.text = word.meaning
        binding.tvPhonetic.text = word.phonetic ?: ""
        binding.tvExample.text = word.example ?: ""
        binding.tvMemoryTip.text = word.memoryTip ?: ""
    }

    private fun showAddWordDialog() {
        val editText = android.widget.EditText(requireContext())
        androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle("Add New Word")
            .setView(editText)
            .setPositiveButton("Add") { _, _ ->
                val wordText = editText.text.toString()
                if (wordText.isNotEmpty()) {
                    wordViewModel.insert(Word(word = wordText, meaning = "Analyzing..."))
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun onResume() {
        super.onResume()
        accelerometer?.let {
            sensorManager?.registerListener(shakeListener, it, SensorManager.SENSOR_DELAY_UI)
        }
    }

    override fun onPause() {
        super.onPause()
        sensorManager?.unregisterListener(shakeListener)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
