package com.pama.plant2.mechanics.domain.constants

data class BusCodeItem(
    val code: String,
    val description: String
)

data class BusComponentSection(
    val code: String,
    val description: String,
    val subComponents: List<BusCodeItem>
)

data class BusMajorComponent(
    val code: String,
    val description: String,
    val isPeriodicalService: Boolean = false,
    val sections: List<BusComponentSection>,
    val symptoms: List<BusCodeItem>
)

data class BusReasonGroup(
    val diagnosisCode: String,
    val diagnosisLabel: String,
    val reasons: List<BusCodeItem>
)

private fun c(code: String, desc: String) = BusCodeItem(code, desc)
private fun s(code: String, desc: String, subs: List<BusCodeItem>) = BusComponentSection(code, desc, subs)

object BusCatalog {
    const val PERIODICAL_SERVICE_MAJOR_CODE = "9000+"
    const val PERIODICAL_SERVICE_MAJOR_DESC = "Periodical Service & Inspection"

    val BUS_PERIODICAL_SERVICE_CODES: List<BusCodeItem> = listOf(
        c("9000", "Oil Sample"),
        c("9050", "12 Month Service"),
        c("9060", "6 Month Service"),
        c("9070", "90 Day Service"),
        c("9080", "30 Day Service"),
        c("9090", "10 Day Service"),
        c("9145", "PPU (Under Carriage Measurement)"),
        c("9150", "PPM (Machine Performance Measurement)"),
        c("9155", "PAP (Oil Quality)"),
        c("9175", "2000 Hour Service"),
        c("9180", "1000 Hour Service"),
        c("9185", "500 Hour Service"),
        c("9190", "250 Hour Service"),
        c("9195", "10 Hour Daily Check"),
        c("9275", "24000 KM Service"),
        c("9280", "18000 KM Service"),
        c("9285", "12000 KM Service"),
        c("9290", "6000 KM Service")
    )

    val BUS_PERIODICAL_CODE_SET: Set<String> = BUS_PERIODICAL_SERVICE_CODES.map { it.code }.toSet()

    fun isPeriodicalServiceCode(code: String?): Boolean {
        val trimmed = code?.trim().orEmpty()
        return trimmed == PERIODICAL_SERVICE_MAJOR_CODE || BUS_PERIODICAL_CODE_SET.contains(trimmed)
    }

    fun formatBusCodePair(code: String?, description: String?): String {
        val cCode = code?.trim().orEmpty()
        val dDesc = description?.trim().orEmpty()
        if (cCode.isEmpty() && dDesc.isEmpty()) return ""
        if (cCode.isEmpty()) return dDesc
        if (dDesc.isEmpty()) return cCode
        return "$cCode : $dDesc"
    }

    fun parseBusCodePair(combined: String?): BusCodeItem {
        val raw = combined?.trim().orEmpty()
        if (raw.isEmpty()) return BusCodeItem("", "")
        val sepIdx = raw.indexOf(" : ")
        if (sepIdx != -1) {
            return BusCodeItem(raw.substring(0, sepIdx).trim(), raw.substring(sepIdx + 3).trim())
        }
        val dashIdx = raw.indexOf(" - ")
        if (dashIdx != -1) {
            return BusCodeItem(raw.substring(0, dashIdx).trim(), raw.substring(dashIdx + 3).trim())
        }
        val firstSpace = raw.indexOf(' ')
        if (firstSpace != -1 && Regex("^[0-9A-Za-z+]{1,6}$").matches(raw.substring(0, firstSpace))) {
            return BusCodeItem(raw.substring(0, firstSpace).trim(), raw.substring(firstSpace + 1).trim())
        }
        return BusCodeItem(raw, "")
    }

