package com.simats.anaesthesia

import android.os.Bundle
import android.widget.ImageButton
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SwitchCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class NotificationSettingsActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_notification_settings)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        findViewById<ImageButton>(R.id.btn_back).setOnClickListener {
            finish()
        }

        // Setup switch listeners if needed (currently just visualization)
        val switchExpiry = findViewById<SwitchCompat>(R.id.switch_expiry)
        val switchMissing = findViewById<SwitchCompat>(R.id.switch_missing)
        val switchChecklist = findViewById<SwitchCompat>(R.id.switch_checklist)
        val switchCompletion = findViewById<SwitchCompat>(R.id.switch_completion)
        val switchUpdates = findViewById<SwitchCompat>(R.id.switch_updates)

       // Example listener
        switchExpiry.setOnCheckedChangeListener { _, isChecked ->
            // Save preference
        }
    }
}
