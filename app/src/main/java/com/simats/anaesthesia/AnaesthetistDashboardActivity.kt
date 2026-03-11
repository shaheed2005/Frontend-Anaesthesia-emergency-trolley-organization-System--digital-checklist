package com.simats.anaesthesia

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.button.MaterialButton

class AnaesthetistDashboardActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_anaesthetist_dashboard)

        findViewById<ImageView>(R.id.btn_menu).setOnClickListener {
            val intent = Intent(this, MenuActivity::class.java)
            intent.putExtra("ROLE", "Anaesthetist")
            startActivity(intent)
        }

        findViewById<ImageView>(R.id.btn_notification).setOnClickListener {
            val intent = Intent(this, NotificationActivity::class.java)
            startActivity(intent)
        }

        // Handle the "Verify Trolley Readiness" button
        findViewById<MaterialButton>(R.id.btn_verify_trolley).setOnClickListener {
            val intent = Intent(this, SelectTrolleyActivity::class.java)
            intent.putExtra("ROLE", "Anaesthetist")
            intent.putExtra("ACTION", "VERIFY_READINESS")
            startActivity(intent)
        }
        
        // Handle "Critical Alert" / "Review Checklist" button
        findViewById<CardView>(R.id.btn_review).setOnClickListener {
            // Navigate to trolley selection with CRITICAL filter
            val intent = Intent(this, SelectTrolleyActivity::class.java)
            intent.putExtra("ROLE", "Anaesthetist")
            intent.putExtra("ACTION", "FILTER_CRITICAL")
            intent.flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
            startActivity(intent)
        }

        // Handle "Audit Logs" button
        findViewById<TextView>(R.id.btn_audit_logs).setOnClickListener {
            startActivity(Intent(this, ChecklistHistoryActivity::class.java))
        }

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottom_nav)
        bottomNav.selectedItemId = R.id.nav_home
        
        bottomNav.setOnItemSelectedListener { item ->
            when(item.itemId) {
                R.id.nav_home -> true
                R.id.nav_checklists -> {
                    val intent = Intent(this, SelectTrolleyActivity::class.java)
                    intent.putExtra("ROLE", "Anaesthetist")
                    intent.putExtra("ACTION", "VIEW_ACCEPTED_REJECTED")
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
                R.id.nav_settings -> {
                    val intent = Intent(this, SettingsActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
                    startActivity(intent)
                    true
                }
                else -> true
            }
        }
        
        loadDynamicData()
        findViewById<TextView>(R.id.tv_name).text = UserSession.userName
    }

    private fun loadDynamicData() {
        com.simats.anaesthesia.network.RetrofitClient.instance.getTrolleys()
            .enqueue(object : retrofit2.Callback<List<com.simats.anaesthesia.network.Trolley>> {
                override fun onResponse(
                    call: retrofit2.Call<List<com.simats.anaesthesia.network.Trolley>>,
                    response: retrofit2.Response<List<com.simats.anaesthesia.network.Trolley>>
                ) {
                    if (response.isSuccessful) {
                        val trolleys = response.body() ?: emptyList()
                        val readyCount = trolleys.count { it.status == "READY" }
                        val criticalCount = trolleys.count { it.status == "CRITICAL" }
                        val attentionCount = trolleys.count { it.status == "ATTENTION" }
                        val notReadyCount = criticalCount + attentionCount
                        
                        findViewById<TextView>(R.id.tv_ready_count).text = readyCount.toString()
                        findViewById<TextView>(R.id.tv_not_ready_count).text = notReadyCount.toString()
                        findViewById<TextView>(R.id.tv_critical_desc).text = "$criticalCount critical issues require verification before surgery."
                        
                        // Update title based on contents
                        val tvRecentTitle = findViewById<TextView>(R.id.tv_recent_title)
                        if (readyCount > 0) {
                            tvRecentTitle?.text = "Pending Verifications"
                        } else {
                            tvRecentTitle?.text = "Recent Verifications"
                        }

                        // Populate dynamic list
                        val container = findViewById<LinearLayout>(R.id.container_recent_verifications)
                        container?.removeAllViews()
                        
                        // Show up to 5 pending or recent trolleys
                        val displayList = trolleys.filter { it.status == "READY" }
                            .sortedByDescending { it.created_at }
                            .take(5)

                        displayList.forEach { trolley ->
                            val itemView = LayoutInflater.from(this@AnaesthetistDashboardActivity)
                                .inflate(R.layout.item_history_card, container, false)
                            
                            itemView.findViewById<TextView>(R.id.tv_record_name).text = trolley.name
                            itemView.findViewById<TextView>(R.id.tv_record_date).text = trolley.location
                            itemView.findViewById<TextView>(R.id.tv_record_users).text = "Status: ${trolley.status.replace("_", " ")}"
                            
                            val tvStatusChip = itemView.findViewById<TextView>(R.id.tv_status_chip)
                            tvStatusChip.text = if (trolley.status == "READY") "Ready" else "Unknown"
                            
                            val ivIcon = itemView.findViewById<ImageView>(R.id.iv_icon)
                            if (trolley.status == "READY") {
                                ivIcon.setImageResource(R.drawable.ic_check_circle)
                                ivIcon.setBackgroundResource(R.drawable.bg_green_light_rounded)
                                ivIcon.setColorFilter(android.graphics.Color.parseColor("#10B981"))
                            } else {
                                ivIcon.setImageResource(R.drawable.ic_info)
                                ivIcon.setBackgroundResource(R.drawable.bg_blue_light_rounded)
                                ivIcon.setColorFilter(android.graphics.Color.parseColor("#3B82F6"))
                            }

                            itemView.setOnClickListener {
                                val intent = Intent(this@AnaesthetistDashboardActivity, TrolleyDetailActivity::class.java).apply {
                                    putExtra("TROLLEY_ID", trolley.id)
                                    putExtra("TROLLEY_NAME", trolley.name)
                                    putExtra("TROLLEY_TYPE", trolley.type)
                                    putExtra("LOCATION", trolley.location)
                                    putExtra("STATUS", trolley.status)
                                    putExtra("SESSION_ID", trolley.last_session_id)
                                    putExtra("ROLE", "Anaesthetist")
                                }
                                startActivity(intent)
                            }
                            
                            val params = LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.MATCH_PARENT,
                                LinearLayout.LayoutParams.WRAP_CONTENT
                            )
                            params.setMargins(0, 0, 0, 16)
                            itemView.layoutParams = params
                            
                            container?.addView(itemView)
                        }

                        // Hide/Show Critical alert card if no critical issues
                        findViewById<CardView>(R.id.btn_review).visibility = if (criticalCount > 0) android.view.View.VISIBLE else android.view.View.GONE
                    }
                }

                override fun onFailure(call: retrofit2.Call<List<com.simats.anaesthesia.network.Trolley>>, t: Throwable) {
                }
            })
    }

    override fun onResume() {
        super.onResume()
        loadDynamicData()
    }
}