    val BUS_MAJOR_COMPONENTS: List<BusMajorComponent> = listOf(
        BusMajorComponent(
            code = "1000",
            description = "Engine",
            sections = listOf(
                s("1100", "Cylinder Head Group", listOf(c("1101", "Cyl. Head & Fitting Parts"), c("1102", "Rocker Arm, Housing & Cover"))),
                s("1200", "Air intake & Exhaust system", listOf(
                    c("1201", "Air Intake Manifold & After Cooler"), c("1202", "Air Cleaner & Fitting Parts"),
                    c("1203", "Turbocharger"), c("1204", "Exhaust Manifold & Muffler"),
                    c("1205", "Exhaust Brake & Cylinder"), c("1206", "Engine Brake retarder")
                )),
                s("1300", "Cylinder Block Group", listOf(
                    c("1301", "Cylinder Block & Liner"), c("1302", "Block Covers"),
                    c("1303", "Front Cover & Support"), c("1304", "Timing Gear & Idle Gear"),
                    c("1305", "Crank Case & Breather"), c("1306", "Flywheel & Housing"),
                    c("1307", "Crankshaft & Damper pulley"), c("1308", "Piston & Connecting Rod"),
                    c("1309", "Camshaft & Follower"), c("1310", "Accessories Drive"),
                    c("1311", "Mounting Parts"), c("1312", "Engine Support")
                )),
                s("1400", "Lubricating Oil System", listOf(
                    c("1401", "Fast Lube filler"), c("1402", "Oil Pump & Suction Pipe"),
                    c("1403", "Filter Assy"), c("1404", "Lub. Oil Piping & Jet Nozzle"),
                    c("1405", "Lubricating Oil Cooler")
                )),
                s("1500", "Fuel System", listOf(
                    c("1501", "Fuel Pump & Mounting"), c("1502", "Fuel Piping & Filters"),
                    c("1503", "Nozzle & Injectors"), c("1504", "Auto Priming & Start Solenoid / APS"),
                    c("1505", "Fuel Pump Coupling"), c("1506", "Automatic timer"),
                    c("1507", "Main fuel tank & mounting"), c("1508", "Float tank & breather"),
                    c("1509", "Quick start system"), c("1510", "Fast Fuel filler")
                )),
                s("1600", "Cooling System", listOf(
                    c("1601", "Water Pump & Mounting"), c("1602", "Cooling Fan & Belt"),
                    c("1603", "Tension Pulley & Fitting Parts"), c("1604", "Corrosion Resistor & Piping"),
                    c("1605", "Water Manifold & Thermostat"), c("1606", "Water Heater & Piping"),
                    c("1607", "Radiator & reservoir tank"), c("1608", "Radiator hose & line"),
                    c("1609", "Radiator Wind Break & Seal"), c("1610", "Radiator Fan Guard & Pulley"),
                    c("1611", "Oil Cooler & Piping"), c("1612", "Radiator Shutter & Control Level"),
                    c("1613", "Radiator Grill and mask")
                )),
                s("1700", "Engine Control", listOf(
                    c("1701", "Accelerator Pedal & Linkage"), c("1702", "Decelerator Pedal & Linkage"),
                    c("1703", "Fuel Control Lever & Linkage")
                )),
                s("1800", "Engine", listOf(c("1801", "Engine")))
            ),
            symptoms = listOf(
                c("1001", "Starting performance is poor - always takes times"),
                c("1002", "Starting defective or badness - no start, no turn or no combustion"),
                c("1003", "Engine does not pick up smoothly"),
                c("1004", "Engine runs abnormally - speed too high, does not stop, hunting"),
                c("1005", "Engine stall during operation"),
                c("1006", "Engine stop during operation"),
                c("1007", "Fuel level goes down / Fuel leak out"),
                c("1008", "Excessive fuel consumption"),
                c("1009", "Engine lack of power (low power)"),
                c("1010", "Exhaust gas is black"),
                c("1011", "Exhaust gas is blue - combustion of oil"),
                c("1012", "Excessive oil consumption - oil leak out"),
                c("1013", "Oil level rises (mixed water or fuel)"),
                c("1014", "Oil quickly becomes dirty"),
                c("1015", "Drop of oil pressure"),
                c("1016", "Oil in Cooling System"),
                c("1017", "Water temperature does not rise"),
                c("1018", "Engine overheat"),
                c("1019", "Water level goes down / Water leak out"),
                c("1020", "Too much vibration on Engine"),
                c("1021", "Abnormal noise emitted"),
                c("1022", "Excessive wear of Engine Parts"),
                c("1023", "Engine Part cracked / broken"),
                c("1024", "Engine related part lost / loosen"),
                c("1025", "Engine Part out of adjustment"),
                c("1026", "Abnormality in Engine Controller"),
                c("1027", "Fault in Engine Controller"),
                c("1028", "Retarder / Exhaust Brake malfunction"),
                c("1029", "Retarder / Exhaust Brake Ineffective"),
                c("1030", "Retarder / Exhaust Brake dragging"),
                c("1031", "Automatic Control malfunction"),
                c("1032", "Automatic Control stuck / dragging"),
                c("1033", "Engine control does not work properly"),
                c("1034", "Auto Deceleration does not work properly"),
                c("1035", "Turbo Charger Burn"),
                c("1036", "Engine Blow by"),
                c("1040", "Mid life Overhaul"),
                c("1050", "Overhaul"),
                c("1060", "Component Exchange")
            )
        ),
        BusMajorComponent(
            code = "2000",
            description = "Clutch System / Coupler",
            sections = listOf(
                s("2100", "Main Clutch", listOf(c("2101", "Clutch Case & Housing"), c("2102", "Main Clutch Inner Parts"), c("2103", "Inertia Brake"))),
                s("2200", "Clutch control", listOf(c("2201", "Clutch Pedal & Linkage"), c("2202", "Clutch Booster & Piping"), c("2203", "Release Bearing & Fitting Parts"))),
                s("2300", "Torque Converter", listOf(
                    c("2301", "T/C Case & Fitting Parts"), c("2302", "T/C Inner Parts & Lock Up Clutch"),
                    c("2303", "T/C Valves & Solenoid"), c("2304", "Scavenging Pump"), c("2305", "T/C Oil Piping & Filter")
                )),
                s("2400", "Damper", listOf(c("2401", "Damper Case"), c("2402", "Damper Inner Parts"))),
                s("2500", "PTO", listOf(c("2501", "PTO Assembly"), c("2502", "PTO Coupling"), c("2503", "PTO Lubricating & Piping"), c("2504", "Fast Lube filler assy"))),
                s("2600", "Universal Joint / Propeller Shaft", listOf(c("2601", "U-Joint / Drive Shaft"), c("2602", "Propeller Shaft"), c("2603", "Center Bearing")))
            ),
            symptoms = listOf(
                c("2001", "Operating force of Clutch Pedal is heavy"),
                c("2002", "Clutch Control malfunction"),
                c("2003", "Torque Converter temperature too high"),
                c("2004", "Torque Converter oil pressure is low"),
                c("2005", "T/C Lock up Clutch does not work"),
                c("2006", "Difficult shifting gear"),
                c("2007", "Machine lack of power or speed"),
                c("2008", "Machine does not move / travel"),
                c("2009", "Machine does not travel smoothly"),
                c("2010", "Too much vibration on Clutch"),
                c("2011", "Unusual noise on Clutch"),
                c("2012", "Leaking out of Lubricant on Clutch"),
                c("2013", "Too much vibration on Damper"),
                c("2014", "Unusual noise on Damper"),
                c("2015", "Leaking out of Lubricant on Damper"),
                c("2016", "Too much vibration PTO"),
                c("2017", "Unusual noise PTO"),
                c("2018", "Leaking out of Lubricant PTO"),
                c("2019", "Fast Lube Filler Malfunction"),
                c("2020", "U Joint / Prop Shaft broken"),
                c("2021", "Too much vibration on U Joint / Prop Shaft"),
                c("2022", "Unusual noise on U Joint / Prop Shaft"),
                c("2040", "Mid life Overhaul"),
                c("2050", "Overhaul"),
                c("2060", "Component Exchange")
            )
        ),
        BusMajorComponent(
            code = "3000",
            description = "Transmission system",
            sections = listOf(
                s("3100", "Transmission", listOf(c("3101", "T/M Case & Mounting"), c("3102", "T/M Inner Parts"), c("3103", "T/M Pump & valves"), c("3104", "T/M Oil Piping & Filter"))),
                s("3200", "Transmission control", listOf(c("3201", "T/M Control Valves"), c("3202", "T/M Control Lever & Linkage"), c("3203", "Inching System"))),
                s("3300", "Transfer / Drop Box", listOf(c("3301", "T/F Case & Mounting"), c("3302", "T/F Gear & Output Shaft"), c("3303", "Transfer / DB Control & Linkage")))
            ),
            symptoms = listOf(
                c("3001", "Excessive time lag"),
                c("3002", "Excess. shock when starting or shifting gear"),
                c("3003", "Difficult shifting gear"),
                c("3004", "Transmission does not shift up"),
                c("3005", "Machine move when Engine is started"),
                c("3006", "Machine travel in one direction only"),
                c("3007", "Transmission temperature too high"),
                c("3008", "High - low Gear does not shift"),
                c("3009", "Too much vibration (T/M)"),
                c("3010", "Unusual noise (T/M)"),
                c("3011", "Leaking out of Lubricant (T/M)"),
                c("3012", "Transfer Control malfunction"),
                c("3013", "Too much vibration (T/F)"),
                c("3014", "Unusual noise (T/F)"),
                c("3015", "Leaking out of Lubricant (T/F)"),
                c("3040", "Mid life Overhaul"),
                c("3050", "Overhaul"),
                c("3060", "Component Exchange")
            )
        ),
        BusMajorComponent(
            code = "4000",
            description = "Final Drive / Travel Motor",
            sections = listOf(
                s("4100", "Final Drive / Travel Drive", listOf(
                    c("4101", "Final Drive Case & Fitting Parts"), c("4102", "Final Drive Gear & Sprocket"),
                    c("4103", "Travel / Tramming Motor & Fitting Parts"), c("4104", "Travel Piping & Drain Piping"),
                    c("4105", "Planetary Gear Unit (Final Drive)"), c("4106", "Travel Gear Box"), c("4107", "Travel Motor")
                )),
                s("4200", "Axle", listOf(c("4201", "Axle"), c("4202", "Knuckle & Tie Rod"))),
                s("4300", "Differential", listOf(c("4301", "Differential Case"), c("4302", "Diff. Inner Parts & Drive Shaft"), c("4303", "Differential Lock"))),
                s("4400", "Tandem drive", listOf(c("4401", "Tandem Drive Case"), c("4402", "Tandem Drive Gear & Chain")))
            ),
            symptoms = listOf(
                c("4001", "Excessive travel deviation"),
                c("4002", "Too much vibration (Final Drive)"),
                c("4003", "Unusual noise (Final Drive)"),
                c("4004", "Leaking out of Lubricant (Final Drive)"),
                c("4005", "Travel speed does not change"),
                c("4006", "Diff. Lock does not work"),
                c("4007", "Machine lack of power or speed"),
                c("4008", "Machine does not move / travel"),
                c("4009", "Machine does not travel smoothly"),
                c("4010", "Too much vibration (Axle/Diff)"),
                c("4011", "Unusual noise (Axle/Diff)"),
                c("4012", "Leaking out of Lubricant (Axle/Diff)"),
                c("4013", "Machine does not move / travel"),
                c("4014", "Tandem Drive Part Crack"),
                c("4015", "Tandem Drive Part Broken"),
                c("4016", "Leaking out of Lubricant (Tandem)"),
                c("4040", "Mid life Overhaul"),
                c("4050", "Overhaul"),
                c("4060", "Component Exchange")
            )
        ),
        BusMajorComponent(
            code = "5000",
            description = "Steering system",
            sections = listOf(
                s("5100", "Steering system", listOf(
                    c("5101", "Steering Pump & Valves"), c("5102", "Steering Piping & Filters & Reservoir"),
                    c("5103", "Steering, Leaning, Articulate Cyl."), c("5104", "Emergency Steering Motor & Piping"),
                    c("5105", "Steering Case & Cover"), c("5106", "Steering Bevel Gear & Shaft"), c("5107", "Steering Clutch")
                )),
                s("5200", "Steering Control", listOf(
                    c("5201", "Steering Wheel & Column"), c("5202", "Steering Linkage"), c("5203", "Steering Gear Box & Booster")
                ))
            ),
            symptoms = listOf(
                c("5001", "Machine does not turn"),
                c("5002", "Machine turn in one direction only"),
                c("5003", "Steering Clutch does not disengaged"),
                c("5004", "Steering Clutch slip"),
                c("5005", "Steering brake does not work or ineffective"),
                c("5006", "Steering Wheel is sluggish or heavy"),
                c("5007", "Steering Wheel does not turn"),
                c("5008", "Steering Wheel moves unsteadily"),
                c("5009", "Steering Wheel shimmy / vibrating"),
                c("5010", "Steering Wheel does not to neutral position"),
                c("5011", "Motoring the Steering Wheel"),
                c("5012", "Str. Wheel are activated in opposite direction"),
                c("5013", "Steering Wheel can be turned continuously"),
                c("5014", "Steering Backlash / Wheel Play too large"),
                c("5015", "Left / Right radius are different"),
                c("5016", "Out of Adjustment in Control Linkage / Lever"),
                c("5017", "Leaking out of Oil / Fluid"),
                c("5018", "Oil / Fluid Line blocked"),
                c("5040", "Mid life Overhaul"),
                c("5050", "Overhaul"),
                c("5060", "Component Exchange")
            )
        ),
        BusMajorComponent(
            code = "6000",
            description = "Under Carriage",
            sections = listOf(
                s("6010", "Track Group", listOf(
                    c("6011", "Recoil Spring & HIC / Track Adjuster"), c("6012", "Front Idler & Yoke"),
                    c("6013", "Roller & Guard"), c("6014", "Track Shoe ass'y"),
                    c("6015", "Bogie & Pin"), c("6016", "Link pad & Fitting parts")
                )),
                s("6030", "Wheel / Roller Drum", listOf(
                    c("6031", "Rim & Fitting Parts"), c("6032", "Tyre & Fitting Parts"),
                    c("6033", "Roller Drum & Fitting Parts"), c("6034", "Wheel Brake assy")
                ))
            ),
            symptoms = listOf(
                c("6001", "Undercarriage Part wear"),
                c("6002", "Undercarriage Part cracked / broken"),
                c("6003", "Undercarriage Part bend / dent"),
                c("6004", "Undercarriage Part lost / loosen"),
                c("6005", "Abnormal noise on Undercarriage Comp."),
                c("6006", "Tyre worn out"),
                c("6007", "Tyre Pressure drop / leak of air pressure"),
                c("6008", "Tyre Broken off"),
                c("6009", "Roller Drum Vibrator malfunction"),
                c("6040", "Mid life Overhaul"),
                c("6050", "Overhaul"),
                c("6060", "Component Exchange")
            )
        ),
        BusMajorComponent(
            code = "6500",
            description = "Main Frame And Guard",
            sections = listOf(
                s("6510", "Guard", listOf(
                    c("6511", "Radiator Guard & Grill"), c("6512", "Engine Hood / Bonnet / Covers"),
                    c("6513", "Battery Case & Lock"), c("6514", "Fender / Left Side Step"),
                    c("6515", "Floor Frame / Plate & Handrail"), c("6516", "Ladder & Emergency ladder"),
                    c("6517", "Hydraulic Tank Guard"), c("6518", "Rear Cover / bottom guard"),
                    c("6519", "Splash Board / Mud Guard"), c("6520", "Drive Shaft Guard"),
                    c("6521", "Bumper"), c("6522", "Travel Motor & Piping Guard")
                )),
                s("6530", "Cabin & Canopy", listOf(
                    c("6531", "ROPS Mount & Canopy"), c("6532", "Operator Compartment / Cab"),
                    c("6533", "Cab Interior / Operator Seat"), c("6534", "Console Box / Control Stand"),
                    c("6535", "Cab Lifting System & Suspension")
                )),
                s("6550", "Cabin Accessories", listOf(
                    c("6551", "Dash Board"), c("6552", "Radio"), c("6553", "Payload meter"),
                    c("6554", "Tachograph"), c("6555", "Dispatcher"), c("6556", "VHMS")
                )),
                s("6570", "Frame", listOf(
                    c("6571", "Main Frame / Revolving Frame"), c("6572", "Member Frame & Sub Frame"),
                    c("6573", "Front Frame"), c("6574", "Car body / lower frame"),
                    c("6575", "Upper frame / super structure"), c("6576", "Cab base"),
                    c("6577", "Rear Frame"), c("6578", "Frame Link / Fifth wheel"),
                    c("6579", "Landing Jack / Outrigger"), c("6580", "Tire Carrier"),
                    c("6581", "Counter Weight"), c("6582", "Log Bolster"), c("6583", "Track Frame & Trunnion")
                ))
            ),
            symptoms = listOf(
                c("6501", "Guard / cover cracked"),
                c("6502", "Guard / cover broken"),
                c("6503", "Guard / cover dent"),
                c("6504", "Guard / cover bend"),
                c("6505", "Guard / cover lost / loosen"),
                c("6506", "Guard / cover rusted / wear"),
                c("6507", "Cabin / Canopy part lost / loosen"),
                c("6508", "Cabin / Canopy dent"),
                c("6509", "Cabin / Canopy rusted / broken"),
                c("6510", "Cabin / Canopy unusual noise"),
                c("6511", "Cabin / Canopy abnormal vibration"),
                c("6512", "Cab Lifting & Suspension malfunction"),
                c("6513", "Cab Accessories malfunction"),
                c("6514", "Frame bend"),
                c("6515", "Frame crack"),
                c("6516", "Frame broken"),
                c("6517", "Malfunction of Frame Supplement - Coupler, Fifth Wheel, Landing Jack")
            )
        ),
        BusMajorComponent(
            code = "7000",
            description = "Electrical system",
            sections = listOf(
                s("7010", "Electric Plant", listOf(
                    c("7011", "Fuse Box"), c("7012", "Wiring harness"), c("7013", "Electric box"),
                    c("7014", "Relay & sensor"), c("7015", "Lighting system"), c("7016", "Motor & wiper")
                )),
                s("7030", "Starting system", listOf(
                    c("7031", "Starting Motor & Mounting"), c("7032", "Safety Relay"),
                    c("7033", "Battery & Relay Switch"), c("7034", "Starting Switch"), c("7035", "Heater System & Wiring")
                )),
                s("7050", "Charging system", listOf(c("7051", "Alternator & Mounting"), c("7052", "Regulator"), c("7053", "Alternator drive"))),
                s("7070", "Instrument & Monitor panel", listOf(
                    c("7071", "Monitor Panel & Related Parts"), c("7072", "Instrument Panel"),
                    c("7073", "Relay Box"), c("7074", "APS Control Unit")
                )),
                s("7090", "Electrical Controller", listOf(
                    c("7091", "Engine electric control"), c("7092", "Transmission electrical control / ECMV"),
                    c("7093", "Hyd. electrical control"), c("7094", "Work equipment electrical control"),
                    c("7095", "Auto Decelerator & Fitting Parts"), c("7096", "Engine Stop Motor"),
                    c("7097", "Boom Kick Out"), c("7098", "Bucket Positioner")
                )),
                s("7110", "Safety & Hazard", listOf(
                    c("7111", "Strobe / Signal Lamp"), c("7112", "Move / Back Alarm"),
                    c("7113", "Fatigue warning"), c("7114", "Emergency shut down"), c("7115", "Lock out switch")
                ))
            ),
            symptoms = listOf(
                c("7001", "Starting performance is poor"),
                c("7002", "Starting defective or badness"),
                c("7003", "Charging System Malfunction"),
                c("7004", "Abnormality in Electrical Parts"),
                c("7005", "Fault in Electrical Plants"),
                c("7006", "Abnormality in Monitor Panel"),
                c("7007", "Malfunction in Monitor Panel"),
                c("7008", "Abnormality in Gauge"),
                c("7009", "Malfunction in Gauge"),
                c("7010", "Abnormality in Caution system"),
                c("7011", "Abnormally in Maintenance Monitor system"),
                c("7012", "Malfunction in Maintenance Monitor system"),
                c("7013", "Abnormality in Pilot Lamp"),
                c("7014", "Malfunction in Pilot Lamp"),
                c("7015", "Abnormality in Meter system"),
                c("7016", "Malfunction in Meter system"),
                c("7017", "Abnormality in Controller system"),
                c("7018", "Malfunction in Controller system"),
                c("7040", "Mid life Overhaul"),
                c("7050", "Overhaul")
            )
        ),
        BusMajorComponent(
            code = "7200",
            description = "Brake System",
            sections = listOf(
                s("7210", "Brake System", listOf(
                    c("7211", "Front Brake"), c("7212", "Rear Brake"),
                    c("7213", "Slack Adjuster & Fitting parts"), c("7214", "Brake Chamber & Fitting parts"),
                    c("7215", "Parking Brake & Fitting Parts"), c("7216", "Brake oil cooler"),
                    c("7217", "Brake Drum & Brake Band"), c("7218", "Brake Clutch")
                )),
                s("7230", "Brake Control", listOf(
                    c("7231", "Brake Pedal / Lever & Linkage"), c("7232", "Reservoir & Master Cylinder"),
                    c("7233", "Brake Cylinder & Oil Piping"), c("7234", "Brake Cooling & Piping"),
                    c("7235", "Treadle & Relay Valve"), c("7236", "Brake Valves & Air Piping")
                ))
            ),
            symptoms = listOf(
                c("7201", "Service Brake does not work"),
                c("7202", "Parking Brake does not work"),
                c("7203", "Service Brake ineffective"),
                c("7204", "Parking Brake ineffective"),
                c("7205", "Service Brake dragging"),
                c("7206", "Parking Brake dragging"),
                c("7207", "Brake Part cracked / broken"),
                c("7208", "Brake Part lost / loosen"),
                c("7209", "Out of Adjustment in Control Linkage / Lever"),
                c("7210", "Leaking out of Oil / Fluid"),
                c("7211", "Oil / Fluid line blocked"),
                c("7212", "Leaking out of Air pressure"),
                c("7213", "Air Line blocked"),
                c("7240", "Mid life Overhaul"),
                c("7250", "Overhaul"),
                c("7260", "Component Exchange")
            )
        ),
        BusMajorComponent(
            code = "7400",
            description = "Suspension system",
            sections = listOf(
                s("7410", "Equalizer bar", listOf(c("7411", "Equalizer Bar / Pivot Shaft"), c("7412", "Rubber Pad"))),
                s("7430", "Suspension", listOf(
                    c("7431", "Front Suspension"), c("7432", "Rear Suspension"),
                    c("7433", "Trunnion & Spring Seat"), c("7434", "Spring & Shock Absorber"),
                    c("7435", "Torque Rod & Stabilizer"), c("7436", "Auto Suspension")
                ))
            ),
            symptoms = listOf(
                c("7401", "Suspension poor performance"),
                c("7402", "Suspension Part wear"),
                c("7403", "Suspension Part broken"),
                c("7404", "Suspension Part lost / loosen"),
                c("7450", "Overhaul")
            )
        ),
        BusMajorComponent(
            code = "7600",
            description = "Hydraulic System",
            sections = listOf(
                s("7610", "Hydraulic Plant", listOf(
                    c("7611", "Hyd. Tank & Suction Pipe"), c("7612", "Hydraulic Pump & OLSS"),
                    c("7613", "Control Valve & Other Valves"), c("7614", "TVC Valve & Servo Valve"),
                    c("7615", "TVC Piping / Lines"), c("7616", "Accumulator"),
                    c("7617", "Swivel Joint"), c("7618", "Hyd. Oil Piping & Filters"),
                    c("7619", "Hyd. Cylinder / Dump Hoist"), c("7620", "Hyd. Motor"), c("7621", "Hydraulic oil Cooler")
                )),
                s("7630", "Work Equipment Control", listOf(
                    c("7631", "W/E Control Lever & Linkage"), c("7632", "Wrist Control / Joy stick & safety lock"),
                    c("7633", "Travel Lever & Linkage"), c("7634", "Bank Cutting & Control System"),
                    c("7635", "Dump PTO & Valves"), c("7636", "Roller Drum Vibration Control"), c("7637", "Rear Control Panel")
                ))
            ),
            symptoms = listOf(
                c("7601", "Hyd oil level down / leak / excess. oil consm."),
                c("7602", "Abnormal noise in Hydraulic system"),
                c("7603", "Work Equipment does not move"),
                c("7604", "Work Equipment poor performance"),
                c("7605", "Output does not charge when operated"),
                c("7606", "Excessive hydraulic drift of Hyd. cylinder"),
                c("7607", "Excessive hydraulic drift of swing"),
                c("7608", "Overheat in Hydraulic system"),
                c("7609", "Insufficient pressure in the system"),
                c("7610", "Pump deliveries insufficient or no fluid"),
                c("7611", "Accumulator gas empty"),
                c("7612", "Opr. force of Control Lever is heavy / stiffly"),
                c("7613", "Pin Puller Cylinder does not work"),
                c("7640", "Mid life Overhaul"),
                c("7650", "Overhaul"),
                c("7660", "Component Exchange")
            )
        ),
        BusMajorComponent(
            code = "7800",
            description = "Pneumatic System",
            sections = listOf(
                s("7810", "Air Compressor", listOf(
                    c("7811", "Compressor air end"), c("7812", "Air valves"), c("7813", "Air cylinder"),
                    c("7814", "Air Reservoir tank / separator tank"), c("7815", "Oiler / Oil Flasher"),
                    c("7816", "Oil Cooler"), c("7817", "Air Dryer"), c("7818", "Air Piping"), c("7819", "Accumulator")
                ))
            ),
            symptoms = listOf(
                c("7801", "Compressor is not relieved / no unloading"),
                c("7802", "Air pressure does not raise"),
                c("7803", "Air pressure drop / leak out"),
                c("7804", "Compressor overheat"),
                c("7805", "Lube oil leak out"),
                c("7840", "Mid life Overhaul"),
                c("7850", "Overhaul"),
                c("7860", "Component Exchange")
            )
        ),
        BusMajorComponent(
            code = "7900",
            description = "Swing System",
            sections = listOf(
                s("7910", "Swing system", listOf(
                    c("7911", "Swing Circle"), c("7912", "Swing Machinery Inner Parts"), c("7913", "Swing Motor & Fitting Parts")
                ))
            ),
            symptoms = listOf(
                c("7901", "Upper Structure does not swing"),
                c("7902", "Too much vibration"),
                c("7903", "Unusual noise"),
                c("7904", "Leaking out of Lubricant"),
                c("7940", "Mid life Overhaul"),
                c("7950", "Overhaul"),
                c("7960", "Component Exchange")
            )
        ),
        BusMajorComponent(
            code = "8000",
            description = "Attachment / Work Equipment",
            sections = listOf(
                s("8010", "Fork Assy", listOf(c("8011", "Cylinder Hyd assy"), c("8012", "Mast assy"), c("8013", "Fork assy"))),
                s("8030", "Bucket assy", listOf(c("8031", "Cylinder Hyd assy"), c("8032", "Bucket assy"), c("8033", "Pin & Bushing"), c("8034", "Boom & Arm"))),
                s("8050", "Blade Assy", listOf(c("8051", "Arm Brace"), c("8052", "Pin & Bushing"), c("8053", "Cylinder Hyd assy"))),
                s("8070", "Grapple assy", listOf(c("8071", "Cylinder Hyd assy"))),
                s("8090", "Ripper assy", listOf(c("8091", "Cylinder Hyd assy"), c("8092", "Shank & Point Ripper"))),
                s("8110", "Winch & Drum Assy", listOf(c("8111", "Gear assy"), c("8112", "Clutch Assy"))),
                s("8130", "Scarifier Assy", listOf(c("8131", "Cylinder Hyd assy"))),
                s("8150", "Breaker Assy", listOf(c("8151", "Cylinder Hyd assy"))),
                s("8170", "Tire Handler Assy", listOf(c("8171", "Cylinder Hyd assy"))),
                s("8190", "Low Bed Trailer assy", listOf(c("8191", "Axle assy"), c("8192", "Low Bed"), c("8193", "Wheel assy"))),
                s("8210", "Vessel Assy", listOf(c("8211", "Vessel & tail gate"), c("8212", "Linkage"))),
                s("8220", "Tank Assy", listOf(c("8221", "Tank Body"), c("8222", "Tank Accessories"))),
                s("8230", "Draw Bar Assy", listOf(c("8231", "Hitch and Pin"))),
                s("8250", "Telescoping", listOf(c("8251", "Cylinder Hyd assy"), c("8252", "Boom"))),
                s("8270", "Mast & drifter Assy", listOf(
                    c("8271", "Air / Hyd motor"), c("8272", "Accumulator"), c("8273", "Gear box"),
                    c("8274", "Rotary head"), c("8275", "Chain Feed & Mast"), c("8276", "Wire rope / chain"),
                    c("8277", "Rotation mechanism"), c("8278", "Fix jaw selector"),
                    c("8279", "Pipe rack / carousel & rod changer"), c("8280", "Drill carriage & pulley"),
                    c("8281", "Steel holder / retaining")
                )),
                s("8290", "Dust Collector", listOf(c("8291", "Primary cyclone"), c("8292", "Dust hood"), c("8293", "Suction head & lines"), c("8294", "Fine dust collector"))),
                s("8310", "Drill Accessories", listOf(c("8311", "Button bit / Tricone bit"), c("8312", "DHD / DTH"), c("8313", "Shank bar / adapter"), c("8314", "Topsub / Bitsub"), c("8315", "Coupling & drill pipe"))),
                s("8330", "Generator", listOf(
                    c("8331", "Main Coil, Field / Armature"), c("8332", "Accessories Coil, Field / Armature"),
                    c("8333", "Exciter Coil, Field / Armature"), c("8334", "Brush"), c("8335", "Rectifier"),
                    c("8336", "Current Transformer"), c("8337", "A V R"), c("8338", "Circuit Breaker"), c("8339", "Distribution Panel")
                )),
                s("8350", "Water Pump", listOf(
                    c("8351", "Pump Housing & Fitting Parts"), c("8352", "Pump Inner Parts"),
                    c("8353", "Impeller / Vane"), c("8354", "Pump Drive Shaft & Coupling"),
                    c("8355", "Submersible Pump Motor"), c("8356", "Motor Safety Device"),
                    c("8357", "Valves & Piping"), c("8358", "Strainer / screen")
                ))
            ),
            symptoms = listOf(
                c("8001", "Wear of Attachment Part"),
                c("8002", "Attachment Part dent"),
                c("8003", "Lube oil leak out"),
                c("8004", "Attachment Part bend"),
                c("8005", "Attachment Part crack"),
                c("8006", "Attachment Part broken"),
                c("8007", "Attachment Part lost / loosen"),
                c("8008", "Attachment unusual noise"),
                c("8009", "Control Panel Part abnormal"),
                c("8010", "Control Panel Part malfunction"),
                c("8011", "No current generated"),
                c("8012", "Water Pump Does Not Prime"),
                c("8013", "Water Pump Not Enough Liquid"),
                c("8014", "Water Pump Ceases to Deliver liquid After a Time"),
                c("8015", "Water Pump Takes Excessive Power"),
                c("8016", "Water Pump Vibrating or Overheating"),
                c("8017", "Pump Leaking at Seal Housing"),
                c("8018", "Water Pump Part cracked / broken"),
                c("8040", "Mid life Overhaul"),
                c("8050", "Overhaul"),
                c("8060", "Component Exchange")
            )
        ),
        BusMajorComponent(
            code = "8500",
            description = "Optional Accessories",
            sections = listOf(
                s("8510", "Fire Suppression", listOf(c("8511", "Detonator"), c("8512", "Control panel"), c("8513", "Tank & piping"), c("8514", "Sensor & Nozzle"))),
                s("8530", "Water injection", listOf(c("8531", "Water tank"), c("8532", "Pump"), c("8533", "Hyd Motor"), c("8534", "Piping"))),
                s("8550", "Air condition", listOf(c("8551", "Condenser"), c("8552", "Compressor"), c("8553", "Evaporator"), c("8554", "Blower"), c("8555", "Piping"))),
                s("8570", "Auto Lubrication / Greasing", listOf(c("8571", "Pump & tank"), c("8572", "Piping & valve"), c("8573", "Nozzle & distributor"), c("8574", "Concentrated Piping & Nipple")))
            ),
            symptoms = listOf(
                c("8501", "Abnormality in Optional Accessories"),
                c("8502", "Malfunction in Optional Accessories"),
                c("8503", "Air Conditioner Abnormal"),
                c("8504", "Air Conditioner Malfunction"),
                c("8505", "Auto Lube line stuck"),
                c("8506", "Auto Lube Malfunction")
            )
        ),
        BusMajorComponent(
            code = "8700",
            description = "Stone Crusher",
            sections = listOf(
                s("8710", "Primary crusher", listOf(
                    c("8711", "Jaw Crusher"), c("8712", "Vibrating Feeder"), c("8713", "Motor Drive"),
                    c("8714", "Conveyor"), c("8715", "Control Panel"), c("8716", "Hopper"), c("8717", "Hyd. Breaker")
                )),
                s("8730", "Secondary crusher", listOf(
                    c("8731", "Motor Drive"), c("8732", "Conveyor"), c("8733", "Cone Crusher"),
                    c("8734", "Omni Cone Crusher"), c("8735", "Hopper"), c("8736", "Screen"), c("8737", "Control Panel")
                )),
                s("8750", "Power Screen", listOf(c("8751", "Screen"), c("8752", "Conveyor")))
            ),
            symptoms = listOf(
                c("8701", "Crusher stuck / stop during operation"),
                c("8702", "Crusher Part wear"),
                c("8703", "Crusher Part cracked / broken"),
                c("8704", "Crusher poor performance"),
                c("8705", "Crusher Part malfunction"),
                c("8706", "Power Screen part wear"),
                c("8707", "Power Screen part cracked / broken"),
                c("8708", "Power Screen poor performance"),
                c("8709", "Power Screen part malfunction"),
                c("8710", "Motor Drive poor performance"),
                c("8711", "Motor Drive malfunction"),
                c("8712", "Conveyor Part cracked / broken"),
                c("8740", "Mid life Overhaul"),
                c("8750", "Overhaul"),
                c("8760", "Component Exchange")
            )
        ),
        BusMajorComponent(
            code = PERIODICAL_SERVICE_MAJOR_CODE,
            description = PERIODICAL_SERVICE_MAJOR_DESC,
            isPeriodicalService = true,
            sections = BUS_PERIODICAL_SERVICE_CODES.map { item ->
                BusComponentSection(item.code, item.description, listOf(item))
            },
            symptoms = BUS_PERIODICAL_SERVICE_CODES
        )
    )

