package com.example.clinicapointmentreservationapp

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore

class UserListFragment : Fragment() {

    private lateinit var db: FirebaseFirestore
    private lateinit var userListRecyclerView: RecyclerView
    private lateinit var userAdapter: UserAdapter
    private var userType: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            userType = it.getString(ARG_USER_TYPE)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_user_list, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        db = FirebaseFirestore.getInstance()
        userListRecyclerView = view.findViewById(R.id.user_list_recycler_view)

        // Set up RecyclerView
        userListRecyclerView.layoutManager = LinearLayoutManager(context)
        userAdapter = UserAdapter(emptyList())
        userListRecyclerView.adapter = userAdapter

        loadUsers()
    }

    private fun loadUsers() {
        val collection = userType ?: return
        db.collection(collection)
            .get()
            .addOnSuccessListener { documents ->
                val users = documents.map { document ->
                    val role = if (collection == "doctors") "Doctor" else "Patient"
                    document.toObject(User::class.java).copy(uid = document.id, role = role)
                }
                userAdapter.updateUsers(users)
            }
    }

    companion object {
        private const val ARG_USER_TYPE = "userType"

        @JvmStatic
        fun newInstance(userType: String) =
            UserListFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_USER_TYPE, userType)
                }
            }
    }
}
