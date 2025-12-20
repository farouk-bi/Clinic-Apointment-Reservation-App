package com.example.clinicapointmentreservationapp

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.CalendarView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.appbar.MaterialToolbar
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.*

class BookingActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore
    private lateinit var toolbar: MaterialToolbar
    private lateinit var doctorNameTextView: TextView
    private lateinit var calendarView: CalendarView
    private lateinit var timeSlotsRecyclerView: RecyclerView
    private lateinit var bookAppointmentButton: Button
    private lateinit var timeSlotAdapter: BookingTimeSlotAdapter

    private var doctorId: String? = null
    private var doctorName: String? = null
    private var doctorSpecialization: String? = null
    private var patientName: String? = null
    private var selectedDate: String = ""
    private var selectedTimeSlot: String? = null
    private val timeSlots = mutableListOf<String>()

    private val paymentResultLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        if (it.resultCode == Activity.RESULT_OK) {
            bookAppointment("Paid")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_booking)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        doctorId = intent.getStringExtra("DOCTOR_ID")
        doctorName = intent.getStringExtra("DOCTOR_NAME")

        // Fetch patient name
        auth.currentUser?.uid?.let {
            db.collection("patients").document(it).get().addOnSuccessListener { document ->
                patientName = document.getString("name")
            }
        }

        // Fetch doctor specialization
        doctorId?.let {
            db.collection("doctors").document(it).get().addOnSuccessListener { document ->
                doctorSpecialization = document.getString("specialization")
            }
        }

        toolbar = findViewById(R.id.toolbar)
        doctorNameTextView = findViewById(R.id.doctor_name_text_view)
        calendarView = findViewById(R.id.calendar_view)
        timeSlotsRecyclerView = findViewById(R.id.time_slots_recycler_view)
        bookAppointmentButton = findViewById(R.id.book_appointment_button)

        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        doctorNameTextView.text = doctorName

        // Set up RecyclerView
        timeSlotsRecyclerView.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        timeSlotAdapter = BookingTimeSlotAdapter(timeSlots) { timeSlot ->
            selectedTimeSlot = timeSlot
        }
        timeSlotsRecyclerView.adapter = timeSlotAdapter

        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        selectedDate = sdf.format(Date(calendarView.date))
        loadAvailableTimeSlots(selectedDate)

        calendarView.setOnDateChangeListener { _, year, month, dayOfMonth ->
            val calendar = Calendar.getInstance()
            calendar.set(year, month, dayOfMonth)
            selectedDate = sdf.format(calendar.time)
            loadAvailableTimeSlots(selectedDate)
        }

        bookAppointmentButton.setOnClickListener {
            if (selectedTimeSlot != null) {
                showPaymentChoiceDialog()
            } else {
                Toast.makeText(this, "Please select a time slot", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showPaymentChoiceDialog() {
        AlertDialog.Builder(this)
            .setTitle("Payment Method")
            .setMessage("How would you like to pay?")
            .setPositiveButton("Pay Now") { _, _ ->
                val intent = Intent(this, PaymentActivity::class.java)
                paymentResultLauncher.launch(intent)
            }
            .setNegativeButton("Pay in Person") { _, _ ->
                bookAppointment("Pending")
            }
            .show()
    }

    private fun loadAvailableTimeSlots(date: String) {
        doctorId?.let {
            db.collection("doctors").document(it).collection("availability").document(date)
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
                }
        }
    }

    private fun bookAppointment(paymentStatus: String) {
        val currentUser = auth.currentUser
        if (currentUser == null) {
            Toast.makeText(this, "Error: You are not signed in. Please sign in and try again.", Toast.LENGTH_LONG).show()
            return
        }
        val patientId = currentUser.uid

        if (patientId == null || doctorId == null || selectedTimeSlot == null || patientName == null || doctorSpecialization == null) {
            Toast.makeText(this, "Booking failed. Please try again.", Toast.LENGTH_SHORT).show()
            return
        }

        val availabilityDocRef = db.collection("doctors").document(doctorId!!).collection("availability").document(selectedDate)
        val newAppointmentRef = db.collection("appointments").document()

        db.runTransaction { transaction ->
            val snapshot = transaction.get(availabilityDocRef)
            val existingSlots = snapshot.get("slots") as? MutableList<String> ?: mutableListOf()

            if (!existingSlots.contains(selectedTimeSlot)) {
                // This time slot is no longer available. The transaction will fail.
                return@runTransaction "slot_taken"
            }

            // If the slot is available, remove it and create the appointment
            existingSlots.remove(selectedTimeSlot)
            transaction.set(availabilityDocRef, mapOf("slots" to existingSlots))

            val appointment = Appointment(
                patientId = patientId,
                patientName = patientName!!,
                doctorId = doctorId!!,
                doctorName = doctorName!!,
                doctorSpecialization = doctorSpecialization!!,
                date = selectedDate,
                time = selectedTimeSlot!!,
                paymentStatus = paymentStatus
            )
            transaction.set(newAppointmentRef, appointment)

            "success"
        }.addOnSuccessListener { result ->
            if (result == "success") {
                showSuccessDialog()
            } else {
                Toast.makeText(this, "This time slot is no longer available. Please select another one.", Toast.LENGTH_LONG).show()
                loadAvailableTimeSlots(selectedDate) // Refresh the time slots
            }
        }.addOnFailureListener { e ->
            Toast.makeText(this, "Error booking appointment: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun showSuccessDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_success, null)
        val dialog = AlertDialog.Builder(this).setView(dialogView).create()

        val doneButton = dialogView.findViewById<Button>(R.id.done_button)
        doneButton.setOnClickListener {
            dialog.dismiss()
            finish()
        }

        dialog.show()
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}
