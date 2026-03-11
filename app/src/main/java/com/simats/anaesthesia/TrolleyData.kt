package com.simats.anaesthesia

object TrolleyData {

    data class DrawerItem(
        val name: String,
        val details: String = "",
        val qty: Int = 1,
        var currentQty: Int = 1,
        var expiryDate: String? = null,
        var isChecked: Boolean = false,
        var isMissing: Boolean = false,
        var isNotSure: Boolean = false,
        var isExpired: Boolean = false,
        var isVerified: Boolean = false
    )

    fun getEmergencyItems(drawerIndex: Int): List<DrawerItem> {
        return when (drawerIndex) {
            0 -> listOf( // Drawer 1 - Airway & Breathing
                DrawerItem("Laryngoscope handle", "Adult", 1),
                DrawerItem("Laryngoscope Blade", "Macintosh Size 3", 1),
                DrawerItem("Laryngoscope Blade", "Macintosh Size 4", 1),
                DrawerItem("Endotracheal Tube", "Size 7.0", 1, expiryDate = "2026-12-01"),
                DrawerItem("Endotracheal Tube", "Size 7.5", 1, expiryDate = "2026-12-01"),
                DrawerItem("Endotracheal Tube", "Size 8.0", 1, expiryDate = "2026-12-01"),
                DrawerItem("Stylet", "Intubation", 1),
                DrawerItem("Bougie", "Intubation", 1),
                DrawerItem("Laryngeal Mask Airway (LMA)", "Size 3", 1),
                DrawerItem("Laryngeal Mask Airway (LMA)", "Size 4", 1),
                DrawerItem("Oropharyngeal airways", "Set", 1),
                DrawerItem("Bag-Valve-Mask (Ambu)", "Adult", 1),
                DrawerItem("Bag-Valve-Mask (Ambu)", "Pediatric", 1),
                DrawerItem("Oxygen masks", "Adult", 1),
                DrawerItem("Nasal cannula", "Adult", 1),
                DrawerItem("Suction catheter", "10Fr", 1),
                DrawerItem("Suction catheter", "12Fr", 1),
                DrawerItem("Yankauer suction tip", "Rigid", 1)
            )
            1 -> listOf( // Drawer 2 - Emergency Drugs
                DrawerItem("Adrenaline", "1mg/ml", 1, expiryDate = "2025-06-15"),
                DrawerItem("Atropine", "0.6mg/ml", 1, expiryDate = "2025-08-20"),
                DrawerItem("Amiodarone", "150mg/3ml", 1, expiryDate = "2026-01-10"),
                DrawerItem("Lidocaine 2%", "20mg/ml", 1, expiryDate = "2025-04-10"),
                DrawerItem("Dopamine", "Ampoule", 1, expiryDate = "2026-03-15"),
                DrawerItem("Dobutamine", "Ampoule", 1, expiryDate = "2026-03-15"),
                DrawerItem("Sodium bicarbonate", "7.5%", 1, expiryDate = "2026-05-20"),
                DrawerItem("Calcium gluconate", "10%", 1, expiryDate = "2026-02-28"),
                DrawerItem("Hydrocortisone", "100mg", 1, expiryDate = "2026-07-10"),
                DrawerItem("Dextrose 25%", "Vial", 1, expiryDate = "2026-09-01"),
                DrawerItem("Dextrose 50%", "Vial", 1, expiryDate = "2026-09-01"),
                DrawerItem("Propofol", "1% 20ml", 1),
                DrawerItem("Midazolam", "1mg/ml", 1),
                DrawerItem("Fentanyl", "50mcg/ml", 1),
                DrawerItem("Neostigmine", "0.5mg/ml", 1),
                DrawerItem("Emergency saline flushes", "10ml", 1, expiryDate = "2027-01-01")
            )
            2 -> listOf( // Drawer 3 - Circulation & IV Access
                DrawerItem("IV cannula 18G", "Green", 1),
                DrawerItem("IV cannula 20G", "Pink", 1),
                DrawerItem("IV cannula 22G", "Blue", 1),
                DrawerItem("IV infusion sets", "Macro & Micro", 2),
                DrawerItem("Three-way stopcocks", "Sterile", 2),
                DrawerItem("Syringe 2ml", "Luer lock", 2),
                DrawerItem("Syringe 5ml", "Luer lock", 2),
                DrawerItem("Syringe 10ml", "Luer lock", 2),
                DrawerItem("Tourniquet", "Elastic", 1),
                DrawerItem("Alcohol swabs", "Pack", 1),
                DrawerItem("Cotton & gauze", "Pack", 1),
                DrawerItem("Adhesive tape", "Roll", 1),
                DrawerItem("Normal saline bottles", "500ml", 1),
                DrawerItem("Extension lines", "100cm", 1)
            )
            3 -> listOf( // Drawer 4 - Monitoring & Defibrillation
                DrawerItem("Defibrillator pads (Adult)", "Adult", 1, expiryDate = "2025-11-30"),
                DrawerItem("Defibrillator pads (Pediatric)", "Pediatric", 1),
                DrawerItem("ECG electrodes", "Pack", 1),
                DrawerItem("ECG cables", "Lead set", 1),
                DrawerItem("Pulse oximeter probe (Adult)", "Adult", 1),
                DrawerItem("Pulse oximeter probe (Pediatric)", "Pediatric", 1),
                DrawerItem("NIBP cuff (Adult)", "Adult", 1),
                DrawerItem("NIBP cuff (Large Adult)", "Large Adult", 1),
                DrawerItem("Temperature probe", "Skin/Core", 1),
                DrawerItem("Capnography tubing", "ETCO2", 1),
                DrawerItem("Stethoscope", "Adult", 1)
            )
            4 -> listOf( // Drawer 5 - Misc / Support
                DrawerItem("Sterile gloves", "Pairs", 5),
                DrawerItem("Non-sterile gloves", "Box", 1),
                DrawerItem("Scissors", "Trauma shears", 1),
                DrawerItem("Torch", "Pen light", 1),
                DrawerItem("Lubricating jelly", "Sachets", 5),
                DrawerItem("Sterile drapes", "Pack", 1),
                DrawerItem("Face masks", "Surgical", 5),
                DrawerItem("PPE kit", "Gown, Visor", 1),
                DrawerItem("Emergency protocol chart", "Laminated", 1)
            )
            5 -> listOf( // Drawer 6 - Extra
                DrawerItem("Cricothyrotomy kit", "Emergency", 1),
                DrawerItem("Spare batteries", "AA/AAA", 4),
                DrawerItem("Backup airway devices", "i-gel/LMA", 1),
                DrawerItem("Spare monitoring probes", "SpO2/Temp", 1)
            )
            else -> emptyList()
        }
    }

