package com.example.littlehabits

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class MainActivity : AppCompatActivity() {

    private lateinit var habitAdapter: HabitAdapter
    private var habitList = mutableListOf<Habit>()
    private lateinit var tvProgressStatus: TextView

    private val addHabitLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == RESULT_OK) {
            val data: Intent? = result.data
            val habitName = data?.getStringExtra("HABIT_NAME")

            if (habitName != null) {
                val newId = habitList.size + 1
                habitList.add(Habit(newId, habitName, false))

                habitAdapter.notifyItemInserted(habitList.size - 1)
                saveData()
                updateProgressHeader()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        loadData()

        tvProgressStatus = findViewById(R.id.tvProgressStatus)
        val rvHabits = findViewById<RecyclerView>(R.id.rvHabits)
        val fabAddHabit = findViewById<FloatingActionButton>(R.id.fabAddHabit)

        rvHabits.layoutManager = LinearLayoutManager(this)
        habitAdapter = HabitAdapter(habitList)
        rvHabits.adapter = habitAdapter

        fabAddHabit.setOnClickListener {
            val intent = Intent(this, AddHabitActivity::class.java)
            addHabitLauncher.launch(intent)
        }

        updateProgressHeader()
    }

    fun saveData() {
        val sharedPreferences = getSharedPreferences("shared_prefs", Context.MODE_PRIVATE)
        val editor = sharedPreferences.edit()
        val gson = Gson()
        val json = gson.toJson(habitList)
        editor.putString("habit_list", json)
        editor.apply()
    }

    fun updateProgressHeader() {
        if (habitList.isEmpty()) {
            tvProgressStatus.text = "No habits added yet!"
            return
        }
        val completedCount = habitList.count { it.isCompleted }
        val percentage = (completedCount * 100) / habitList.size
        tvProgressStatus.text = "Today's Progress: $percentage%"
    }

    private fun loadData() {
        val sharedPreferences = getSharedPreferences("shared_prefs", Context.MODE_PRIVATE)
        val gson = Gson()
        val json = sharedPreferences.getString("habit_list", null)
        val type = object : TypeToken<ArrayList<Habit>>() {}.type

        if (json != null) {
            habitList = gson.fromJson(json, type)
        } else {
            habitList = mutableListOf(
                Habit(1, "Study Kotlin", false),
                Habit(2, "Study UX", false)
            )
        }
    }
}