package com.example.clinicapointmentreservationapp

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.appbar.MaterialToolbar
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class MessagesActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore
    private lateinit var toolbar: MaterialToolbar
    private lateinit var messagesRecyclerView: RecyclerView
    private lateinit var chatChannelAdapter: ChatChannelAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_messages)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        toolbar = findViewById(R.id.toolbar)
        messagesRecyclerView = findViewById(R.id.messages_recycler_view)

        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        // Set up RecyclerView
        messagesRecyclerView.layoutManager = LinearLayoutManager(this)
        chatChannelAdapter = ChatChannelAdapter(emptyList(), auth.currentUser!!.uid) { channel ->
            val intent = Intent(this, ChatActivity::class.java)
            intent.putExtra("CHANNEL_ID", channel.id)
            startActivity(intent)
        }
        messagesRecyclerView.adapter = chatChannelAdapter

        loadChatChannels()
    }

    private fun loadChatChannels() {
        val userId = auth.currentUser?.uid ?: return
        db.collection("chatChannels")
            .whereArrayContains("userIds", userId)
            .get()
            .addOnSuccessListener { documents ->
                val channels = documents.toObjects(ChatChannel::class.java)
                chatChannelAdapter.updateChannels(channels)
            }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}