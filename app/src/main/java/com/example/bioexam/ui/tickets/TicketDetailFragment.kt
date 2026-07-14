package com.example.bioexam.ui.tickets

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.bioexam.R
import com.example.bioexam.data.ProgressManager
import com.example.bioexam.data.TicketsRepository
import com.example.bioexam.data.model.Question
import com.example.bioexam.databinding.FragmentTicketDetailBinding

class TicketDetailFragment : Fragment() {

    private var _binding: FragmentTicketDetailBinding? = null
    private val binding get() = _binding!!

    private lateinit var questions: List<Question>
    private var currentPosition = 0
    private var isAnswerVisible = false

    // Получаем ticketId из аргументов вручную
    private val ticketId: Int by lazy {
        arguments?.getInt("ticketId") ?: 1
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTicketDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Загружаем билеты и ищем нужный
        val ticket = TicketsRepository.getTickets(requireContext()).find { it.id == ticketId }

        if (ticket == null) {
            Toast.makeText(requireContext(), "Билет не найден", Toast.LENGTH_SHORT).show()
            requireActivity().onBackPressed()
            return
        }

        questions = ticket.questions
        binding.tvTicketTitle.text = ticket.title

        // Обновляем счётчик вопросов
        updateQuestionCounter()

        // Проверяем, выучен ли билет
        if (ProgressManager.isTicketLearned(ticketId)) {
            binding.btnMarkLearned.isEnabled = false
            binding.btnMarkLearned.text = "✅ Выучено!"
        }

        // Показываем первый вопрос
        showQuestion(0)

        // Кнопка "Показать ответ"
        binding.btnShowAnswer.setOnClickListener {
            if (!isAnswerVisible) {
                binding.tvAnswer.text = questions[currentPosition].answer
                binding.tvAnswer.visibility = View.VISIBLE
                binding.btnShowAnswer.text = "Скрыть ответ"
                isAnswerVisible = true
            } else {
                binding.tvAnswer.visibility = View.GONE
                binding.btnShowAnswer.text = "Показать ответ"
                isAnswerVisible = false
            }
        }

        // Кнопка "Назад"
        binding.btnPrev.setOnClickListener {
            if (currentPosition > 0) {
                currentPosition--
                showQuestion(currentPosition)
                // Скрываем ответ при переключении
                binding.tvAnswer.visibility = View.GONE
                binding.btnShowAnswer.text = "Показать ответ"
                isAnswerVisible = false
            } else {
                Toast.makeText(requireContext(), "Это первый вопрос", Toast.LENGTH_SHORT).show()
            }
        }

        // Кнопка "Далее"
        binding.btnNext.setOnClickListener {
            if (currentPosition < questions.size - 1) {
                currentPosition++
                showQuestion(currentPosition)
                // Скрываем ответ при переключении
                binding.tvAnswer.visibility = View.GONE
                binding.btnShowAnswer.text = "Показать ответ"
                isAnswerVisible = false
            } else {
                Toast.makeText(requireContext(), "Это последний вопрос!", Toast.LENGTH_SHORT).show()
            }
        }

        // Кнопка "Отметить как выученный"
        binding.btnMarkLearned.setOnClickListener {
            ProgressManager.markTicketLearned(ticketId)
            Toast.makeText(requireContext(), "✅ Билет отмечен как выученный!", Toast.LENGTH_SHORT).show()
            binding.btnMarkLearned.isEnabled = false
            binding.btnMarkLearned.text = "✅ Выучено!"
        }

        // Кнопка "Добавить в избранное"
        binding.btnAddFavorite.setOnClickListener {
            val question = questions[currentPosition]
            ProgressManager.toggleFavorite(question.id)
            val isFav = ProgressManager.isFavorite(question.id)
            binding.btnAddFavorite.text = if (isFav) "⭐ В избранном" else "⭐ Добавить в избранное"
            Toast.makeText(
                requireContext(),
                if (isFav) "Добавлено в избранное" else "Удалено из избранного",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun updateQuestionCounter() {
        val total = questions.size
        binding.tvQuestionCounter.text = "Вопрос ${currentPosition + 1} из $total"
    }

    private fun showQuestion(position: Int) {
        val question = questions[position]
        binding.tvQuestionText.text = question.text

        // Обновляем счётчик
        updateQuestionCounter()

        // Очищаем ответ
        binding.tvAnswer.text = ""
        binding.tvAnswer.visibility = View.GONE
        binding.btnShowAnswer.text = "Показать ответ"
        isAnswerVisible = false

        // Обновляем кнопку избранного для текущего вопроса
        val isFav = ProgressManager.isFavorite(question.id)
        binding.btnAddFavorite.text = if (isFav) "⭐ В избранном" else "⭐ Добавить в избранное"

        // Показываем подсказку для задач
        if (question.type == "TASK" && question.hint != null) {
            Toast.makeText(requireContext(), "💡 ${question.hint}", Toast.LENGTH_LONG).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}