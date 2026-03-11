package com.simats.anaesthesia

import android.content.Intent
import android.os.Bundle
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.button.MaterialButton

class ForgotPasswordActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_forgot_password)
        
        // Handle window insets for edge-to-edge display
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val btnBack = findViewById<ImageView>(R.id.btn_back)
        val btnSendReset = findViewById<MaterialButton>(R.id.btn_send_reset)
        val etEmail = findViewById<EditText>(R.id.et_email)

        btnBack.setOnClickListener {
            finish() // Go back to the previous screen (Login)
        }

        btnSendReset.setOnClickListener {
            val email = etEmail.text.toString().trim()
            if (email.isNotEmpty()) {
                val request = com.simats.anaesthesia.network.ForgotPasswordRequest(email)
                com.simats.anaesthesia.network.RetrofitClient.instance.forgotPassword(request)
                    .enqueue(object : retrofit2.Callback<com.simats.anaesthesia.network.SimpleResponse> {
                        override fun onResponse(
                            call: retrofit2.Call<com.simats.anaesthesia.network.SimpleResponse>,
                            response: retrofit2.Response<com.simats.anaesthesia.network.SimpleResponse>
                        ) {
                            if (response.isSuccessful) {
                                val intent = Intent(this@ForgotPasswordActivity, CheckEmailActivity::class.java)
                                intent.putExtra("EMAIL", email)
                                startActivity(intent)
                                finish()
                            } else {
                                val errorBody = response.errorBody()?.string()
                                val errorMessage = try {
                                    com.google.gson.Gson().fromJson(errorBody, com.simats.anaesthesia.network.SimpleResponse::class.java).message
                                } catch (e: Exception) {
                                    "Failed to send reset email"
                                }
                                Toast.makeText(this@ForgotPasswordActivity, errorMessage ?: "Email not registered", Toast.LENGTH_SHORT).show()
                            }
                        }

                        override fun onFailure(call: retrofit2.Call<com.simats.anaesthesia.network.SimpleResponse>, t: Throwable) {
                            Toast.makeText(this@ForgotPasswordActivity, "Network Error: ${t.message}", Toast.LENGTH_SHORT).show()
                        }
                    })
            } else {
                Toast.makeText(this, "Please enter your email", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
