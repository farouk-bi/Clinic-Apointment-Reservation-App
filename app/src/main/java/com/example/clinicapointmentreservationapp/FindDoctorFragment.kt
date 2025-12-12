package com.example.clinicapointmentreservationapp

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.appcompat.widget.SearchView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore

class FindDoctorFragment : Fragment() {

    private lateinit var db: FirebaseFirestore
    private lateinit var doctorSearchView: SearchView
    private lateinit var doctorsRecyclerView: RecyclerView
    private lateinit var doctorAdapter: DoctorAdapter
    private lateinit var emptyView: LinearLayout

    private val allDoctors = mutableListOf<Doctor>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_find_doctor, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        db = FirebaseFirestore.getInstance()

        doctorSearchView = view.findViewById(R.id.doctor_search_view)
        doctorsRecyclerView = view.findViewById(R.id.doctors_recycler_view)
        emptyView = view.findViewById(R.id.empty_view)

        // Set up RecyclerView
        doctorsRecyclerView.layoutManager = LinearLayoutManager(context)
        doctorAdapter = DoctorAdapter(emptyList()) { doctor ->
            val intent = Intent(context, BookingActivity::class.java)
            intent.putExtra("DOCTOR_ID", doctor.uid)
            intent.putExtra("DOCTOR_NAME", doctor.name)
            startActivity(intent)
        }
        doctorsRecyclerView.adapter = doctorAdapter

        loadAllDoctors()

        doctorSearchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                return false
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                filterDoctors(newText)
                return true
            }
        })
    }

    private fun loadAllDoctors() {
        db.collection("doctors")
            .get()
            .addOnSuccessListener { documents ->
                allDoctors.clear()
                for (document in documents) {
                    val doctor = document.toObject(Doctor::class.java).copy(uid = document.id)
                    allDoctors.add(doctor)
                }
                updateDoctorList(allDoctors)
            }
    }

    private fun filterDoctors(query: String?) {
        val filteredList = if (query.isNullOrEmpty()) {
            allDoctors
        } else {
            allDoctors.filter {
                it.name.contains(query, ignoreCase = true) || it.specialization.contains(query, ignoreCase = true)
            }
        }
        updateDoctorList(filteredList)
    }

    private fun updateDoctorList(doctors: List<Doctor>) {
        doctorAdapter.updateDoctors(doctors)
        if (doctors.isEmpty()) {
            emptyView.visibility = View.VISIBLE
            doctorsRecyclerView.visibility = View.GONE
        } else {
            emptyView.visibility = View.GONE
            doctorsRecyclerView.visibility = View.VISIBLE
        }
    }
}