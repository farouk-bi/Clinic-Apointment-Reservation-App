package com.example.clinicapointmentreservationapp

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter

class PatientViewPagerAdapter(fragmentActivity: FragmentActivity) : FragmentStateAdapter(fragmentActivity) {

    override fun getItemCount(): Int = 2

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> FindDoctorFragment()
            1 -> PatientAppointmentsFragment()
            else -> throw IllegalStateException("Invalid position")
        }
    }
}