package com.simats.anaesthesia

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.button.MaterialButton

class AdminDashboardActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_dashboard)
        
        findViewById<ImageView>(R.id.btn_menu).setOnClickListener {
            val intent = Intent(this, MenuActivity::class.java)
            intent.putExtra("ROLE", "Administrator")
            startActivity(intent)
        }

        findViewById<ImageView>(R.id.btn_notification).setOnClickListener {
            val intent = Intent(this, NotificationActivity::class.java)
            startActivity(intent)
        }

        // 1. Compliance Overview Section -> Opens History
        findViewById<CardView>(R.id.card_compliance_overview).setOnClickListener {
            val intent = Intent(this, ChecklistHistoryActivity::class.java)
            intent.putExtra("MODE", "COMPLIANCE_REPORT")
            startActivity(intent)
        }

        // 2. Manage Trolleys Button -> Opens Select Trolley
        findViewById<MaterialButton>(R.id.btn_manage_trolleys).setOnClickListener {
            val intent = Intent(this, SelectTrolleyActivity::class.java)
            intent.putExtra("ROLE", "Administrator")
            startActivity(intent)
        }

        // 3. Manage Users Button -> Opens ManageUsersActivity
        findViewById<MaterialButton>(R.id.btn_manage_users).setOnClickListener {
            val intent = Intent(this, ManageUsersActivity::class.java)
            intent.putExtra("ROLE", "Administrator")
            startActivity(intent)
        }

        // 4. System Activity Section -> Opens System Activity Logs
        findViewById<View>(R.id.section_system_activity).setOnClickListener {
            val intent = Intent(this, SystemActivityLogsActivity::class.java)
            startActivity(intent)
        }

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottom_nav)
        bottomNav.selectedItemId = R.id.nav_home
        
         bottomNav.setOnItemSelectedListener { item ->
            when(item.itemId) {
                R.id.nav_home -> true
                R.id.nav_checklists -> {
                    val intent = Intent(this, SelectTrolleyActivity::class.java)
                    intent.putExtra("ROLE", "Administrator")
                    startActivity(intent)
                    true
                }
                R.id.nav_history -> {
                    // History icon in bottom nav leads to Checklist History
                    startActivity(Intent(this, ChecklistHistoryActivity::class.java))
                    true
                }
                R.id.nav_settings -> {
                    val intent = Intent(this, SettingsActivity::class.java)
                    startActivity(intent)
                    true
                }
                else -> true
            }
        }
        
        findViewById<TextView>(R.id.tv_name).text = UserSession.userName
        
        loadComplianceStats()
    }

    private fun loadComplianceStats() {
        com.simats.anaesthesia.network.RetrofitClient.instance.getTrolleys()
            .enqueue(object : retrofit2.Callback<List<com.simats.anaesthesia.network.Trolley>> {
                override fun onResponse(
                    call: retrofit2.Call<List<com.simats.anaesthesia.network.Trolley>>,
                    response: retrofit2.Response<List<com.simats.anaesthesia.network.Trolley>>
                ) {
                    if (response.isSuccessful) {
                        val trolleys = response.body() ?: emptyList()
                        val total = trolleys.size
                        if (total == 0) return

                        val doneCount = trolleys.count { it.status == "READY" }
                        val pendingCount = trolleys.count { it.status == "NOT_CHECKED" || it.status == "REJECTED" }
                        val criticalCount = trolleys.count { it.status == "CRITICAL" || it.status == "ATTENTION" }
                        
                        val completionRate = ((doneCount.toFloat() / total.toFloat()) * 100).toInt()

                        findViewById<TextView>(R.id.tv_completion_rate).text = "$completionRate%"
                        findViewById<TextView>(R.id.tv_total_checks).text = doneCount.toString()
                        findViewById<TextView>(R.id.tv_pending_checks).text = (pendingCount + criticalCount).toString()
                    }
                }

                override fun onFailure(call: retrofit2.Call<List<com.simats.anaesthesia.network.Trolley>>, t: Throwable) {
                }
            })
    }

    override fun onResume() {
        super.onResume()
        loadComplianceStats()
    }
}
