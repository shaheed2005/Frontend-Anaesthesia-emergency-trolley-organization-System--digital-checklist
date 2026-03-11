package com.simats.anaesthesia

import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.button.MaterialButton

class SelectRoleActivity : AppCompatActivity() {

    private lateinit var cardAnaesthetist: CardView
    private lateinit var cardNurse: CardView
    private lateinit var cardAdmin: CardView
    private lateinit var radioAnaesthetist: ImageView
    private lateinit var radioNurse: ImageView
    private lateinit var radioAdmin: ImageView
    private lateinit var btnContinue: MaterialButton

    private var selectedRole: String? = null
    private var mode: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_select_role)
        
        mode = intent.getStringExtra("MODE")

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        cardAnaesthetist = findViewById(R.id.card_anaesthetist)
        cardNurse = findViewById(R.id.card_nurse)
        cardAdmin = findViewById(R.id.card_admin)
        
        radioAnaesthetist = findViewById(R.id.radio_anaesthetist)
        radioNurse = findViewById(R.id.radio_nurse)
        radioAdmin = findViewById(R.id.radio_admin)
        
        btnContinue = findViewById(R.id.btn_continue)

        cardAnaesthetist.setOnClickListener { selectRole("Anaesthetist") }
        cardNurse.setOnClickListener { selectRole("OT Nurse") }
        cardAdmin.setOnClickListener { selectRole("Administrator") }

        findViewById<ImageView>(R.id.btn_back).setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        if (mode == "PICKER") {
            cardAdmin.visibility = android.view.View.GONE
        }

        btnContinue.setOnClickListener {
            if (selectedRole != null) {
                if (mode == "PICKER") {
                    // Return selected role to the calling activity (SignupActivity)
                    val resultIntent = Intent()
                    resultIntent.putExtra("SELECTED_ROLE", selectedRole)
                    setResult(RESULT_OK, resultIntent)
                    finish()
                } else if (mode == "SIGNUP") {
                    val name = intent.getStringExtra("SIGNUP_NAME") ?: ""
                    val email = intent.getStringExtra("SIGNUP_EMAIL") ?: ""
                    val password = intent.getStringExtra("SIGNUP_PASSWORD") ?: ""
                    
                    UserManager.addUser(this, UserManager.User(
                        name = name,
                        email = email,
                        password = password,
                        role = selectedRole!!,
                        status = "PENDING"
                    ))
                    
                    Toast.makeText(this, "Registration successful. Waiting for Admin approval.", Toast.LENGTH_LONG).show()
                    val loginIntent = Intent(this, LoginActivity::class.java)
                    loginIntent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
                    startActivity(loginIntent)
                    finish()
                } else {
                    UserSession.userRole = selectedRole!!
                    val intent = Intent(this, LoginActivity::class.java)
                    intent.putExtra("ROLE", selectedRole)
                    startActivity(intent)
                }
            }
        }
    }

    private fun selectRole(role: String) {
        selectedRole = role
        radioAnaesthetist.setImageResource(R.drawable.ic_radio_unchecked)
        radioNurse.setImageResource(R.drawable.ic_radio_unchecked)
        radioAdmin.setImageResource(R.drawable.ic_radio_unchecked)
        
        when (role) {
            "Anaesthetist" -> radioAnaesthetist.setImageResource(R.drawable.ic_radio_checked)
            "OT Nurse" -> radioNurse.setImageResource(R.drawable.ic_radio_checked)
            "Administrator" -> radioAdmin.setImageResource(R.drawable.ic_radio_checked)
        }

        btnContinue.isEnabled = true
        btnContinue.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#448AFF"))
    }
}