    val BUS_FAILURE_CODES: List<BusCodeItem> = listOf(
        c("1", "ABUSE"), c("2", "ACCIDENT"), c("3", "ARCED"), c("4", "BENT"), c("5", "BLOCKED"),
        c("6", "BLOWN"), c("7", "BROKEN"), c("8", "BURNT"), c("9", "CLOGGED"), c("10", "CRACKED"),
        c("11", "DIRTY"), c("12", "FLAT"), c("13", "LACK OF OIL"), c("14", "LEAKING"), c("15", "LOW POWER"),
        c("16", "NO LUBE"), c("17", "NORMAL WEAR"), c("18", "OPERATOR ERROR"), c("19", "OUT OF ADJUSTMENT"),
        c("20", "OVERHEATED"), c("21", "OVER LOADED"), c("22", "OVER SPEED"), c("23", "OVER PRESSURE"),
        c("24", "PUNCTURED"), c("25", "SHORTED"), c("26", "TORN"), c("27", "TWISTED"),
        c("28", "WORN ABNORMAL"), c("29", "OUT OF FUEL")
    )

    val BUS_DIAGNOSIS_CODES: List<BusCodeItem> = listOf(
        c("1", "FACTORY DEFECTIVE"),
        c("2", "MAINTENANCE ERROR"),
        c("3", "OPERATION ERROR"),
        c("4", "ENVIRONMENT INFLUENCE"),
        c("5", "NORMAL DEFECTIVE"),
        c("6", "DOWN BY SERVICE PROGRAM")
    )