    fun getCriticalItems(): List<DrawerItem> {
        return listOf(
            DrawerItem("Laryngoscope handle", "Adult", 1),
            DrawerItem("Adrenaline", "1mg/ml", 1, expiryDate = "2025-06-15"),
            DrawerItem("Defibrillator pads (Adult)", "Adult", 1, expiryDate = "2025-11-30"),
            DrawerItem("Bag-Valve-Mask (Ambu)", "Adult", 1)
        )
    }

    fun getGeneralItems(drawerIndex: Int): List<DrawerItem> {
        return when (drawerIndex) {
            0 -> listOf(
                DrawerItem("Sterile gloves", "Pairs", 5),
                DrawerItem("Non-sterile gloves", "Box", 1),
                DrawerItem("Cotton rolls", "Pack", 1),
                DrawerItem("Gauze pieces", "Pack", 1),
                DrawerItem("Adhesive plasters", "Strip", 10),
                DrawerItem("Face masks", "Surgical", 5),
                DrawerItem("Hand sanitizer", "Bottle", 1)
            )
            1 -> listOf(
                DrawerItem("Syringes", "Various sizes", 10),
                DrawerItem("Needles", "Various gauges", 10),
                DrawerItem("IV cannula (limited)", "Common sizes", 5),
                DrawerItem("Alcohol swabs", "Pack", 1),
                DrawerItem("Dressing trays", "Set", 1),
                DrawerItem("Betadine solution", "Bottle", 1),
                DrawerItem("Normal saline", "Pour bottle", 1),
                DrawerItem("Adhesive tape", "Roll", 1)
            )
            2 -> listOf(
                DrawerItem("Paracetamol", "Infusion/Tablet", 5, expiryDate = "2026-05-15"),
                DrawerItem("Anti-emetics", "Ondansetron", 5, expiryDate = "2026-08-20"),
                DrawerItem("Antibiotics", "Ward stock", 1),
                DrawerItem("IV fluids (routine)", "NS/RL/DNS", 5),
                DrawerItem("Multivitamins", "Ampoule/Tab", 1),
                DrawerItem("Antacids", "Syrup/Tab", 1)
            )
            3 -> listOf(
                DrawerItem("BP apparatus", "Manual/Digital", 1),
                DrawerItem("Thermometer", "Digital", 1),
                DrawerItem("Stethoscope", "Adult", 1),
                DrawerItem("Kidney tray", "Plastic/Steel", 1),
                DrawerItem("Forceps", "Artery/Plain", 1),
                DrawerItem("Scissors", "General", 1)
            )
            4 -> listOf(
                DrawerItem("Patient files", "Forms", 5),
                DrawerItem("Charts", "Obs charts", 5),
                DrawerItem("Waste disposal bags", "Yellow/Red/Black", 5),
                DrawerItem("PPE items", "Aprons/Masks", 5),
                DrawerItem("Extra gauze & cotton", "Stock", 1)
            )
            5 -> listOf(
                DrawerItem("Spare consumables", "General", 1),
                DrawerItem("Department-specific items", "Specific", 1)
            )
            else -> emptyList()
        }
    }

    fun getDrawerTitle(trolleyType: String, index: Int): String {
        return if (trolleyType == "Emergency") {
            when (index) {
                0 -> "Airway & Breathing"
                1 -> "Emergency Drugs"
                2 -> "Circulation & IV Access"
                3 -> "Monitoring & Defibrillation"
                4 -> "Misc / Support"
                5 -> "Extra"
                else -> "Extra Drawer ${index + 1}"
            }
        } else {
            when (index) {
                0 -> "Basic Consumables"
                1 -> "Injection & Dressing"
                2 -> "Medications"
                3 -> "Instruments"
                4 -> "Miscellaneous"
                5 -> "Extra"
                else -> "Extra Drawer ${index + 1}"
            }
        }
    }
}
