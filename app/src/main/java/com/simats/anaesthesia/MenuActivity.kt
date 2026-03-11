package com.simats.anaesthesia

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.net.Uri
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MenuActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_menu)
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val role = intent.getStringExtra("ROLE") ?: "Anaesthetist"
        
        // Update Profile Info based on Role
        val tvName = findViewById<TextView>(R.id.tv_user_name)
        val tvRole = findViewById<TextView>(R.id.tv_user_role)
        val tvHospital = findViewById<TextView>(R.id.tv_hospital_name)

        tvRole.text = role
        
        tvName.text = if (UserSession.userName.isNotEmpty()) UserSession.userName else "User"
        tvHospital.text = "City General Hospital"
        
        val ivProfile = findViewById<ImageView>(R.id.iv_profile_img)
        if (UserSession.profileImage.isNotEmpty()) {
            ivProfile.setImageURI(Uri.parse(UserSession.profileImage))
            ivProfile.setPadding(0, 0, 0, 0)
            ivProfile.scaleType = ImageView.ScaleType.CENTER_CROP
        }
        
        if (role == "Administrator") {
            findViewById<View>(R.id.btn_system_logs).visibility = View.VISIBLE
        }

        // Trolley Type Navigation
        findViewById<LinearLayout>(R.id.btn_emergency_type).setOnClickListener {
            val intent = Intent(this, SelectTrolleyActivity::class.java)
            intent.putExtra("ROLE", role)
            intent.putExtra("TROLLEY_TYPE", "Emergency")
            startActivity(intent)
        }

        findViewById<LinearLayout>(R.id.btn_general_type).setOnClickListener {
            val intent = Intent(this, SelectTrolleyActivity::class.java)
            intent.putExtra("ROLE", role)
            intent.putExtra("TROLLEY_TYPE", "General")
            startActivity(intent)
        }

        // Navigate to Profile
        findViewById<LinearLayout>(R.id.section_profile).setOnClickListener {
            val intent = Intent(this, ProfileActivity::class.java)
            intent.putExtra("ROLE", role)
            startActivity(intent)
        }

        // Close Button
        findViewById<ImageButton>(R.id.btn_close).setOnClickListener {
            finish()
        }
        
        // Checklist History
        findViewById<LinearLayout>(R.id.btn_checklist_history).setOnClickListener {
             startActivity(Intent(this, ChecklistHistoryActivity::class.java))
        }

        // System Activity Logs
        findViewById<LinearLayout>(R.id.btn_system_logs).setOnClickListener {
            startActivity(Intent(this, SystemActivityLogsActivity::class.java))
        }

        // Settings
        findViewById<LinearLayout>(R.id.btn_settings).setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        // Privacy
        findViewById<LinearLayout>(R.id.btn_privacy).setOnClickListener {
            startActivity(Intent(this, PrivacySecurityActivity::class.java))
        }

        // Help
        findViewById<LinearLayout>(R.id.btn_help).setOnClickListener {
            startActivity(Intent(this, HelpSupportActivity::class.java))
        }

        // Logout
        findViewById<TextView>(R.id.btn_logout).setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }
    }
}
