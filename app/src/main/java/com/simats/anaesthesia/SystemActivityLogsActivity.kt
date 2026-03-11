package com.simats.anaesthesia

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class SystemActivityLogsActivity : AppCompatActivity() {

    private lateinit var rvLogs: RecyclerView

    data class ActivityLog(
        val type: String, // user, approval, checklist, trolley, compliance
        val title: String,
        val description: String,
        val detail: String,
        val admin: String,
        val time: String
    )

    private val logs = listOf(
        ActivityLog("user", "User Added", "New OT Nurse account created", "Nurse Sarah Martinez - OT Block", "Admin Sarah Johnson", "2026-02-25 10:15 AM"),
        ActivityLog("approval", "Trolley Approved", "Adult Emergency Trolley - OT 1", "52/52 items available", "Dr. Michael Chen", "2026-02-25 08:30 AM"),
        ActivityLog("checklist", "Checklist Completed", "Morning inspection completed", "Adult Emergency Trolley - OT 1", "Nurse Emily Davis", "2026-02-25 07:45 AM"),
        ActivityLog("trolley", "Trolley Modified", "Template updated with new items", "Added 3 new emergency drugs to template", "Admin Sarah Johnson", "2026-02-24 03:20 PM"),
        ActivityLog("approval", "Trolley Rejected", "ICU Emergency Trolley", "Missing: 2 items, Expired: 1 item", "Dr. Michael Chen", "2026-02-24 11:15 AM"),
        ActivityLog("user", "User Deactivated", "Account suspended", "Nurse John Smith - Transferred", "Admin Sarah Johnson", "2026-02-24 10:45 AM"),
        ActivityLog("compliance", "Compliance Report Generated", "Weekly compliance summary", "94% completion rate", "System Auto", "2026-02-23 12:00 PM"),
        ActivityLog("trolley", "Trolley Created", "New trolley template added", "Trauma Emergency Trolley", "Admin Sarah Johnson", "2026-02-23 10:20 AM"),
        ActivityLog("checklist", "Missed Check Alert", "Trolley not inspected on time", "Paediatric Emergency Trolley - OT 2", "System Auto", "2026-02-23 09:00 AM")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_system_activity_logs)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            findViewById<View>(R.id.header_bg).setPadding(0, systemBars.top, 0, 0)
            insets
        }

        findViewById<ImageButton>(R.id.btn_back).setOnClickListener { finish() }

        rvLogs = findViewById(R.id.rv_activity_logs)
        rvLogs.layoutManager = LinearLayoutManager(this)
        rvLogs.adapter = LogsAdapter(logs)
    }

    inner class LogsAdapter(private val items: List<ActivityLog>) :
        RecyclerView.Adapter<LogsAdapter.ViewHolder>() {

        inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val ivIcon: ImageView = view.findViewById(R.id.iv_log_icon)
            val tvTitle: TextView = view.findViewById(R.id.tv_log_title)
            val tvTag: TextView = view.findViewById(R.id.tv_log_tag)
            val tvDesc: TextView = view.findViewById(R.id.tv_log_desc)
            val tvDetail: TextView = view.findViewById(R.id.tv_log_detail)
            val tvUser: TextView = view.findViewById(R.id.tv_log_user)
            val tvTime: TextView = view.findViewById(R.id.tv_log_time)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_activity_log_card, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val log = items[position]
            holder.tvTitle.text = log.title
            holder.tvTag.text = log.type
            holder.tvDesc.text = log.description
            holder.tvDetail.text = log.detail
            holder.tvUser.text = log.admin
            holder.tvTime.text = log.time

            // Style based on type
            when (log.type) {
                "user" -> {
                    holder.ivIcon.setImageResource(R.drawable.ic_person)
                    holder.ivIcon.backgroundTintList = ContextCompat.getColorStateList(this@SystemActivityLogsActivity, R.color.light_purple_bg)
                    holder.ivIcon.setColorFilter(ContextCompat.getColor(this@SystemActivityLogsActivity, R.color.primary_purple))
                    holder.tvTag.setBackgroundResource(R.drawable.bg_purple_light_pill)
                    holder.tvTag.setTextColor(ContextCompat.getColor(this@SystemActivityLogsActivity, R.color.primary_purple))
                }
                "approval" -> {
                    holder.ivIcon.setImageResource(R.drawable.ic_check_circle)
                    holder.ivIcon.backgroundTintList = ContextCompat.getColorStateList(this@SystemActivityLogsActivity, R.color.light_yellow_bg)
                    holder.ivIcon.setColorFilter(ContextCompat.getColor(this@SystemActivityLogsActivity, R.color.primary_yellow))
                    holder.tvTag.setBackgroundResource(R.drawable.bg_yellow_light_pill)
                    holder.tvTag.setTextColor(ContextCompat.getColor(this@SystemActivityLogsActivity, R.color.primary_yellow))
                }
                "checklist" -> {
                    holder.ivIcon.setImageResource(R.drawable.ic_checklist)
                    holder.ivIcon.backgroundTintList = ContextCompat.getColorStateList(this@SystemActivityLogsActivity, R.color.light_purple_bg)
                    holder.ivIcon.setColorFilter(ContextCompat.getColor(this@SystemActivityLogsActivity, R.color.primary_purple))
                    holder.tvTag.setBackgroundResource(R.drawable.bg_purple_light_pill)
                    holder.tvTag.setTextColor(ContextCompat.getColor(this@SystemActivityLogsActivity, R.color.primary_purple))
                }
                "trolley" -> {
                    holder.ivIcon.setImageResource(R.drawable.ic_box)
                    holder.ivIcon.backgroundTintList = ContextCompat.getColorStateList(this@SystemActivityLogsActivity, R.color.light_green_bg)
                    holder.ivIcon.setColorFilter(ContextCompat.getColor(this@SystemActivityLogsActivity, R.color.primary_green))
                    holder.tvTag.setBackgroundResource(R.drawable.bg_green_light_pill)
                    holder.tvTag.setTextColor(ContextCompat.getColor(this@SystemActivityLogsActivity, R.color.primary_green))
                }
                "compliance" -> {
                    holder.ivIcon.setImageResource(R.drawable.ic_analytics)
                    holder.ivIcon.backgroundTintList = ContextCompat.getColorStateList(this@SystemActivityLogsActivity, R.color.light_red_bg)
                    holder.ivIcon.setColorFilter(ContextCompat.getColor(this@SystemActivityLogsActivity, R.color.accent_red))
                    holder.tvTag.setBackgroundResource(R.drawable.bg_red_light_pill)
                    holder.tvTag.setTextColor(ContextCompat.getColor(this@SystemActivityLogsActivity, R.color.accent_red))
                }
            }
        }

        override fun getItemCount() = items.size
    }
}
