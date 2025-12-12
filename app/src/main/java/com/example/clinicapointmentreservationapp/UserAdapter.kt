package com.example.clinicapointmentreservationapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class UserAdapter(
    private var users: List<User>
) : RecyclerView.Adapter<UserAdapter.UserViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.user_item, parent, false)
        return UserViewHolder(view)
    }

    override fun onBindViewHolder(holder: UserViewHolder, position: Int) {
        val user = users[position]
        holder.userNameTextView.text = user.name
        holder.userEmailTextView.text = user.email

        val avatarResId = if (user.role == "Doctor") {
            R.drawable.ic_doctor_avatar
        } else {
            R.drawable.ic_patient_avatar
        }
        holder.userAvatarImageView.setImageResource(avatarResId)
    }

    override fun getItemCount() = users.size

    fun updateUsers(newUsers: List<User>) {
        users = newUsers
        notifyDataSetChanged()
    }

    class UserViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val userAvatarImageView: ImageView = itemView.findViewById(R.id.user_avatar_image_view)
        val userNameTextView: TextView = itemView.findViewById(R.id.user_name_text_view)
        val userEmailTextView: TextView = itemView.findViewById(R.id.user_email_text_view)
    }
}