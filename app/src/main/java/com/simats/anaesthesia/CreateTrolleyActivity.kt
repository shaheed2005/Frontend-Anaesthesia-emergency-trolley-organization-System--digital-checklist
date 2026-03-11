package com.simats.anaesthesia

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import androidx.core.content.ContextCompat
import com.google.android.material.card.MaterialCardView

class CreateTrolleyActivity : AppCompatActivity() {

    private lateinit var cardEmergency: MaterialCardView
    private lateinit var cardGeneral: MaterialCardView
    private lateinit var ivEmergencyCheck: ImageView
    private lateinit var ivGeneralCheck: ImageView
    
    private lateinit var tvDrawer4: TextView
    private lateinit var tvDrawer5: TextView
    private lateinit var tvDrawer6: TextView
    private lateinit var tvDrawer7: TextView
    private lateinit var tvDrawer8: TextView
    
    private lateinit var etTrolleyName: EditText
    private lateinit var etLocation: EditText

    private var selectedTrolleyType = "Emergency" // Emergency, General
    private var selectedDrawerCount = 6

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_create_trolley)

        initViews()
        setupListeners()
        updateTrolleyTypeUI()
        updateDrawerCountUI()
    }

    private fun initViews() {
        cardEmergency = findViewById(R.id.card_emergency)
        cardGeneral = findViewById(R.id.card_general)
        ivEmergencyCheck = findViewById(R.id.iv_emergency_check)
        ivGeneralCheck = findViewById(R.id.iv_general_check)
        
        tvDrawer4 = findViewById(R.id.tv_drawer_4)
        tvDrawer5 = findViewById(R.id.tv_drawer_5)
        tvDrawer6 = findViewById(R.id.tv_drawer_6)
        tvDrawer7 = findViewById(R.id.tv_drawer_7)
        tvDrawer8 = findViewById(R.id.tv_drawer_8)
        
        etTrolleyName = findViewById(R.id.et_trolley_name)
        etLocation = findViewById(R.id.et_location)
    }

    private fun setupListeners() {
        findViewById<View>(R.id.btn_back).setOnClickListener {
            finish()
        }

        findViewById<AppCompatButton>(R.id.btn_cancel).setOnClickListener {
            finish()
        }

        findViewById<AppCompatButton>(R.id.btn_create).setOnClickListener {
            validateAndCreate()
        }

        cardEmergency.setOnClickListener {
            selectedTrolleyType = "Emergency"
            updateTrolleyTypeUI()
        }

        cardGeneral.setOnClickListener {
            selectedTrolleyType = "General"
            updateTrolleyTypeUI()
        }
        
        val drawerListener = { count: Int ->
            selectedDrawerCount = count
            updateDrawerCountUI()
        }
        
        tvDrawer4.setOnClickListener { drawerListener(4) }
        tvDrawer5.setOnClickListener { drawerListener(5) }
        tvDrawer6.setOnClickListener { drawerListener(6) }
        tvDrawer7.setOnClickListener { drawerListener(7) }
        tvDrawer8.setOnClickListener { drawerListener(8) }
    }

    private fun updateTrolleyTypeUI() {
        if (selectedTrolleyType == "Emergency") {
            cardEmergency.strokeColor = ContextCompat.getColor(this, R.color.accent_red)
            cardEmergency.strokeWidth = dpToPx(2)
            ivEmergencyCheck.visibility = View.VISIBLE
            
            cardGeneral.strokeColor = ContextCompat.getColor(this, R.color.dot_inactive)
            cardGeneral.strokeWidth = dpToPx(1)
            ivGeneralCheck.visibility = View.GONE
            
        } else {
            cardGeneral.strokeColor = ContextCompat.getColor(this, R.color.bg_blue)
            cardGeneral.strokeWidth = dpToPx(2)
            ivGeneralCheck.visibility = View.VISIBLE
            
            cardEmergency.strokeColor = ContextCompat.getColor(this, R.color.dot_inactive)
            cardEmergency.strokeWidth = dpToPx(1)
            ivEmergencyCheck.visibility = View.GONE
        }
    }

    private fun updateDrawerCountUI() {
        val views = listOf(tvDrawer4, tvDrawer5, tvDrawer6, tvDrawer7, tvDrawer8)
        val counts = listOf(4, 5, 6, 7, 8)
        
        for (i in views.indices) {
            val view = views[i]
            val count = counts[i]
            
            if (count == selectedDrawerCount) {
                view.background = ContextCompat.getDrawable(this, R.drawable.bg_pill_blue)
                view.setTextColor(ContextCompat.getColor(this, R.color.white))
            } else {
                view.background = ContextCompat.getDrawable(this, R.drawable.bg_gray_light_rounded)
                view.setTextColor(ContextCompat.getColor(this, R.color.text_dark)) 
            }
        }
    }
    
    private fun validateAndCreate() {
        val name = etTrolleyName.text.toString().trim()
        val location = etLocation.text.toString().trim()
        
        if (name.isEmpty()) {
            etTrolleyName.error = "Please enter trolley name"
            return
        }
        
        if (location.isEmpty()) {
            etLocation.error = "Please enter location"
            return
        }
        
        val request = com.simats.anaesthesia.network.CreateTrolleyRequest(
            name = name,
            location = location,
            type = selectedTrolleyType,
            created_by = UserSession.userId
        )

        com.simats.anaesthesia.network.RetrofitClient.instance.createTrolley(request)
            .enqueue(object : retrofit2.Callback<com.simats.anaesthesia.network.CreateTrolleyResponse> {
                override fun onResponse(
                    call: retrofit2.Call<com.simats.anaesthesia.network.CreateTrolleyResponse>,
                    response: retrofit2.Response<com.simats.anaesthesia.network.CreateTrolleyResponse>
                ) {
                    if (response.isSuccessful) {
                        Toast.makeText(this@CreateTrolleyActivity, "Trolley Created! Status: NOT CHECKED", Toast.LENGTH_SHORT).show()
                        finish()
                    } else {
                        Toast.makeText(this@CreateTrolleyActivity, "Failed to create trolley", Toast.LENGTH_SHORT).show()
                    }
                }

                override fun onFailure(call: retrofit2.Call<com.simats.anaesthesia.network.CreateTrolleyResponse>, t: Throwable) {
                    Toast.makeText(this@CreateTrolleyActivity, "Network Error: ${t.message}", Toast.LENGTH_SHORT).show()
                }
            })
    }
    
    private fun dpToPx(dp: Int): Int {
        val density = resources.displayMetrics.density
        return (dp * density).toInt()
    }
}