    val BUS_REASON_CODES_BY_DIAGNOSIS: List<BusReasonGroup> = listOf(
        BusReasonGroup(
            "1", "1 : FACTORY DEFECTIVE",
            listOf(
                c("1A", "Mis assembly"), c("1B", "Poor torque"), c("1C", "Bad Weld"), c("1D", "Weak Weld"),
                c("1E", "Poor Durability"), c("1F", "Bad Material"), c("1G", "Bad Design"), c("1H", "Bad Construction")
            )
        ),
        BusReasonGroup(
            "2", "2 : MAINTENANCE ERROR",
            listOf(
                c("2A", "Mis Maintenance"), c("2B", "Mis Adjustment"), c("2C", "Mis Assembly"), c("2D", "Poor Torque"),
                c("2E", "Bad Weld"), c("2F", "Weak Weld"), c("2G", "Bad Modification"), c("2H", "Repair Improper")
            )
        ),
        BusReasonGroup(
            "3", "3 : OPERATION ERROR",
            listOf(
                c("3A", "Mis Application"), c("3B", "Mis Operation"), c("3C", "Bad Method"), c("3D", "Bad Operator Skill"),
                c("3E", "Careless"), c("3F", "Inattentive"), c("3G", "Indecency"), c("3H", "Tired"), c("3I", "Over Loaded")
            )
        ),
        BusReasonGroup(
            "4", "4 : ENVIRONMENT INFLUENCE",
            listOf(
                c("4A", "Dirty Fuel"), c("4B", "Foreign Material"), c("4C", "Bad Infrastructure"), c("4D", "Rough Terrain"),
                c("4E", "High Altitude"), c("4F", "Low Temperature Area"), c("4G", "High Temperature Area"),
                c("4H", "Abrasive Area"), c("4I", "Corrosive Area"), c("4J", "Contaminative Area"),
                c("4K", "Bad Weather"), c("4L", "Disaster")
            )
        ),
        BusReasonGroup(
            "5", "5 : NORMAL DEFECTIVE",
            listOf(
                c("5A", "Part Experiment"), c("5B", "Modified Component"), c("5C", "Fatigue Fracture"),
                c("5D", "Out of Adjustment"), c("5E", "Out of Standard Setting")
            )
        ),
        BusReasonGroup(
            "6", "6 : DOWN BY SERVICE PROGRAM",
            listOf(
                c("6A", "Schedule Overhaul"), c("6B", "Program Pemeliharaan U/C"), c("6C", "Program Pemeriksaan Mesin"),
                c("6D", "Program Analisis Pelumas"), c("6E", "Periodical Service"), c("6F", "Midlife Service")
            )
        )
    )

