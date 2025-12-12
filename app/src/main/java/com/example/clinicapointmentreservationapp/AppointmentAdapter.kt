package com.example.clinicapointmentreservationapp

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton

class AppointmentAdapter(
    private var appointments: List<Appointment>,
    private val userType: String, // "patient" or "doctor"
    private val onCancelClick: (Appointment) -> Unit
) : RecyclerView.Adapter<AppointmentAdapter.AppointmentViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AppointmentViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.appointment_item, parent, false)
        return AppointmentViewHolder(view)
    }

    override fun onBindViewHolder(holder: AppointmentViewHolder, position: Int) {
        val appointment = appointments[position]

        if (userType == "patient") {
            holder.primaryTextView.text = appointment.doctorName
            holder.secondaryTextView.text = appointment.doctorSpecialization
            holder.appointmentIcon.setImageResource(R.drawable.ic_doctor_avatar)
        } else {
            holder.primaryTextView.text = appointment.patientName
            holder.secondaryTextView.text = "Appointment"
            holder.appointmentIcon.setImageResource(R.drawable.ic_patient_avatar)
        }

        holder.appointmentTimeTextView.text = appointment.time
        holder.paymentStatusTextView.text = "Payment: ${appointment.paymentStatus}"

        if (appointment.paymentStatus == "Paid") {
            holder.paymentStatusTextView.setTextColor(Color.GREEN)
        } else {
            holder.paymentStatusTextView.setTextColor(Color.RED)
        }

        holder.cancelButton.setOnClickListener { onCancelClick(appointment) }
    }

    override fun getItemCount() = appointments.size

    fun updateAppointments(newAppointments: List<Appointment>) {
        appointments = newAppointments
        notifyDataSetChanged()
    }

    class AppointmentViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val appointmentIcon: ImageView = itemView.findViewById(R.id.appointment_icon)
        val primaryTextView: TextView = itemView.findViewById(R.id.primary_text_view)
        val secondaryTextView: TextView = itemView.findViewById(R.id.secondary_text_view)
        val paymentStatusTextView: TextView = itemView.findViewById(R.id.payment_status_text_view)
        val appointmentTimeTextView: TextView = itemView.findViewById(R.id.appointment_time_text_view)
        val cancelButton: MaterialButton = itemView.findViewById(R.id.cancel_button)
    }
}