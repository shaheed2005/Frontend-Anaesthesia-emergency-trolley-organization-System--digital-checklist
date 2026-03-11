package com.simats.anaesthesia

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

object TrolleyManager {
    data class ChecklistItem(
        val name: String,
        val details: String = "",
        val qty: Int = 1,
        var isChecked: Boolean = false,
        var isMissing: Boolean = false,
        var isExpired: Boolean = false,
        var expiryDate: String? = null,
        var isVerified: Boolean = false,
        var drawerIndex: Int = 0
    )

    data class Trolley(
        val id: Int = -1,
        val name: String,
        val location: String,
        var itemsCount: Int,
        var status: String, // NOT_CHECKED, READY, ATTENTION, CRITICAL, PENDING_VERIFICATION, REJECTED
        var approvalStatus: String = "PENDING", // PENDING, APPROVED, REJECTED
        var lastChecked: String,
        var checkedBy: String?,
        val type: String, // Emergency, General
        var items: MutableList<ChecklistItem> = mutableListOf(),
        var lastSessionId: Int? = null
    )

    private const val PREFS_NAME = "trolley_prefs"
    private const val KEY_TROLLEYS = "all_trolleys"

    var allTrolleys = mutableListOf<Trolley>()
        private set

    fun init(context: Context) {
        if (allTrolleys.isNotEmpty()) return
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val json = prefs.getString(KEY_TROLLEYS, null)
        if (json != null) {
            try {
                val type = object : TypeToken<MutableList<Trolley>>() {}.type
                allTrolleys = Gson().fromJson(json, type) ?: mutableListOf()
            } catch (e: Exception) {
                allTrolleys = mutableListOf()
            }
        }
        
        // Final safety: If no trolleys loaded or list is empty, load defaults
        if (allTrolleys.isEmpty()) {
            val emergencyItems = getPredefinedItems("Emergency")
            val generalItems = getPredefinedItems("General")
            
            allTrolleys = mutableListOf(
                Trolley(-1, "Emergency Trolley - OT 1", "Operation Theatre 1", emergencyItems.size, "READY", "APPROVED", "2 hours ago", "Nurse Emily Davis", "Emergency", emergencyItems.toMutableList()),
                Trolley(-1, "Emergency Trolley - OT 2", "Operation Theatre 2", emergencyItems.size, "CRITICAL", "PENDING", "1 day ago", "Nurse Priya Sharma", "Emergency", getPredefinedItems("Emergency").toMutableList()),
                Trolley(-1, "Emergency Trolley - ICU", "Intensive Care Unit", emergencyItems.size, "READY", "APPROVED", "5 hours ago", "Nurse David Wilson", "Emergency", getPredefinedItems("Emergency").toMutableList()),
                Trolley(-1, "General Trolley - OT 1", "Operation Theatre 1", generalItems.size, "READY", "APPROVED", "1 hour ago", "Nurse Emily Davis", "General", generalItems.toMutableList()),
                Trolley(-1, "General Trolley - OT 3", "Operation Theatre 3", generalItems.size, "READY", "PENDING", "2 hours ago", "Nurse Jessica Brown", "General", getPredefinedItems("General").toMutableList())
            )
            saveTrolleys(context)
        }
    }

    fun getPredefinedItems(type: String): MutableList<ChecklistItem> {
        val items = mutableListOf<ChecklistItem>()
        val totalDrawers = 6
        for (i in 0 until totalDrawers) {
            val dataItems = if (type == "Emergency") TrolleyData.getEmergencyItems(i) else TrolleyData.getGeneralItems(i)
            dataItems.forEach { dataItem ->
                items.add(ChecklistItem(
                    name = dataItem.name,
                    details = dataItem.details,
                    qty = dataItem.qty,
                    expiryDate = dataItem.expiryDate,
                    drawerIndex = i,
                    // Initially all false
                    isChecked = false,
                    isMissing = false,
                    isExpired = false,
                    isVerified = false
                ))
            }
        }
        return items
    }

    fun saveTrolleys(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val json = Gson().toJson(allTrolleys)
        prefs.edit().putString(KEY_TROLLEYS, json).apply()
    }

    fun addTrolley(context: Context, name: String, location: String, type: String) {
        val items = getPredefinedItems(type)
        allTrolleys.add(0, Trolley(-1, name, location, items.size, "NOT_CHECKED", "PENDING", "Never", null, type, items))
        saveTrolleys(context)
    }

    fun updateTrolleyStatus(context: Context, name: String, newStatus: String, user: String?) {
        val trolley = allTrolleys.find { it.name == name }
        if (trolley != null) {
            trolley.status = newStatus
            trolley.lastChecked = "Just now"
            if (user != null) {
                trolley.checkedBy = user
            }
            saveTrolleys(context)
        }
    }

    fun updateTrolleyItems(context: Context, name: String, updatedItems: List<ChecklistItem>, user: String?) {
        val trolley = allTrolleys.find { it.name == name }
        if (trolley != null) {
            trolley.items = updatedItems.toMutableList()
            trolley.itemsCount = updatedItems.size // Keep count in sync
            trolley.lastChecked = "Just now"
            if (user != null) {
                trolley.checkedBy = user
            }
            
            // Re-calculate status based on items
            var hasExpired = false
            var hasMissing = false
            var allChecked = true
            
            for (item in updatedItems) {
                if (!item.isChecked && !item.isMissing && !item.isExpired) allChecked = false
                if (item.isExpired) hasExpired = true
                if (item.isMissing) hasMissing = true
            }
            
            trolley.status = when {
                hasExpired -> "CRITICAL"
                hasMissing -> "ATTENTION"
                allChecked -> "READY" // No issues, ready for anaesthetist approval
                else -> "NOT_CHECKED"
            }
            
            // Approval status resets on change
            trolley.approvalStatus = "PENDING"
            
            saveTrolleys(context)
        }
    }

    fun approveTrolley(context: Context, name: String, isApproved: Boolean) {
        val trolley = allTrolleys.find { it.name == name }
        if (trolley != null) {
            trolley.approvalStatus = if (isApproved) "APPROVED" else "REJECTED"
            // If approved, it goes from READY to READY (but verified)
            if (isApproved) {
                trolley.status = "READY"
            } else {
                // If rejected, it needs a fresh check, mark as REJECTED status
                trolley.status = "REJECTED"
            }
            saveTrolleys(context)
        }
    }

    fun syncTrolleys(context: Context, apiTrolleys: List<com.simats.anaesthesia.network.Trolley>) {
        apiTrolleys.forEach { t ->
            val existing = allTrolleys.find { it.name.trim().equals(t.name.trim(), ignoreCase = true) }
            if (existing == null) {
                val items = getPredefinedItems(t.type)
                allTrolleys.add(Trolley(
                    id = t.id,
                    name = t.name,
                    location = t.location,
                    itemsCount = items.size,
                    status = t.status,
                    approvalStatus = if (t.status == "READY") "PENDING" else "UNKNOWN",
                    lastChecked = "Never",
                    checkedBy = null,
                    type = t.type,
                    items = items,
                    lastSessionId = t.last_session_id
                ))
            } else {
                // Update basic info from API while preserving local items if they exist
                if (existing.id == -1) {
                    val index = allTrolleys.indexOf(existing)
                    allTrolleys[index] = existing.copy(id = t.id)
                }
                val updatedTrolley = allTrolleys.find { it.name == t.name }
                updatedTrolley?.let {
                    it.status = t.status
                    it.lastSessionId = t.last_session_id
                }
            }
        }
        saveTrolleys(context)
    }
}
