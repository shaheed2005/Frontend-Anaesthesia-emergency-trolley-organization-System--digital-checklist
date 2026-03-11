package com.simats.anaesthesia

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.content.res.ColorStateList
import android.graphics.Color
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class ChecklistHistoryActivity : AppCompatActivity() {

    private lateinit var etSearch: EditText
    private lateinit var tvRecordsFound: TextView
    private lateinit var rvHistory: RecyclerView
    private lateinit var layoutEmpty: View
    private var mode: String? = null
    private var filterTrolleyName: String? = null
    
    data class ChecklistRecord(
        val trolleyName: String,
        val location: String,
        val date: String,
        val time: String,
        val user: String,
        val userId: Int = 0,
        val verifiedBy: String,
        val duration: String,
        val status: String,
        val total: Int,
        val verified: Int,
        val missing: Int,
        val expired: Int,
        val type: String,
        val issueDetails: String? = null
    )

    private val records = listOf(
        ChecklistRecord("Emergency Trolley - OT 1", "Operation Theatre 1", "22 Jan 2026", "10:45 AM", "Nurse Emily Davis", 101, "Dr. Sarah Johnson", "12 minutes", "Ready", 52, 52, 0, 0, "Emergency"),
        ChecklistRecord("Emergency Trolley - OT 2", "Operation Theatre 2", "22 Jan 2026", "08:30 AM", "Nurse Priya Sharma", 102, "Dr. Michael Chen", "15 minutes", "Critical", 52, 48, 4, 0, "Emergency", "MISSING:Laryngoscope blade (Size 4), Adrenaline 1mg (2), Stylet"),
        ChecklistRecord("Emergency Trolley - ICU", "Intensive Care Unit", "21 Jan 2026", "04:15 PM", "Nurse David Wilson", 103, "Admin", "10 minutes", "Ready", 52, 52, 0, 0, "Emergency"),
        ChecklistRecord("General Trolley - OT 1", "Operation Theatre 1", "21 Jan 2026", "09:00 AM", "Nurse Emily Davis", 101, "Approved", "14 minutes", "Ready", 38, 38, 0, 0, "General"),
        ChecklistRecord("General Trolley - OT 3", "Operation Theatre 3", "20 Jan 2026", "11:30 PM", "Nurse Jessica Brown", 104, "Pending", "11 minutes", "Ready", 38, 38, 0, 0, "General"),
        ChecklistRecord("Emergency Trolley - OT 1", "OT Block, Level 2", "22 Jan 2026", "11:00 AM", "Nurse Emily Chain", 105, "Admin", "0 minutes", "REJECTED", 52, 48, 4, 0, "Emergency", "MISSING:Defibrillator pads (Adult), Endotracheal Tube (Size 7.5);EXPIRED:Atropine (Expired 15 Feb 2026)"),
        ChecklistRecord("Nurse Dashboard Update", "N/A", "22 Jan 2026", "11:15 AM", "Admin", 1, "System", "0 minutes", "USER_CREATED", 0, 0, 0, 0, "Log")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_checklist_history)
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        findViewById<View>(R.id.btn_back).setOnClickListener { finish() }
        
        initViews()
        setupFilters()
        setupSearch()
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
        
        mode = intent.getStringExtra("MODE")
        val tvTitle = findViewById<TextView>(R.id.tv_title)
        if (mode == "COMPLIANCE_REPORT") {
            tvTitle.text = "Compliance Records"
        } else {
            tvTitle.text = "Checklist History"
        }
        
        filterTrolleyName = intent.getStringExtra("TROLLEY_NAME")
        if (filterTrolleyName != null) {
            tvTitle.text = "History: $filterTrolleyName"
        }
        
        applyFilters()
    }

    private fun setupBottomNav() {
        val bottomNav = findViewById<com.google.android.material.bottomnavigation.BottomNavigationView>(R.id.bottom_nav)
        bottomNav.selectedItemId = R.id.nav_history
        
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    finish()
                    true
                }
                R.id.nav_checklists -> {
                    val intent = Intent(this, SelectTrolleyActivity::class.java)
                    intent.putExtra("ROLE", UserSession.userRole)
                    intent.flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
                    startActivity(intent)
                    finish()
                    true
                }
                R.id.nav_history -> true
                R.id.nav_settings -> {
                    val intent = Intent(this, SettingsActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
                    startActivity(intent)
                    finish()
                    true
                }
                else -> false
            }
        }
    }

    private fun initViews() {
        etSearch = findViewById(R.id.et_search)
        tvRecordsFound = findViewById(R.id.tv_records_found)
        rvHistory = findViewById(R.id.rv_history)
        layoutEmpty = findViewById(R.id.layout_empty_state)
        rvHistory.layoutManager = LinearLayoutManager(this)
    }

    private fun setupFilters() {
        findViewById<View>(R.id.tv_filter_all).setOnClickListener { 
            updateFilterUi(it)
            applyFilters("All") 
        }
        findViewById<View>(R.id.btn_filter_emergency).setOnClickListener { 
            updateFilterUi(it)
            applyFilters("Emergency") 
        }
        findViewById<View>(R.id.btn_filter_general).setOnClickListener { 
            updateFilterUi(it)
            applyFilters("General") 
        }
        
        val tvUserCreated = findViewById<View>(R.id.tv_filter_user_created)
        val tvRejected = findViewById<View>(R.id.tv_filter_rejected)
        
        if (UserSession.userRole == "Administrator" || UserSession.userRole == "Admin") {
            tvUserCreated.visibility = View.VISIBLE
            tvRejected.visibility = View.VISIBLE
            
            tvUserCreated.setOnClickListener {
                updateFilterUi(it)
                applyFilters("Accepted")
            }
            tvRejected.setOnClickListener {
                updateFilterUi(it)
                applyFilters("Rejected")
            }
        } else {
            tvUserCreated.visibility = View.GONE
            tvRejected.visibility = View.GONE
        }
    }

    private fun updateFilterUi(selectedView: View) {
        val filterIds = mutableListOf(R.id.tv_filter_all, R.id.btn_filter_emergency, R.id.btn_filter_general)
        if (UserSession.userRole == "Administrator" || UserSession.userRole == "Admin") {
            filterIds.add(R.id.tv_filter_user_created)
            filterIds.add(R.id.tv_filter_rejected)
        }
        
        filterIds.forEach { id ->
            val view = findViewById<View>(id)
            if (view == selectedView) {
                view.setBackgroundResource(R.drawable.bg_blue_pill)
                setFilterContentColor(view, Color.WHITE)
            } else {
                view.setBackgroundResource(R.drawable.bg_pill_gray_outline)
                setFilterContentColor(view, Color.parseColor("#64748B"))
            }
        }
    }

    private fun setFilterContentColor(view: View, color: Int) {
        if (view is TextView) {
            view.setTextColor(color)
        } else if (view is ViewGroup) {
            for (i in 0 until view.childCount) {
                val child = view.getChildAt(i)
                if (child is TextView) child.setTextColor(color)
                if (child is ImageView) child.setColorFilter(color)
            }
        }
    }

    private var currentRecords = mutableListOf<ChecklistRecord>()

    private fun applyFilters(filter: String = "All") {
        com.simats.anaesthesia.network.RetrofitClient.instance.getAuditLogs()
            .enqueue(object : retrofit2.Callback<List<com.simats.anaesthesia.network.AuditLog>> {
                override fun onResponse(
                    call: retrofit2.Call<List<com.simats.anaesthesia.network.AuditLog>>,
                    response: retrofit2.Response<List<com.simats.anaesthesia.network.AuditLog>>
                ) {
                    if (response.isSuccessful) {
                        val logs = response.body() ?: emptyList()
                        val mappedRecords = logs.map { log ->
                            val desc = log.action_description
                            var type = "Log"
                            var status = "Ready"
                            var trolleyName = desc
                            
                            if (desc.contains("Trolley", ignoreCase = true)) {
                                type = if (desc.contains("General", ignoreCase = true)) "General" else "Emergency"
                                status = when {
                                    desc.contains("REJECT", ignoreCase = true) -> "REJECTED"
                                    desc.contains("Critical", ignoreCase = true) -> "Critical"
                                    desc.contains("Attention", ignoreCase = true) -> "Attention"
                                    desc.contains("Create", ignoreCase = true) -> "USER_CREATED"
                                    else -> "Ready"
                                }
                            } else if (desc.contains("User", ignoreCase = true)) {
                                type = "Log"
                                status = when {
                                    desc.contains("Reject", ignoreCase = true) -> "REJECTED"
                                    desc.contains("Create", ignoreCase = true) || desc.contains("Added", ignoreCase = true) -> "USER_CREATED"
                                    else -> "Ready"
                                }
                            }

                            ChecklistRecord(
                                trolleyName = trolleyName,
                                location = "N/A",
                                date = log.created_at.split("T").firstOrNull() ?: log.created_at,
                                time = log.created_at.split("T").lastOrNull()?.take(5) ?: "",
                                user = "User ID: ${log.user_id}",
                                userId = log.user_id,
                                verifiedBy = "System",
                                duration = "N/A",
                                status = status,
                                total = if (type == "Log") 0 else 52,
                                verified = if (status == "Ready") 52 else 0,
                                missing = 0,
                                expired = 0,
                                type = type
                            )
                        }

                        currentRecords.clear()
                        currentRecords.addAll(mappedRecords)
                        
                        val query = etSearch.text.toString().lowercase()
                        val filteredList = currentRecords.filter { record ->
                            val isAdmin = UserSession.userRole == "Administrator" || UserSession.userRole == "Admin"
                            val matchesRole = if (isAdmin) true else record.type != "Log"
                            
                            val matchesUser = if (isAdmin) true else record.userId == UserSession.userId

                            val matchesSearch = record.trolleyName.lowercase().contains(query) || 
                                               record.user.lowercase().contains(query)
                            
                            val matchesFilter = when (filter) {
                                "All" -> true
                                "Emergency" -> record.type == "Emergency"
                                "General" -> record.type == "General"
                                "Accepted" -> record.type == "Log" && (record.status == "USER_CREATED" || record.status == "Ready")
                                "Rejected" -> record.type == "Log" && record.status == "REJECTED"
                                else -> true
                            }
                            val matchesTrolley = if (filterTrolleyName != null) record.trolleyName.contains(filterTrolleyName!!, ignoreCase = true) else true
                            
                            matchesRole && matchesUser && matchesSearch && matchesFilter && matchesTrolley
                        }

                        rvHistory.adapter = HistoryAdapter(filteredList)
                        tvRecordsFound.text = "${filteredList.size} records found"
                        layoutEmpty.visibility = if (filteredList.isEmpty()) View.VISIBLE else View.GONE
                        rvHistory.visibility = if (filteredList.isEmpty()) View.GONE else View.VISIBLE
                    }
                }

                override fun onFailure(call: retrofit2.Call<List<com.simats.anaesthesia.network.AuditLog>>, t: Throwable) {
                    // Fallback to empty if network fails
                    rvHistory.adapter = HistoryAdapter(emptyList())
                    layoutEmpty.visibility = View.VISIBLE
                }
            })
    }

    private fun setupSearch() {
        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) { applyFilters() }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    inner class HistoryAdapter(private val items: List<ChecklistRecord>) :
        RecyclerView.Adapter<HistoryAdapter.ViewHolder>() {

        inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val tvName: TextView = view.findViewById(R.id.tv_record_name)
            val tvDate: TextView = view.findViewById(R.id.tv_record_date)
            val tvUsers: TextView = view.findViewById(R.id.tv_record_users)
            val tvStatus: TextView = view.findViewById(R.id.tv_status_chip)
            val tvItems: TextView = view.findViewById(R.id.tv_item_count)
            val ivIcon: ImageView = view.findViewById(R.id.iv_icon)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context).inflate(R.layout.item_history_card, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val record = items[position]
            holder.tvName.text = record.trolleyName
            holder.tvDate.text = "${record.date}  •  ${record.time}"
            holder.tvUsers.text = "By: ${record.user}"
            
            when (record.status) {
                "Ready" -> {
                    holder.tvStatus.text = if (record.type == "Log") "Approved" else "Complete"
                    holder.tvStatus.setBackgroundResource(R.drawable.bg_green_status_pill)
                    holder.tvStatus.setTextColor(Color.parseColor("#059669"))
                    holder.tvStatus.setCompoundDrawablesWithIntrinsicBounds(R.drawable.ic_check_circle, 0, 0, 0)
                    holder.tvStatus.compoundDrawableTintList = ColorStateList.valueOf(Color.parseColor("#10B981"))
                    
                    holder.ivIcon.setImageResource(R.drawable.ic_check_circle)
                    holder.ivIcon.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#EBFDF5"))
                    holder.ivIcon.setColorFilter(Color.parseColor("#10B981"))
                }
                "Critical" -> {
                    holder.tvStatus.text = "Critical Issues"
                    holder.tvStatus.setBackgroundResource(R.drawable.bg_red_light_pill)
                    holder.tvStatus.setTextColor(Color.parseColor("#991B1B"))
                    holder.tvStatus.setCompoundDrawablesWithIntrinsicBounds(R.drawable.ic_alert_triangle, 0, 0, 0)
                    holder.tvStatus.compoundDrawableTintList = ColorStateList.valueOf(Color.parseColor("#EF4444"))

                    holder.ivIcon.setImageResource(R.drawable.ic_close)
                    holder.ivIcon.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#FEF2F2"))
                    holder.ivIcon.setColorFilter(Color.parseColor("#EF4444"))
                }
                "USER_CREATED" -> {
                    holder.tvStatus.text = if (record.type == "Log") "User Created" else "Trolley Created"
                    holder.tvStatus.setBackgroundResource(R.drawable.bg_pill_gray_outline)
                    holder.tvStatus.setTextColor(Color.parseColor("#6366F1"))
                    holder.tvStatus.setCompoundDrawablesWithIntrinsicBounds(R.drawable.ic_person, 0, 0, 0)
                    holder.tvStatus.compoundDrawableTintList = ColorStateList.valueOf(Color.parseColor("#6366F1"))

                    holder.ivIcon.setImageResource(if (record.type == "Log") R.drawable.ic_person else R.drawable.ic_box)
                    holder.ivIcon.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#EEF2FF"))
                    holder.ivIcon.setColorFilter(Color.parseColor("#6366F1"))
                }
                "REJECTED" -> {
                    holder.tvStatus.text = "Rejected"
                    holder.tvStatus.setBackgroundResource(R.drawable.bg_pill_gray_outline)
                    holder.tvStatus.setTextColor(Color.parseColor("#B91C1C"))
                    holder.tvStatus.setCompoundDrawablesWithIntrinsicBounds(R.drawable.ic_close, 0, 0, 0)
                    holder.tvStatus.compoundDrawableTintList = ColorStateList.valueOf(Color.parseColor("#B91C1C"))

                    holder.ivIcon.setImageResource(R.drawable.ic_close)
                    holder.ivIcon.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#FEF2F2"))
                    holder.ivIcon.setColorFilter(Color.parseColor("#B91C1C"))
                }
                else -> {
                    holder.tvStatus.text = "Attention"
                    holder.tvStatus.setBackgroundResource(R.drawable.bg_yellow_status_pill)
                    holder.tvStatus.setTextColor(Color.parseColor("#B45309"))
                    holder.tvStatus.setCompoundDrawablesWithIntrinsicBounds(R.drawable.ic_alert_triangle, 0, 0, 0)
                    holder.tvStatus.compoundDrawableTintList = ColorStateList.valueOf(Color.parseColor("#F59E0B"))

                    holder.ivIcon.setImageResource(R.drawable.ic_alert_triangle)
                    holder.ivIcon.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#FFFBEB"))
                    holder.ivIcon.setColorFilter(Color.parseColor("#F59E0B"))
                }
            }
            
            holder.tvItems.text = "${record.verified}/${record.total} items"

            holder.itemView.setOnClickListener {
                if (record.type == "Log") {
                    // Logic for log details if any
                    return@setOnClickListener
                }
                val intent = Intent(this@ChecklistHistoryActivity, ChecklistRecordActivity::class.java).apply {
                    putExtra("TROLLEY_NAME", record.trolleyName)
                    putExtra("TROLLEY_TYPE", record.type)
                    putExtra("LOCATION", record.location)
                    putExtra("DATE", record.date)
                    putExtra("TIME", record.time)
                    putExtra("USER", record.user)
                    putExtra("DURATION", record.duration)
                    putExtra("VERIFIED_BY", record.verifiedBy)
                    putExtra("STATUS", record.status)
                    putExtra("TOTAL", record.total)
                    putExtra("VERIFIED", record.verified)
                    putExtra("MISSING", record.missing)
                    putExtra("EXPIRED", record.expired)
                    putExtra("ISSUE_DETAILS", record.issueDetails)
                    putExtra("ROLE", UserSession.userRole)
                }
                startActivity(intent)
            }
        }

        override fun getItemCount() = items.size
    }
}
