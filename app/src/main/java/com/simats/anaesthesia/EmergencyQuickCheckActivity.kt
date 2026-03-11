package com.simats.anaesthesia

import android.app.AlertDialog
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import android.content.Intent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.button.MaterialButton

class EmergencyQuickCheckActivity : AppCompatActivity() {

    private lateinit var containerItems: LinearLayout
    private lateinit var btnConfirm: MaterialButton
    private lateinit var progressBar: ProgressBar
    private lateinit var tvProgressCount: TextView
    
    private var trolleyName: String = ""
    private var location: String = ""
    
    private val checkItems = mutableListOf<QuickCheckItem>()

    data class QuickCheckItem(
        val name: String,
        var selection: String? = null // YES, NO, NOT_SURE
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_emergency_quick_check)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.header)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(0, systemBars.top, 0, 0)
            insets
        }

        trolleyName = intent.getStringExtra("TROLLEY_NAME") ?: "Emergency Trolley"
        location = intent.getStringExtra("LOCATION") ?: "OT Room"

        initViews()
        loadAnaesthetistItems()
    }

    private fun initViews() {
        containerItems = findViewById(R.id.container_items)
        btnConfirm = findViewById(R.id.btn_confirm)
        progressBar = findViewById(R.id.progress_bar)
        tvProgressCount = findViewById(R.id.tv_progress_count)
        
        findViewById<TextView>(R.id.tv_trolley_info).text = "$trolleyName • $location"
        findViewById<View>(R.id.btn_back).setOnClickListener { finish() }

        btnConfirm.setOnClickListener {
            if (checkItems.any { it.selection == null }) {
                Toast.makeText(this, "Please verify all items", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Safety logic: If any item is marked as "NO", show a critical safety warning
            if (checkItems.any { it.selection == "NO" }) {
                showCriticalSafetyWarning()
            } else {
                showReadyConfirmation()
            }
        }
    }

    private fun loadAnaesthetistItems() {
        checkItems.clear()
        
        val itemsList = listOf(
            "Oxygen supply available",
            "Bag-Valve-Mask present",
            "Laryngoscope working",
            "ET tubes (basic sizes)",
            "Adrenaline available",
            "IV access ready",
            "Defibrillator ready",
            "ECG working",
            "SpO₂ probe available"
        )

        itemsList.forEach { name ->
            checkItems.add(QuickCheckItem(name))
        }
        
        progressBar.max = checkItems.size
        updateProgressUI()
        renderItems()
    }

    private fun renderItems() {
        containerItems.removeAllViews()
        
        checkItems.forEachIndexed { _, item ->
            val row = LayoutInflater.from(this).inflate(R.layout.item_quick_check_anaesthetist, containerItems, false)
            val tvName = row.findViewById<TextView>(R.id.tv_item_name)
            val rgOptions = row.findViewById<RadioGroup>(R.id.rg_options)
            
            tvName.text = item.name
            
            rgOptions.setOnCheckedChangeListener { _, checkedId ->
                when (checkedId) {
                    R.id.rb_yes -> item.selection = "YES"
                    R.id.rb_no -> item.selection = "NO"
                    R.id.rb_not_sure -> item.selection = "NOT_SURE"
                }
                updateProgressUI()
            }
            
            containerItems.addView(row)
        }
    }

    private fun updateProgressUI() {
        val verifiedCount = checkItems.count { it.selection != null }
        progressBar.progress = verifiedCount
        tvProgressCount.text = "$verifiedCount/${checkItems.size}"
    }

    private fun showReadyConfirmation() {
        val sessionId = intent.getIntExtra("SESSION_ID", -1)
        val trolleyId = intent.getIntExtra("TROLLEY_ID", -1)
        
        val apiItems = checkItems.map { 
            com.simats.anaesthesia.network.EmergencyCheckItem(it.name, it.selection ?: "YES") 
        }
        
        val request = com.simats.anaesthesia.network.EmergencyCheckRequest(
            trolley_id = trolleyId,
            anaesthetist_id = UserSession.userId,
            checks = apiItems
        )
        
        com.simats.anaesthesia.network.RetrofitClient.instance.emergencyCheck(request)
            .enqueue(object : retrofit2.Callback<com.simats.anaesthesia.network.EmergencyCheckResponse> {
                override fun onResponse(call: retrofit2.Call<com.simats.anaesthesia.network.EmergencyCheckResponse>, response: retrofit2.Response<com.simats.anaesthesia.network.EmergencyCheckResponse>) {
                    TrolleyManager.approveTrolley(this@EmergencyQuickCheckActivity, trolleyName, true)
                    AlertDialog.Builder(this@EmergencyQuickCheckActivity)
                        .setTitle("Trolley Verified")
                        .setMessage("All critical items are confirmed. Trolley is READY for clinical use.")
                        .setPositiveButton("OK") { _, _ -> 
                            val intent = Intent(this@EmergencyQuickCheckActivity, SelectTrolleyActivity::class.java).apply {
                                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
                            }
                            startActivity(intent)
                            finish()
                        }
                        .show()
                }
                override fun onFailure(call: retrofit2.Call<com.simats.anaesthesia.network.EmergencyCheckResponse>, t: Throwable) {
                    Toast.makeText(this@EmergencyQuickCheckActivity, "Error syncing with server", Toast.LENGTH_SHORT).show()
                }
            })
    }

    private fun showCriticalSafetyWarning() {
        val trolleyId = intent.getIntExtra("TROLLEY_ID", -1)
        val apiItems = checkItems.map { 
            com.simats.anaesthesia.network.EmergencyCheckItem(it.name, it.selection ?: "NO") 
        }
        
        val request = com.simats.anaesthesia.network.EmergencyCheckRequest(
            trolley_id = trolleyId,
            anaesthetist_id = UserSession.userId,
            checks = apiItems
        )
        
        com.simats.anaesthesia.network.RetrofitClient.instance.emergencyCheck(request)
            .enqueue(object : retrofit2.Callback<com.simats.anaesthesia.network.EmergencyCheckResponse> {
                override fun onResponse(call: retrofit2.Call<com.simats.anaesthesia.network.EmergencyCheckResponse>, response: retrofit2.Response<com.simats.anaesthesia.network.EmergencyCheckResponse>) {
                    TrolleyManager.approveTrolley(this@EmergencyQuickCheckActivity, trolleyName, false)
                    AlertDialog.Builder(this@EmergencyQuickCheckActivity)
                        .setTitle("⚠️ SAFETY ALERT: NOT READY")
                        .setMessage("Critical items are missing or non-functional. This trolley is NOT SAFE for use. Please inform the duty nurse immediately to resolve the issues.")
                        .setPositiveButton("OK") { _, _ -> 
                             val intent = Intent(this@EmergencyQuickCheckActivity, SelectTrolleyActivity::class.java).apply {
                                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
                            }
                            startActivity(intent)
                            finish()
                        }
                        .setCancelable(false)
                        .show()
                }
                override fun onFailure(call: retrofit2.Call<com.simats.anaesthesia.network.EmergencyCheckResponse>, t: Throwable) {
                    Toast.makeText(this@EmergencyQuickCheckActivity, "Error syncing with server", Toast.LENGTH_SHORT).show()
                }
            })
    }
}
