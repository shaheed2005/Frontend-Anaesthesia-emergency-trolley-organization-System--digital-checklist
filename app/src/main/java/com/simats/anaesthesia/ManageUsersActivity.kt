package com.simats.anaesthesia

import android.app.Dialog
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.PopupMenu
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton

class ManageUsersActivity : AppCompatActivity() {

    private lateinit var rvUsers: RecyclerView
    private lateinit var btnPending: MaterialButton
    private lateinit var btnActive: MaterialButton
    private lateinit var etSearch: EditText
    private lateinit var tvTotalCount: TextView
    private lateinit var tvActiveCount: TextView

    private var currentStatusFilter = "ACTIVE" // PENDING, ACTIVE, INACTIVE
    private var searchQuery = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_manage_users)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main_layout)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom)
            insets
        }

        initViews()
        setupSearch()
        setupFilters()
        updateUserList()
    }

    private fun initViews() {
        rvUsers = findViewById(R.id.rv_users)
        btnPending = findViewById(R.id.btn_filter_pending)
        btnActive = findViewById(R.id.btn_filter_active)
        etSearch = findViewById(R.id.et_search_users)
        tvTotalCount = findViewById(R.id.tv_total_users_count)
        tvActiveCount = findViewById(R.id.tv_active_users_count)

        findViewById<ImageButton>(R.id.btn_back).setOnClickListener { finish() }

        findViewById<View>(R.id.btn_add_user).setOnClickListener {
            val intent = Intent(this, AddUserActivity::class.java)
            startActivity(intent)
        }
    }

    override fun onResume() {
        super.onResume()
        updateUserList()
    }

    private fun setupSearch() {
        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                searchQuery = s.toString()
                updateUserList()
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun setupFilters() {
        btnPending.setOnClickListener { currentStatusFilter = "PENDING"; updateUserList() }
        btnActive.setOnClickListener  { currentStatusFilter = "ACTIVE";  updateUserList() }
    }

    private fun updateUserList() {
        resetFilterButtons()
        
        val selectedBtn = when (currentStatusFilter) {
            "PENDING" -> btnPending
            "ACTIVE"  -> btnActive
            else      -> btnActive
        }
        
        selectedBtn.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#9333EA"))
        selectedBtn.setTextColor(Color.WHITE)
        selectedBtn.strokeWidth = 0

        com.simats.anaesthesia.network.RetrofitClient.instance.getUsers()
            .enqueue(object : retrofit2.Callback<List<com.simats.anaesthesia.network.UserResponse>> {
                override fun onResponse(
                    call: retrofit2.Call<List<com.simats.anaesthesia.network.UserResponse>>,
                    response: retrofit2.Response<List<com.simats.anaesthesia.network.UserResponse>>
                ) {
                    if (response.isSuccessful) {
                        val allFetchedUsers = response.body() ?: emptyList()
                        
                        // Map UserResponse to UserManager.User for internal adapter usage
                        val mappedUsers = allFetchedUsers.map { resp ->
                            val appRole = when (resp.role) {
                                "ADMIN" -> "Administrator"
                                "NURSE" -> "OT Nurse"
                                "ANAESTHETIST" -> "Anaesthetist"
                                else -> "OT Nurse"
                            }
                            UserManager.User(
                                name = resp.full_name,
                                email = resp.email,
                                password = "",
                                role = appRole,
                                status = resp.status,
                                lastSeen = resp.created_at
                            )
                        }

                        // Updated filtering logic to bridge backend status with frontend tabs
                        var filteredList = mappedUsers.filter { user ->
                            when (currentStatusFilter) {
                                "PENDING" -> user.status == "PENDING"
                                "ACTIVE"  -> user.status == "ACTIVE"
                                else -> true
                            }
                        }

                        // Apply role filter if any (based on current selection in UI)
                        // Note: actual role filtering variables might need to be added to class state 
                        // but for now let's fix the basic status issue first.

                        if (searchQuery.isNotBlank()) {
                            filteredList = filteredList.filter {
                                it.name.contains(searchQuery, ignoreCase = true) ||
                                it.email.contains(searchQuery, ignoreCase = true)
                            }
                        }

                        tvTotalCount.text = mappedUsers.size.toString()
                        tvActiveCount.text = mappedUsers.count { it.status == "ACTIVE" }.toString()

                        rvUsers.layoutManager = LinearLayoutManager(this@ManageUsersActivity)
                        rvUsers.adapter = UserAdapter(filteredList)
                    } else {
                        val errorDetail = response.errorBody()?.string() ?: "Unknown error"
                        Toast.makeText(this@ManageUsersActivity, "Error ${response.code()}: $errorDetail", Toast.LENGTH_LONG).show()
                    }
                }

                override fun onFailure(call: retrofit2.Call<List<com.simats.anaesthesia.network.UserResponse>>, t: Throwable) {
                    Toast.makeText(this@ManageUsersActivity, "Network Failure: ${t.message}", Toast.LENGTH_LONG).show()
                }
            })
    }

    private fun resetFilterButtons() {
        val grayText = Color.parseColor("#64748B")
        listOf(btnPending, btnActive).forEach {
            it.backgroundTintList = ColorStateList.valueOf(Color.WHITE)
            it.setTextColor(grayText)
            it.setStrokeColor(ColorStateList.valueOf(Color.parseColor("#E5E7EB")))
            it.strokeWidth = 2
        }
    }

    private fun approveUserAccount(email: String) {
        com.simats.anaesthesia.network.RetrofitClient.instance.approveUser(email)
            .enqueue(object : retrofit2.Callback<com.simats.anaesthesia.network.SimpleResponse> {
                override fun onResponse(call: retrofit2.Call<com.simats.anaesthesia.network.SimpleResponse>, response: retrofit2.Response<com.simats.anaesthesia.network.SimpleResponse>) {
                    if (response.isSuccessful) {
                        updateUserList()
                        Toast.makeText(this@ManageUsersActivity, "User Approved", Toast.LENGTH_SHORT).show()
                    }
                }
                override fun onFailure(call: retrofit2.Call<com.simats.anaesthesia.network.SimpleResponse>, t: Throwable) {}
            })
    }

    private fun rejectUserAccount(email: String) {
        com.simats.anaesthesia.network.RetrofitClient.instance.rejectUser(email)
            .enqueue(object : retrofit2.Callback<com.simats.anaesthesia.network.SimpleResponse> {
                override fun onResponse(call: retrofit2.Call<com.simats.anaesthesia.network.SimpleResponse>, response: retrofit2.Response<com.simats.anaesthesia.network.SimpleResponse>) {
                    if (response.isSuccessful) {
                        updateUserList()
                        Toast.makeText(this@ManageUsersActivity, "User Rejected", Toast.LENGTH_SHORT).show()
                    }
                }
                override fun onFailure(call: retrofit2.Call<com.simats.anaesthesia.network.SimpleResponse>, t: Throwable) {}
            })
    }

    inner class UserAdapter(private val users: List<UserManager.User>) :
        RecyclerView.Adapter<UserAdapter.ViewHolder>() {

        inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val ivIcon: ImageView = view.findViewById(R.id.iv_user_icon)
            val tvName: TextView = view.findViewById(R.id.tv_user_name)
            val tvEmail: TextView = view.findViewById(R.id.tv_user_email)
            val tvRole: TextView = view.findViewById(R.id.tv_user_role)
            val tvTime: TextView = view.findViewById(R.id.tv_time)
            val viewDot: View = view.findViewById(R.id.view_status_dot)
            val btnMore: ImageButton = view.findViewById(R.id.btn_more)
            val tvUserStatus: TextView = view.findViewById(R.id.tv_user_status)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context).inflate(R.layout.item_user_card, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val user = users[position]
            holder.tvName.text = user.name
            holder.tvEmail.text = user.email
            holder.tvRole.text = user.role
            holder.tvTime.text = user.lastSeen
            holder.tvUserStatus.text = user.status

            holder.viewDot.setBackgroundResource(
                when(user.status) {
                    "ACTIVE" -> R.drawable.circle_green
                    "PENDING" -> R.drawable.bg_pill_warning // Assuming this exists or using a generic yellow
                    else -> R.drawable.circle_red_filled
                }
            )

            when (user.role) {
                "Administrator" -> {
                    holder.ivIcon.setColorFilter(Color.parseColor("#9333EA"))
                    holder.tvRole.setBackgroundResource(R.drawable.bg_purple_light_pill)
                    holder.tvRole.setTextColor(Color.parseColor("#9333EA"))
                }
                "Anaesthetist" -> {
                    holder.ivIcon.setColorFilter(Color.parseColor("#3B82F6"))
                    holder.tvRole.setBackgroundResource(R.drawable.bg_blue_light_pill)
                    holder.tvRole.setTextColor(Color.parseColor("#3B82F6"))
                }
                else -> {
                    holder.ivIcon.setColorFilter(Color.parseColor("#10B981"))
                    holder.tvRole.setBackgroundResource(R.drawable.bg_green_light_pill)
                    holder.tvRole.setTextColor(Color.parseColor("#10B981"))
                }
            }
            
            holder.tvUserStatus.setTextColor(when(user.status) {
                "ACTIVE" -> Color.parseColor("#10B981")
                "PENDING" -> Color.parseColor("#F59E0B")
                else -> Color.parseColor("#EF4444")
            })

            holder.btnMore.setOnClickListener { anchor ->
                val popup = PopupMenu(this@ManageUsersActivity, anchor)
                if (user.status == "PENDING") {
                    popup.menu.add("Approve Account")
                    popup.menu.add("Reject Account")
                } else {
                    popup.menu.add(if (user.status == "ACTIVE") "Deactivate Account" else "Activate Account")
                    popup.menu.add("Change Role")
                    popup.menu.add("Delete User")
                }
                
                popup.setOnMenuItemClickListener { item ->
                    when (item.title) {
                        "Approve Account" -> {
                            approveUserAccount(user.email)
                        }
                        "Reject Account" -> {
                            rejectUserAccount(user.email)
                        }
                        "Deactivate Account" -> {
                            // Backend doesn't have deactivate yet, but we could use reject or add deactivate
                            rejectUserAccount(user.email)
                        }
                        "Activate Account" -> {
                            approveUserAccount(user.email)
                        }
                        "Delete User" -> {
                            // Backend doesn't have delete yet
                            Toast.makeText(this@ManageUsersActivity, "Delete not implemented in backend", Toast.LENGTH_SHORT).show()
                        }
                    }
                    true
                }
                popup.show()
            }
        }

        override fun getItemCount() = users.size
    }
}
