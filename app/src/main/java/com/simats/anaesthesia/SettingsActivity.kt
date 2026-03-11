package com.simats.anaesthesia

import android.content.Intent
import android.os.Bundle
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class SettingsActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_settings)
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        findViewById<ImageButton>(R.id.btn_back).setOnClickListener {
            finish()
        }

        // Account Section
        findViewById<LinearLayout>(R.id.btn_profile).setOnClickListener {
            val intent = Intent(this, ProfileActivity::class.java)
            startActivity(intent)
        }

        findViewById<LinearLayout>(R.id.btn_notifications).setOnClickListener {
            val intent = Intent(this, NotificationSettingsActivity::class.java)
            startActivity(intent)
        }

        // App Settings Section
        findViewById<LinearLayout>(R.id.btn_appearance).setOnClickListener {
            Toast.makeText(this, "Appearance Settings", Toast.LENGTH_SHORT).show()
        }

        // Privacy & Security Section
        findViewById<LinearLayout>(R.id.btn_privacy).setOnClickListener {
            val intent = Intent(this, PrivacySecurityActivity::class.java)
            startActivity(intent)
        }

        // Support Section
        findViewById<LinearLayout>(R.id.btn_help).setOnClickListener {
            val intent = Intent(this, HelpSupportActivity::class.java)
            startActivity(intent)
        }

        findViewById<LinearLayout>(R.id.btn_about).setOnClickListener {
            Toast.makeText(this, "AETOS v1.0.0", Toast.LENGTH_SHORT).show()
        }

        // Logout Section - Now navigates to LogoutActivity
        findViewById<androidx.cardview.widget.CardView>(R.id.btn_logout_card).setOnClickListener {
            val intent = Intent(this, LogoutActivity::class.java)
            startActivity(intent)
        }

        setupBottomNav()
    }

    private fun setupBottomNav() {
        val bottomNav = findViewById<com.google.android.material.bottomnavigation.BottomNavigationView>(R.id.bottom_nav)
        bottomNav.selectedItemId = R.id.nav_settings
        
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    val role = UserSession.userRole
                    val intent = when (role) {
                        "Administrator" -> Intent(this, AdminDashboardActivity::class.java)
                        "OT Nurse" -> Intent(this, NurseDashboardActivity::class.java)
                        else -> Intent(this, AnaesthetistDashboardActivity::class.java)
                    }
                    intent.flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
                    startActivity(intent)
                    true
                }
                R.id.nav_checklists -> {
                    val intent = Intent(this, SelectTrolleyActivity::class.java)
                    intent.putExtra("ROLE", UserSession.userRole)
                    intent.flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
                    startActivity(intent)
                    true
                }
                R.id.nav_history -> {
                    val intent = Intent(this, ChecklistHistoryActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
                    startActivity(intent)
                    true
                }
                R.id.nav_settings -> true
                else -> false
            }
        }
    }
}
