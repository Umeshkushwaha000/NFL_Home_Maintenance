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

class ACActivity : AppCompatActivity() {

    private lateinit var rgAcType: RadioGroup
    private lateinit var rgMaintenanceType: RadioGroup
    private lateinit var etProblemDescription: EditText
    private lateinit var spinnerUrgency: Spinner
    private lateinit var btnSubmit: Button

    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_ac)

        rgAcType = findViewById(R.id.rgAcType)
        rgMaintenanceType = findViewById(R.id.rgMaintenanceType)
        etProblemDescription = findViewById(R.id.etProblemDescription)
        spinnerUrgency = findViewById(R.id.spinnerUrgency)
        btnSubmit = findViewById(R.id.btnSubmit)

        db = FirebaseFirestore.getInstance()

        btnSubmit.setOnClickListener {
            val selectedAcType = when (rgAcType.checkedRadioButtonId) {
                R.id.rbSplit -> "Split AC"
                R.id.rbWindow -> "Window AC"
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
                selectedAcType == null -> showToast("Please select an AC type")
                selectedMaintenanceType == null -> showToast("Please select a maintenance type")
                problemDescription.isEmpty() -> showToast("Please describe the problem")
                urgencyLevel.isEmpty() -> showToast("Please select an urgency level")
                else -> {
                    val username = FirebaseAuth.getInstance().currentUser?.email ?: "Unknown"
                    val request = hashMapOf(
                        "username" to username,
                        "acType" to selectedAcType,
                        "maintenanceType" to selectedMaintenanceType,
                        "problemDescription" to problemDescription,
                        "urgencyLevel" to urgencyLevel,
                        "timestamp" to Date()
                    )
                    db.collection("acRequests")
                        .add(request)
                        .addOnSuccessListener {
                            Toast.makeText(this, "Request submitted ✅", Toast.LENGTH_SHORT).show()
                            etProblemDescription.text.clear()
                            rgAcType.clearCheck()
                            rgMaintenanceType.clearCheck()
                            spinnerUrgency.setSelection(0)
                        }
                        .addOnFailureListener { e ->
                            Toast.makeText(this, "Failed: ${e.message}", Toast.LENGTH_LONG).show()
                        }
                }
            }
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }
}
