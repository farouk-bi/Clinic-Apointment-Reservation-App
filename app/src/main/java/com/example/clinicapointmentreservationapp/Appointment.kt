package com.example.clinicapointmentreservationapp

import com.google.firebase.firestore.DocumentId

data class Appointment(
    @DocumentId val id: String = "",
    val patientId: String = "",
    val patientName: String = "",
    val doctorId: String = "",
    val doctorName: String = "",
    val doctorSpecialization: String = "",
    val date: String = "",
    val time: String = "",
    val status: String = "booked",
    val paymentStatus: String = "pending" // Added payment status
){
    constructor() : this("", "", "", "", "", "", "", "", "booked", "pending")
}