    val BUS_ALL_REASON_CODES: List<BusCodeItem> = BUS_REASON_CODES_BY_DIAGNOSIS.flatMap { it.reasons }

    val BUS_FINDING_CODES: List<BusCodeItem> = listOf(
        c("1", "Corrosion found in area"), c("2", "Loss of fluid"), c("3", "Lack of lubrication"),
        c("4", "Continual overloading"), c("5", "Specification not adhered to"), c("6", "Not evident"),
        c("7", "Collision"), c("8", "Lack of inhibitor"), c("9", "Deteriorated seals"),
        c("10", "Inadequate compound"), c("11", "Parts loose"), c("12", "Worn abnormal"),
        c("13", "Worn normal"), c("14", "Crack"), c("15", "Bend"), c("16", "Rusty"),
        c("17", "Broken"), c("18", "Malfunction"), c("19", "Leaks")
    )

    val BUS_AREA_CODES: List<BusCodeItem> = listOf(
        c("1", "POSITION 1"), c("2", "POSITION 2"), c("3", "POSITION 3"), c("4", "POSITION 4"),
        c("5", "POSITION 5"), c("6", "POSITION 6"), c("7", "POSITION 7"), c("8", "POSITION 8"),
        c("9", "POSITION 9"), c("10", "POSITION 10"), c("11", "POSITION 11"), c("12", "POSITION 12"),
        c("AD", "ADJUSTABLE"), c("AL", "ALL"), c("BT", "BOTTOM"), c("CR", "CORNER"),
        c("FR", "FRONT"), c("LC", "LEFT HAND CENTRE"), c("LF", "LEFT HAND FRONT"), c("LH", "LEFT HAND"),
        c("LR", "LEFT HAND REAR"), c("LW", "LOWER"), c("RC", "RIGHT HAND CENTRE"), c("RE", "REAR"),
        c("RF", "RIGHT HAND FRONT"), c("RH", "RIGHT HAND"), c("RR", "RIGHT HAND REAR"),
        c("TP", "TOP"), c("UP", "UPPER")
    )

