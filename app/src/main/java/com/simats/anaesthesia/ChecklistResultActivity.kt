package com.simats.anaesthesia

import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.button.MaterialButton
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ChecklistResultActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_checklist_result)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.toolbar)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(0, systemBars.top, 0, 0)
            insets
        }

        // Get Data
        val trolleyName = intent.getStringExtra("TROLLEY_NAME") ?: "Emergency Trolley A"
        val role = intent.getStringExtra("ROLE") ?: "Dr. Sarah Johnson"
        val verifiedCount = intent.getIntExtra("VERIFIED_COUNT", 45)
        val missingCount = intent.getIntExtra("MISSING_COUNT", 2)
        val expiredCount = intent.getIntExtra("EXPIRED_COUNT", 1)
        val totalItems = verifiedCount + missingCount + expiredCount

        // Init Views
        val tvResultTitle = findViewById<TextView>(R.id.tv_result_title)
        val tvResultSubtitle = findViewById<TextView>(R.id.tv_result_subtitle)
        
        val tvStatTotal = findViewById<TextView>(R.id.tv_stat_total)
        val tvStatVerified = findViewById<TextView>(R.id.tv_stat_verified)
        val tvStatIssues = findViewById<TextView>(R.id.tv_stat_issues)
        
        val containerIssuesList = findViewById<LinearLayout>(R.id.container_issues_list)
        
        val tvDetailTrolley = findViewById<TextView>(R.id.tv_detail_trolley)
        val tvDetailUser = findViewById<TextView>(R.id.tv_detail_user)
        val tvDetailDateTime = findViewById<TextView>(R.id.tv_detail_datetime)
        
        val btnHome = findViewById<MaterialButton>(R.id.btn_home)

        // Initialize Trolley Manager
        TrolleyManager.init(this)
        val trolleys = TrolleyManager.allTrolleys
        val currentTrolley = trolleys.find { it.name.trim().equals(trolleyName.trim(), ignoreCase = true) }

        // Set Stats
        val actualVerifiedCount = currentTrolley?.items?.count { it.isChecked } ?: verifiedCount
        val actualMissingCount = currentTrolley?.items?.count { it.isMissing } ?: missingCount
        val actualExpiredCount = currentTrolley?.items?.count { it.isExpired } ?: expiredCount
        val actualTotalItems = currentTrolley?.items?.size ?: totalItems

        tvStatTotal.text = actualTotalItems.toString()
        tvStatVerified.text = actualVerifiedCount.toString()
        val actualIssuesCount = actualMissingCount + actualExpiredCount
        tvStatIssues.text = actualIssuesCount.toString()

        // Set Title & Status
        if (actualIssuesCount > 0) {
            tvResultTitle.text = "ATTENTION"
            tvResultTitle.setTextColor(Color.parseColor("#D97706")) // Orange
            tvResultSubtitle.text = "Some items require attention"
        } else {
            tvResultTitle.text = "SUCCESS"
            tvResultTitle.setTextColor(ContextCompat.getColor(this, R.color.primary_green))
            tvResultSubtitle.text = "All items verified successfully"
        }

        val tvItemsHeader = findViewById<TextView>(R.id.tv_items_header)

        // Populate Actual Items
        containerIssuesList.removeAllViews()
        
        currentTrolley?.items?.let { items ->
            val issues = items.filter { it.isMissing || it.isExpired }
            
            if (actualIssuesCount > 0) {
                 tvItemsHeader.text = "Issues Found (${actualIssuesCount})"
                 tvItemsHeader.setTextColor(Color.parseColor("#EF4444")) // Red-ish for issues
            } else {
                 tvItemsHeader.text = "Verified Items Summary"
                 tvItemsHeader.setTextColor(Color.parseColor("#111827")) // Default text color
            }

            // List Missing First
            items.filter { it.isMissing }.forEach { item ->
                addIssueRow(containerIssuesList, item.name, "Missing: ${item.qty} unit(s)", isMissing = true, isExpired = false)
            }
            
            // List Expired
            items.filter { it.isExpired }.forEach { item ->
                addIssueRow(containerIssuesList, item.name, "Expired: ${item.expiryDate ?: "Check date"}", isMissing = false, isExpired = true)
            }

            // List Available (only if requested, showing all might be a lot, but user asked for it)
            // If there are many items, we might want to limit this or use a scrollable list (which it is)
            items.filter { it.isChecked }.forEach { item ->
                addAvailableRow(containerIssuesList, item.name, "Available: ${item.qty} unit(s)")
            }
        }

        // Set Details
        tvDetailTrolley.text = trolleyName
        tvDetailUser.text = role
        
        val dateFormat = SimpleDateFormat("dd MMM yyyy , hh:mm a", Locale.getDefault())
        tvDetailDateTime.text = dateFormat.format(Date())

        // Home Navigation
        btnHome.setOnClickListener {
            // Navigate to appropriate Dashboard based on Role
            val userRole = UserSession.userRole
            val dashboardIntent = when (userRole) {
                "Anaesthetist" -> Intent(this, AnaesthetistDashboardActivity::class.java)
                "OT Nurse" -> Intent(this, NurseDashboardActivity::class.java)
                "Administrator" -> Intent(this, AdminDashboardActivity::class.java)
                else -> Intent(this, AnaesthetistDashboardActivity::class.java)
            }
            dashboardIntent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            dashboardIntent.putExtra("ROLE", userRole)
            startActivity(dashboardIntent)
            finish()
        }
    }

    private fun addIssueRow(container: LinearLayout, title: String, subtitle: String, isMissing: Boolean, isExpired: Boolean) {
        val context = container.context
        
        val layout = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                setMargins(0, 0, 0, 16)
            }
            setPadding(16, 16, 16, 16)
            gravity = Gravity.CENTER_VERTICAL
            
            // Set Background based on type
            if (isMissing) {
                setBackgroundResource(R.drawable.bg_red_light_rounded)
            } else if (isExpired) {
                setBackgroundResource(R.drawable.bg_yellow_light_rounded)
            }
        }

        // Icon
        val icon = ImageView(context).apply {
            layoutParams = LinearLayout.LayoutParams(48, 48)
            if (isMissing) {
                setImageResource(R.drawable.ic_close)
                // Assuming circle_red_filled or tinting
                // Let's use a background circle for the icon
                background = ContextCompat.getDrawable(context, R.drawable.circle_white) // White background for icon? 
                // Screenshot: Red circle with white X. 
                // I'll stick to a simple tint logic or creating a shape if needed.
                // Let's just use the icon tinted red for now, simpler.
                // Actually screenshot has a Red Circle with a White X. 
                // Let's us `ic_close` with Red Tint on a White background? No.
                // Reusing `ic_close` tinted Red.
                setColorFilter(ContextCompat.getColor(context, R.color.accent_red))
                setBackgroundResource(R.drawable.circle_white) // White circle behind red X? 
                // Or Red circle behind white X.
                // Let's try Red Circle behind White X.
                setImageResource(R.drawable.ic_close)
                setColorFilter(Color.WHITE)
                setBackgroundResource(R.drawable.circle_red_filled)
                setPadding(8,8,8,8)
            } else {
                setImageResource(R.drawable.ic_clock) // or ic_history / ic_time
                setColorFilter(Color.parseColor("#D97706")) // Dark Orange
                // Warning icon usually
                // Screenshot shows Clock icon for expired.
                // Background: Transparent or light yellow?
                // Let's use simple icon.
            }
        }
        
        val textLayout = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                marginStart = 32 // 16dp
            }
        }

        val tvTitle = TextView(context).apply {
            text = title
            textSize = 15f // sp
            // Bold
            setTypeface(null, android.graphics.Typeface.BOLD)
            setTextColor(if (isMissing) Color.parseColor("#991B1B") else Color.parseColor("#92400E"))
        }

        val tvSubtitle = TextView(context).apply {
            text = subtitle
            textSize = 13f
            setTextColor(if (isMissing) Color.parseColor("#EF4444") else Color.parseColor("#D97706"))
            // Screenshot: "Missing: 2 unit(s)" is Red. "Expired..." is Orange.
        }

        textLayout.addView(tvTitle)
        textLayout.addView(tvSubtitle)

        layout.addView(icon)
        layout.addView(textLayout)

        container.addView(layout)
    }

    private fun addAvailableRow(container: LinearLayout, title: String, subtitle: String) {
        val context = container.context
        
        val layout = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                setMargins(0, 0, 0, 16)
            }
            setPadding(16, 16, 16, 16)
            gravity = Gravity.CENTER_VERTICAL
            setBackgroundResource(R.drawable.bg_green_light_rounded)
        }

        // Icon
        val icon = ImageView(context).apply {
            layoutParams = LinearLayout.LayoutParams(48, 48)
            setImageResource(R.drawable.ic_check_circle)
            setColorFilter(Color.WHITE)
            val shape = android.graphics.drawable.GradientDrawable().apply {
                shape = android.graphics.drawable.GradientDrawable.OVAL
                setColor(Color.parseColor("#10B981")) // Green
            }
            background = shape
            setPadding(8,8,8,8)
        }
        
        val textLayout = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                marginStart = 32
            }
        }

        val tvTitle = TextView(context).apply {
            text = title
            textSize = 15f
            setTypeface(null, android.graphics.Typeface.BOLD)
            setTextColor(Color.parseColor("#065F46")) // Dark Green
        }

        val tvSubtitle = TextView(context).apply {
            text = subtitle
            textSize = 13f
            setTextColor(Color.parseColor("#10B981")) // Green
        }

        textLayout.addView(tvTitle)
        textLayout.addView(tvSubtitle)

        layout.addView(icon)
        layout.addView(textLayout)

        container.addView(layout)
    }
}
