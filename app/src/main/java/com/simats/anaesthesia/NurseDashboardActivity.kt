package com.simats.anaesthesia

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.LayoutInflater
import android.graphics.Color
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import android.widget.TextView

class NurseDashboardActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_nurse_dashboard)
        
        // Ensure data is loaded
        TrolleyManager.init(this)
        
        findViewById<ImageView>(R.id.btn_menu).setOnClickListener {
            val intent = Intent(this, MenuActivity::class.java)
            intent.putExtra("ROLE", "OT Nurse")
            startActivity(intent)
        }

        findViewById<ImageView>(R.id.btn_notification).setOnClickListener {
            val intent = Intent(this@NurseDashboardActivity, NotificationActivity::class.java)
            startActivity(intent)
        }

        // Handle "Start Checklist" task button
        findViewById<MaterialButton>(R.id.btn_start_checklist_task).setOnClickListener {
            val intent = Intent(this, SelectTrolleyActivity::class.java)
            intent.putExtra("ROLE", "OT Nurse")
            intent.putExtra("ACTION", "INSPECT")
            startActivity(intent)
        }

        // Handle "Checklist" button
        findViewById<MaterialButton>(R.id.btn_checklist_action).setOnClickListener {
            val intent = Intent(this, SelectTrolleyActivity::class.java)
            intent.putExtra("ROLE", "OT Nurse")
            startActivity(intent)
        }

        // Handle "Restock" action button
        findViewById<MaterialButton>(R.id.btn_restock).setOnClickListener {
            val intent = Intent(this, SelectTrolleyActivity::class.java)
            intent.putExtra("ROLE", "OT Nurse")
            intent.putExtra("ACTION", "RESTOCK")
            startActivity(intent)
        }

        // Handle "Fix" attention button -> Show Attention & Critical
        findViewById<TextView>(R.id.btn_fix_attention).setOnClickListener {
            val intent = Intent(this, SelectTrolleyActivity::class.java)
            intent.putExtra("ROLE", "OT Nurse")
            intent.putExtra("ACTION", "FIX_REQUIRED") // New filter
            startActivity(intent)
        }

        // Handle "View All" assigned trolleys -> Show NOT_CHECKED
        findViewById<TextView>(R.id.btn_view_all_assigned).setOnClickListener {
            val intent = Intent(this, SelectTrolleyActivity::class.java)
            intent.putExtra("ROLE", "OT Nurse")
            intent.putExtra("ACTION", "NOT_CHECKED_ONLY") // New filter
            startActivity(intent)
        }

        loadAssignedTrolleys()
        findViewById<TextView>(R.id.tv_welcome_name).text = UserSession.userName

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottom_nav)
        bottomNav.selectedItemId = R.id.nav_home
        
        bottomNav.setOnItemSelectedListener { item ->
            when(item.itemId) {
                R.id.nav_home -> true
                R.id.nav_checklists -> {
                    val intent = Intent(this, SelectTrolleyActivity::class.java)
                    intent.putExtra("ROLE", "OT Nurse")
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
    }

    private fun loadAssignedTrolleys() {
        val container = findViewById<LinearLayout>(R.id.container_assigned_trolleys)
        container.removeAllViews()

        com.simats.anaesthesia.network.RetrofitClient.instance.getTrolleys()
            .enqueue(object : retrofit2.Callback<List<com.simats.anaesthesia.network.Trolley>> {
                override fun onResponse(
                    call: retrofit2.Call<List<com.simats.anaesthesia.network.Trolley>>,
                    response: retrofit2.Response<List<com.simats.anaesthesia.network.Trolley>>
                ) {
                    if (response.isSuccessful) {
                        val apiTrolleys = response.body() ?: emptyList()
                        val assignedTrolleys = apiTrolleys.filter { 
                            it.status == "NOT_CHECKED" || it.status == "REJECTED"
                        }
                        
                        assignedTrolleys.take(3).forEach { trolley ->
                            val card = LayoutInflater.from(this@NurseDashboardActivity).inflate(R.layout.item_trolley_card, container, false)
                            
                            card.findViewById<TextView>(R.id.tv_trolley_name).text = trolley.name
                            card.findViewById<TextView>(R.id.tv_location).text = trolley.location
                            card.findViewById<TextView>(R.id.tv_details).text = "Checklist required"
                            
                            val tvStatus = card.findViewById<TextView>(R.id.tv_status_pill)
                            when (trolley.status) {
                                "READY" -> {
                                    tvStatus.text = "READY"
                                    tvStatus.setBackgroundResource(R.drawable.bg_green_light_pill)
                                    tvStatus.setTextColor(Color.parseColor("#10B981"))
                                }
                                "ATTENTION" -> {
                                    tvStatus.text = "ATTENTION"
                                    tvStatus.setBackgroundResource(R.drawable.bg_yellow_light_pill)
                                    tvStatus.setTextColor(Color.parseColor("#D97706"))
                                }
                                "CRITICAL" -> {
                                    tvStatus.text = "CRITICAL"
                                    tvStatus.setBackgroundResource(R.drawable.bg_red_light_pill)
                                    tvStatus.setTextColor(Color.parseColor("#EF4444"))
                                }
                                "REJECTED" -> {
                                    tvStatus.text = "REJECTED"
                                    tvStatus.setBackgroundResource(R.drawable.bg_red_light_pill)
                                    tvStatus.setTextColor(Color.parseColor("#EF4444"))
                                }
                                else -> {
                                    tvStatus.text = "NOT CHECKED"
                                    tvStatus.setBackgroundResource(R.drawable.bg_gray_light_rounded)
                                    tvStatus.setTextColor(Color.parseColor("#6B7280"))
                                }
                            }

                            val ivIcon = card.findViewById<ImageView>(R.id.iv_trolley_icon)
                            val iconRes = if (trolley.type == "Emergency") R.drawable.ic_alert_triangle else R.drawable.ic_box
                            ivIcon.setImageResource(iconRes)
                            
                            val tvApproval = card.findViewById<TextView>(R.id.tv_approval_pill)
                            tvApproval.visibility = View.GONE

                            card.setOnClickListener {
                                val intent = Intent(this@NurseDashboardActivity, TrolleyDetailActivity::class.java).apply {
                                    putExtra("TROLLEY_ID", trolley.id)
                                    putExtra("TROLLEY_NAME", trolley.name)
                                    putExtra("TROLLEY_TYPE", trolley.type)
                                    putExtra("ROLE", "OT Nurse")
                                    putExtra("ACTION", "INSPECT")
                                }
                                startActivity(intent)
                            }
                            
                            container.addView(card)
                        }
                    }
                }

                override fun onFailure(call: retrofit2.Call<List<com.simats.anaesthesia.network.Trolley>>, t: Throwable) {
                }
            })
    }

    override fun onResume() {
        super.onResume()
        loadAssignedTrolleys()
    }
}

object ToastUtil {
    fun show(context: android.content.Context, message: String) {
        android.widget.Toast.makeText(context, message, android.widget.Toast.LENGTH_SHORT).show()
    }
}