    val BUS_ACTION_CODES: List<BusCodeItem> = listOf(
        c("1", "REPAIR"), c("2", "CLEAN"), c("3", "ADJUST / RESET"), c("4", "REPOSITION"),
        c("5", "REINSTALL"), c("6", "RETIGHTEN"), c("7", "GREASING"), c("8", "ADD OIL"),
        c("9", "REPLACE PARTS"), c("10", "REPLACE COMP. ASSY"), c("11", "REBUILD"), c("12", "CALIBRATION"),
        c("13", "OUT SITE REPAIR"), c("14", "BREAK DOWN OVERHAUL"), c("15", "PTA / PTC EX STOCK"),
        c("16", "CANNIBAL"), c("17", "CLAIM WARRANTY"), c("18", "CLAIM INSURANCE"),
        c("19", "SCRAP / DISPOSE"), c("20", "REINFORCE"), c("21", "SCHEDULED REPAIR"),
        c("22", "SCHEDULED OVERHAUL"), c("23", "FACTORY MODIFICATION"),
        c("24", "SERVICES NEWS FOLLOW UP"), c("25", "SITE MODIFICATION")
    )

    val BUS_SPECIAL_INSTRUCTIONS: List<BusCodeItem> = listOf(
        c("1", "OVH. ENGINE"), c("2", "OVH. TRANSMISSION"), c("3", "OVH. TORQUE CONVERTER"),
        c("4", "OVH. FINAL DRIVE"), c("5", "OVH. UNDERCARRIAGE"), c("6", "OVH. TRAVEL MOTOR"),
        c("7", "OVH. POWER TAKE OFF"), c("8", "OVH. SWING MACHINERY"), c("9", "OVH. MAIN PUMP"),
        c("10", "OVH. BOOM/LIFT CYLINDER"), c("11", "OVH. ARM CYLINDER"), c("12", "OVH. BUCKET CYLINDER"),
        c("13", "OVH. DIFFERENTIAL/AXLE"), c("14", "OVH. SUSPENSION"), c("15", "OVH. SWING MOTOR"),
        c("16", "OVH. BRAKE SYSTEM"), c("17", "OVH. TRANSFER"), c("18", "OVH. COMPRESSOR"),
        c("19", "PPU EXCAVATOR"), c("20", "PPU BULLDOZER"), c("21", "PPU DUMP TRUCK / TYRE"),
        c("22", "P P M"), c("23", "P A P ENGINE"), c("24", "P A P TRANSMISSION"),
        c("25", "P A P HYDRAULIC"), c("26", "P S INTERVAL 250"), c("27", "P S INTERVAL 500"),
        c("28", "P S FIRST 1000 HM"), c("29", "P S INTERVAL 1000 AF 1000"),
        c("30", "MIDLIFE OVERHAUL"), c("31", "SCHEDULE REPAIR")
    )
}
