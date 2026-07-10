package com.example.littlehabits

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.textfield.TextInputEditText

class AddHabitActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_habit)

        val etHabitName = findViewById<TextInputEditText>(R.id.etHabitName)
        val etDuration = findViewById<TextInputEditText>(R.id.etDuration)
        val btnSaveHabit = findViewById<Button>(R.id.btnSaveHabit)

        btnSaveHabit.setOnClickListener {
            val habitName = etHabitName.text.toString().trim()
            val durationText = etDuration.text.toString().trim()

            if (habitName.isEmpty()) {
                Toast.makeText(this, "Please write a habit name first!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Default to 25 minutes if duration field is left blank
            val minutes = if (durationText.isNotEmpty()) durationText.toLong() else 25L
            val totalSeconds = minutes * 60

            val resultIntent = Intent()
            resultIntent.putExtra("HABIT_NAME", habitName)
            resultIntent.putExtra("HABIT_DURATION", totalSeconds)
            setResult(RESULT_OK, resultIntent)
            finish()
        }
    }
}