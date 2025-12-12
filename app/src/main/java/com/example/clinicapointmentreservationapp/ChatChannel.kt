package com.example.clinicapointmentreservationapp

import com.google.firebase.firestore.DocumentId

data class ChatChannel(
    @DocumentId val id: String = "",
    val userIds: List<String> = emptyList(),
    val lastMessage: String? = null
)
