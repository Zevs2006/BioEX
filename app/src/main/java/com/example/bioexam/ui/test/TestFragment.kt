package com.example.bioexam.ui.test

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.bioexam.R
import com.example.bioexam.data.TicketsRepository
import com.example.bioexam.data.model.Question
import com.example.bioexam.data.model.TestQuestion
import com.example.bioexam.databinding.FragmentTestBinding

class TestFragment : Fragment() {

    private var _binding: FragmentTestBinding? = null
    private val binding get() = _binding!!

    private var testQuestions: List<TestQuestion> = emptyList()
    private var currentIndex = 0
    private var correctCount = 0

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTestBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Загружаем все вопросы
        val allQuestions = mutableListOf<Question>()
        TicketsRepository.getTickets(requireContext()).forEach { ticket ->
            allQuestions.addAll(ticket.questions)
        }

        // Генерируем варианты ответов
        testQuestions = allQuestions.map { question ->
            val options = generateOptions(question, allQuestions)
            TestQuestion(
                question = question,
                shuffledOptions = options.shuffled(),
                correctAnswer = question.answer
            )
        }.shuffled() // ← ПЕРЕМЕШИВАЕМ ВОПРОСЫ

        // Показываем первый вопрос
        showQuestion(0)

        // Кнопка "Проверить"
        binding.btnCheckAnswers.setOnClickListener {
            checkAnswers()
        }

        // Кнопка "Сбросить"
        binding.btnResetTest.setOnClickListener {
            resetTest()
        }
    }

    private fun generateOptions(question: Question, allQuestions: List<Question>): List<String> {
        val options = mutableListOf(question.answer)

        // Добавляем случайные неправильные ответы
        val wrongAnswers = allQuestions
            .filter { it.answer != question.answer }
            .map { it.answer }
            .shuffled()
            .take(3)

        options.addAll(wrongAnswers)
        return options.shuffled()
    }

    private fun updateProgress() {
        val total = testQuestions.size
        binding.tvProgress.text = "Вопрос ${currentIndex + 1} из $total"
        binding.tvScore.text = "✅ $correctCount / $total"
    }

    private fun checkAnswers() {
        val testQuestion = testQuestions.getOrNull(currentIndex) ?: return
        val selectedId = binding.questionOptions.checkedRadioButtonId

        if (selectedId == -1) {
            Toast.makeText(requireContext(), "Выберите вариант ответа", Toast.LENGTH_SHORT).show()
            return
        }

        val selectedRadioButton = binding.questionOptions.findViewById<RadioButton>(selectedId)
        val selectedAnswer = selectedRadioButton.text.toString()
        val isCorrect = selectedAnswer == testQuestion.correctAnswer

        if (isCorrect) {
            correctCount++
        }

        // Показываем правильный ответ
        Toast.makeText(
            requireContext(),
            if (isCorrect) "✅ Правильно!" else "❌ Неправильно. Правильный ответ: ${testQuestion.correctAnswer}",
            Toast.LENGTH_SHORT
        ).show()

        // Переходим к следующему вопросу
        if (currentIndex < testQuestions.size - 1) {
            currentIndex++
            showQuestion(currentIndex)
        } else {
            // Тест завершён — показываем результат
            showResult()
        }

        updateProgress()
    }

    private fun showQuestion(index: Int) {
        val testQuestion = testQuestions[index]
        binding.tvQuestionText.text = testQuestion.question.text

        // Очищаем предыдущие варианты
        binding.questionOptions.removeAllViews()

        // Добавляем варианты ответов
        testQuestion.shuffledOptions.forEach { option ->
            val radioButton = RadioButton(requireContext())
            radioButton.text = option
            radioButton.id = View.generateViewId()
            binding.questionOptions.addView(radioButton)
        }

        // Сбрасываем выбор
        binding.questionOptions.clearCheck()

        updateProgress()

        // Если тест был завершён, разблокируем кнопку
        if (!binding.btnCheckAnswers.isEnabled) {
            binding.btnCheckAnswers.isEnabled = true
            binding.btnCheckAnswers.text = "✅ Проверить"
        }
    }

    private fun resetTest() {
        currentIndex = 0
        correctCount = 0
        testQuestions = testQuestions.shuffled()
        binding.btnCheckAnswers.isEnabled = true
        binding.btnCheckAnswers.text = "✅ Проверить"
        showQuestion(0)
        Toast.makeText(requireContext(), "🔄 Тест сброшен", Toast.LENGTH_SHORT).show()
    }

    private fun showResult() {
        val total = testQuestions.size
        val percent = (correctCount * 100) / total

        val message = when {
            percent == 100 -> "🎉 ИДЕАЛЬНО! Ты знаешь всё!"
            percent >= 80 -> "🌟 Отлично! Ты хорошо подготовился!"
            percent >= 60 -> "💪 Неплохо! Есть куда расти!"
            percent >= 40 -> "📖 Повтори материал!"
            else -> "😅 Нужно больше практики!"
        }

        AlertDialog.Builder(requireContext())
            .setTitle("📊 Результат теста")
            .setMessage("""
                Правильных ответов: $correctCount из $total
                Процент: $percent%
                
                $message
            """.trimIndent())
            .setPositiveButton("Повторить") { _, _ ->
                resetTest()
            }
            .setNegativeButton("На главную") { _, _ ->
                findNavController().popBackStack()
            }
            .setCancelable(false)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}