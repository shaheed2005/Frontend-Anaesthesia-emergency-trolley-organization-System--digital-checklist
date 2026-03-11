package com.simats.anaesthesia

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class SelectTrolleyActivity : AppCompatActivity() {

    private lateinit var containerEmergency: LinearLayout
    private lateinit var containerGeneral: LinearLayout
    private lateinit var groupEmergency: LinearLayout
    private lateinit var groupGeneral: LinearLayout
    private lateinit var tvEmergencyCount: TextView
    private lateinit var tvGeneralCount: TextView
    private lateinit var btnNew: View
    
    private var userRole: String = "OT Nurse"
    private var action: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_select_trolley)
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        initViews()
        TrolleyManager.init(this)
        handleIntent(intent)
        setupBottomNav()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent?) {
        if (intent == null) return
        userRole = intent.getStringExtra("ROLE") ?: UserSession.userRole
        val newAction = intent.getStringExtra("ACTION")
        
        // If action is NOT specified, it means "View All" from bottom nav, so clear old action
        action = newAction

        findViewById<TextView>(R.id.tv_title).text = when (action) {
            "RESTOCK" -> "Restock Trolley"
            "VERIFY_READINESS" -> "Verify Readiness"
            "VIEW_ACCEPTED_REJECTED" -> "Verification History"
            "FILTER_CRITICAL" -> "Critical Issues"
            "FIX_REQUIRED" -> "Fix Required"
            "NOT_CHECKED_ONLY" -> "Assigned Trolleys"
            else -> "Select Trolley"
        }
        
        loadTrolleys()
        
        // Update New button visibility based on role
        if (::btnNew.isInitialized) {
            btnNew.visibility = if (userRole == "Administrator" || userRole == "Admin") View.VISIBLE else View.GONE
        }
    }

    private fun setupBottomNav() {
        val bottomNav = findViewById<com.google.android.material.bottomnavigation.BottomNavigationView>(R.id.bottom_nav)
        bottomNav.selectedItemId = R.id.nav_checklists
        
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    val role = UserSession.userRole
                    val intent = when (role) {
                        "Administrator" -> Intent(this, AdminDashboardActivity::class.java)
                        "OT Nurse" -> Intent(this, NurseDashboardActivity::class.java)
                        else -> Intent(this, AnaesthetistDashboardActivity::class.java)
                    }
                    startActivity(intent)
                    finish()
                    true
                }
                R.id.nav_checklists -> {
                    if (userRole == "Anaesthetist") {
                        action = "VIEW_ACCEPTED_REJECTED"
                        findViewById<TextView>(R.id.tv_title).text = "Verification History"
                        loadTrolleys()
                    }
                    true
                }
                R.id.nav_history -> {
                    startActivity(Intent(this, ChecklistHistoryActivity::class.java))
                    finish()
                    true
                }
                R.id.nav_settings -> {
                    startActivity(Intent(this, SettingsActivity::class.java))
                    finish()
                    true
                }
                else -> false
            }
        }
    }

    override fun onResume() {
        super.onResume()
        loadTrolleys()
    }

    private fun initViews() {
        containerEmergency = findViewById(R.id.container_emergency)
        containerGeneral = findViewById(R.id.container_general)
        groupEmergency = findViewById(R.id.group_emergency)
        groupGeneral = findViewById(R.id.group_general)
        tvEmergencyCount = findViewById(R.id.tv_emergency_count)
        tvGeneralCount = findViewById(R.id.tv_general_count)
        btnNew = findViewById(R.id.btn_new)

        findViewById<ImageButton>(R.id.btn_back).setOnClickListener { finish() }
        
        btnNew.setOnClickListener {
            val intent = Intent(this, CreateTrolleyActivity::class.java)
            intent.putExtra("ROLE", userRole)
            startActivity(intent)
        }
        
        
    }

    private fun loadTrolleys() {
        com.simats.anaesthesia.network.RetrofitClient.instance.getTrolleys()
            .enqueue(object : retrofit2.Callback<List<com.simats.anaesthesia.network.Trolley>> {
                override fun onResponse(
                    call: retrofit2.Call<List<com.simats.anaesthesia.network.Trolley>>,
                    response: retrofit2.Response<List<com.simats.anaesthesia.network.Trolley>>
                ) {
                    if (response.isSuccessful) {
                        val apiTrolleys = response.body() ?: emptyList()
                        
                        // Sync with local manager
                        TrolleyManager.syncTrolleys(this@SelectTrolleyActivity, apiTrolleys)
                        
                        // Use managed list as unified source
                        var list = TrolleyManager.allTrolleys.toList()

                        // Apply action-based filtering
                        list = when (action) {
                            "RESTOCK" -> list.filter { 
                                (it.status == "READY" && (it.approvalStatus == "APPROVED" || it.approvalStatus == "REJECTED")) ||
                                it.status == "REJECTED" ||
                                it.status == "ATTENTION" || 
                                it.status == "CRITICAL" 
                            }
                            "VERIFY_READINESS" -> list.filter { it.status == "READY" && it.approvalStatus == "PENDING" }
                            "VIEW_ACCEPTED_REJECTED" -> list.filter { it.status == "READY" || it.approvalStatus == "APPROVED" || it.approvalStatus == "REJECTED" }
                            "NOT_CHECKED_ONLY", "INSPECT" -> list.filter { it.status == "NOT_CHECKED" || it.status == "REJECTED" }
                            "FILTER_CRITICAL", "CRITICAL_ONLY" -> list.filter { it.status == "CRITICAL" }
                            "FIX_REQUIRED" -> list.filter { it.status == "ATTENTION" || it.status == "CRITICAL" }
                            else -> {
                                if (userRole.contains("Nurse")) {
                                    list.filter { 
                                        it.status == "NOT_CHECKED" || 
                                        it.status == "ATTENTION" || 
                                        it.status == "CRITICAL" || 
                                        it.status == "REJECTED" ||
                                        (it.status == "READY" && it.approvalStatus != "APPROVED")
                                    }
                                } else if (userRole == "Anaesthetist") {
                                    list.filter { it.status == "READY" || it.approvalStatus == "APPROVED" || it.approvalStatus == "REJECTED" }
                                } else {
                                    list
                                }
                            }
                        }

                        displayTrolleys(list)
                    }
                }

                override fun onFailure(call: retrofit2.Call<List<com.simats.anaesthesia.network.Trolley>>, t: Throwable) {
                    // Even if API fails, show local trolleys
                    displayTrolleys(TrolleyManager.allTrolleys)
                }
            })
    }

    private fun displayTrolleys(list: List<TrolleyManager.Trolley>) {
        containerEmergency.removeAllViews()
        containerGeneral.removeAllViews()

        val emergencyList = list.filter { it.type == "Emergency" }
        val generalList = list.filter { it.type == "General" }

        tvEmergencyCount.text = emergencyList.size.toString()
        tvGeneralCount.text = generalList.size.toString()

        emergencyList.forEach { containerEmergency.addView(createTrolleyCard(it)) }
        generalList.forEach { containerGeneral.addView(createTrolleyCard(it)) }
        
        groupEmergency.visibility = if (emergencyList.isEmpty()) View.GONE else View.VISIBLE
        groupGeneral.visibility = if (generalList.isEmpty()) View.GONE else View.VISIBLE
    }

    private fun createTrolleyCard(trolley: TrolleyManager.Trolley): View {
        val view = LayoutInflater.from(this).inflate(R.layout.item_trolley_card, null)
        val params = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        params.setMargins(0, 0, 0, 32)
        view.layoutParams = params

        view.findViewById<TextView>(R.id.tv_trolley_name).text = trolley.name
        view.findViewById<TextView>(R.id.tv_location).text = trolley.location
        
        val details = if (trolley.status == "NOT_CHECKED") "No items verified yet"
                      else "${trolley.itemsCount} items  •  ${if (trolley.status == "IN_CHECK") "Checking now" else "Checked " + trolley.lastChecked}"
        view.findViewById<TextView>(R.id.tv_details).text = details
        
        val tvStatus = view.findViewById<TextView>(R.id.tv_status_pill)
        val tvApprovalStatus = view.findViewById<TextView>(R.id.tv_approval_pill)
        val ivIcon = view.findViewById<ImageView>(R.id.iv_trolley_icon)
        tvStatus.text = trolley.status.replace("_", " ")

        // Set Approval Status
        tvApprovalStatus.visibility = View.VISIBLE
        tvApprovalStatus.text = trolley.approvalStatus
        when (trolley.approvalStatus) {
            "APPROVED" -> {
                tvApprovalStatus.setBackgroundResource(R.drawable.bg_green_light_pill)
                tvApprovalStatus.setTextColor(Color.parseColor("#10B981"))
            }
            "REJECTED" -> {
                tvApprovalStatus.setBackgroundResource(R.drawable.bg_red_light_pill)
                tvApprovalStatus.setTextColor(Color.parseColor("#EF4444"))
            }
            "PENDING" -> {
                tvApprovalStatus.setBackgroundResource(R.drawable.bg_blue_light_pill)
                tvApprovalStatus.setTextColor(Color.parseColor("#3B82F6"))
            }
            else -> {
                tvApprovalStatus.visibility = View.GONE
            }
        }

        val iconRes = if (trolley.type == "Emergency") R.drawable.ic_alert_triangle else R.drawable.ic_box
        ivIcon.setImageResource(iconRes)

        when (trolley.status) {
            "READY" -> {
                tvStatus.setBackgroundResource(R.drawable.bg_green_light_pill)
                tvStatus.setTextColor(Color.parseColor("#10B981"))
                ivIcon.setBackgroundResource(R.drawable.bg_green_light_rounded)
                ivIcon.setColorFilter(Color.parseColor("#10B981"))
                
                if (userRole == "Anaesthetist") {
                    tvStatus.text = "PENDING"
                    tvStatus.setBackgroundResource(R.drawable.bg_blue_light_pill)
                    tvStatus.setTextColor(Color.parseColor("#3B82F6"))
                    ivIcon.setBackgroundResource(R.drawable.bg_blue_light_rounded)
                    ivIcon.setColorFilter(Color.parseColor("#3B82F6"))
                }
            }
            "CRITICAL" -> {
                tvStatus.setBackgroundResource(R.drawable.bg_red_light_pill)
                tvStatus.setTextColor(Color.parseColor("#EF4444"))
                ivIcon.setBackgroundResource(R.drawable.bg_red_light_rounded)
                ivIcon.setColorFilter(Color.parseColor("#EF4444"))
            }
            "ATTENTION" -> {
                tvStatus.setBackgroundResource(R.drawable.bg_yellow_light_pill)
                tvStatus.setTextColor(Color.parseColor("#F59E0B"))
                ivIcon.setBackgroundResource(R.drawable.bg_yellow_light_rounded)
                ivIcon.setColorFilter(Color.parseColor("#F59E0B"))
            }
            "NOT_CHECKED" -> {
                tvStatus.setBackgroundResource(R.drawable.bg_gray_light_rounded)
                tvStatus.setTextColor(Color.parseColor("#6B7280"))
                ivIcon.setBackgroundResource(R.drawable.bg_gray_light_rounded)
                ivIcon.setColorFilter(Color.parseColor("#6B7280"))
            }
            "IN_CHECK" -> {
                tvStatus.setBackgroundResource(R.drawable.bg_blue_light_pill)
                tvStatus.setTextColor(Color.parseColor("#3B82F6"))
                ivIcon.setBackgroundResource(R.drawable.bg_blue_light_rounded)
                ivIcon.setColorFilter(Color.parseColor("#3B82F6"))
            }
        }

        view.setOnClickListener {
            val intent = Intent(this, TrolleyDetailActivity::class.java).apply {
                putExtra("TROLLEY_ID", trolley.id)
                putExtra("TROLLEY_NAME", trolley.name)
                putExtra("TROLLEY_TYPE", trolley.type)
                putExtra("LOCATION", trolley.location)
                putExtra("STATUS", trolley.status)
                putExtra("SESSION_ID", trolley.lastSessionId)
                putExtra("ROLE", userRole)
                putExtra("ACTION", action)
                putExtra("CHECKED_BY", trolley.checkedBy)
                putExtra("APPROVAL_STATUS", trolley.approvalStatus)
            }
            startActivity(intent)
        }

        return view
    }
}
