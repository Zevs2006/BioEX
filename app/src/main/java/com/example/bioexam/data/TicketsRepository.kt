package com.example.bioexam.data

import android.content.Context
import android.util.Log
import com.example.bioexam.data.model.Ticket
import com.example.bioexam.data.model.Question
import com.google.gson.Gson
import com.google.gson.annotations.SerializedName

private const val TAG = "TicketsRepo"

// Обновлённые модели для парсинга JSON
data class TicketJson(
    @SerializedName("id")
    val id: Int,
    @SerializedName("questions")
    val questions: List<QuestionJson>
)

data class QuestionJson(
    @SerializedName("id")
    val id: Int,
    @SerializedName("text")
    val text: String,
    @SerializedName("answer")
    val answer: String,
    @SerializedName("type")
    val type: String,
    @SerializedName("hint")
    val hint: String? = null
)

data class TicketWrapper(
    @SerializedName("tickets")
    val tickets: List<TicketJson>
)

object TicketsRepository {

    private var cachedTickets: List<Ticket>? = null

    fun getTickets(context: Context): List<Ticket> {
        cachedTickets?.let {
            Log.d(TAG, "Возвращаем кэшированные билеты: ${it.size}")
            return it
        }

        return try {
            val jsonString = context.assets.open("tickets.json")
                .bufferedReader()
                .use { it.readText() }

            Log.d(TAG, "JSON загружен, длина: ${jsonString.length}")
            Log.d(TAG, "JSON: $jsonString")

            val wrapper = Gson().fromJson(jsonString, TicketWrapper::class.java)
            Log.d(TAG, "Распаршено билетов: ${wrapper.tickets.size}")

            cachedTickets = wrapper.tickets.map { ticketJson ->
                Ticket(
                    id = ticketJson.id,
                    title = "Билет №${ticketJson.id}",
                    questions = ticketJson.questions.map { questionJson ->
                        Question(
                            id = questionJson.id,
                            text = questionJson.text,
                            answer = questionJson.answer,
                            type = questionJson.type,
                            hint = questionJson.hint
                        )
                    }
                )
            }

            cachedTickets ?: emptyList()

        } catch (e: Exception) {
            Log.e(TAG, "Ошибка загрузки JSON", e)
            e.printStackTrace()
            // Если ошибка — возвращаем тестовые данные
            getTestTickets()
        }
    }

    // Тестовые данные на случай ошибки загрузки
    private fun getTestTickets(): List<Ticket> {
        Log.d(TAG, "Используем тестовые данные")
        return List(3) { index ->
            Ticket(
                id = index + 1,
                title = "Билет №${index + 1} (ТЕСТ)",
                questions = listOf(
                    Question(
                        id = (index * 3) + 1,
                        text = "Тестовый вопрос ${(index * 3) + 1}",
                        answer = "Тестовый ответ ${(index * 3) + 1}",
                        type = "THEORY"
                    ),
                    Question(
                        id = (index * 3) + 2,
                        text = "Тестовый вопрос ${(index * 3) + 2}",
                        answer = "Тестовый ответ ${(index * 3) + 2}",
                        type = "THEORY"
                    ),
                    Question(
                        id = (index * 3) + 3,
                        text = "Тестовый вопрос ${(index * 3) + 3}",
                        answer = "Тестовый ответ ${(index * 3) + 3}",
                        type = "TASK"
                    )
                )
            )
        }
    }
}