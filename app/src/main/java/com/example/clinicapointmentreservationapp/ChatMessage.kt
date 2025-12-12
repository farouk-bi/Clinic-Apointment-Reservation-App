package com.example.clinicapointmentreservationapp

import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

data class ChatMessage(
    val message: String = "",
    val senderId: String = "",
    @ServerTimestamp val timestamp: Date? = null
)
