package com.example.littlehabits

data class Habit(
    val id: Int,
    val name: String,
    var isCompleted: Boolean = false
)