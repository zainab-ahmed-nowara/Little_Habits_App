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
        val btnSaveHabit = findViewById<Button>(R.id.btnSaveHabit)

        btnSaveHabit.setOnClickListener {
            val habitName = etHabitName.text.toString().trim()

            if (habitName.isNotEmpty()) {
                // إرسال البيانات للخلف عبر الـ Intent
                val resultIntent = Intent()
                resultIntent.putExtra("HABIT_NAME", habitName)
                setResult(RESULT_OK, resultIntent)
                finish() // إغلاق هذه الشاشة والعودة للشاشة السابقة
            } else {
                Toast.makeText(this, "من فضلكِ اكتب اسم العادة أولاً!", Toast.LENGTH_SHORT).show()
            }
        }
    }
}