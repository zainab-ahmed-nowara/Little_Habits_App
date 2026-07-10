package com.example.littlehabits

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class HabitRepository(context: Context) {

    private val sharedPreferences = context.getSharedPreferences("shared_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    fun saveHabits(habits: List<Habit>) {
        val json = gson.toJson(habits)
        sharedPreferences.edit().putString("habit_list", json).apply()
    }

    fun loadHabits(): MutableList<Habit> {
        val json = sharedPreferences.getString("habit_list", null)
        val type = object : TypeToken<ArrayList<Habit>>() {}.type

        return if (json != null) {
            gson.fromJson(json, type)
        } else {
            mutableListOf(
                Habit(1, "Study Kotlin", false, 1500, 1500),
                Habit(2, "Study UX", false, 1500, 1500)
            )
        }
    }

    fun calculateProgress(habits: List<Habit>): Int {
        if (habits.isEmpty()) return 0
        val completedCount = habits.count { it.isCompleted }
        return (completedCount * 100) / habits.size
    }
}