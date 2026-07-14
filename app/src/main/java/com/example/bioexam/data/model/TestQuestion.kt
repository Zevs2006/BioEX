package com.example.bioexam.data.model

data class TestQuestion(
    val question: Question,
    val shuffledOptions: List<String>,
    val correctAnswer: String
)