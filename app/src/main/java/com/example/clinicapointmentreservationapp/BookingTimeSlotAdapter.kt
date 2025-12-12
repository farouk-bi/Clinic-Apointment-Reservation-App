package com.example.clinicapointmentreservationapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton

class BookingTimeSlotAdapter(
    private val timeSlots: List<String>,
    private val onTimeSlotSelected: (String) -> Unit
) : RecyclerView.Adapter<BookingTimeSlotAdapter.TimeSlotViewHolder>() {

    private var selectedPosition = -1

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TimeSlotViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.time_slot_item, parent, false)
        return TimeSlotViewHolder(view)
    }

    override fun onBindViewHolder(holder: TimeSlotViewHolder, position: Int) {
        val timeSlot = timeSlots[position]
        holder.timeSlotButton.text = timeSlot
        holder.timeSlotButton.icon = null // Hide delete icon

        holder.timeSlotButton.isChecked = selectedPosition == position

        holder.timeSlotButton.setOnClickListener {
            selectedPosition = holder.adapterPosition
            onTimeSlotSelected(timeSlot)
            notifyDataSetChanged()
        }
    }

    override fun getItemCount() = timeSlots.size

    class TimeSlotViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val timeSlotButton: MaterialButton = itemView.findViewById(R.id.time_slot_button)
    }
}