package com.simats.anaesthesia

import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DrawerChecklistActivity : AppCompatActivity() {

    private lateinit var tvDrawerTitle: TextView
    private lateinit var tvSectionInfo: TextView
    private lateinit var tvProgressTitle: TextView
    private lateinit var tvVerifiedCount: TextView
    private lateinit var tvProgressPercent: TextView
    private lateinit var progressBar: ProgressBar
    private lateinit var rvItems: RecyclerView
    private lateinit var btnNext: MaterialButton

    private var trolleyType: String = "Emergency"
    private var drawerIndex: Int = 0
    private var totalDrawers: Int = 6
    private var userRole: String = "OT Nurse"
    private var action: String? = null
    
    private var drawerItems = mutableListOf<TrolleyManager.ChecklistItem>()
    private var currentTrolley: TrolleyManager.Trolley? = null
    private lateinit var adapter: DrawerItemAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_drawer_checklist)
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(0, systemBars.top, 0, 0)
            insets
        }

        trolleyType = intent.getStringExtra("TROLLEY_TYPE") ?: "Emergency"
        drawerIndex = intent.getIntExtra("DRAWER_INDEX", 0)
        totalDrawers = intent.getIntExtra("TOTAL_DRAWERS", 6)
        userRole = intent.getStringExtra("ROLE") ?: UserSession.userRole
        action = intent.getStringExtra("ACTION")

        val trolleyNameParam = intent.getStringExtra("TROLLEY_NAME")?.trim() ?: ""
        initViews()
        
        // Ensure TrolleyManager is fully initialized
        TrolleyManager.init(this)

        // Find trolley with extremely robust matching
        val trolleys = TrolleyManager.allTrolleys
        currentTrolley = trolleys.find { it.name.trim().equals(trolleyNameParam, ignoreCase = true) }
            ?: trolleys.find { it.name.replace(" ", "").equals(trolleyNameParam.replace(" ", ""), ignoreCase = true) }
            ?: trolleys.find { it.type.equals(trolleyType, ignoreCase = true) }
            ?: trolleys.firstOrNull()

        if (currentTrolley == null) {
            Toast.makeText(this, "Error: Trolley not found. Returning to dashboard.", Toast.LENGTH_LONG).show()
            finish()
            return
        }

        // Sync local trolley state and ensure items are ALWAYS populated
        currentTrolley?.let { trolley ->
            trolleyType = trolley.type
            if (trolley.items.isEmpty()) {
                trolley.items = TrolleyManager.getPredefinedItems(trolley.type)
                TrolleyManager.saveTrolleys(this)
                Toast.makeText(this, "Restoring equipment data for ${trolley.name}", Toast.LENGTH_SHORT).show()
            }
        }

        // If starting a fresh checklist at drawer 0
        if (drawerIndex == 0 && userRole == "OT Nurse") {
            // Only reset if we are NOT in the middle of a check (optional, but let's always reset for now to ensure clean start)
            currentTrolley?.items?.forEach { 
                it.isVerified = false
                it.isChecked = false
                it.isMissing = false
                it.isExpired = false
            }
            TrolleyManager.saveTrolleys(this)
        }
        
        loadDrawerData()
    }

    private fun initViews() {
        tvDrawerTitle = findViewById(R.id.tv_drawer_title)
        tvSectionInfo = findViewById(R.id.tv_section_info)
        tvProgressTitle = findViewById(R.id.tv_progress_title)
        tvVerifiedCount = findViewById(R.id.tv_verified_count)
        tvProgressPercent = findViewById(R.id.tv_progress_percent)
        progressBar = findViewById(R.id.progress_bar)
        rvItems = findViewById(R.id.rv_items)
        btnNext = findViewById(R.id.btn_next)

        findViewById<View>(R.id.btn_back).setOnClickListener { finish() }

        btnNext.setOnClickListener {
            // Check if all items in the current drawer are verified
            if (drawerItems.all { it.isVerified }) {
                if (action == "QUICK_CHECK") {
                    finish()
                } else if (drawerIndex < totalDrawers - 1) {
                    TrolleyManager.saveTrolleys(this)
                    val intent = Intent(this, DrawerChecklistActivity::class.java).apply {
                        putExtra("TROLLEY_ID", this@DrawerChecklistActivity.intent.getIntExtra("TROLLEY_ID", -1))
                        putExtra("SESSION_ID", this@DrawerChecklistActivity.intent.getIntExtra("SESSION_ID", -1))
                        putExtra("TROLLEY_NAME", currentTrolley?.name)
                        putExtra("TROLLEY_TYPE", trolleyType)
                        putExtra("DRAWER_INDEX", drawerIndex + 1)
                        putExtra("TOTAL_DRAWERS", totalDrawers)
                        putExtra("ROLE", userRole)
                        putExtra("ACTION", action) 
                    }
                    startActivity(intent)
                    overridePendingTransition(0, 0) // Smooth transition
                    finish()
                } else {
                    // Update Trolley status in Manager before proceeding
                    currentTrolley?.let { trolley ->
                        TrolleyManager.updateTrolleyItems(this, trolley.name, trolley.items, UserSession.userName)
                    }
                    
                    val intent = Intent(this, ReviewSubmitActivity::class.java).apply {
                        putExtra("TROLLEY_ID", this@DrawerChecklistActivity.intent.getIntExtra("TROLLEY_ID", -1))
                        putExtra("SESSION_ID", this@DrawerChecklistActivity.intent.getIntExtra("SESSION_ID", -1))
                        putExtra("TROLLEY_NAME", currentTrolley?.name ?: "Trolley")
                        putExtra("TROLLEY_TYPE", trolleyType)
                        putExtra("ROLE", userRole)
                        putExtra("MODE", if (userRole == "Anaesthetist") "VERIFY" else "SUBMIT")
                        putExtra("VERIFIED_COUNT", currentTrolley?.items?.count { it.isChecked } ?: 0)
                        putExtra("MISSING_COUNT", currentTrolley?.items?.count { it.isMissing } ?: 0)
                        putExtra("EXPIRED_COUNT", currentTrolley?.items?.count { it.isExpired } ?: 0)
                    }
                    startActivity(intent)
                    finish()
                }
            } else {
                Toast.makeText(this, "Verify all items", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun loadDrawerData() {
        if (action == "QUICK_CHECK") {
            tvDrawerTitle.text = "Emergency Quick Check"
            tvProgressTitle.text = "Critical Items Verification"
            tvSectionInfo.text = "High Priority Only"
            
            drawerItems.clear()
            val criticalItems = currentTrolley?.items?.take(3) ?: emptyList()
            drawerItems.addAll(criticalItems)
            
            btnNext.text = "Done Quick Check"
        } else {
            val title = TrolleyData.getDrawerTitle(trolleyType, drawerIndex)
            tvDrawerTitle.text = title
            tvProgressTitle.text = "$title Checklist"
            tvSectionInfo.text = "Section ${drawerIndex + 1} of $totalDrawers"

            drawerItems.clear()
            
            // Check if items exist for this drawer
            val itemsForThisDrawer = currentTrolley?.items?.filter { it.drawerIndex == drawerIndex } ?: emptyList()
            
            if (itemsForThisDrawer.isEmpty() && currentTrolley != null) {
                // Check if the trolley has items at all
                if (currentTrolley!!.items.isEmpty()) {
                    currentTrolley!!.items = TrolleyManager.getPredefinedItems(currentTrolley!!.type)
                    TrolleyManager.saveTrolleys(this)
                }
                
                // Re-filter after recovery
                val recoveredItems = currentTrolley!!.items.filter { it.drawerIndex == drawerIndex }
                if (recoveredItems.isNotEmpty()) {
                    drawerItems.addAll(recoveredItems)
                } else {
                    // Final fallback: show items from ANY drawer to prevent white screen
                    drawerItems.addAll(currentTrolley!!.items.take(10))
                }
            } else {
                drawerItems.addAll(itemsForThisDrawer)
            }
            
            // Final fallback: if still empty, take some items to avoid white screen
            if (drawerItems.isEmpty()) {
                currentTrolley?.items?.take(10)?.let { drawerItems.addAll(it) }
            }
            
            if (drawerIndex == totalDrawers - 1) {
                btnNext.text = "Submit Checklist"
            } else {
                btnNext.text = "Next Drawer"
            }
        }

        if (drawerItems.isEmpty()) {
             // Final fallback: just show first few items so the screen isn't blank
             currentTrolley?.items?.take(10)?.let { drawerItems.addAll(it) }
             Toast.makeText(this, "Displaying general items (Drawer recovery mode)", Toast.LENGTH_SHORT).show()
        }

        adapter = DrawerItemAdapter(drawerItems) { updateProgress() }
        rvItems.layoutManager = LinearLayoutManager(this)
        rvItems.adapter = adapter
        updateProgress()
    }

    private fun updateProgress() {
        val total = drawerItems.size
        val verified = drawerItems.count { it.isVerified }
        val percent = if (total > 0) (verified * 100) / total else 0
        tvVerifiedCount.text = "$verified of $total verified"
        tvProgressPercent.text = "$percent %"
        progressBar.progress = percent
    }

    inner class DrawerItemAdapter(
        private val items: List<TrolleyManager.ChecklistItem>,
        private val onCheckChanged: () -> Unit
    ) : RecyclerView.Adapter<DrawerItemAdapter.ViewHolder>() {

        inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val tvName: TextView = view.findViewById(R.id.tv_item_name)
            val tvQty: TextView = view.findViewById(R.id.tv_item_qty)
            val btnAvailable: MaterialButton = view.findViewById(R.id.btn_available)
            val btnMissing: MaterialButton = view.findViewById(R.id.btn_missing)
            val btnExpired: MaterialButton = view.findViewById(R.id.btn_expired)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context).inflate(R.layout.item_drawer_checklist, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val item = items[position]
            holder.tvName.text = item.name
            holder.tvQty.text = "Qty: ${item.qty}"

            updateButtonStates(holder, item)

            holder.btnAvailable.setOnClickListener {
                item.isVerified = true
                item.isChecked = true
                item.isMissing = false
                item.isExpired = false
                updateButtonStates(holder, item)
                recordItemStatus(item.name, "YES")
                onCheckChanged()
            }

            holder.btnMissing.setOnClickListener {
                item.isVerified = true
                item.isChecked = false
                item.isMissing = true
                item.isExpired = false
                updateButtonStates(holder, item)
                recordItemStatus(item.name, "MISSING")
                onCheckChanged()
            }

            holder.btnExpired.setOnClickListener {
                item.isVerified = true
                item.isChecked = false
                item.isMissing = false
                item.isExpired = true
                updateButtonStates(holder, item)
                recordItemStatus(item.name, "EXPIRED")
                onCheckChanged()
            }
        }

        private fun recordItemStatus(itemName: String, status: String) {
            val sessionId = intent.getIntExtra("SESSION_ID", -1)
            if (sessionId == -1) return

            val request = com.simats.anaesthesia.network.AddItemStatusRequest(
                session_id = sessionId,
                item_name = itemName,
                condition_status = status,
                remarks = ""
            )

            com.simats.anaesthesia.network.RetrofitClient.instance.addItemStatus(request)
                .enqueue(object : retrofit2.Callback<com.simats.anaesthesia.network.SimpleResponse> {
                    override fun onResponse(call: retrofit2.Call<com.simats.anaesthesia.network.SimpleResponse>, response: retrofit2.Response<com.simats.anaesthesia.network.SimpleResponse>) {}
                    override fun onFailure(call: retrofit2.Call<com.simats.anaesthesia.network.SimpleResponse>, t: Throwable) {}
                })
        }

        private fun updateButtonStates(holder: ViewHolder, item: TrolleyManager.ChecklistItem) {
            resetButtonStyle(holder.btnAvailable)
            resetButtonStyle(holder.btnMissing)
            resetButtonStyle(holder.btnExpired)

            if (item.isVerified) {
                when {
                    item.isChecked -> setButtonActive(holder.btnAvailable, "#10B981") // Green
                    item.isMissing -> setButtonActive(holder.btnMissing, "#EF4444") // Red
                    item.isExpired -> setButtonActive(holder.btnExpired, "#F59E0B") // Yellow
                }
            }
        }

        private fun resetButtonStyle(btn: MaterialButton) {
            btn.strokeColor = ColorStateList.valueOf(Color.parseColor("#E2E8F0"))
            btn.setTextColor(Color.parseColor("#64748B"))
            btn.iconTint = ColorStateList.valueOf(Color.parseColor("#64748B"))
            btn.backgroundTintList = ColorStateList.valueOf(Color.TRANSPARENT)
        }

        private fun setButtonActive(btn: MaterialButton, colorHex: String) {
            val color = Color.parseColor(colorHex)
            btn.strokeColor = ColorStateList.valueOf(color)
            btn.setTextColor(color)
            btn.iconTint = ColorStateList.valueOf(color)
            btn.backgroundTintList = ColorStateList.valueOf(adjustAlpha(color, 0.1f))
        }

        private fun adjustAlpha(color: Int, factor: Float): Int {
            val alpha = Math.round(Color.alpha(color) * factor)
            val red = Color.red(color)
            val green = Color.green(color)
            val blue = Color.blue(color)
            return Color.argb(alpha, red, green, blue)
        }

        override fun getItemCount() = items.size
    }
}
