package com.example.littlehabits
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "habits")
data class Habit(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String, 
var isCompleted: Boolean = false, 
val totalTimerSeconds: Long = 1500, 
var remainingSeconds: Long = 1500 
)