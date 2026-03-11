package com.simats.anaesthesia

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.card.MaterialCardView

class SelectDrawerActivity : AppCompatActivity() {

    private lateinit var rvDrawers: RecyclerView
    private lateinit var tvTitle: TextView
    private lateinit var tvSubtitle: TextView
    private lateinit var tvDrawerStats: TextView
    private lateinit var tvTotalIssues: TextView
    
    // Default dummy data
    private var trolleyName = "Emergency Trolley A"
    private var trolleyType = "Emergency"
    private var trolleyStatus = "Ready"
    private var userRole = "OT Nurse"
    private var action: String? = null
    
    // Data list
    private val drawers = ArrayList<Drawer>()
    
    data class Drawer(
        val index: Int, // The real index in the trolley
        val name: String,
        val itemsCount: Int,
        val issues: Int = 0,
        val isCritical: Boolean = false,
        val hasEquipment: Boolean = true
    )

    private val addItemLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val data = result.data
            val drawerIndex = data?.getIntExtra("DRAWER_INDEX", -1) ?: -1
            val quantity = data?.getStringExtra("ITEM_QUANTITY")?.toIntOrNull() ?: 1
            
            if (drawerIndex != -1 && drawerIndex < drawers.size) {
                // Update the drawer item count
                val drawer = drawers[drawerIndex]
                val newDrawer = drawer.copy(itemsCount = drawer.itemsCount + quantity)
                drawers[drawerIndex] = newDrawer
                rvDrawers.adapter?.notifyItemChanged(drawerIndex)
                
                // Update total stats
                updateStats()
                
                Toast.makeText(this, "Item added successfully to ${newDrawer.name}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_select_drawer)
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Get trolley data from intent if available
        intent.getStringExtra("TROLLEY_NAME")?.let { trolleyName = it }
        intent.getStringExtra("TROLLEY_TYPE")?.let { trolleyType = it }
        intent.getStringExtra("STATUS")?.let { trolleyStatus = it }
        intent.getStringExtra("ROLE")?.let { userRole = it }
        action = intent.getStringExtra("ACTION")

        initViews()
        setupRecyclerView()
    }

    private fun initViews() {
        rvDrawers = findViewById(R.id.rv_drawers)
        tvTitle = findViewById(R.id.tv_title)
        tvSubtitle = findViewById(R.id.tv_subtitle)
        tvDrawerStats = findViewById(R.id.tv_drawer_stats)
        tvTotalIssues = findViewById(R.id.tv_total_issues)
        
        tvSubtitle.text = trolleyName
        
        findViewById<ImageButton>(R.id.btn_back).setOnClickListener {
             finish()
        }

        // Hide "Add Item" for Anaesthetist
        val btnAddItem = findViewById<AppCompatButton>(R.id.btn_add_item)
        if (userRole == "Anaesthetist") {
            btnAddItem.visibility = View.GONE
        } else {
            btnAddItem.visibility = View.VISIBLE
            btnAddItem.setOnClickListener {
                val addItemIntent = Intent(this, AddItemActivity::class.java)
                addItemIntent.putExtra("TROLLEY_TYPE", trolleyType)
                // Pass the drawer count that was used to generate this list
                addItemIntent.putExtra("DRAWER_COUNT", intent.getIntExtra("DRAWER_COUNT", 6)) 
                addItemLauncher.launch(addItemIntent)
            }
        }
    }

    private fun setupRecyclerView() {
        drawers.clear()
        
        // Load drawers based on trolley type and status
        val allDrawers = if (trolleyType == "Emergency") {
            getEmergencyDrawers()
        } else {
            getGeneralDrawers()
        }
        
        // Logic: For a "Ready" trolley, only show drawers that actually HAVE equipment.
        // For Critical/Attention, show all to allow fixing.
        if (trolleyStatus.equals("Ready", ignoreCase = true)) {
            drawers.addAll(allDrawers.filter { it.hasEquipment && it.itemsCount > 0 })
        } else {
            drawers.addAll(allDrawers)
        }

        updateStats()

        rvDrawers.layoutManager = GridLayoutManager(this, 2)
        rvDrawers.adapter = DrawerAdapter(drawers)
    }

    private fun updateStats() {
        val totalDrawers = drawers.size
        val totalItems = drawers.sumOf { it.itemsCount }
        val totalIssues = drawers.sumOf { it.issues }

        tvDrawerStats.text = "$totalDrawers drawers • $totalItems items"

        if (totalIssues > 0) {
            tvTotalIssues.text = "$totalIssues issues"
            tvTotalIssues.visibility = View.VISIBLE
        } else {
            tvTotalIssues.visibility = View.GONE
        }
    }

    private fun getEmergencyDrawers(): List<Drawer> {
        return listOf(
            Drawer(0, "Drawer 1 - Airway & Breathing", 18, 0, true, true), 
            Drawer(1, "Drawer 2 - Emergency Drugs", 16, 0, true, true), 
            Drawer(2, "Drawer 3 - Circulation & IV Access", 14, 0, false, true),
            Drawer(3, "Drawer 4 - Monitoring & Defibrillation", 11, 0, false, true),
            Drawer(4, "Drawer 5 - Misc / Support", 9, 0, false, true),
            Drawer(5, "Drawer 6 - Extra", 0, 0, false, false) // Empty drawer
        )
    }

    private fun getGeneralDrawers(): List<Drawer> {
        return listOf(
            Drawer(0, "Drawer 1 - Basic Consumables", 7, 0, false, true),
            Drawer(1, "Drawer 2 - Injection & Dressing", 8, 0, false, true),
            Drawer(2, "Drawer 3 - Medications (Routine)", 6, 0, false, true),
            Drawer(3, "Drawer 4 - Instruments", 6, 0, false, true),
            Drawer(4, "Drawer 5 - Miscellaneous", 5, 0, false, true),
            Drawer(5, "Drawer 6 - Extra", 0, 0, false, false) // Empty drawer
        )
    }

    inner class DrawerAdapter(private val items: List<Drawer>) : RecyclerView.Adapter<DrawerAdapter.ViewHolder>() {

        inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val ivIcon: ImageView = view.findViewById(R.id.iv_drawer_icon)
            val viewStatusDot: View = view.findViewById(R.id.view_status_dot)
            val tvTitle: TextView = view.findViewById(R.id.tv_drawer_title)
            val tvItems: TextView = view.findViewById(R.id.tv_item_count)
            val tvIssueBadge: TextView = view.findViewById(R.id.tv_issue_badge)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context).inflate(R.layout.item_drawer_card, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val item = items[position]
            holder.tvTitle.text = item.name
            holder.tvItems.text = "${item.itemsCount} items"

            if (item.isCritical) {
                holder.ivIcon.setBackgroundResource(R.drawable.bg_red_light_rounded)
                holder.ivIcon.setColorFilter(ContextCompat.getColor(this@SelectDrawerActivity, R.color.accent_red))
                holder.viewStatusDot.setBackgroundResource(R.drawable.badge_pill_red) 
                holder.viewStatusDot.background.setTint(ContextCompat.getColor(this@SelectDrawerActivity, R.color.accent_red))

                if (item.issues > 0) {
                     holder.tvIssueBadge.visibility = View.VISIBLE
                     holder.tvIssueBadge.text = "${item.issues} issues"
                } else {
                     holder.tvIssueBadge.visibility = View.GONE
                }
            } else {
                holder.ivIcon.setBackgroundResource(R.drawable.bg_blue_light_rounded)
                holder.ivIcon.setColorFilter(ContextCompat.getColor(this@SelectDrawerActivity, R.color.bg_blue))
                
                holder.viewStatusDot.setBackgroundResource(R.drawable.circle_green)
                holder.viewStatusDot.background.setTintList(null) // Reset tint

                holder.tvIssueBadge.visibility = View.GONE
            }

            holder.itemView.setOnClickListener {
                val intent = Intent(this@SelectDrawerActivity, DrawerChecklistActivity::class.java).apply {
                    putExtra("TROLLEY_ID", this@SelectDrawerActivity.intent.getIntExtra("TROLLEY_ID", -1))
                    putExtra("SESSION_ID", this@SelectDrawerActivity.intent.getIntExtra("SESSION_ID", -1))
                    putExtra("TROLLEY_NAME", trolleyName)
                    putExtra("TROLLEY_TYPE", trolleyType)
                    putExtra("DRAWER_INDEX", item.index) // Use the real index
                    putExtra("TOTAL_DRAWERS", items.size)
                    putExtra("ROLE", userRole)
                    putExtra("ACTION", action)
                }
                startActivity(intent)
            }
        }

        override fun getItemCount() = items.size
    }
}
