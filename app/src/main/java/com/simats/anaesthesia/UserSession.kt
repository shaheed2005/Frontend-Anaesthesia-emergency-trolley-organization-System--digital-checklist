package com.simats.anaesthesia

import android.content.Context
import android.content.SharedPreferences

object UserSession {
    private const val PREFS_NAME = "user_session"
    private var prefs: SharedPreferences? = null

    var userId: Int = -1
        set(value) { field = value; save() }
    var userRole: String = ""
        set(value) { field = value; save() }
    var userName: String = ""
        set(value) { field = value; save() }
    var userEmail: String = ""
        set(value) { field = value; save() }
    var userPhone: String = ""
        set(value) { field = value; save() }
    var userDepartment: String = ""
        set(value) { field = value; save() }
    var userHospital: String = "City General Hospital"
        set(value) { field = value; save() }
    var userEmpId: String = ""
        set(value) { field = value; save() }
    var memberSince: String = ""
        set(value) { field = value; save() }
    var profileImage: String = ""
        set(value) { field = value; save() }

    fun init(context: Context) {
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        userId = prefs?.getInt("userId", -1) ?: -1
        userRole = prefs?.getString("userRole", "") ?: ""
        userName = prefs?.getString("userName", "") ?: ""
        userEmail = prefs?.getString("userEmail", "") ?: ""
        userPhone = prefs?.getString("userPhone", "") ?: ""
        userDepartment = prefs?.getString("userDepartment", "") ?: ""
        userHospital = prefs?.getString("userHospital", "City General Hospital") ?: "City General Hospital"
        userEmpId = prefs?.getString("userEmpId", "") ?: ""
        memberSince = prefs?.getString("memberSince", "") ?: ""
        profileImage = prefs?.getString("profileImage", "") ?: ""
    }

    private fun save() {
        prefs?.edit()?.apply {
            putInt("userId", userId)
            putString("userRole", userRole)
            putString("userName", userName)
            putString("userEmail", userEmail)
            putString("userPhone", userPhone)
            putString("userDepartment", userDepartment)
            putString("userHospital", userHospital)
            putString("userEmpId", userEmpId)
            putString("memberSince", memberSince)
            putString("profileImage", profileImage)
            apply()
        }
    }

    fun logout() {
        userId = -1
        userRole = ""
        userName = ""
        userEmail = ""
        userPhone = ""
        userDepartment = ""
        userHospital = "City General Hospital"
        userEmpId = ""
        memberSince = ""
        profileImage = ""
        prefs?.edit()?.clear()?.apply()
    }
}
