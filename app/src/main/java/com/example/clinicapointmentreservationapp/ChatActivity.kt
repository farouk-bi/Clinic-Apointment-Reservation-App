package com.example.clinicapointmentreservationapp

import android.os.Bundle
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

class ChatActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore
    private lateinit var toolbar: MaterialToolbar
    private lateinit var chatRecyclerView: RecyclerView
    private lateinit var messageEditText: EditText
    private lateinit var sendButton: MaterialButton
    private lateinit var chatMessageAdapter: ChatMessageAdapter

    private var channelId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_chat)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        channelId = intent.getStringExtra("CHANNEL_ID")

        toolbar = findViewById(R.id.toolbar)
        chatRecyclerView = findViewById(R.id.chat_recycler_view)
        messageEditText = findViewById(R.id.message_edit_text)
        sendButton = findViewById(R.id.send_button)

        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        // Set up RecyclerView
        chatRecyclerView.layoutManager = LinearLayoutManager(this)
        chatMessageAdapter = ChatMessageAdapter(emptyList(), auth.currentUser!!.uid)
        chatRecyclerView.adapter = chatMessageAdapter

        loadMessages()

        sendButton.setOnClickListener {
            sendMessage()
        }
    }

    private fun loadMessages() {
        channelId?.let {
            db.collection("chatChannels").document(it).collection("messages")
                .orderBy("timestamp", Query.Direction.ASCENDING)
                .addSnapshotListener { snapshots, e ->
                    if (e != null) {
                        // Handle error
                        return@addSnapshotListener
                    }

                    val messages = snapshots!!.toObjects(ChatMessage::class.java)
                    chatMessageAdapter.updateMessages(messages)
                    chatRecyclerView.scrollToPosition(messages.size - 1)
                }
        }
    }

    private fun sendMessage() {
        val messageText = messageEditText.text.toString().trim()
        if (messageText.isNotEmpty()) {
            val userId = auth.currentUser?.uid ?: return
            val message = ChatMessage(messageText, userId)

            channelId?.let {
                db.collection("chatChannels").document(it).collection("messages")
                    .add(message)
                    .addOnSuccessListener {
                        messageEditText.text.clear()
                    }

                // Update last message in channel
                db.collection("chatChannels").document(it).update("lastMessage", messageText)
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}