package com.example.clinicapointmentreservationapp

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class PatientAppointmentsFragment : Fragment() {

    private lateinit var db: FirebaseFirestore
    private lateinit var auth: FirebaseAuth
    private lateinit var appointmentsRecyclerView: RecyclerView
    private lateinit var noAppointmentsTextView: TextView
    private lateinit var appointmentAdapter: AppointmentAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_patient_appointments, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        db = FirebaseFirestore.getInstance()
        auth = FirebaseAuth.getInstance()
        appointmentsRecyclerView = view.findViewById(R.id.appointments_recycler_view)
        noAppointmentsTextView = view.findViewById(R.id.no_appointments_text_view)

        // Set up RecyclerView
        appointmentsRecyclerView.layoutManager = LinearLayoutManager(context)
        appointmentAdapter = AppointmentAdapter(emptyList(), "patient") { appointment ->
            showCancelConfirmationDialog(appointment)
        }
        appointmentsRecyclerView.adapter = appointmentAdapter

        loadAppointments()
    }

    private fun loadAppointments() {
        val patientId = auth.currentUser?.uid ?: return
        db.collection("appointments")
            .whereEqualTo("patientId", patientId)
            .get()
            .addOnSuccessListener { documents ->
                val appointments = documents.toObjects(Appointment::class.java)
                appointmentAdapter.updateAppointments(appointments)
                updateEmptyView(appointments)
            }
    }

    private fun showCancelConfirmationDialog(appointment: Appointment) {
        AlertDialog.Builder(requireContext())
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
                    Toast.makeText(context, "Appointment canceled successfully", Toast.LENGTH_SHORT).show()
                    loadAppointments() // Refresh the list
                }
            }
            .addOnFailureListener { e ->
                Toast.makeText(context, "Error canceling appointment: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun updateEmptyView(appointments: List<Appointment>) {
        if (appointments.isEmpty()) {
            noAppointmentsTextView.visibility = View.VISIBLE
            appointmentsRecyclerView.visibility = View.GONE
        } else {
            noAppointmentsTextView.visibility = View.GONE
            appointmentsRecyclerView.visibility = View.VISIBLE
        }
    }
}