package com.example.bioexam.data.model

data class Ticket(
    val id: Int,
    val title: String,
    val questions: List<Question> = emptyList()
)

data class Question(
    val id: Int,
    val text: String,
    val answer: String,
    val type: String,  // "THEORY" или "TASK"
    val hint: String? = null
)