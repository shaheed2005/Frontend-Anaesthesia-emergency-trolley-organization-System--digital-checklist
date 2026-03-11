package com.simats.anaesthesia

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import androidx.core.content.ContextCompat
import com.google.android.material.card.MaterialCardView
import java.util.Calendar

import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class AddItemActivity : AppCompatActivity() {

    private lateinit var etItemName: EditText
    private lateinit var etQuantity: EditText
    private lateinit var etExpiry: EditText
    private lateinit var spinnerDrawer: Spinner
    private lateinit var btnCancel: AppCompatButton
    private lateinit var btnAddConfirm: AppCompatButton

    private lateinit var cardDrug: MaterialCardView
    private lateinit var cardEquipment: MaterialCardView
    private lateinit var cardConsumable: MaterialCardView
    private lateinit var cardMonitoring: MaterialCardView
    private lateinit var checkDrug: ImageView
    private lateinit var checkEquipment: ImageView
    private lateinit var checkConsumable: ImageView
    private lateinit var checkMonitoring: ImageView

    private var selectedCategory = "Drug"
    private var trolleyType = "Emergency"
    private var drawerCount = 6

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_add_item)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Get trolley data from intent
        intent.getStringExtra("TROLLEY_TYPE")?.let { trolleyType = it }
        drawerCount = intent.getIntExtra("DRAWER_COUNT", 6)

        initViews()
        setupListeners()
        setupDrawerSpinner()
    }

    private fun initViews() {
        etItemName = findViewById(R.id.et_item_name)
        etQuantity = findViewById(R.id.et_quantity)
        etExpiry = findViewById(R.id.et_expiry)
        spinnerDrawer = findViewById(R.id.spinner_drawer)
        btnCancel = findViewById(R.id.btn_cancel)
        btnAddConfirm = findViewById(R.id.btn_add_confirm)

        cardDrug = findViewById(R.id.card_drug)
        cardEquipment = findViewById(R.id.card_equipment)
        cardConsumable = findViewById(R.id.card_consumable)
        cardMonitoring = findViewById(R.id.card_monitoring)
        
        checkDrug = findViewById(R.id.check_drug)
        checkEquipment = findViewById(R.id.check_equipment)
        checkConsumable = findViewById(R.id.check_consumable)
        checkMonitoring = findViewById(R.id.check_monitoring)

        findViewById<ImageButton>(R.id.btn_back).setOnClickListener { finish() }
    }

    private fun setupListeners() {
        btnCancel.setOnClickListener { finish() }

        btnAddConfirm.setOnClickListener {
            validateAndAdd()
        }

        etExpiry.setOnClickListener {
            showDatePicker()
        }

        // Category Selection
        cardDrug.setOnClickListener { selectCategory("Drug") }
        cardEquipment.setOnClickListener { selectCategory("Equipment") }
        cardConsumable.setOnClickListener { selectCategory("Consumable") }
        cardMonitoring.setOnClickListener { selectCategory("Monitoring") }
    }
    
    private fun showDatePicker() {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val datePickerDialog = DatePickerDialog(
            this,
            { _, selectedYear, selectedMonth, selectedDay ->
                val date = "${selectedMonth + 1}/$selectedDay/$selectedYear"
                etExpiry.setText(date)
            },
            year,
            month,
            day
        )
        datePickerDialog.show()
    }

    private fun selectCategory(category: String) {
        selectedCategory = category

        // Reset all first
        updateCategoryUI(cardDrug, checkDrug, false, R.color.light_purple_bg, R.color.primary_purple)
        updateCategoryUI(cardEquipment, checkEquipment, false, R.color.light_blue_bg, R.color.primary_blue)
        updateCategoryUI(cardConsumable, checkConsumable, false, R.color.light_green_bg, R.color.primary_green)
        updateCategoryUI(cardMonitoring, checkMonitoring, false, R.color.light_yellow_bg, R.color.primary_yellow)

        // Set selected
        when (category) {
            "Drug" -> updateCategoryUI(cardDrug, checkDrug, true, R.color.light_purple_bg, R.color.primary_purple)
            "Equipment" -> updateCategoryUI(cardEquipment, checkEquipment, true, R.color.light_blue_bg, R.color.primary_blue)
            "Consumable" -> updateCategoryUI(cardConsumable, checkConsumable, true, R.color.light_green_bg, R.color.primary_green)
            "Monitoring" -> updateCategoryUI(cardMonitoring, checkMonitoring, true, R.color.light_yellow_bg, R.color.primary_yellow)
        }
    }

    private fun updateCategoryUI(card: MaterialCardView, checkIcon: ImageView, isSelected: Boolean, bgRes: Int, strokeColorRes: Int) {
        if (isSelected) {
            card.strokeWidth = dpToPx(2)
            card.strokeColor = ContextCompat.getColor(this, R.color.bg_blue) // Selection border always blue per design? Or match category? Design shows blue check. Let's stick to blue for selection state.
            // Actually the image shows the card background changes too or just the icon bg. The image shows Drug selected with blue border and blue check.
            // But let's use the passed colors for potentially tinted backgrounds if we wanted, but for now just use blue for selection as per image.
            card.setCardBackgroundColor(ContextCompat.getColor(this, R.color.bg_blue_light_extra)) 
            checkIcon.visibility = View.VISIBLE
        } else {
            card.strokeWidth = dpToPx(1)
            card.strokeColor = ContextCompat.getColor(this, R.color.dot_inactive) 
            card.setCardBackgroundColor(ContextCompat.getColor(this, R.color.white))
            checkIcon.visibility = View.GONE
        }
    }

    private fun setupDrawerSpinner() {
        val drawers = ArrayList<String>()
        
        // Base drawers based on type (logic copied from SelectDrawerActivity to ensure consistency)
        val baseDrawers = if (trolleyType == "Emergency") {
             listOf(
                "Drawer 1 - Airway & Breathing",
                "Drawer 2 - Emergency Drugs",
                "Drawer 3 - Circulation & IV Access",
                "Drawer 4 - Monitoring & Defibrillation",
                "Drawer 5 - Misc / Support"
            )
        } else {
             listOf(
                "Drawer 1 - Basic Consumables",
                "Drawer 2 - Injection & Dressing",
                "Drawer 3 - Medications",
                "Drawer 4 - Instruments",
                "Drawer 5 - Miscellaneous"
            )
        }
        
        drawers.addAll(baseDrawers)
        
        // Add extra drawers if count > base
        if (drawerCount > baseDrawers.size) {
            for (i in (baseDrawers.size + 1)..drawerCount) {
                drawers.add("Drawer $i - Extra")
            }
        } else if (drawerCount < baseDrawers.size) {
             val truncatedList = ArrayList<String>()
             for (i in 0 until drawerCount) {
                 truncatedList.add(baseDrawers[i])
             }
             drawers.clear()
             drawers.addAll(truncatedList)
        }

        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, drawers)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerDrawer.adapter = adapter
    }

    private fun validateAndAdd() {
        val name = etItemName.text.toString().trim()
        val quantity = etQuantity.text.toString().trim()
        val expiry = etExpiry.text.toString().trim()
        
        if (name.isEmpty()) {
            etItemName.error = "Item name is required"
            return
        }
        
        if (quantity.isEmpty()) {
            etQuantity.error = "Quantity is required"
            return
        }

        // Return result
        val resultIntent = Intent()
        resultIntent.putExtra("ITEM_NAME", name)
        resultIntent.putExtra("ITEM_CATEGORY", selectedCategory)
        resultIntent.putExtra("ITEM_QUANTITY", quantity)
        resultIntent.putExtra("ITEM_EXPIRY", expiry)
        resultIntent.putExtra("DRAWER_INDEX", spinnerDrawer.selectedItemPosition)
        resultIntent.putExtra("DRAWER_NAME", spinnerDrawer.selectedItem.toString())
        
        setResult(RESULT_OK, resultIntent)
        finish()
    }
    
    private fun dpToPx(dp: Int): Int {
        val density = resources.displayMetrics.density
        return (dp * density).toInt()
    }
}
