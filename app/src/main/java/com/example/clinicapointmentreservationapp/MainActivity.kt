package com.example.clinicapointmentreservationapp

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val patientButton = findViewById<Button>(R.id.patient_button)
        val doctorButton = findViewById<Button>(R.id.doctor_button)
        val adminButton = findViewById<Button>(R.id.admin_button)

        patientButton.setOnClickListener {
            startActivity(Intent(this, PatientLoginActivity::class.java))
        }

        doctorButton.setOnClickListener {
            startActivity(Intent(this, DoctorLoginActivity::class.java))
        }

        adminButton.setOnClickListener {
            startActivity(Intent(this, AdminDashboardActivity::class.java))
        }
    }
}
