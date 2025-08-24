package com.example.nflhome

import android.os.Bundle
import android.widget.*
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.util.*

class OthersActivity : AppCompatActivity() {

    private lateinit var spinnerServiceType: Spinner
    private lateinit var rgMaintenanceType: RadioGroup
    private lateinit var etProblemDescription: EditText
    private lateinit var spinnerUrgency: Spinner
    private lateinit var btnSubmit: Button

    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_other)

        spinnerServiceType = findViewById(R.id.spinnerServiceType)
        rgMaintenanceType = findViewById(R.id.rgMaintenanceType)
        etProblemDescription = findViewById(R.id.etProblemDescription)
        spinnerUrgency = findViewById(R.id.spinnerUrgency)
        btnSubmit = findViewById(R.id.btnSubmit)

        db = FirebaseFirestore.getInstance()

        val serviceTypes = arrayOf("General Maintenance", "Repair Services", "Installation Services", "Consultation Services")
        spinnerServiceType.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, serviceTypes)
        spinnerUrgency.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, resources.getStringArray(R.array.urgency_levels))

        btnSubmit.setOnClickListener {
            val selectedServiceType = spinnerServiceType.selectedItem.toString()
            val selectedMaintenanceType = when (rgMaintenanceType.checkedRadioButtonId) {
                R.id.rbRegularMaintenance -> "Regular Maintenance"
                R.id.rbEmergencyRepair -> "Emergency Repair"
                R.id.rbInstallation -> "Installation"
                else -> "Not Selected"
            }
            val problemDescription = etProblemDescription.text.toString()
            val urgencyLevel = spinnerUrgency.selectedItem.toString()

            if (selectedMaintenanceType == "Not Selected" || problemDescription.isEmpty()) {
                Toast.makeText(this, "Please select a maintenance type and provide a problem description.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val username = FirebaseAuth.getInstance().currentUser?.email ?: "Unknown"

            val requestData = hashMapOf(
                "username" to username,
                "serviceType" to selectedServiceType,
                "maintenanceType" to selectedMaintenanceType,
                "problemDescription" to problemDescription,
                "urgencyLevel" to urgencyLevel,
                "timestamp" to Date()
            )

            db.collection("otherRequests")
                .add(requestData)
                .addOnSuccessListener {
                    Toast.makeText(this, "Request submitted successfully!", Toast.LENGTH_LONG).show()
                    etProblemDescription.text.clear()
                    rgMaintenanceType.clearCheck()
                    spinnerServiceType.setSelection(0)
                    spinnerUrgency.setSelection(0)
                }
                .addOnFailureListener { e ->
                    Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_LONG).show()
                }
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }
}


