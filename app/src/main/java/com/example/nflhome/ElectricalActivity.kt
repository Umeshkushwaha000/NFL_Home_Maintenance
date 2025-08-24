package com.example.nflhome

import android.os.Bundle
import android.widget.*
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class ElectricalActivity : AppCompatActivity() {

    private lateinit var rgServiceType: RadioGroup
    private lateinit var rgMaintenanceType: RadioGroup
    private lateinit var etProblemDescription: EditText
    private lateinit var spinnerUrgency: Spinner
    private lateinit var btnSubmit: Button
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_electrical)

        rgServiceType = findViewById(R.id.rgServiceType)
        rgMaintenanceType = findViewById(R.id.rgMaintenanceType)
        etProblemDescription = findViewById(R.id.etProblemDescription)
        spinnerUrgency = findViewById(R.id.spinnerUrgency)
        btnSubmit = findViewById(R.id.btnSubmit)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        btnSubmit.setOnClickListener {
            val selectedServiceType = when (rgServiceType.checkedRadioButtonId) {
                R.id.rbWiring -> "Wiring"
                R.id.rbLighting -> "Lighting"
                R.id.rbOutlets -> "Outlets"
                else -> null
            }

            val selectedMaintenanceType = when (rgMaintenanceType.checkedRadioButtonId) {
                R.id.rbRegular -> "Regular Maintenance"
                R.id.rbRepair -> "Repair Service"
                R.id.rbInstall -> "Installation"
                else -> null
            }

            val problemDescription = etProblemDescription.text.toString().trim()
            val urgencyLevel = spinnerUrgency.selectedItem?.toString() ?: ""

            when {
                selectedServiceType == null -> showToast("Select service type")
                selectedMaintenanceType == null -> showToast("Select maintenance type")
                problemDescription.isEmpty() -> showToast("Describe the problem")
                urgencyLevel.isEmpty() -> showToast("Select urgency")
                else -> submitRequest(selectedServiceType, selectedMaintenanceType, problemDescription, urgencyLevel)
            }
        }
    }

    private fun submitRequest(serviceType: String, maintenanceType: String, description: String, urgency: String) {
        val userEmail = auth.currentUser?.email ?: "Unknown User"

        val request = hashMapOf(
            "username" to userEmail,
            "serviceType" to serviceType,
            "maintenanceType" to maintenanceType,
            "description" to description,
            "urgency" to urgency,
            "timestamp" to System.currentTimeMillis()
        )

        db.collection("electricalRequests")
            .add(request)
            .addOnSuccessListener {
                Toast.makeText(this, "Request submitted ✅", Toast.LENGTH_SHORT).show()
                etProblemDescription.text.clear()
                rgServiceType.clearCheck()
                rgMaintenanceType.clearCheck()
                spinnerUrgency.setSelection(0)
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Failed to submit: ${e.message}", Toast.LENGTH_LONG).show()
            }
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}






