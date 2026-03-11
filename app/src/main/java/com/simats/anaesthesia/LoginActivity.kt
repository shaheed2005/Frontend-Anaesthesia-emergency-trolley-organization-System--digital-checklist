package com.simats.anaesthesia

import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class LoginActivity : AppCompatActivity() {

    private var isPasswordVisible = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_login)
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val role = intent.getStringExtra("ROLE")
        if (role == "Administrator") {
            findViewById<android.view.View>(R.id.tv_forgot_password).visibility = android.view.View.GONE
            findViewById<android.view.View>(R.id.layout_signup).visibility = android.view.View.GONE
        }

        val etEmail = findViewById<EditText>(R.id.et_email)
        val etPassword = findViewById<EditText>(R.id.et_password)
        val ivPasswordToggle = findViewById<ImageView>(R.id.iv_password_toggle)

        ivPasswordToggle.setOnClickListener {
            if (isPasswordVisible) {
                etPassword.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
                ivPasswordToggle.setImageResource(android.R.drawable.ic_menu_view)
            } else {
                etPassword.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                ivPasswordToggle.setImageResource(android.R.drawable.ic_menu_view)
            }
            isPasswordVisible = !isPasswordVisible
            etPassword.setSelection(etPassword.text.length)
        }

        findViewById<ImageView>(R.id.btn_back).setOnClickListener {
            val intent = Intent(this, SelectRoleActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            startActivity(intent)
            finish()
        }

        findViewById<TextView>(R.id.tv_forgot_password).setOnClickListener {
            startActivity(Intent(this, ForgotPasswordActivity::class.java))
        }

        findViewById<Button>(R.id.btn_sign_in).setOnClickListener {
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please enter email and password", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val request = com.simats.anaesthesia.network.LoginRequest(email, password)
            com.simats.anaesthesia.network.RetrofitClient.instance.login(request)
                .enqueue(object : retrofit2.Callback<com.simats.anaesthesia.network.LoginResponse> {
                    override fun onResponse(
                        call: retrofit2.Call<com.simats.anaesthesia.network.LoginResponse>,
                        response: retrofit2.Response<com.simats.anaesthesia.network.LoginResponse>
                    ) {
                        if (response.isSuccessful) {
                            val body = response.body()
                            if (body != null) {
                                // 1. Update Session Data
                                UserSession.userId = body.user_id ?: -1
                                UserSession.userName = body.full_name ?: ""
                                UserSession.userEmail = email
                                
                                val backendRole = body.role?.uppercase() ?: ""
                                
                                // Robust staff ID extraction - check specific role fields first
                                val staffId = when (backendRole) {
                                    "NURSE" -> body.nurse_id
                                    "ANAESTHETIST" -> body.anaesthetist_id
                                    else -> null
                                }?.takeIf { it.isNotBlank() } 
                                  ?: body.nurse_id?.takeIf { it.isNotBlank() } 
                                  ?: body.anaesthetist_id?.takeIf { it.isNotBlank() } 
                                  ?: "STF-${body.user_id ?: "000"}"
                                
                                UserSession.userEmpId = staffId
                                
                                // Robust Date Join extraction
                                val joinDate = body.created_at?.takeIf { it.isNotBlank() } ?: "2024-03-10" 
                                UserSession.memberSince = joinDate
                                
                                // Capture Hospital if sent by backend
                                body.hospital_name?.let { 
                                    if (it.isNotBlank()) UserSession.userHospital = it 
                                }

                                val finalRole = when (backendRole) {
                                    "ADMIN" -> "Administrator"
                                    "NURSE" -> "OT Nurse"
                                    "ANAESTHETIST" -> "Anaesthetist"
                                    else -> "OT Nurse"
                                }
                                UserSession.userRole = finalRole

                                // 2. Navigate based on Role
                                val intent = when (finalRole) {
                                    "Anaesthetist" -> Intent(this@LoginActivity, AnaesthetistDashboardActivity::class.java)
                                    "OT Nurse" -> Intent(this@LoginActivity, NurseDashboardActivity::class.java)
                                    "Administrator" -> Intent(this@LoginActivity, AdminDashboardActivity::class.java)
                                    else -> Intent(this@LoginActivity, NurseDashboardActivity::class.java)
                                }
                                intent.putExtra("ROLE", finalRole)
                                startActivity(intent)
                                finishAffinity()
                            }
                        } else {
                            val errorBody = response.errorBody()?.string()
                            val errorMessage = try {
                                com.google.gson.Gson().fromJson(errorBody, com.simats.anaesthesia.network.LoginResponse::class.java).error
                            } catch (e: Exception) {
                                "Login failed"
                            }
                            Toast.makeText(this@LoginActivity, errorMessage ?: "Invalid Credentials", Toast.LENGTH_SHORT).show()
                        }
                    }

                    override fun onFailure(call: retrofit2.Call<com.simats.anaesthesia.network.LoginResponse>, t: Throwable) {
                        Toast.makeText(this@LoginActivity, "Network Error: ${t.message}", Toast.LENGTH_SHORT).show()
                    }
                })
        }

        findViewById<TextView>(R.id.tv_sign_up).setOnClickListener {
            startActivity(Intent(this, SignupActivity::class.java))
        }
    }
}
