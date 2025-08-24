package com.example.nflhome

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.nflhome.databinding.ActivityMainBinding
import com.google.firebase.auth.FirebaseAuth

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // ViewBinding setup
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance() // ✅ Firebase instance

        // Handle edge-to-edge display
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { _, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            binding.root.setPadding(0, 0, 0, systemBars.bottom)
            insets
        }

        // Button click listeners
        with(binding) {
            btnPlumbing.setOnClickListener { launchServiceActivity(PlumbingActivity::class.java) }
            btnElectrical.setOnClickListener { launchServiceActivity(ElectricalActivity::class.java) }
            btnAc.setOnClickListener { launchServiceActivity(ACActivity::class.java) }
            btnothers.setOnClickListener { launchServiceActivity(OthersActivity::class.java) }
            btnViewRequests.setOnClickListener {
                startActivity(Intent(this@MainActivity, ViewRequestsActivity::class.java))
            }
        }
    }

    // ✅ Auto logout when app is closed
    override fun onDestroy() {
        super.onDestroy()
        auth.signOut()
    }

    // Helper function to launch service activities
    private fun launchServiceActivity(activityClass: Class<*>) {
        startActivity(Intent(this, activityClass))
    }
}



