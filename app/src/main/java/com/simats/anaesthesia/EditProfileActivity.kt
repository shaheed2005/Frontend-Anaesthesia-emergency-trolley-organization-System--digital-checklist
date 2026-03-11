package com.simats.anaesthesia

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.io.File

class EditProfileActivity : AppCompatActivity() {

    private lateinit var ivProfileImg: ImageView
    private var imageUri: Uri? = null

    private val galleryLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val data: Intent? = result.data
            imageUri = data?.data
            updateProfileImage()
        }
    }

    private val cameraLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            updateProfileImage()
        }
    }

    private val requestPermissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted: Boolean ->
        if (isGranted) {
            openCamera()
        } else {
            Toast.makeText(this, "Camera permission is required to take photos", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_edit_profile)
        
        UserSession.init(this) // Ensure session is loaded

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        ivProfileImg = findViewById(R.id.iv_profile_img)
        
        // Load existing profile image if available
        if (UserSession.profileImage.isNotEmpty()) {
            imageUri = Uri.parse(UserSession.profileImage)
            updateProfileImage()
        }

        val btnChangePhoto = findViewById<androidx.constraintlayout.widget.ConstraintLayout>(R.id.layout_change_photo)

        btnChangePhoto.setOnClickListener {
            showImagePickerOptions()
        }
        
        // Prepopulate data
        findViewById<EditText>(R.id.et_full_name).setText(UserSession.userName)
        findViewById<EditText>(R.id.et_email).setText(UserSession.userEmail)
        findViewById<EditText>(R.id.et_phone).setText(UserSession.userPhone)
        findViewById<EditText>(R.id.et_department).setText(UserSession.userDepartment)
        findViewById<EditText>(R.id.et_emp_id).setText(UserSession.userEmpId)

        // Set Staff ID label
        val tvLabelId = findViewById<TextView>(R.id.tv_label_emp_id)
        val currentRole = UserSession.userRole.lowercase()
        when {
            currentRole.contains("nurse") -> tvLabelId.text = "Nurse ID"
            currentRole.contains("anaesthetist") -> tvLabelId.text = "Anaesthetist ID"
            else -> tvLabelId.text = "Staff ID"
        }

        findViewById<ImageButton>(R.id.btn_back).setOnClickListener {
            finish()
        }

        findViewById<Button>(R.id.btn_cancel).setOnClickListener {
            finish()
        }

        findViewById<Button>(R.id.btn_save).setOnClickListener {
            val name = findViewById<EditText>(R.id.et_full_name).text.toString().trim()
            val email = findViewById<EditText>(R.id.et_email).text.toString().trim()
            val phone = findViewById<EditText>(R.id.et_phone).text.toString().trim()
            val dept = findViewById<EditText>(R.id.et_department).text.toString().trim()
            val staffId = findViewById<EditText>(R.id.et_emp_id).text.toString().trim()

            if (name.isBlank() || email.isBlank()) {
                Toast.makeText(this, "Name and Email cannot be empty", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Update local session immediately for responsiveness
            UserSession.userName = name
            UserSession.userEmail = email
            UserSession.userPhone = phone
            UserSession.userDepartment = dept
            UserSession.userEmpId = staffId
            
            // Persist the profile image path
            imageUri?.let {
                UserSession.profileImage = it.toString()
            }

            // Call Backend API to persist changes
            val request = com.simats.anaesthesia.network.UpdateProfileRequest(
                user_id = UserSession.userId,
                full_name = name,
                email = email,
                phone = phone,
                department = dept,
                staff_id = staffId
            )

            // Call Backend API to update other fields
            com.simats.anaesthesia.network.RetrofitClient.instance.updateProfile(request)
                .enqueue(object : retrofit2.Callback<com.simats.anaesthesia.network.SimpleResponse> {
                    override fun onResponse(
                        call: retrofit2.Call<com.simats.anaesthesia.network.SimpleResponse>,
                        response: retrofit2.Response<com.simats.anaesthesia.network.SimpleResponse>
                    ) {
                        if (response.isSuccessful) {
                            // If user chose a new photo, upload it as well
                            if (imageUri != null) {
                                uploadImageToServer(UserSession.userId, imageUri!!)
                            } else {
                                Toast.makeText(this@EditProfileActivity, "Profile updated successfully", Toast.LENGTH_SHORT).show()
                                finish()
                            }
                        } else {
                            val msg = response.body()?.message ?: response.body()?.error ?: "Backend failure"
                            Toast.makeText(this@EditProfileActivity, "Profile update failed: $msg", Toast.LENGTH_LONG).show()
                            finish()
                        }
                    }

                    override fun onFailure(call: retrofit2.Call<com.simats.anaesthesia.network.SimpleResponse>, t: Throwable) {
                        Toast.makeText(this@EditProfileActivity, "Network Error: ${t.message}", Toast.LENGTH_SHORT).show()
                        finish()
                    }
                })
        }
    }

    private fun uploadImageToServer(userId: Int, uri: Uri) {
        val file: File? = try {
            if (uri.scheme == "content") {
                val inputStream = contentResolver.openInputStream(uri)
                val tempFile = File(externalCacheDir, "upload_profile.jpg")
                tempFile.outputStream().use { os -> inputStream?.copyTo(os) }
                tempFile
            } else {
                File(uri.path!!)
            }
        } catch (e: Exception) {
            null
        }

        if (file == null) {
            Toast.makeText(this, "Profile basic info updated. Failed to prepare image for upload.", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        val requestFile = okhttp3.RequestBody.create(okhttp3.MediaType.parse("image/jpeg"), file)
        val imagePart = okhttp3.MultipartBody.Part.createFormData("image", file.name, requestFile)
        val userIdPart = okhttp3.RequestBody.create(okhttp3.MediaType.parse("text/plain"), userId.toString())

        com.simats.anaesthesia.network.RetrofitClient.instance.uploadProfileImage(userIdPart, imagePart)
            .enqueue(object : retrofit2.Callback<com.simats.anaesthesia.network.SimpleResponse> {
                override fun onResponse(call: retrofit2.Call<com.simats.anaesthesia.network.SimpleResponse>, response: retrofit2.Response<com.simats.anaesthesia.network.SimpleResponse>) {
                    if (response.isSuccessful) {
                        Toast.makeText(this@EditProfileActivity, "Profile and Photo updated successfully", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(this@EditProfileActivity, "Profile updated, but photo upload failed", Toast.LENGTH_SHORT).show()
                    }
                    finish()
                }
                override fun onFailure(call: retrofit2.Call<com.simats.anaesthesia.network.SimpleResponse>, t: Throwable) {
                    Toast.makeText(this@EditProfileActivity, "Profile updated, but network error uploading photo", Toast.LENGTH_SHORT).show()
                    finish()
                }
            })
    }

    private fun updateProfileImage() {
        ivProfileImg.setImageURI(imageUri)
        ivProfileImg.setPadding(0, 0, 0, 0) 
        ivProfileImg.scaleType = ImageView.ScaleType.CENTER_CROP
    }

    private fun showImagePickerOptions() {
        val options = arrayOf("Take Photo", "Choose from Gallery", "Cancel")
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Change Profile Photo")
        builder.setItems(options) { dialog, which ->
            when (which) {
                0 -> checkCameraPermissionAndOpen()
                1 -> openGallery()
                2 -> dialog.dismiss()
            }
        }
        builder.show()
    }

    private fun checkCameraPermissionAndOpen() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            openCamera()
        } else {
            requestPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    private fun openGallery() {
        val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        galleryLauncher.launch(intent)
    }

    private fun openCamera() {
        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        val photoFile = File(externalCacheDir, "profile_photo.jpg")
        imageUri = FileProvider.getUriForFile(this, "${packageName}.provider", photoFile)
        intent.putExtra(MediaStore.EXTRA_OUTPUT, imageUri)
        cameraLauncher.launch(intent)
    }
}
