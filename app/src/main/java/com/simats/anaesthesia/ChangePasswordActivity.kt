package com.simats.anaesthesia

import android.os.Bundle
import android.text.InputType
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class ChangePasswordActivity : AppCompatActivity() {
    private var isPasswordVisible = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_change_password)
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        findViewById<ImageButton>(R.id.btn_back).setOnClickListener {
            finish()
        }

        findViewById<Button>(R.id.btn_cancel).setOnClickListener {
            finish()
        }

        findViewById<Button>(R.id.btn_update).setOnClickListener {
            // Update password logic would go here
            finish()
        }

        // Toggle Password Visibility
        val btnToggle = findViewById<LinearLayout>(R.id.btn_toggle_visibility)
        val tvToggle = findViewById<TextView>(R.id.tv_show_passwords)
        val etCurrent = findViewById<EditText>(R.id.et_current_password)
        val etNew = findViewById<EditText>(R.id.et_new_password)
        val etConfirm = findViewById<EditText>(R.id.et_confirm_password)

        btnToggle.setOnClickListener {
            isPasswordVisible = !isPasswordVisible
            val inputType = if (isPasswordVisible) {
                InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
            } else {
                InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
            }

            etCurrent.inputType = inputType
            etNew.inputType = inputType
            etConfirm.inputType = inputType

            // Retain cursor position
            etCurrent.setSelection(etCurrent.text.length)
            etNew.setSelection(etNew.text.length)
            etConfirm.setSelection(etConfirm.text.length)

            tvToggle.text = if (isPasswordVisible) "Hide passwords" else "Show passwords"
        }
    }
}
