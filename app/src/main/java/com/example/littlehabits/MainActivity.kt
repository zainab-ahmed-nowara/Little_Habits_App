package com.example.littlehabits

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton

class MainActivity : AppCompatActivity() {

    private lateinit var habitAdapter: HabitAdapter
    private lateinit var repository: HabitRepository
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

        repository = HabitRepository(this)
        habitList = repository.loadHabits()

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
        repository.saveHabits(habitList)
    }

    fun updateProgressHeader() {
        if (habitList.isEmpty()) {
            tvProgressStatus.text = "No habits added yet!"
            return
        }
        val percentage = repository.calculateProgress(habitList)
        tvProgressStatus.text = "Today's Progress: $percentage%"
    }
}