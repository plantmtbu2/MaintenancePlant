package com.pama.plant2.mechanics.domain.constants

import com.pama.plant2.mechanics.domain.model.ChecklistDefinition
import com.pama.plant2.mechanics.domain.model.ChecklistFieldType

object ChecklistsCatalog {
    val DEFAULT_RIGID_CHECKLIST: List<ChecklistDefinition> = listOf(
        ChecklistDefinition("rig_1", "1. Engine Oil Level", ChecklistFieldType.STATUS),
        ChecklistDefinition("rig_2", "2. T/M Oil Level", ChecklistFieldType.STATUS),
        ChecklistDefinition("rig_3", "3. Hyd Oil Level", ChecklistFieldType.STATUS),
        ChecklistDefinition("rig_4", "4. V-Belts", ChecklistFieldType.STATUS),
        ChecklistDefinition("rig_5", "5. E/G Oil Leakage", ChecklistFieldType.STATUS),
        ChecklistDefinition("rig_6", "6. Common Rail Connector", ChecklistFieldType.STATUS),
        ChecklistDefinition("rig_7", "7. Injector Tube", ChecklistFieldType.STATUS),
        ChecklistDefinition("rig_8", "8. FM Radio", ChecklistFieldType.STATUS),
        ChecklistDefinition("rig_9", "9. Fatigue Warning", ChecklistFieldType.STATUS),
        ChecklistDefinition("rig_10", "10. Power Window", ChecklistFieldType.STATUS),
        ChecklistDefinition("rig_11", "11. Operator Seat", ChecklistFieldType.STATUS),
        ChecklistDefinition("rig_12", "12. Hand Rail", ChecklistFieldType.STATUS),
        ChecklistDefinition("rig_13", "13. Common Rail Press ON (kg/cm²)", ChecklistFieldType.MEASUREMENT, unit = "kg/cm²", placeholder = "Contoh: 380"),
        ChecklistDefinition("rig_14", "14. Power Supply Voltage ON (V)", ChecklistFieldType.MEASUREMENT, unit = "V", placeholder = "Contoh: 27.8"),
        ChecklistDefinition("rig_15", "15. Susp Pressure FL (mm/kg)", ChecklistFieldType.MEASUREMENT, unit = "mm/kg", placeholder = "Contoh: 120 / 35"),
        ChecklistDefinition("rig_16", "16. Susp Pressure FR (mm/kg)", ChecklistFieldType.MEASUREMENT, unit = "mm/kg", placeholder = "Contoh: 120 / 35"),
        ChecklistDefinition("rig_17", "17. Susp Pressure RL (mm/kg)", ChecklistFieldType.MEASUREMENT, unit = "mm/kg", placeholder = "Contoh: 140 / 40"),
        ChecklistDefinition("rig_18", "18. Susp Pressure RR (mm/kg)", ChecklistFieldType.MEASUREMENT, unit = "mm/kg", placeholder = "Contoh: 140 / 40"),
        ChecklistDefinition("rig_19", "19. Tyre Condition", ChecklistFieldType.STATUS)
    )

    val DEFAULT_ARTIC_CHECKLIST: List<ChecklistDefinition> = listOf(
        ChecklistDefinition("art_1", "1. Lock Door & Handle", ChecklistFieldType.STATUS),
        ChecklistDefinition("art_2", "2. Wiper & Washer", ChecklistFieldType.STATUS),
        ChecklistDefinition("art_3", "3. Radio Komunikasi", ChecklistFieldType.STATUS),
        ChecklistDefinition("art_4", "4. Rotary Lamp", ChecklistFieldType.STATUS),
        ChecklistDefinition("art_5", "5. Work Lamp Front/Rear", ChecklistFieldType.STATUS),
        ChecklistDefinition("art_6", "6. LOTO / Safety Isolation", ChecklistFieldType.STATUS),
        ChecklistDefinition("art_7", "7. Air Pressure Indicator", ChecklistFieldType.STATUS),
        ChecklistDefinition("art_8", "8. Lever Hydraulic CV", ChecklistFieldType.STATUS),
        ChecklistDefinition("art_9", "9. Engine Oil Level", ChecklistFieldType.STATUS),
        ChecklistDefinition("art_10", "10. Coolant Radiator Level", ChecklistFieldType.STATUS),
        ChecklistDefinition("art_11", "11. V-Belt & AC Compressor", ChecklistFieldType.STATUS),
        ChecklistDefinition("art_12", "12. Transmission Oil Level", ChecklistFieldType.STATUS),
        ChecklistDefinition("art_13", "13. Hydraulic Oil Level", ChecklistFieldType.STATUS),
        ChecklistDefinition("art_14", "14. Hydraulic Oil Leaks", ChecklistFieldType.STATUS),
        ChecklistDefinition("art_15", "15. Fuel Wiggins Pressureless", ChecklistFieldType.STATUS),
        ChecklistDefinition("art_16", "16. Battery & Terminal", ChecklistFieldType.STATUS),
        ChecklistDefinition("art_17", "17. PDU Power Distribution", ChecklistFieldType.STATUS),
        ChecklistDefinition("art_18", "18. Spider Joint / Drive Shaft", ChecklistFieldType.STATUS),
        ChecklistDefinition("art_19", "19. Pin Lock Artic", ChecklistFieldType.STATUS),
        ChecklistDefinition("art_20", "20. Artic Frame Lubrication", ChecklistFieldType.STATUS),
        ChecklistDefinition("art_21", "21. Grease Fitting & Auto Lube", ChecklistFieldType.STATUS),
        ChecklistDefinition("art_22", "22. LH Steering Cylinder", ChecklistFieldType.STATUS),
        ChecklistDefinition("art_23", "23. RH Steering Cylinder", ChecklistFieldType.STATUS),
        ChecklistDefinition("art_24", "24. LH Articulation Cylinder", ChecklistFieldType.STATUS),
        ChecklistDefinition("art_25", "25. RH Articulation Cylinder", ChecklistFieldType.STATUS),
        ChecklistDefinition("art_26", "26. Pinion & Segment Circle", ChecklistFieldType.STATUS),
        ChecklistDefinition("art_27", "27. Spacer & Wear Plate Circle", ChecklistFieldType.STATUS),
        ChecklistDefinition("art_28", "28. Circle Reverse Motor", ChecklistFieldType.STATUS),
        ChecklistDefinition("art_29", "29. Guide Blade & Cutting Edge", ChecklistFieldType.STATUS),
        ChecklistDefinition("art_30", "30. Wheel Leaning Cylinder", ChecklistFieldType.STATUS),
        ChecklistDefinition("art_31", "31. Blade Side Shift Cylinder", ChecklistFieldType.STATUS),
        ChecklistDefinition("art_32", "32. Power Tilt Cylinder", ChecklistFieldType.STATUS),
        ChecklistDefinition("art_33", "33. Drawbar Ball Joint Cylinder", ChecklistFieldType.STATUS),
        ChecklistDefinition("art_34", "34. LH Lift Cylinder", ChecklistFieldType.STATUS),
        ChecklistDefinition("art_35", "35. RH Lift Cylinder", ChecklistFieldType.STATUS),
        ChecklistDefinition("art_36", "36. Ripper / Scarifier Cylinder", ChecklistFieldType.STATUS)
    )
}
