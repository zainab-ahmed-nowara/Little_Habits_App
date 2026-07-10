package com.example.littlehabits

data class Habit(
    val id: Int,
    val name: String,
    var isCompleted: Boolean = false,
    val totalTimerSeconds: Long = 1500,
    var remainingSeconds: Long = 1500
)