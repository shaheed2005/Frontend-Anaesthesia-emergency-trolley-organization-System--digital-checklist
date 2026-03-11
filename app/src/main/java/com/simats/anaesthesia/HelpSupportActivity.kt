package com.simats.anaesthesia

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class HelpSupportActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_help_support)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        findViewById<ImageButton>(R.id.btn_back).setOnClickListener {
            finish()
        }

        findViewById<CardView>(R.id.btn_user_guide).setOnClickListener {
            Toast.makeText(this, "Opening User Guide PDF...", Toast.LENGTH_SHORT).show()
        }

        findViewById<CardView>(R.id.btn_video_tutorials).setOnClickListener {
           Toast.makeText(this, "Opening Video Tutorials...", Toast.LENGTH_SHORT).show()
        }
        
        findViewById<LinearLayout>(R.id.btn_live_chat).setOnClickListener {
            Toast.makeText(this, "Connecting to agent...", Toast.LENGTH_SHORT).show()
        }

        findViewById<LinearLayout>(R.id.btn_email_support).setOnClickListener {
            val intent = Intent(Intent.ACTION_SENDTO).apply {
                data = Uri.parse("mailto:support@aetos.health")
                putExtra(Intent.EXTRA_SUBJECT, "Support Request")
            }
            try {
                startActivity(intent)
            } catch (e: Exception) {
                Toast.makeText(this, "No email app found", Toast.LENGTH_SHORT).show()
            }
        }

        findViewById<LinearLayout>(R.id.btn_phone_support).setOnClickListener {
             val intent = Intent(Intent.ACTION_DIAL).apply {
                data = Uri.parse("tel:+18001234567")
            }
            try {
                startActivity(intent)
            } catch (e: Exception) {
                Toast.makeText(this, "No phone app found", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
