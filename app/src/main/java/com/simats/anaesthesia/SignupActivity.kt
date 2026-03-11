package com.simats.anaesthesia

import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.view.WindowManager
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.button.MaterialButton

class SignupActivity : AppCompatActivity() {

    private var isPasswordVisible = false
    private var selectedRole: String? = null
    
    private val selectRoleLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == RESULT_OK) {
            selectedRole = result.data?.getStringExtra("SELECTED_ROLE")
            findViewById<MaterialButton>(R.id.btn_select_role).text = selectedRole
            updateFieldVisibility()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_signup)
        
        window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }

        val etFullName = findViewById<EditText>(R.id.et_fullname)
        val etEmail = findViewById<EditText>(R.id.et_email)
        val etEmpId = findViewById<EditText>(R.id.et_emp_id)
        val etSetupCode = findViewById<EditText>(R.id.et_setup_code)
        val etPassword = findViewById<EditText>(R.id.et_password)
        val etConfirmPassword = findViewById<EditText>(R.id.et_confirm_password)
        val ivPasswordToggle = findViewById<ImageView>(R.id.iv_password_toggle)
        val btnSelectRole = findViewById<MaterialButton>(R.id.btn_select_role)

        val layoutEmpId = findViewById<android.view.View>(R.id.layout_emp_id)
        val layoutSetupCode = findViewById<android.view.View>(R.id.layout_setup_code)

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

        btnSelectRole.setOnClickListener {
            val intent = Intent(this, SelectRoleActivity::class.java).apply {
                putExtra("MODE", "PICKER")
            }
            selectRoleLauncher.launch(intent)
        }

        findViewById<ImageView>(R.id.btn_back).setOnClickListener { finish() }

        findViewById<MaterialButton>(R.id.btn_create_account).setOnClickListener {
            val name = etFullName.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val empId = etEmpId.text.toString().trim()
            val setupCode = etSetupCode.text.toString().trim()
            val password = etPassword.text.toString()
            val confirm = etConfirmPassword.text.toString()

            if (name.isEmpty() || email.isEmpty() || password.isEmpty() || selectedRole == null) {
                Toast.makeText(this, "Please fill in all basic fields and select a role", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (empId.isEmpty()) {
                Toast.makeText(this, "Internal ID is required", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (password != confirm) {
                Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val backendRole = when (selectedRole) {
                "Administrator" -> "ADMIN"
                "OT Nurse" -> "NURSE"
                "Anaesthetist" -> "ANAESTHETIST"
                else -> "NURSE"
            }

            val request = com.simats.anaesthesia.network.RegisterRequest(
                full_name = name,
                email = email,
                password = password,
                confirm_password = confirm,
                role = backendRole,
                admin_id = if (backendRole == "ADMIN") empId else null,
                nurse_id = if (backendRole == "NURSE") empId else null,
                anaesthetist_id = if (backendRole == "ANAESTHETIST") empId else null,
                hospital_code = "DEFAULT", // Single hospital app
                admin_setup_code = if (backendRole == "ADMIN") setupCode else null
            )

            com.simats.anaesthesia.network.RetrofitClient.instance.register(request)
                .enqueue(object : retrofit2.Callback<com.simats.anaesthesia.network.AuthResponse> {
                    override fun onResponse(
                        call: retrofit2.Call<com.simats.anaesthesia.network.AuthResponse>,
                        response: retrofit2.Response<com.simats.anaesthesia.network.AuthResponse>
                    ) {
                        if (response.isSuccessful) {
                            val msg = response.body()?.message ?: "Registration successful"
                            Toast.makeText(this@SignupActivity, msg, Toast.LENGTH_LONG).show()
                            
                            val loginIntent = Intent(this@SignupActivity, LoginActivity::class.java)
                            loginIntent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
                            startActivity(loginIntent)
                            finish()
                        } else {
                            val errorBody = response.errorBody()?.string()
                            val errorMessage = try {
                                com.google.gson.Gson().fromJson(errorBody, com.simats.anaesthesia.network.AuthResponse::class.java).error
                            } catch (e: Exception) {
                                "Registration failed"
                            }
                            Toast.makeText(this@SignupActivity, errorMessage ?: "Error: ${response.code()}", Toast.LENGTH_LONG).show()
                        }
                    }

                    override fun onFailure(call: retrofit2.Call<com.simats.anaesthesia.network.AuthResponse>, t: Throwable) {
                        Toast.makeText(this@SignupActivity, "Network Error: ${t.message}", Toast.LENGTH_SHORT).show()
                    }
                })
        }

        updateFieldVisibility()
    }

    private fun updateFieldVisibility() {
        val layoutEmpId = findViewById<android.view.View>(R.id.layout_emp_id)
        val layoutSetupCode = findViewById<android.view.View>(R.id.layout_setup_code)
        val tvEmpIdLabel = findViewById<android.widget.TextView>(R.id.tv_emp_id_label)
        val etEmpId = findViewById<android.widget.EditText>(R.id.et_emp_id)

        when (selectedRole) {
            "Administrator" -> {
                layoutEmpId.visibility = android.view.View.VISIBLE
                layoutSetupCode.visibility = android.view.View.VISIBLE
                tvEmpIdLabel.text = "Admin ID"
                etEmpId.hint = "Enter admin ID"
            }
            "Anaesthetist" -> {
                layoutEmpId.visibility = android.view.View.VISIBLE
                layoutSetupCode.visibility = android.view.View.GONE
                tvEmpIdLabel.text = "Anaesthetist ID"
                etEmpId.hint = "Enter your Anaesthetist ID"
            }
            "OT Nurse" -> {
                layoutEmpId.visibility = android.view.View.VISIBLE
                layoutSetupCode.visibility = android.view.View.GONE
                tvEmpIdLabel.text = "Nurse ID"
                etEmpId.hint = "Enter your Nurse ID"
            }
            else -> {
                layoutEmpId.visibility = android.view.View.GONE
                layoutSetupCode.visibility = android.view.View.GONE
            }
        }
    }
}
