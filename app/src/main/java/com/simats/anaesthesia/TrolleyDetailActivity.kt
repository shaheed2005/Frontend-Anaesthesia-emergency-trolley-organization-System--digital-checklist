package com.simats.anaesthesia

import android.app.Dialog
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView

class TrolleyDetailActivity : AppCompatActivity() {

    private lateinit var tvStatusHeader: TextView
    private lateinit var tvTrolleyName: TextView
    private lateinit var tvTrolleyLocation: TextView
    private lateinit var tvTrolleyType: TextView
    private lateinit var tvLastChecked: TextView
    private lateinit var cardStatusBanner: MaterialCardView
    private lateinit var ivStatusIcon: ImageView
    private lateinit var tvStatusTitle: TextView
    private lateinit var tvStatusDesc: TextView
    private lateinit var layoutSummaryContainer: LinearLayout
    private lateinit var layoutIssuesContainer: LinearLayout
    private lateinit var layoutSummaryRows: LinearLayout
    private lateinit var layoutIssuesRows: LinearLayout
    private lateinit var btnPrimaryAction: MaterialButton
    private lateinit var btnSecondaryAction: MaterialButton
    private lateinit var ivTrolleyIcon: ImageView

    private var trolleyName = "Emergency Trolley"
    private var trolleyId: Int = -1
    private var trolleyType = "Emergency"
    private var location = "OT Room"
    private var status = "READY" // Defaulting
    private var role = "OT Nurse"
    private var action: String? = null
    private var approvalStatus = "PENDING"
    private var sessionId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_trolley_detail)
        
        TrolleyManager.init(this)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(0, systemBars.top, 0, 0)
            insets
        }

        trolleyId = intent.getIntExtra("TROLLEY_ID", -1)
        trolleyName = intent.getStringExtra("TROLLEY_NAME") ?: "Emergency Trolley"
        trolleyType = intent.getStringExtra("TROLLEY_TYPE") ?: "Emergency"
        role = intent.getStringExtra("ROLE") ?: UserSession.userRole
        action = intent.getStringExtra("ACTION")
        status = intent.getStringExtra("STATUS") ?: "READY"
        sessionId = intent.getIntExtra("SESSION_ID", -1)
        approvalStatus = intent.getStringExtra("APPROVAL_STATUS") ?: "PENDING"

        val trolley = if (trolleyId != -1) {
             TrolleyManager.allTrolleys.find { it.id == trolleyId }
        } else {
             TrolleyManager.allTrolleys.find { it.name.trim().equals(trolleyName.trim(), ignoreCase = true) }
        }
        if (trolley != null) {
            trolleyName = trolley.name
            trolleyType = trolley.type
            location = trolley.location
            status = trolley.status
            approvalStatus = trolley.approvalStatus
            if (sessionId == -1) sessionId = trolley.lastSessionId ?: -1
        }

        initViews()
        setupUI()
    }

    private fun getTrolley() = TrolleyManager.allTrolleys.find { it.name == trolleyName }

    private fun initViews() {
        tvStatusHeader = findViewById(R.id.tv_header_status)
        tvTrolleyName = findViewById(R.id.tv_trolley_name)
        tvTrolleyLocation = findViewById(R.id.tv_trolley_location)
        tvTrolleyType = findViewById(R.id.tv_trolley_type)
        tvLastChecked = findViewById(R.id.tv_last_checked)
        cardStatusBanner = findViewById(R.id.card_status_banner)
        ivStatusIcon = findViewById(R.id.iv_status_icon)
        tvStatusTitle = findViewById(R.id.tv_status_title)
        tvStatusDesc = findViewById(R.id.tv_status_desc)
        layoutSummaryContainer = findViewById(R.id.layout_summary_container)
        layoutIssuesContainer = findViewById(R.id.layout_issues_container)
        layoutSummaryRows = findViewById(R.id.layout_summary_rows)
        layoutIssuesRows = findViewById(R.id.layout_issues_rows)
        btnPrimaryAction = findViewById(R.id.btn_primary_action)
        btnSecondaryAction = findViewById(R.id.btn_secondary_action)
        ivTrolleyIcon = findViewById(R.id.iv_trolley_icon)

        findViewById<ImageButton>(R.id.btn_back).setOnClickListener { finish() }
    }

    private fun setupUI() {
        tvTrolleyName.text = trolleyName
        tvTrolleyLocation.text = location
        tvTrolleyType.text = trolleyType
        tvStatusHeader.text = (status ?: "NOT_CHECKED").uppercase()

        val textPrimary = Color.parseColor("#1E293B")
        val textSecondary = Color.parseColor("#64748B")

        tvTrolleyName.setTextColor(textPrimary)
        tvTrolleyLocation.setTextColor(textSecondary)
        
        val trolleyObj = getTrolley()
        val checkedByName = trolleyObj?.checkedBy ?: "Nurse"
        val lastCheckedTime = trolleyObj?.lastChecked ?: "Never"

        if (role == "Anaesthetist" || role == "Administrator" || role == "Admin") {
            tvLastChecked.text = "Checked by: $checkedByName ($lastCheckedTime)"
        } else {
            tvLastChecked.text = "Last checked: $lastCheckedTime"
        }
        tvLastChecked.setTextColor(textSecondary)

        if (trolleyType == "Emergency") {
            tvTrolleyType.setBackgroundResource(R.drawable.bg_red_light_pill)
            tvTrolleyType.setTextColor(ContextCompat.getColor(this, R.color.accent_red))
            ivTrolleyIcon.setImageResource(R.drawable.ic_alert_triangle)
            ivTrolleyIcon.setBackgroundResource(R.drawable.bg_red_light_rounded)
            ivTrolleyIcon.setColorFilter(ContextCompat.getColor(this, R.color.accent_red))
        } else {
            tvTrolleyType.setBackgroundResource(R.drawable.bg_blue_light_pill)
            tvTrolleyType.setTextColor(ContextCompat.getColor(this, R.color.bg_blue))
            ivTrolleyIcon.setImageResource(R.drawable.ic_box)
            ivTrolleyIcon.setBackgroundResource(R.drawable.bg_blue_light_rounded)
            ivTrolleyIcon.setColorFilter(ContextCompat.getColor(this, R.color.bg_blue))
        }

        when (status) {
            "READY" -> setupReadyState()
            "CRITICAL" -> setupCriticalState()
            "ATTENTION" -> setupAttentionState()
            "NOT_CHECKED" -> setupNotCheckedState()
            "IN_CHECK" -> setupInCheckState()
            else -> setupReadyState()
        }

        getTrolley()?.let { trolley ->
            if (trolley.approvalStatus != "PENDING") {
                showApprovalBanner(trolley.approvalStatus)
            }
        }
    }

    private fun showApprovalBanner(approval: String) {
        val banner = MaterialCardView(this).apply {
            radius = 24f
            cardElevation = 0f
            setCardBackgroundColor(if (approval == "APPROVED") Color.parseColor("#F0FDF4") else Color.parseColor("#FEF2F2"))
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                setMargins(48, 0, 48, 24)
            }
        }
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(32, 16, 32, 16)
            gravity = Gravity.CENTER_VERTICAL
        }
        val icon = ImageView(this).apply {
            setImageResource(if (approval == "APPROVED") R.drawable.ic_check_circle else R.drawable.ic_close)
            setColorFilter(if (approval == "APPROVED") Color.parseColor("#10B981") else Color.parseColor("#EF4444"))
            layoutParams = LinearLayout.LayoutParams(40, 40)
        }
        val text = TextView(this).apply {
            text = "Approval Status: $approval"
            textSize = 13f
            setTypeface(null, android.graphics.Typeface.BOLD)
            setTextColor(if (approval == "APPROVED") Color.parseColor("#166534") else Color.parseColor("#991B1B"))
            setPadding(16, 0, 0, 0)
        }
        layout.addView(icon)
        layout.addView(text)
        banner.addView(layout)
        
        val bottomActionsLayout = findViewById<LinearLayout>(R.id.layout_bottom_actions)
        bottomActionsLayout.addView(banner, 0)
    }

    private fun setupReadyState() {
        tvStatusHeader.setBackgroundResource(R.drawable.bg_green_light_pill)
        tvStatusHeader.setTextColor(ContextCompat.getColor(this, R.color.primary_green))

        cardStatusBanner.setCardBackgroundColor(Color.parseColor("#F0FDF4")) 
        ivStatusIcon.setImageResource(R.drawable.ic_check_circle)
        ivStatusIcon.setColorFilter(ContextCompat.getColor(this, R.color.primary_green))
        
        if (role == "Anaesthetist") {
            tvStatusTitle.text = "Pending Verification"
            tvStatusTitle.setTextColor(Color.parseColor("#92400E"))
            tvStatusDesc.text = "All items checked. Please verify readiness."
            tvStatusDesc.setTextColor(Color.parseColor("#92400E"))
            cardStatusBanner.setCardBackgroundColor(Color.parseColor("#FFFBEB"))
            ivStatusIcon.setImageResource(R.drawable.ic_info)
            ivStatusIcon.setColorFilter(Color.parseColor("#D97706"))
        } else {
            tvStatusTitle.text = "All Systems Ready"
            tvStatusTitle.setTextColor(Color.parseColor("#166534"))
            tvStatusDesc.text = "Trolley is fully stocked and verified"
            tvStatusDesc.setTextColor(Color.parseColor("#166534"))
        }

        layoutSummaryContainer.visibility = View.VISIBLE
        layoutIssuesContainer.visibility = View.GONE

        populateSummaryList()
        handleRoleActions()
    }

    private fun setupCriticalState() {
        tvStatusHeader.setBackgroundResource(R.drawable.bg_red_light_pill)
        tvStatusHeader.setTextColor(ContextCompat.getColor(this, R.color.accent_red))

        cardStatusBanner.setCardBackgroundColor(Color.parseColor("#FEF2F2"))
        ivStatusIcon.setImageResource(R.drawable.ic_alert_triangle)
        ivStatusIcon.setColorFilter(ContextCompat.getColor(this, R.color.accent_red))
        tvStatusTitle.text = "Critical Status"
        tvStatusTitle.setTextColor(Color.parseColor("#991B1B"))
        tvStatusDesc.text = "Immediate action required"
        tvStatusDesc.setTextColor(Color.parseColor("#991B1B"))

        layoutSummaryContainer.visibility = View.GONE
        layoutIssuesContainer.visibility = View.VISIBLE

        populateIssuesList(isCritical = true)
        handleRoleActions()
    }

    private fun setupAttentionState() {
        tvStatusHeader.setBackgroundResource(R.drawable.bg_yellow_light_pill)
        tvStatusHeader.setTextColor(ContextCompat.getColor(this, R.color.primary_yellow))

        cardStatusBanner.setCardBackgroundColor(Color.parseColor("#FFFBEB"))
        ivStatusIcon.setImageResource(R.drawable.ic_alert_triangle)
        ivStatusIcon.setColorFilter(Color.parseColor("#D97706"))
        tvStatusTitle.text = "Attention Required"
        tvStatusTitle.setTextColor(Color.parseColor("#92400E"))
        tvStatusDesc.text = "Issues detected in recent check"
        tvStatusDesc.setTextColor(Color.parseColor("#92400E"))

        layoutSummaryContainer.visibility = View.GONE
        layoutIssuesContainer.visibility = View.VISIBLE

        populateIssuesList(isCritical = false)
        handleRoleActions()
    }

    private fun setupNotCheckedState() {
        tvStatusHeader.setBackgroundResource(R.drawable.bg_gray_light_rounded)
        tvStatusHeader.setTextColor(Color.parseColor("#64748B"))

        cardStatusBanner.setCardBackgroundColor(Color.parseColor("#F8FAFC"))
        ivStatusIcon.setImageResource(R.drawable.ic_info)
        ivStatusIcon.setColorFilter(Color.parseColor("#64748B"))
        tvStatusTitle.text = "Not Checked"
        tvStatusTitle.setTextColor(Color.parseColor("#475569"))
        tvStatusDesc.text = "Verification required before clinical use"
        tvStatusDesc.setTextColor(Color.parseColor("#475569"))

        layoutSummaryContainer.visibility = View.VISIBLE
        layoutIssuesContainer.visibility = View.GONE
        populateSummaryList()
        handleRoleActions()
    }

    private fun setupInCheckState() {
        tvStatusHeader.setBackgroundResource(R.drawable.bg_blue_light_pill)
        tvStatusHeader.setTextColor(Color.parseColor("#3B82F6"))

        cardStatusBanner.setCardBackgroundColor(Color.parseColor("#EFF6FF"))
        ivStatusIcon.setImageResource(R.drawable.ic_info)
        ivStatusIcon.setColorFilter(Color.parseColor("#3B82F6"))
        tvStatusTitle.text = "Check in Progress"
        tvStatusTitle.setTextColor(Color.parseColor("#1E40AF"))
        tvStatusDesc.text = "A checklist is currently being completed"
        tvStatusDesc.setTextColor(Color.parseColor("#1E40AF"))

        layoutSummaryContainer.visibility = View.VISIBLE
        layoutIssuesContainer.visibility = View.GONE
        populateSummaryList()
        handleRoleActions()
    }

    private fun setupPendingVerificationState() {
        tvStatusHeader.setBackgroundResource(R.drawable.bg_yellow_light_pill)
        tvStatusHeader.setTextColor(Color.parseColor("#D97706"))

        cardStatusBanner.setCardBackgroundColor(Color.parseColor("#FFFBEB"))
        ivStatusIcon.setImageResource(R.drawable.ic_info)
        ivStatusIcon.setColorFilter(Color.parseColor("#D97706"))
        tvStatusTitle.text = "Pending Verification"
        tvStatusTitle.setTextColor(Color.parseColor("#92400E"))
        tvStatusDesc.text = "Awaiting anaesthetist review"
        tvStatusDesc.setTextColor(Color.parseColor("#92400E"))

        layoutSummaryContainer.visibility = View.VISIBLE
        layoutIssuesContainer.visibility = View.GONE
        populateSummaryList()
        handleRoleActions()
    }


    private fun handleRoleActions() {
        val currentRole = role.trim()
        when {
            currentRole.equals("OT Nurse", ignoreCase = true) -> {
                btnPrimaryAction.visibility = View.VISIBLE
                btnPrimaryAction.text = when {
                    status == "REJECTED" || approvalStatus == "REJECTED" -> "Start Checklist / Re-check"
                    status == "ATTENTION" || status == "CRITICAL" || status == "READY" -> "Start Checklist / Re-check"
                    else -> "Start Checklist"
                }
                
                btnPrimaryAction.isEnabled = true
                btnPrimaryAction.alpha = 1.0f

                btnPrimaryAction.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#22C55E"))
                btnPrimaryAction.setOnClickListener {
                    val actualTrolleyId = if (trolleyId != -1) trolleyId else (getTrolley()?.id ?: -1)
                    if (actualTrolleyId == -1) {
                         Toast.makeText(this, "Error: Trolley ID not found", Toast.LENGTH_SHORT).show()
                         return@setOnClickListener
                    }
                    
                    if (UserSession.userId == -1) {
                         Toast.makeText(this, "Error: User session expired. Please login again.", Toast.LENGTH_SHORT).show()
                         return@setOnClickListener
                    }

                    val request = com.simats.anaesthesia.network.StartChecklistRequest(actualTrolleyId, UserSession.userId)
                    com.simats.anaesthesia.network.RetrofitClient.instance.startChecklist(request)
                        .enqueue(object : retrofit2.Callback<com.simats.anaesthesia.network.StartChecklistResponse> {
                            override fun onResponse(
                                call: retrofit2.Call<com.simats.anaesthesia.network.StartChecklistResponse>,
                                response: retrofit2.Response<com.simats.anaesthesia.network.StartChecklistResponse>
                            ) {
                                if (response.isSuccessful) {
                                    val sessionId = response.body()?.session_id ?: -1
                                    val intent = Intent(this@TrolleyDetailActivity, DrawerChecklistActivity::class.java).apply {
                                        putExtra("TROLLEY_ID", actualTrolleyId)
                                        putExtra("SESSION_ID", sessionId)
                                        putExtra("TROLLEY_NAME", trolleyName)
                                        putExtra("TROLLEY_TYPE", trolleyType)
                                        putExtra("DRAWER_INDEX", 0)
                                        putExtra("TOTAL_DRAWERS", 6)
                                        putExtra("ROLE", role)
                                        putExtra("ACTION", action)
                                    }
                                    startActivity(intent)
                                } else {
                                    val errorDetail = response.errorBody()?.string() ?: "Unknown error"
                                    Toast.makeText(this@TrolleyDetailActivity, "Failed: ${response.code()} - $errorDetail", Toast.LENGTH_LONG).show()
                                }
                            }

                            override fun onFailure(call: retrofit2.Call<com.simats.anaesthesia.network.StartChecklistResponse>, t: Throwable) {
                                Toast.makeText(this@TrolleyDetailActivity, "Network Error: ${t.message}", Toast.LENGTH_SHORT).show()
                            }
                        })
                }
                
                btnSecondaryAction.visibility = View.VISIBLE
                btnSecondaryAction.text = "View History"
                btnSecondaryAction.setTextColor(Color.parseColor("#2563EB"))
                btnSecondaryAction.setOnClickListener {
                    val intent = Intent(this, ChecklistHistoryActivity::class.java)
                    intent.putExtra("TROLLEY_NAME", trolleyName)
                    startActivity(intent)
                }
            }
            currentRole.equals("Anaesthetist", ignoreCase = true) -> {
                if (status.uppercase() == "READY" || status.uppercase() == "PENDING_VERIFICATION") {
                    btnPrimaryAction.visibility = View.VISIBLE
                    btnPrimaryAction.text = "Verify & Approve Checklist"
                    btnPrimaryAction.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#3B82F6"))
                    btnPrimaryAction.setOnClickListener {
                        val intent = Intent(this, ReviewSubmitActivity::class.java).apply {
                            putExtra("TROLLEY_NAME", trolleyName)
                            putExtra("TROLLEY_TYPE", trolleyType)
                            putExtra("ROLE", role)
                            putExtra("MODE", "VERIFY")
                            putExtra("SESSION_ID", sessionId)
                            val trolleyObj = getTrolley()
                            putExtra("CHECKED_BY", trolleyObj?.checkedBy ?: "Nurse")
                            putExtra("LOCATION", location)
                        }
                        startActivity(intent)
                    }
                    
                    btnSecondaryAction.visibility = View.VISIBLE
                    btnSecondaryAction.text = "Quick Emergency Check"
                    btnSecondaryAction.setTextColor(Color.parseColor("#EF4444"))
                    btnSecondaryAction.setOnClickListener {
                        val intent = Intent(this, EmergencyQuickCheckActivity::class.java).apply {
                            putExtra("TROLLEY_NAME", trolleyName)
                            putExtra("TROLLEY_TYPE", trolleyType)
                            putExtra("LOCATION", location)
                            putExtra("ROLE", role)
                        }
                        startActivity(intent)
                    }
                } else {
                    btnPrimaryAction.visibility = View.GONE
                    btnSecondaryAction.visibility = View.GONE
                }
            }
            currentRole.equals("Administrator", ignoreCase = true) || currentRole.equals("Admin", ignoreCase = true) -> {
                btnPrimaryAction.visibility = View.VISIBLE
                btnPrimaryAction.text = "Edit Configuration"
                btnPrimaryAction.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#A855F7"))
                btnPrimaryAction.setOnClickListener {
                    Toast.makeText(this, "Opening Configuration...", Toast.LENGTH_SHORT).show()
                }
                btnSecondaryAction.visibility = View.VISIBLE
                btnSecondaryAction.text = "Audit History"
                btnSecondaryAction.setTextColor(Color.parseColor("#64748B"))
                btnSecondaryAction.setOnClickListener {
                    val intent = Intent(this, ChecklistHistoryActivity::class.java)
                    intent.putExtra("TROLLEY_NAME", trolleyName)
                    startActivity(intent)
                }
            }
        }
    }

    private fun populateSummaryList() {
        layoutSummaryRows.removeAllViews()
        val textPrimary = Color.parseColor("#1E293B")
        val textSecondary = Color.parseColor("#64748B")

        // Get actual items for the trolley to count properly
        val trolley = getTrolley()
        val allItems = trolley?.items?.ifEmpty { TrolleyManager.getPredefinedItems(trolleyType) }
            ?: TrolleyManager.getPredefinedItems(trolleyType)

        // Count items grouped by drawer to match Trollery Summary logic
        val drawerCounts = mutableMapOf<Int, Int>()
        for (item in allItems) {
            drawerCounts[item.drawerIndex] = (drawerCounts[item.drawerIndex] ?: 0) + 1
        }

        val totalItemsCount = allItems.size
        findViewById<TextView>(R.id.tv_total_items).text = totalItemsCount.toString()
        findViewById<TextView>(R.id.tv_total_items).setTextColor(textPrimary)

        // Populate the summary list with categorized items
        for (i in 0 until 6) {
            val count = drawerCounts[i] ?: 0
            if (count == 0) continue

            val categoryName = TrolleyData.getDrawerTitle(trolleyType, i)
            val rowView = LayoutInflater.from(this).inflate(R.layout.item_trolley_summary_row, layoutSummaryRows, false)
            val tvName = rowView.findViewById<TextView>(R.id.tv_category_name)
            val tvCount = rowView.findViewById<TextView>(R.id.tv_item_count)
            val ivCheck = rowView.findViewById<ImageView>(R.id.iv_check_icon)

            tvName.text = categoryName
            tvName.setTextColor(textPrimary)
            tvCount.text = "$count items"
            tvCount.setTextColor(textSecondary)
            
            ivCheck.setImageResource(R.drawable.ic_check_circle)
            ivCheck.setColorFilter(Color.parseColor("#10B981"))
            layoutSummaryRows.addView(rowView)
        }
    }

    private fun populateIssuesList(isCritical: Boolean) {
        layoutIssuesRows.removeAllViews()
        val issues = if (trolleyType == "Emergency") {
            if (isCritical) {
                listOf(Triple("Adrenaline EXPIRED", "Replace Now", 1), Triple("Defibrillator pads missing", "Replace Now", 3), Triple("Ambu bag not found", "Replace Now", 0))
            } else {
                listOf(Triple("2 drugs expiring within 7 days", "Resolve Issue", 1), Triple("1 monitoring device needs calibration", "Resolve Issue", 3))
            }
        } else {
            listOf(Triple("Paracetamol low stock", "Restock Now", 2), Triple("BP apparatus needs check", "Resolve Issue", 3))
        }

        for (issue in issues) {
            val card = MaterialCardView(this).apply {
                radius = 32f
                cardElevation = 0f
                setCardBackgroundColor(if (isCritical) Color.parseColor("#FEF2F2") else Color.parseColor("#FFFBEB"))
                layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply { setMargins(0, 0, 0, 24) }
            }

            val container = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(32, 32, 32, 32)
            }

            val headerRow = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = android.view.Gravity.CENTER_VERTICAL
            }

            val icon = ImageView(this).apply {
                setImageResource(if (isCritical) R.drawable.ic_close else R.drawable.ic_alert_triangle)
                setColorFilter(if (isCritical) Color.parseColor("#EF4444") else Color.parseColor("#D97706"))
                layoutParams = LinearLayout.LayoutParams(48, 48)
            }

            val title = TextView(this).apply {
                text = issue.first
                textSize = 14f
                setTypeface(null, android.graphics.Typeface.BOLD)
                setTextColor(if (isCritical) Color.parseColor("#991B1B") else Color.parseColor("#92400E"))
                setPadding(24, 0, 0, 0)
            }

            headerRow.addView(icon)
            headerRow.addView(title)
            container.addView(headerRow)

            if (role == "OT Nurse") {
                val btn = MaterialButton(this).apply {
                    text = "RESOLVE ISSUE"
                    textSize = 12f
                    cornerRadius = 16
                    backgroundTintList = ColorStateList.valueOf(Color.WHITE)
                    setTextColor(if (isCritical) Color.parseColor("#EF4444") else Color.parseColor("#D97706"))
                    layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply { setMargins(72, 16, 0, 0) }
                    stateListAnimator = null
                    
                    setOnClickListener {
                        showResolveIssueDrawer(issue.first, if (isCritical) "Critical" else "Non-Critical")
                    }
                }
                container.addView(btn)
            }

            card.addView(container)
            layoutIssuesRows.addView(card)
        }
    }

    private fun showResolveIssueDrawer(itemName: String, issueType: String) {
        val dialog = Dialog(this)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setContentView(R.layout.dialog_resolve_issue)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog.window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        dialog.window?.setGravity(Gravity.BOTTOM)

        dialog.findViewById<TextView>(R.id.tv_item_name).text = itemName
        val tvDesc = dialog.findViewById<TextView>(R.id.tv_issue_desc)
        val ivIcon = dialog.findViewById<ImageView>(R.id.iv_issue_icon)
        
        if (itemName.contains("EXPIRED")) {
            tvDesc.text = "Item is EXPIRED"
            ivIcon.setImageResource(R.drawable.ic_warning)
            ivIcon.setColorFilter(Color.parseColor("#D97706"))
        } else {
            tvDesc.text = "Item is MISSING"
            ivIcon.setImageResource(R.drawable.ic_close)
            ivIcon.setColorFilter(Color.parseColor("#EF4444"))
        }

        dialog.findViewById<MaterialButton>(R.id.btn_mark_resolved).setOnClickListener {
            Toast.makeText(this, "Issue Resolved & Recorded", Toast.LENGTH_SHORT).show()
            dialog.dismiss()
        }

        dialog.findViewById<MaterialButton>(R.id.btn_cancel_resolution).setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
    }
}
