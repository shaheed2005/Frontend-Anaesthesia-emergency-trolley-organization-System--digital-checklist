package com.simats.anaesthesia

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class ChecklistActivity : AppCompatActivity() {

    private lateinit var rvChecklist: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var tvProgressPercentage: TextView
    private lateinit var tvTrolleyName: TextView
    private lateinit var tvTrolleyLocation: TextView
    
    private var checklistItems = mutableListOf<ChecklistItem>()
    private lateinit var adapter: ChecklistAdapter
    private var isReadOnly: Boolean = false

    data class ChecklistItem(
        val name: String,
        val description: String,
        var isChecked: Boolean = false
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_checklist)
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        isReadOnly = intent.getBooleanExtra("READ_ONLY", false)

        initViews()
        setupRecyclerView()
        loadData()
    }

    private fun initViews() {
        rvChecklist = findViewById(R.id.rv_checklist)
        progressBar = findViewById(R.id.progress_bar)
        tvProgressPercentage = findViewById(R.id.tv_progress_percentage)
        tvTrolleyName = findViewById(R.id.tv_trolley_name)
        tvTrolleyLocation = findViewById(R.id.tv_trolley_location)

        findViewById<ImageButton>(R.id.btn_back).setOnClickListener { finish() }
    }

    private fun setupRecyclerView() {
        adapter = ChecklistAdapter(checklistItems, isReadOnly) {
            updateProgress()
        }
        rvChecklist.layoutManager = LinearLayoutManager(this)
        rvChecklist.adapter = adapter
    }

    private fun loadData() {
        // In a real app, these would come from an Intent or Database
        tvTrolleyName.text = intent.getStringExtra("TROLLEY_NAME") ?: "Emergency Trolley - OT 1"
        tvTrolleyLocation.text = intent.getStringExtra("LOCATION") ?: "Operation Theatre 1"

        checklistItems.addAll(listOf(
            ChecklistItem("Adrenaline 1mg/ml", "Drawer 1 - Shelf A"),
            ChecklistItem("Atropine 0.6mg/ml", "Drawer 1 - Shelf A"),
            ChecklistItem("Amiodarone 150mg", "Drawer 1 - Shelf B"),
            ChecklistItem("Laryngoscope Handle", "Top Surface"),
            ChecklistItem("Macintosh Blade Size 3", "Top Surface"),
            ChecklistItem("Endotracheal Tube Size 7.0", "Drawer 2"),
            ChecklistItem("Endotracheal Tube Size 7.5", "Drawer 2"),
            ChecklistItem("Ambu Bag - Adult", "Side Rack"),
            ChecklistItem("Oxygen Mask", "Drawer 3"),
            ChecklistItem("Suction Catheter", "Drawer 3")
        ))
        adapter.notifyDataSetChanged()
        updateProgress()
    }

    private fun updateProgress() {
        val checkedCount = checklistItems.count { it.isChecked }
        val totalCount = checklistItems.size
        val progress = if (totalCount > 0) (checkedCount * 100) / totalCount else 0
        
        progressBar.progress = progress
        tvProgressPercentage.text = "$progress%"
    }

    inner class ChecklistAdapter(
        private val items: List<ChecklistItem>,
        private val readOnly: Boolean,
        private val onCheckChanged: () -> Unit
    ) : RecyclerView.Adapter<ChecklistAdapter.ViewHolder>() {

        inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val checkbox: CheckBox = view.findViewById(R.id.checkbox)
            val tvName: TextView = view.findViewById(R.id.tv_item_name)
            val tvDesc: TextView = view.findViewById(R.id.tv_item_desc)
            val ivCamera: ImageView = view.findViewById(R.id.iv_camera)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context).inflate(R.layout.item_checklist_item, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val item = items[position]
            holder.tvName.text = item.name
            holder.tvDesc.text = item.description
            holder.checkbox.isChecked = item.isChecked
            holder.checkbox.isEnabled = !readOnly

            holder.checkbox.setOnCheckedChangeListener { _, isChecked ->
                item.isChecked = isChecked
                onCheckChanged()
            }
        }

        override fun getItemCount() = items.size
    }
}
