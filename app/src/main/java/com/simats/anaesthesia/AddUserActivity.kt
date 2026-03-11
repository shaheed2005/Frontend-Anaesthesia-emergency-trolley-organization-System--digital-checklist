package com.simats.anaesthesia

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.material.button.MaterialButton

class AddUserActivity : AppCompatActivity() {

    private var selectedRole = "OT Nurse"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_user)

        val etFullName   = findViewById<EditText>(R.id.et_full_name)
        val etEmail      = findViewById<EditText>(R.id.et_email)
        val etDepartment = findViewById<EditText>(R.id.et_department)
        val etPhone      = findViewById<EditText>(R.id.et_phone)
        val tvRole       = findViewById<TextView>(R.id.tv_selected_role)

        val chipAdmin        = findViewById<LinearLayout>(R.id.chip_admin)
        val chipAnaesthetist = findViewById<LinearLayout>(R.id.chip_anaesthetist)
        val chipNurse        = findViewById<LinearLayout>(R.id.chip_nurse)

        val btnClose  = findViewById<View>(R.id.btn_close)
        val btnSubmit = findViewById<MaterialButton>(R.id.btn_add_user_submit)
        val btnCancel = findViewById<MaterialButton>(R.id.btn_cancel)

        // Default selection
        selectChip(chipNurse, chipAdmin, chipAnaesthetist, "OT Nurse", tvRole)

        chipAdmin.setOnClickListener {
            selectChip(chipAdmin, chipNurse, chipAnaesthetist, "Administrator", tvRole)
        }
        chipAnaesthetist.setOnClickListener {
            selectChip(chipAnaesthetist, chipAdmin, chipNurse, "Anaesthetist", tvRole)
        }
        chipNurse.setOnClickListener {
            selectChip(chipNurse, chipAdmin, chipAnaesthetist, "OT Nurse", tvRole)
        }

        btnClose.setOnClickListener  { finish() }
        btnCancel.setOnClickListener { finish() }

        btnSubmit.setOnClickListener {
            val name  = etFullName.text.toString().trim()
            val email = etEmail.text.toString().trim()

            if (name.isEmpty()) {
                etFullName.error = "Full name is required"
                etFullName.requestFocus()
                return@setOnClickListener
            }
            if (email.isEmpty() || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                etEmail.error = "Valid email is required"
                etEmail.requestFocus()
                return@setOnClickListener
            }

            // Create and save user
            val newUser = UserManager.User(
                name = name,
                email = email,
                password = "Password123", // Default password
                role = selectedRole,
                status = "ACTIVE", // Admin-added users are active by default
                lastSeen = "New Account"
            )
            
            UserManager.addUser(this, newUser)

            Toast.makeText(
                this,
                "✓ $name added as $selectedRole",
                Toast.LENGTH_LONG
            ).show()
            
            // Set result to refresh ManageUsersActivity if needed
            setResult(RESULT_OK)
            finish()
        }
    }

    private fun selectChip(
        selected: LinearLayout,
        other1:   LinearLayout,
        other2:   LinearLayout,
        role:     String,
        tvRole:   TextView
    ) {
        selectedRole = role

        // Elevate selected chip
        selected.elevation = 6f
        other1.elevation   = 0f
        other2.elevation   = 0f

        // Give a solid tinted border to selected chip
        val stroke = 3
        setChipStroke(selected, true,  role)
        setChipStroke(other1,   false, "")
        setChipStroke(other2,   false, "")

        tvRole.text = role
    }

    private fun setChipStroke(chip: LinearLayout, isSelected: Boolean, role: String) {
        if (isSelected) {
            val color = when (role) {
                "Administrator" -> Color.parseColor("#9333EA")
                "Anaesthetist"  -> Color.parseColor("#3B82F6")
                else            -> Color.parseColor("#10B981")
            }
            chip.background.setTint(Color.argb(60,
                Color.red(color), Color.green(color), Color.blue(color)))
        } else {
            // Reset to faint background
            chip.background.setTintList(null)
        }
    }
}
