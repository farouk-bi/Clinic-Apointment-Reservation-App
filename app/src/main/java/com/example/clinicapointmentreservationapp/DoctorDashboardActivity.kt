package com.example.clinicapointmentreservationapp

import android.app.AlertDialog
import android.app.TimePickerDialog
import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.Button
import android.widget.CalendarView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.appbar.MaterialToolbar
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.*

class DoctorDashboardActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore
    private lateinit var toolbar: MaterialToolbar
    private lateinit var calendarView: CalendarView
    private lateinit var timeSlotsRecyclerView: RecyclerView
    private lateinit var appointmentsRecyclerView: RecyclerView
    private lateinit var addTimeSlotButton: Button
    private lateinit var noTimeSlotsTextView: TextView
    private lateinit var noAppointmentsTextView: TextView
    private lateinit var timeSlotAdapter: TimeSlotAdapter
    private lateinit var appointmentAdapter: AppointmentAdapter

    private val timeSlots = mutableListOf<String>()
    private val appointments = mutableListOf<Appointment>()
    private var selectedDate: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_doctor_dashboard)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        toolbar = findViewById(R.id.toolbar)
        calendarView = findViewById(R.id.calendar_view)
        timeSlotsRecyclerView = findViewById(R.id.time_slots_recycler_view)
        appointmentsRecyclerView = findViewById(R.id.appointments_recycler_view)
        addTimeSlotButton = findViewById(R.id.add_time_slot_button)
        noTimeSlotsTextView = findViewById(R.id.no_time_slots_text_view)
        noAppointmentsTextView = findViewById(R.id.no_appointments_text_view)

        setSupportActionBar(toolbar)

        // Set up RecyclerViews
        timeSlotsRecyclerView.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        timeSlotAdapter = TimeSlotAdapter(timeSlots) { timeSlot ->
            deleteTimeSlot(timeSlot)
        }
        timeSlotsRecyclerView.adapter = timeSlotAdapter

        appointmentsRecyclerView.layoutManager = LinearLayoutManager(this)
        appointmentAdapter = AppointmentAdapter(appointments, "doctor") { appointment ->
            showCancelConfirmationDialog(appointment)
        }
        appointmentsRecyclerView.adapter = appointmentAdapter

        // Get today's date
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        selectedDate = sdf.format(Date(calendarView.date))
        loadData(selectedDate)

        calendarView.setOnDateChangeListener { _, year, month, dayOfMonth ->
            val calendar = Calendar.getInstance()
            calendar.set(year, month, dayOfMonth)
            selectedDate = sdf.format(calendar.time)
            loadData(selectedDate)
        }

        addTimeSlotButton.setOnClickListener {
            showTimePickerDialog()
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.dashboard_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_profile -> {
                startActivity(Intent(this, ProfileActivity::class.java))
                true
            }
            R.id.action_messages -> {
                startActivity(Intent(this, MessagesActivity::class.java))
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun loadData(date: String) {
        loadTimeSlots(date)
        loadAppointments(date)
    }

    private fun loadTimeSlots(date: String) {
        val doctorId = auth.currentUser?.uid ?: return
        db.collection("doctors").document(doctorId).collection("availability").document(date)
            .get()
            .addOnSuccessListener { document ->
                timeSlots.clear()
                if (document.exists()) {
                    val slots = document.get("slots") as? List<String>
                    if (slots != null) {
                        timeSlots.addAll(slots)
                    }
                }
                timeSlotAdapter.notifyDataSetChanged()
                updateEmptyView(timeSlots, noTimeSlotsTextView, timeSlotsRecyclerView)
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Error loading time slots: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun loadAppointments(date: String) {
        val doctorId = auth.currentUser?.uid ?: return
        db.collection("appointments")
            .whereEqualTo("doctorId", doctorId)
            .whereEqualTo("date", date)
            .get()
            .addOnSuccessListener { documents ->
                appointments.clear()
                for (document in documents) {
                    val appointment = document.toObject(Appointment::class.java)
                    appointments.add(appointment)
                }
                appointmentAdapter.updateAppointments(appointments)
                updateEmptyView(appointments, noAppointmentsTextView, appointmentsRecyclerView)
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Error loading appointments: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun showCancelConfirmationDialog(appointment: Appointment) {
        AlertDialog.Builder(this)
            .setTitle("Cancel Appointment")
            .setMessage("Are you sure you want to cancel this appointment?")
            .setPositiveButton("Yes") { _, _ ->
                cancelAppointment(appointment)
            }
            .setNegativeButton("No", null)
            .show()
    }

    private fun cancelAppointment(appointment: Appointment) {
        db.collection("appointments").document(appointment.id).delete()
            .addOnSuccessListener {
                // Add the time slot back to the doctor's availability
                val availabilityDocRef = db.collection("doctors").document(appointment.doctorId).collection("availability").document(appointment.date)
                db.runTransaction { transaction ->
                    val snapshot = transaction.get(availabilityDocRef)
                    val existingSlots = snapshot.get("slots") as? MutableList<String> ?: mutableListOf()
                    if (!existingSlots.contains(appointment.time)) {
                        existingSlots.add(appointment.time)
                        existingSlots.sort()
                        transaction.set(availabilityDocRef, mapOf("slots" to existingSlots))
                    }
                    null
                }.addOnSuccessListener {
                    Toast.makeText(this, "Appointment canceled successfully", Toast.LENGTH_SHORT).show()
                    loadData(selectedDate) // Refresh both lists
                }
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Error canceling appointment: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun <T> updateEmptyView(list: List<T>, emptyView: View, recyclerView: RecyclerView) {
        if (list.isEmpty()) {
            emptyView.visibility = View.VISIBLE
            recyclerView.visibility = View.GONE
        } else {
            emptyView.visibility = View.GONE
            recyclerView.visibility = View.VISIBLE
        }
    }

    private fun showTimePickerDialog() {
        val calendar = Calendar.getInstance()
        val hour = calendar.get(Calendar.HOUR_OF_DAY)
        val minute = calendar.get(Calendar.MINUTE)

        val timePickerDialog = TimePickerDialog(
            this,
            { _, selectedHour, selectedMinute ->
                val time = String.format("%02d:%02d", selectedHour, selectedMinute)
                addTimeSlot(time)
            },
            hour,
            minute,
            true
        )
        timePickerDialog.show()
    }

    private fun addTimeSlot(time: String) {
        val doctorId = auth.currentUser?.uid ?: return
        val availabilityDocRef = db.collection("doctors").document(doctorId).collection("availability").document(selectedDate)

        db.runTransaction { transaction ->
            val snapshot = transaction.get(availabilityDocRef)
            val existingSlots = snapshot.get("slots") as? MutableList<String> ?: mutableListOf()
            if (!existingSlots.contains(time)) {
                existingSlots.add(time)
                existingSlots.sort() // Keep the list sorted
                transaction.set(availabilityDocRef, mapOf("slots" to existingSlots))
            }
            null
        }.addOnSuccessListener {
            loadTimeSlots(selectedDate)
        }.addOnFailureListener { e ->
            Toast.makeText(this, "Error adding time slot: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }


    private fun deleteTimeSlot(time: String) {
        val doctorId = auth.currentUser?.uid ?: return
        val availabilityDocRef = db.collection("doctors").document(doctorId).collection("availability").document(selectedDate)

        db.runTransaction { transaction ->
            val snapshot = transaction.get(availabilityDocRef)
            val existingSlots = snapshot.get("slots") as? MutableList<String>
            if (existingSlots != null && existingSlots.contains(time)) {
                existingSlots.remove(time)
                transaction.set(availabilityDocRef, mapOf("slots" to existingSlots))
            }
            null
        }.addOnSuccessListener {
            loadTimeSlots(selectedDate)
        }.addOnFailureListener { e ->
            Toast.makeText(this, "Error deleting time slot: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }
}