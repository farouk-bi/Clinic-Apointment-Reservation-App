package com.example.clinicapointmentreservationapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore

class ChatChannelAdapter(
    private var channels: List<ChatChannel>,
    private val currentUserId: String,
    private val onChannelClick: (ChatChannel) -> Unit
) : RecyclerView.Adapter<ChatChannelAdapter.ChatChannelViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChatChannelViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.chat_channel_item, parent, false)
        return ChatChannelViewHolder(view)
    }

    override fun onBindViewHolder(holder: ChatChannelViewHolder, position: Int) {
        val channel = channels[position]
        val otherUserId = channel.userIds.first { it != currentUserId }

        // Fetch the other user's name and set it
        val db = FirebaseFirestore.getInstance()
        db.collection("users").document(otherUserId).get().addOnSuccessListener { document ->
            val name = document.getString("name")
            holder.userNameTextView.text = name
            // You can also set the avatar here if you have a URL
        }

        holder.lastMessageTextView.text = channel.lastMessage
        holder.itemView.setOnClickListener { onChannelClick(channel) }
    }

    override fun getItemCount() = channels.size

    fun updateChannels(newChannels: List<ChatChannel>) {
        channels = newChannels
        notifyDataSetChanged()
    }

    class ChatChannelViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val userAvatarImageView: ImageView = itemView.findViewById(R.id.user_avatar_image_view)
        val userNameTextView: TextView = itemView.findViewById(R.id.user_name_text_view)
        val lastMessageTextView: TextView = itemView.findViewById(R.id.last_message_text_view)
    }
}