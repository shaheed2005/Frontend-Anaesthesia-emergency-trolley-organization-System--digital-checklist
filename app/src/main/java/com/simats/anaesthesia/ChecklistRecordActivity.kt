package com.simats.anaesthesia

import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class ChecklistRecordActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_checklist_record)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.header)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(0, systemBars.top, 0, 0)
            insets
        }

        findViewById<View>(R.id.btn_back).setOnClickListener { finish() }
        
        val btnExportTop = findViewById<View>(R.id.btn_export_top)
        val btnExportBottom = findViewById<View>(R.id.btn_export_bottom)
        
        val exportAction = View.OnClickListener {
            Toast.makeText(this, "Exporting Report...", Toast.LENGTH_SHORT).show()
        }
        
        btnExportTop.setOnClickListener(exportAction)
        btnExportBottom.setOnClickListener(exportAction)

        // Get Data from Intent
        val trolleyName = intent.getStringExtra("TROLLEY_NAME") ?: "Emergency Trolley A"
        val location = intent.getStringExtra("LOCATION") ?: "OT Room 1"
        val date = intent.getStringExtra("DATE") ?: "22 Jan 2026"
        val time = intent.getStringExtra("TIME") ?: "10:45 AM"
        val user = intent.getStringExtra("USER") ?: "Dr. Sarah Johnson"
        val duration = intent.getStringExtra("DURATION") ?: "12 minutes"
        val status = intent.getStringExtra("STATUS") ?: "Issues Found"
        val total = intent.getIntExtra("TOTAL", 45)
        val verified = intent.getIntExtra("VERIFIED", 43)
        val missing = intent.getIntExtra("MISSING", 1)
        val expired = intent.getIntExtra("EXPIRED", 1)
        
        findViewById<TextView>(R.id.tv_record_trolley_name).text = trolleyName
        findViewById<TextView>(R.id.tv_record_location).text = location
        findViewById<TextView>(R.id.tv_record_date).text = date
        findViewById<TextView>(R.id.tv_record_time).text = time
        findViewById<TextView>(R.id.tv_record_user).text = user
        findViewById<TextView>(R.id.tv_record_duration).text = duration
        
        val tvStatus = findViewById<TextView>(R.id.tv_record_status)
        tvStatus.text = status
        
        findViewById<TextView>(R.id.tv_stat_total).text = total.toString()
        findViewById<TextView>(R.id.tv_stat_verified).text = verified.toString()
        findViewById<TextView>(R.id.tv_stat_missing).text = missing.toString()
        findViewById<TextView>(R.id.tv_stat_expired).text = expired.toString()
        
        if (status == "Complete" || status == "Verified") {
            tvStatus.text = "Verified"
            tvStatus.setBackgroundResource(R.drawable.bg_green_light_pill)
            tvStatus.setTextColor(Color.parseColor("#10B981"))
        } else if (status == "Incomplete") {
            tvStatus.setBackgroundResource(R.drawable.bg_red_light_pill)
            tvStatus.setTextColor(Color.parseColor("#EF4444"))
        } else {
            tvStatus.setBackgroundResource(R.drawable.bg_yellow_light_pill)
            tvStatus.setTextColor(Color.parseColor("#D97706"))
        }

        populateBreakdown(trolleyName)
        setupRoleAccess()
    }

    private fun setupRoleAccess() {
        val role = intent.getStringExtra("ROLE") ?: UserSession.userRole
        val tvReadOnlyBadge = findViewById<TextView>(R.id.tv_read_only_badge)
        val btnEditDetails = findViewById<View>(R.id.btn_edit_details)

        when (role) {
            "Anaesthetist" -> {
                tvReadOnlyBadge.visibility = View.VISIBLE
                btnEditDetails.visibility = View.GONE
            }
            "OT Nurse" -> {
                tvReadOnlyBadge.visibility = View.GONE
                btnEditDetails.visibility = View.VISIBLE
                btnEditDetails.setOnClickListener {
                    Toast.makeText(this, "Opening Edit Mode...", Toast.LENGTH_SHORT).show()
                }
            }
            else -> {
                tvReadOnlyBadge.visibility = View.GONE
                btnEditDetails.visibility = View.GONE
            }
        }
    }

    private fun populateBreakdown(trolleyName: String) {
        val container = findViewById<LinearLayout>(R.id.container_breakdown)
        container.removeAllViews()

        val trolleyType = intent.getStringExtra("TROLLEY_TYPE") ?: "Emergency"
        val status = intent.getStringExtra("STATUS") ?: "Ready"
        val issueDetails = intent.getStringExtra("ISSUE_DETAILS") ?: ""

        // Sections based on trolley type
        val sections = if (trolleyType == "Emergency") {
            listOf("Airway & Breathing", "Emergency Drugs", "Circulation & IV Access", "Monitoring & Defibrillation", "Misc / Support")
        } else {
            listOf("Basic Consumables", "Injection & Dressing", "Medications", "Instruments", "Miscellaneous")
        }

        // Parse issues: format "MISSING:Item1,Item2;EXPIRED:Item3"
        val missingItems = issueDetails.split(";").find { it.startsWith("MISSING:") }?.removePrefix("MISSING:")?.split(",") ?: emptyList()
        val expiredItems = issueDetails.split(";").find { it.startsWith("EXPIRED:") }?.removePrefix("EXPIRED:")?.split(",") ?: emptyList()

        for (sectionTitle in sections) {
            val sectionView = layoutInflater.inflate(R.layout.item_record_breakdown_row, container, false)
            val tvName = sectionView.findViewById<TextView>(R.id.tv_breakdown_name)
            val tvCount = sectionView.findViewById<TextView>(R.id.tv_breakdown_count)
            val layoutIssues = sectionView.findViewById<LinearLayout>(R.id.layout_section_issues)

            tvName.text = sectionTitle
            
            if (status == "Ready" || status == "Verified") {
                tvCount.text = "Verified"
                layoutIssues.visibility = View.GONE
            } else {
                var sectionHasIssue = false
                
                // For demo/simulated history, we assign specific items to specific sections
                if ((sectionTitle == "Emergency Drugs" || sectionTitle == "Medications") && expiredItems.isNotEmpty()) {
                    tvCount.text = "Issues Found"
                    layoutIssues.visibility = View.VISIBLE
                    expiredItems.forEach { addIssueRow(layoutIssues, it.trim(), "Expired", false) }
                    sectionHasIssue = true
                }
                
                // Check missing items - assign to most likely section
                val relevantMissing = when(sectionTitle) {
                    "Airway & Breathing" -> missingItems.filter { it.contains("Blade", true) || it.contains("Tube", true) || it.contains("Laryngoscope", true) || it.contains("Stylet", true) }
                    "Emergency Drugs" -> missingItems.filter { it.contains("Adrenaline", true) || it.contains("Atropine", true) }
                    "Monitoring & Defibrillation" -> missingItems.filter { it.contains("Pads", true) || it.contains("Cuff", true) }
                    else -> emptyList()
                }

                if (relevantMissing.isNotEmpty()) {
                    tvCount.text = "Issues Found"
                    layoutIssues.visibility = View.VISIBLE
                    relevantMissing.forEach { addIssueRow(layoutIssues, it.trim(), "Missing", true) }
                    sectionHasIssue = true
                }

                if (!sectionHasIssue) {
                    tvCount.text = "Verified"
                    layoutIssues.visibility = View.GONE
                }
            }
            container.addView(sectionView)
        }
    }

    private fun addIssueRow(container: LinearLayout, name: String, detail: String, isMissing: Boolean) {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(12, 12, 12, 12)
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                topMargin = 8
            }
            if (isMissing) {
                setBackgroundResource(R.drawable.bg_red_light_rounded)
            } else {
                setBackgroundResource(R.drawable.bg_yellow_light_rounded)
            }
        }

        val icon = ImageView(this).apply {
            layoutParams = LinearLayout.LayoutParams(24, 24)
            setImageResource(if (isMissing) R.drawable.ic_close else R.drawable.ic_alert_triangle)
            if (isMissing) {
                setBackgroundResource(R.drawable.circle_red_filled)
                setColorFilter(Color.WHITE)
                setPadding(4, 4, 4, 4)
            } else {
                setColorFilter(Color.parseColor("#D97706"))
            }
        }

        val tvInfo = TextView(this).apply {
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                marginStart = 12
            }
            text = "$name  -  $detail"
            textSize = 12f
            setTextColor(if (isMissing) Color.parseColor("#991B1B") else Color.parseColor("#92400E"))
        }

        row.addView(icon)
        row.addView(tvInfo)
        container.addView(row)
    }
}
