package com.example.bioexam.ui.statistics

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.appcompat.app.AlertDialog
import com.example.bioexam.R
import com.example.bioexam.data.ProgressManager
import com.example.bioexam.databinding.FragmentStatisticsBinding

class StatisticsFragment : Fragment() {

    private var _binding: FragmentStatisticsBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentStatisticsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        updateStatistics()

        binding.btnResetProgress.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("Сбросить прогресс")
                .setMessage("Вы уверены? Все данные о выученных билетах и результатах тестов будут удалены.")
                .setPositiveButton("Сбросить") { _, _ ->
                    ProgressManager.resetProgress()
                    Toast.makeText(requireContext(), "Прогресс сброшен", Toast.LENGTH_SHORT).show()
                    updateStatistics()
                }
                .setNegativeButton("Отмена", null)
                .show()
        }
    }

    private fun updateStatistics() {
        val totalTickets = 28
        val totalQuestions = 84
        val learned = ProgressManager.getLearnedCount(totalTickets)
        val percent = if (totalTickets > 0) (learned * 100) / totalTickets else 0

        binding.tvLearned.text = "$learned / $totalTickets"
        binding.tvPercent.text = "$percent%"
        binding.progressBar.progress = percent

        val best = ProgressManager.getBestScore()
        val last = ProgressManager.getLastScore()
        val lastTotal = ProgressManager.getLastTotal()

        binding.tvBestScore.text = if (best > 0) "$best / $lastTotal" else "Нет данных"
        binding.tvLastScore.text = if (last > 0) "$last / $lastTotal" else "Нет данных"

        val history = ProgressManager.getHistory()
        if (history.isNotEmpty()) {
            val parts = history.split(",").filter { it.isNotEmpty() }
            val historyText = parts.take(10).joinToString(" → ")
            binding.tvHistory.text = historyText
        } else {
            binding.tvHistory.text = "Нет данных"
        }

        val advice = when {
            percent == 0 -> "Начни изучать билеты! 📚"
            percent < 30 -> "Хороший старт! Продолжай! 💪"
            percent < 60 -> "Ты на полпути! Не останавливайся! 🚀"
            percent < 90 -> "Осталось совсем немного! 🔥"
            else -> "🎉 Ты готов к экзамену! Отличная работа!"
        }
        binding.tvAdvice.text = advice
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}