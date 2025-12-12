package com.example.clinicapointmentreservationapp

import com.google.firebase.firestore.DocumentId

data class Doctor(
    @DocumentId val uid: String = "",
    val name: String = "",
    val email: String = "",
    val specialization: String = "",
    val fcmToken: String = ""
)
