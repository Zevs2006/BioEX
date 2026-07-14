package com.example.bioexam.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.bioexam.R
import com.example.bioexam.data.ProgressManager
import com.example.bioexam.databinding.FragmentHomeBinding

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Билеты
        binding.cardTickets.setOnClickListener {
            findNavController().navigate(R.id.action_homeFragment_to_ticketsFragment)
        }

        // Тест
        binding.cardTest.setOnClickListener {
            findNavController().navigate(R.id.action_homeFragment_to_testFragment)
        }

        // Избранное
        binding.cardFavorites.setOnClickListener {
            findNavController().navigate(R.id.action_homeFragment_to_favoritesFragment)
        }

        // Статистика
        binding.cardStatistics.setOnClickListener {
            findNavController().navigate(R.id.action_homeFragment_to_statisticsFragment)
        }

        updateProgress()
    }

    private fun updateProgress() {
        val totalTickets = 28
        val learned = ProgressManager.getLearnedCount(totalTickets)
        val percent = if (totalTickets > 0) (learned * 100) / totalTickets else 0

        binding.tvProgressPercent.text = "$percent%"
        binding.progressBar.progress = percent

        val text = when {
            percent == 0 -> "Начни подготовку! 💪"
            percent < 30 -> "Хороший старт! 🚀"
            percent < 60 -> "Продолжай в том же духе! 💪"
            percent < 90 -> "Ты почти у цели! 🔥"
            else -> "Ты готов к экзамену! 🎉"
        }

        val tvProgressText = binding.root.findViewById<TextView>(R.id.tvProgressText)
        tvProgressText?.text = text
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}