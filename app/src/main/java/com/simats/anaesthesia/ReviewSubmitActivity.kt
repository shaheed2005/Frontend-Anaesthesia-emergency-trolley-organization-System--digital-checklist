package com.simats.anaesthesia

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ReviewSubmitActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_review_submit)
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.toolbar)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(0, systemBars.top, 0, 0)
            insets
        }

        // Get Data
        val trolleyName = intent.getStringExtra("TROLLEY_NAME") ?: "Emergency Trolley A"
        val trolleyType = intent.getStringExtra("TROLLEY_TYPE") ?: "Emergency"
        val role = intent.getStringExtra("ROLE") ?: UserSession.userRole
        val mode = intent.getStringExtra("MODE") ?: "SUBMIT" // SUBMIT (Nurse) or VERIFY (Anaesthetist)
        
        // Initialize TrolleyManager to get live data
        TrolleyManager.init(this)
        val trolley = TrolleyManager.allTrolleys.find { it.name.trim().equals(trolleyName.trim(), ignoreCase = true) }
        
        val verifiedCount = trolley?.items?.count { it.isChecked } ?: intent.getIntExtra("VERIFIED_COUNT", 0)
        val missingCount = trolley?.items?.count { it.isMissing } ?: intent.getIntExtra("MISSING_COUNT", 0)
        val expiredCount = trolley?.items?.count { it.isExpired } ?: intent.getIntExtra("EXPIRED_COUNT", 0)
        val totalItems = trolley?.items?.size ?: (verifiedCount + missingCount + expiredCount)

        // Init Views
        val tvReviewTitle = findViewById<TextView>(R.id.tv_review_title)
        val tvProgressPercent = findViewById<TextView>(R.id.tv_progress_percent)
        val progressBar = findViewById<ProgressBar>(R.id.progress_circle)
        val tvStatusSummary = findViewById<TextView>(R.id.tv_status_summary)
        val tvItemsVerifiedSubtitle = findViewById<TextView>(R.id.tv_items_verified_subtitle)
        
        val cardIssuesWarning = findViewById<MaterialCardView>(R.id.card_issues_warning)
        val tvIssuesDescription = findViewById<TextView>(R.id.tv_issues_description)
        
        val tvCountVerified = findViewById<TextView>(R.id.tv_count_verified)
        val tvCountMissing = findViewById<TextView>(R.id.tv_count_missing)
        val tvCountExpired = findViewById<TextView>(R.id.tv_count_expired)
        
        val tvDetailTrolley = findViewById<TextView>(R.id.tv_detail_trolley)
        val tvDetailUser = findViewById<TextView>(R.id.tv_detail_user)
        val tvDetailDate = findViewById<TextView>(R.id.tv_detail_date)
        val tvDetailTime = findViewById<TextView>(R.id.tv_detail_time)
        
        val btnSubmit = findViewById<MaterialButton>(R.id.btn_submit)
        val btnBack = findViewById<ImageButton>(R.id.btn_back)
        val layoutAnaesthetistDecisions = findViewById<LinearLayout>(R.id.layout_anaesthetist_decisions)
        val btnApprove = findViewById<MaterialButton>(R.id.btn_approve)
        val btnNotReady = findViewById<MaterialButton>(R.id.btn_not_ready)
        val btnQuickCheck = findViewById<MaterialButton>(R.id.btn_quick_check)

        // Bind Data
        if (mode == "VERIFY") {
            tvReviewTitle.text = "Verify Readiness"
            btnSubmit.visibility = View.GONE
            layoutAnaesthetistDecisions.visibility = View.VISIBLE
        } else {
            tvReviewTitle.text = "Review & Submit"
            btnSubmit.visibility = View.VISIBLE
            layoutAnaesthetistDecisions.visibility = View.GONE
        }

        val percentage = if (totalItems > 0) (verifiedCount * 100) / totalItems else 0
        tvProgressPercent.text = "$percentage %"
        progressBar.progress = percentage
        tvItemsVerifiedSubtitle.text = "$verifiedCount of $totalItems items verified"
        
        if (missingCount + expiredCount > 0) {
            tvStatusSummary.text = "Complete with Issues"
            cardIssuesWarning.visibility = View.VISIBLE
            tvIssuesDescription.text = "$missingCount missing and $expiredCount expired items require attention."
        } else {
            tvStatusSummary.text = "Complete & Verified"
            cardIssuesWarning.visibility = View.GONE
        }

        tvCountVerified.text = verifiedCount.toString()
        tvCountMissing.text = missingCount.toString()
        tvCountExpired.text = expiredCount.toString()

        tvDetailTrolley.text = trolleyName
        tvDetailUser.text = if (role.contains("Dr.") || role.contains("Nurse")) role else "Nurse Emily"
        
        val now = Date()
        tvDetailDate.text = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(now)
        tvDetailTime.text = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(now)

        // Listeners
        btnBack.setOnClickListener { finish() }
        
        btnSubmit.setOnClickListener { 
            val sessionId = intent.getIntExtra("SESSION_ID", -1)
            val trolleyId = intent.getIntExtra("TROLLEY_ID", -1)
            if (sessionId == -1) {
                Toast.makeText(this, "Error: Session ID not found", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val request = com.simats.anaesthesia.network.SubmitChecklistRequest(
                session_id = sessionId,
                trolley_id = trolleyId,
                nurse_id = UserSession.userId
            )

            com.simats.anaesthesia.network.RetrofitClient.instance.submitChecklist(request)
                .enqueue(object : retrofit2.Callback<com.simats.anaesthesia.network.SimpleResponse> {
                    override fun onResponse(call: retrofit2.Call<com.simats.anaesthesia.network.SimpleResponse>, response: retrofit2.Response<com.simats.anaesthesia.network.SimpleResponse>) {
                        if (response.isSuccessful) {
                            Toast.makeText(this@ReviewSubmitActivity, "Checklist Submitted for Verification", Toast.LENGTH_LONG).show()
                            navigateToResult(trolleyName, role, verifiedCount, missingCount, expiredCount) 
                        }
                    }
                    override fun onFailure(call: retrofit2.Call<com.simats.anaesthesia.network.SimpleResponse>, t: Throwable) {
                        Toast.makeText(this@ReviewSubmitActivity, "Submission Error: ${t.message}", Toast.LENGTH_SHORT).show()
                    }
                })
        }
        
        btnApprove.setOnClickListener { 
            val sessionId = intent.getIntExtra("SESSION_ID", -1)
            val request = com.simats.anaesthesia.network.VerifyRequest(
                session_id = sessionId,
                anaesthetist_id = UserSession.userId,
                decision = "READY",
                remarks = "Approved by Anaesthetist"
            )
            
            com.simats.anaesthesia.network.RetrofitClient.instance.verify(request)
                .enqueue(object : retrofit2.Callback<com.simats.anaesthesia.network.VerifyResponse> {
                    override fun onResponse(call: retrofit2.Call<com.simats.anaesthesia.network.VerifyResponse>, response: retrofit2.Response<com.simats.anaesthesia.network.VerifyResponse>) {
                        if (response.isSuccessful) {
                            // Sync local state
                            TrolleyManager.approveTrolley(this@ReviewSubmitActivity, trolleyName, true)
                            
                            val intent = Intent(this@ReviewSubmitActivity, SelectTrolleyActivity::class.java).apply {
                                putExtra("ROLE", role)
                                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                            }
                            startActivity(intent)
                            finish()
                        }
                    }
                    override fun onFailure(call: retrofit2.Call<com.simats.anaesthesia.network.VerifyResponse>, t: Throwable) {}
                })
        }
        
        btnNotReady.setOnClickListener {
            val sessionId = intent.getIntExtra("SESSION_ID", -1)
            val request = com.simats.anaesthesia.network.VerifyRequest(
                session_id = sessionId,
                anaesthetist_id = UserSession.userId,
                decision = "NOT_READY",
                remarks = "Rejected by Anaesthetist"
            )
            
            com.simats.anaesthesia.network.RetrofitClient.instance.verify(request)
                .enqueue(object : retrofit2.Callback<com.simats.anaesthesia.network.VerifyResponse> {
                    override fun onResponse(call: retrofit2.Call<com.simats.anaesthesia.network.VerifyResponse>, response: retrofit2.Response<com.simats.anaesthesia.network.VerifyResponse>) {
                        if (response.isSuccessful) {
                            // Sync local state
                            TrolleyManager.approveTrolley(this@ReviewSubmitActivity, trolleyName, false)

                            val intent = Intent(this@ReviewSubmitActivity, SelectTrolleyActivity::class.java).apply {
                                putExtra("ROLE", role)
                                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                            }
                            startActivity(intent)
                            finish()
                        }
                    }
                    override fun onFailure(call: retrofit2.Call<com.simats.anaesthesia.network.VerifyResponse>, t: Throwable) {}
                })
        }

        btnQuickCheck.setOnClickListener {
            val intent = Intent(this, EmergencyQuickCheckActivity::class.java).apply {
                putExtra("TROLLEY_ID", intent.getIntExtra("TROLLEY_ID", -1))
                putExtra("SESSION_ID", intent.getIntExtra("SESSION_ID", -1))
                putExtra("TROLLEY_NAME", trolleyName)
                putExtra("LOCATION", intent.getStringExtra("LOCATION"))
                putExtra("ROLE", role)
            }
            startActivity(intent)
        }
    }

    private fun navigateToResult(name: String, role: String, verified: Int, missing: Int, expired: Int) {
        val intent = Intent(this, ChecklistResultActivity::class.java).apply {
            putExtra("TROLLEY_NAME", name)
            putExtra("ROLE", role)
            putExtra("VERIFIED_COUNT", verified)
            putExtra("MISSING_COUNT", missing)
            putExtra("EXPIRED_COUNT", expired)
        }
        startActivity(intent)
        finish()
    }
}
