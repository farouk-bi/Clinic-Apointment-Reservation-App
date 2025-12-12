package com.example.clinicapointmentreservationapp

import com.google.firebase.firestore.DocumentId

data class Patient(
    @DocumentId val uid: String = "",
    val name: String = "",
    val email: String = "",
    val fcmToken: String = ""
)
