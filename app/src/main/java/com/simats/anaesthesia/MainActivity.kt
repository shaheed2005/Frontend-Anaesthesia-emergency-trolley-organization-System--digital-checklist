package com.simats.anaesthesia

import android.os.Bundle
import android.widget.ImageButton
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.button.MaterialButton
import android.widget.LinearLayout

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val btnMenu = findViewById<ImageButton>(R.id.btn_menu)
        val btnNotification = findViewById<ImageButton>(R.id.btn_notification)
        val btnStartChecklist = findViewById<MaterialButton>(R.id.btn_start_checklist)
        val btnAddTrolley = findViewById<LinearLayout>(R.id.btn_add_trolley)
        val bottomNavigation = findViewById<com.google.android.material.bottomnavigation.BottomNavigationView>(R.id.bottom_navigation)

        btnMenu.setOnClickListener {
            // Navigate to MenuActivity
            startActivity(android.content.Intent(this, MenuActivity::class.java))
        }

        btnNotification.setOnClickListener {
            Toast.makeText(this, "Notifications clicked", Toast.LENGTH_SHORT).show()
        }

        btnStartChecklist.setOnClickListener {
            // Navigate to Checklist flow
            // startActivity(Intent(this, ChecklistIntroActivity::class.java))
             Toast.makeText(this, "Start Checklist", Toast.LENGTH_SHORT).show()
        }

        btnAddTrolley.setOnClickListener {
            Toast.makeText(this, "Add Trolley", Toast.LENGTH_SHORT).show()
        }

        bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    // Current screen
                    true
                }
                R.id.nav_checklists -> {
                    Toast.makeText(this, "Checklists", Toast.LENGTH_SHORT).show()
                    true
                }
                R.id.nav_history -> {
                    Toast.makeText(this, "History", Toast.LENGTH_SHORT).show()
                    true
                }
                R.id.nav_alerts -> {
                    Toast.makeText(this, "Alerts", Toast.LENGTH_SHORT).show()
                    true
                }
                R.id.nav_settings -> {
                    Toast.makeText(this, "Settings", Toast.LENGTH_SHORT).show()
                    true
                }
                else -> false
            }
        }
    }
}
