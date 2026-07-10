package com.example.littlehabits

import android.app.AlertDialog
import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView

class HabitAdapter(private val habits: MutableList<Habit>) : RecyclerView.Adapter<HabitAdapter.HabitViewHolder>() {

    class HabitViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvHabitName: TextView = itemView.findViewById(R.id.tvHabitName)
        val cbHabitDone: CheckBox = itemView.findViewById(R.id.cbHabitDone)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HabitViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_habit, parent, false)
        return HabitViewHolder(view)
    }

    override fun onBindViewHolder(holder: HabitViewHolder, position: Int) {
        val currentHabit = habits[position]
        holder.tvHabitName.text = currentHabit.name

        holder.cbHabitDone.setOnCheckedChangeListener(null)
        holder.cbHabitDone.isChecked = currentHabit.isCompleted

        updateTextStrikethrough(holder.tvHabitName, currentHabit.isCompleted)

        holder.cbHabitDone.setOnCheckedChangeListener { _, isChecked ->
            currentHabit.isCompleted = isChecked
            updateTextStrikethrough(holder.tvHabitName, isChecked)

            val context = holder.itemView.context
            if (context is MainActivity) {
                context.saveData()
                context.updateProgressHeader()
            }
        }

        holder.itemView.setOnLongClickListener {
            val context = holder.itemView.context
            AlertDialog.Builder(context)
                .setTitle("Delete Habit")
                .setMessage("Are you sure you want to delete \"${currentHabit.name}\"?")
                .setPositiveButton("Delete") { _, _ ->
                    val currentPosition = holder.adapterPosition
                    if (currentPosition != RecyclerView.NO_POSITION) {
                        habits.removeAt(currentPosition)
                        notifyItemRemoved(currentPosition)
                        if (context is MainActivity) {
                            context.saveData()
                            context.updateProgressHeader()
                        }
                    }
                }
                .setNegativeButton("Cancel", null)
                .show()
            true
        }
    }

    override fun getItemCount(): Int {
        return habits.size
    }

    private fun updateTextStrikethrough(textView: TextView, isCompleted: Boolean) {
        if (isCompleted) {
            textView.paintFlags = textView.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
            textView.setTextColor(ContextCompat.getColor(textView.context, android.R.color.darker_gray))
        } else {
            textView.paintFlags = textView.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
            textView.setTextColor(ContextCompat.getColor(textView.context, android.R.color.black))
        }
    }
}