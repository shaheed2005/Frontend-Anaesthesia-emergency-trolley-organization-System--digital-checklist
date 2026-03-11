package com.simats.anaesthesia

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

object UserManager {
    data class User(
        val name: String,
        val email: String,
        val password: String,
        var role: String = "Not Assigned",
        var status: String = "PENDING", // PENDING, ACTIVE, REJECTED, INACTIVE
        var lastSeen: String = "Never",
        var empId: String? = null,
        var hospitalCode: String? = null
    )

    private const val PREFS_NAME = "user_prefs"
    private const val KEY_USERS = "all_users"

    var allUsers = mutableListOf<User>()
        private set

    fun init(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val json = prefs.getString(KEY_USERS, null)
        if (json != null) {
            val type = object : TypeToken<MutableList<User>>() {}.type
            allUsers = Gson().fromJson(json, type)
        } else {
            // Start with empty user list for fresh install
            allUsers = mutableListOf()
            saveUsers(context)
        }
    }

    fun saveUsers(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_USERS, Gson().toJson(allUsers)).apply()
    }

    fun findUser(email: String): User? {
        return allUsers.find { it.email.equals(email, ignoreCase = true) }
    }

    fun addUser(context: Context, user: User) {
        if (findUser(user.email) == null) {
            allUsers.add(0, user)
            saveUsers(context)
        }
    }
}
