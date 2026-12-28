package com.pama.plant2.mechanics.domain.usecase

import com.pama.plant2.mechanics.domain.model.DailyCheckArtic
import com.pama.plant2.mechanics.domain.model.DailyCheckRigid
import com.pama.plant2.mechanics.domain.model.InspectionPlanEntry
import com.pama.plant2.mechanics.domain.model.InspectionPlanModule
import com.pama.plant2.mechanics.domain.model.PlanningCategory
import com.pama.plant2.mechanics.domain.model.QAType

enum class DashboardPeriodType(val label: String) {
    HARIAN("HARIAN"),
    BULANAN("BULANAN"),
    TAHUNAN("TAHUNAN")
}

data class ParsedDateInfo(
    val day: Int,
    val month: Int,
    val year: Int,
    val iso: String
)

data class NormalizedInspectionForCalc(
    val id: String,
    val codeUnit: String,
    val qaTypeNormalized: QAType,
    val fleetType: String, // "RIGID" or "ARTIC"
    val hmUnit: Double,
    val planningCategory: PlanningCategory,
    val dateParts: ParsedDateInfo?
)

data class ModuleAchievementResult(
    val module: InspectionPlanModule,
    val plannedCount: Int,
    val plannedRealizedCount: Int,
    val unplannedRealizedCount: Int,
    val totalRealizedCount: Int,
    val achievementPct: Double,
    val planCompliancePct: Double,
    val pendingPlannedUnits: List<String>,
    val unplannedUnitCodes: List<String>,
    val totalValidFormsCount: Int,
    val excludedZeroHmCount: Int,
    val hasExplicitPlan: Boolean
)

data class CombinedAchievementResult(
    val plannedCount: Int,
    val plannedRealizedCount: Int,
    val unplannedRealizedCount: Int,
    val totalRealizedCount: Int,
    val achievementPct: Double,
    val planCompliancePct: Double,
    val totalValidFormsCount: Int,
    val excludedZeroHmCount: Int,
    val hasExplicitPlan: Boolean
)

data class ModuleQaFleetMeta(
    val qaType: QAType,
    val fleet: String,
    val label: String
)

object CalculateAchievementUseCase {

    val MODULE_TO_QA_AND_FLEET: Map<InspectionPlanModule, ModuleQaFleetMeta> = mapOf(
        InspectionPlanModule.DAILY_RIGID to ModuleQaFleetMeta(QAType.DAILY_INSPECTION, "RIGID", "Daily Check Rigid (DT)"),
        InspectionPlanModule.DAILY_ARTIC to ModuleQaFleetMeta(QAType.DAILY_INSPECTION, "ARTIC", "Daily Check Artic (GR/CP/WL)"),
        InspectionPlanModule.QA1_RIGID to ModuleQaFleetMeta(QAType.QA1_PRE, "RIGID", "QA 1 Pre Rigid (DT)"),
        InspectionPlanModule.QA7_RIGID to ModuleQaFleetMeta(QAType.QA7_FINAL, "RIGID", "QA 7 Final Rigid (DT)"),
        InspectionPlanModule.QA1_ARTIC to ModuleQaFleetMeta(QAType.QA1_PRE, "ARTIC", "QA 1 Pre Artic (GR/CP/WL)"),
        InspectionPlanModule.QA7_ARTIC to ModuleQaFleetMeta(QAType.QA7_FINAL, "ARTIC", "QA 7 Final Artic (GR/CP/WL)")
    )

    fun parseIsoDateParts(isoStr: String?): ParsedDateInfo? {
        if (isoStr.isNullOrBlank()) return null
        val normalized = DateTimeAndFilterUseCases.formatDateForInput(isoStr)
        val clean = normalized.trim().take(10)
        val parts = clean.split("-")
        if (parts.size != 3) return null
        val year = parts[0].toIntOrNull() ?: return null
        val month = parts[1].toIntOrNull() ?: return null
        val day = parts[2].toIntOrNull() ?: return null
        return ParsedDateInfo(
            day = day,
            month = month,
            year = year,
            iso = "${year.toString().padStart(4, '0')}-${month.toString().padStart(2, '0')}-${day.toString().padStart(2, '0')}"
        )
    }

    fun normalizeInspections(
        rigids: List<DailyCheckRigid>,
        artics: List<DailyCheckArtic>
    ): List<NormalizedInspectionForCalc> {
        val rigidItems = rigids.map { r ->
            NormalizedInspectionForCalc(
                id = r.id,
                codeUnit = r.codeUnit,
                qaTypeNormalized = r.qaType,
                fleetType = "RIGID",
                hmUnit = r.hmUnit,
                planningCategory = r.planningCategory,
                dateParts = parseIsoDateParts(r.tanggal)
            )
        }
        val articItems = artics.map { a ->
            NormalizedInspectionForCalc(
                id = a.id,
                codeUnit = a.codeUnit,
                qaTypeNormalized = a.qaType,
                fleetType = "ARTIC",
                hmUnit = a.hmUnit,
                planningCategory = a.planningCategory,
                dateParts = parseIsoDateParts(a.tanggal)
            )
        }
        return rigidItems + articItems
    }

    fun matchesDateInPeriod(
        p: ParsedDateInfo?,
        periodType: DashboardPeriodType,
        selectedDate: String,
        selectedMonth: Int,
        selectedYear: Int
    ): Boolean {
        if (p == null) return false
        return when (periodType) {
            DashboardPeriodType.HARIAN -> {
                val target = parseIsoDateParts(selectedDate)
                target != null && p.iso == target.iso
            }
            DashboardPeriodType.BULANAN -> p.month == selectedMonth && p.year == selectedYear
            DashboardPeriodType.TAHUNAN -> p.year == selectedYear
        }
    }

    fun calculateModuleAchievement(
        module: InspectionPlanModule,
        allInspections: List<NormalizedInspectionForCalc>,
        allPlans: List<InspectionPlanEntry>,
        periodType: DashboardPeriodType,
        selectedDate: String,
        selectedMonth: Int,
        selectedYear: Int
    ): ModuleAchievementResult {
        val meta = MODULE_TO_QA_AND_FLEET.getValue(module)

        val moduleInspections = allInspections.filter {
            it.fleetType == meta.fleet &&
                it.qaTypeNormalized == meta.qaType &&
                matchesDateInPeriod(it.dateParts, periodType, selectedDate, selectedMonth, selectedYear)
        }

        val modulePlans = allPlans.filter { p ->
            p.module == module && matchesDateInPeriod(
                parseIsoDateParts(p.date),
                periodType,
                selectedDate,
                selectedMonth,
                selectedYear
            )
        }

        val excludedZeroHmCount = moduleInspections.count { !(it.hmUnit > 0.0) }
        val validHmInspections = moduleInspections.filter { it.hmUnit > 0.0 }

        val allDates = linkedSetOf<String>()
        val plansByDate = linkedMapOf<String, MutableSet<String>>()
        modulePlans.forEach { p ->
            val iso = parseIsoDateParts(p.date)?.iso ?: p.date.take(10)
            allDates.add(iso)
            val set = plansByDate.getOrPut(iso) { linkedSetOf() }
            p.plannedUnitCodes.forEach { cu ->
                val clean = cu.trim().uppercase()
                if (clean.isNotEmpty()) set.add(clean)
            }
        }

        val allInspByDate = linkedMapOf<String, MutableList<NormalizedInspectionForCalc>>()
        moduleInspections.forEach { insp ->
            val iso = insp.dateParts?.iso ?: return@forEach
            allDates.add(iso)
            allInspByDate.getOrPut(iso) { mutableListOf() }.add(insp)
        }

        val hasExplicitPlanAny = plansByDate.values.any { it.isNotEmpty() }

        if (periodType == DashboardPeriodType.HARIAN) {
            val targetIso = parseIsoDateParts(selectedDate)?.iso ?: selectedDate
            val explicitPlanUnits = plansByDate[targetIso] ?: emptySet()
            val dayAllInspections = allInspByDate[targetIso] ?: emptyList()
            val dayValidInspections = dayAllInspections.filter { it.hmUnit > 0.0 }

            val plannedUnits = linkedSetOf<String>()
            val plannedRealizedUnits = linkedSetOf<String>()
            val unplannedUnits = linkedSetOf<String>()

            if (explicitPlanUnits.isNotEmpty()) {
                plannedUnits.addAll(explicitPlanUnits)
                val validByUnit = linkedMapOf<String, MutableList<NormalizedInspectionForCalc>>()
                dayValidInspections.forEach { i ->
                    val u = i.codeUnit.trim().uppercase()
                    if (u.isNotEmpty()) {
                        validByUnit.getOrPut(u) { mutableListOf() }.add(i)
                    }
                }
                validByUnit.forEach { (u, records) ->
                    val hasPlannedRecord = records.any { it.planningCategory != PlanningCategory.UNPLANNED }
                    if (plannedUnits.contains(u) && hasPlannedRecord) {
                        plannedRealizedUnits.add(u)
                    } else {
                        unplannedUnits.add(u)
                    }
                }
            } else {
                dayAllInspections.forEach { i ->
                    val u = i.codeUnit.trim().uppercase()
                    if (u.isNotEmpty() && i.planningCategory != PlanningCategory.UNPLANNED) {
                        plannedUnits.add(u)
                    }
                }
                dayValidInspections.forEach { i ->
                    val u = i.codeUnit.trim().uppercase()
                    if (u.isNotEmpty()) {
                        if (i.planningCategory == PlanningCategory.UNPLANNED) {
                            unplannedUnits.add(u)
                        } else {
                            plannedRealizedUnits.add(u)
                        }
                    }
                }
            }

            val plannedCount = plannedUnits.size
            val plannedRealizedCount = plannedRealizedUnits.size
            val unplannedRealizedCount = unplannedUnits.size
            val totalRealizedCount = plannedRealizedCount + unplannedRealizedCount
            val pendingPlannedUnits = plannedUnits.filter { !plannedRealizedUnits.contains(it) }

            val achievementPct = when {
                plannedCount > 0 -> (totalRealizedCount.toDouble() / plannedCount) * 100.0
                totalRealizedCount > 0 -> 100.0
                else -> 0.0
            }
            val planCompliancePct =
                if (plannedCount > 0) (plannedRealizedCount.toDouble() / plannedCount) * 100.0 else 0.0

            return ModuleAchievementResult(
                module = module,
                plannedCount = plannedCount,
                plannedRealizedCount = plannedRealizedCount,
                unplannedRealizedCount = unplannedRealizedCount,
                totalRealizedCount = totalRealizedCount,
                achievementPct = achievementPct,
                planCompliancePct = planCompliancePct,
                pendingPlannedUnits = pendingPlannedUnits,
                unplannedUnitCodes = unplannedUnits.toList(),
                totalValidFormsCount = validHmInspections.size,
                excludedZeroHmCount = excludedZeroHmCount,
                hasExplicitPlan = explicitPlanUnits.isNotEmpty()
            )
        }

        // BULANAN & TAHUNAN
        val plannedCountByUnit = linkedMapOf<String, Int>()
        allDates.forEach { dateIso ->
            val explicitOnDay = plansByDate[dateIso]
            if (!explicitOnDay.isNullOrEmpty()) {
                explicitOnDay.forEach { u ->
                    plannedCountByUnit[u] = (plannedCountByUnit[u] ?: 0) + 1
                }
            } else {
                val dayInsps = allInspByDate[dateIso] ?: emptyList()
                val dayPlannedUnits = linkedSetOf<String>()
                dayInsps.forEach { i ->
                    val u = i.codeUnit.trim().uppercase()
                    if (u.isNotEmpty() && i.planningCategory != PlanningCategory.UNPLANNED) {
                        dayPlannedUnits.add(u)
                    }
                }
                dayPlannedUnits.forEach { u ->
                    plannedCountByUnit[u] = (plannedCountByUnit[u] ?: 0) + 1
                }
            }
        }

        val validUnitDaysMap = linkedMapOf<String, Pair<String, Boolean>>() // unit to hasPlannedStyle
        validHmInspections.forEach { i ->
            val iso = i.dateParts?.iso ?: return@forEach
            val u = i.codeUnit.trim().uppercase()
            if (u.isEmpty()) return@forEach
            val key = "${iso}__$u"
            val existing = validUnitDaysMap[key]
            val isPlannedStyle = i.planningCategory != PlanningCategory.UNPLANNED
            if (existing == null) {
                validUnitDaysMap[key] = u to isPlannedStyle
            } else if (isPlannedStyle) {
                validUnitDaysMap[key] = u to true
            }
        }

        val eligiblePlannedByUnit = linkedMapOf<String, Int>()
        var explicitUnplannedCount = 0
        val unplannedUnitsList = linkedSetOf<String>()

        validUnitDaysMap.values.forEach { (unitCode, hasPlannedStyle) ->
            if (hasPlannedStyle) {
                eligiblePlannedByUnit[unitCode] = (eligiblePlannedByUnit[unitCode] ?: 0) + 1
            } else {
                explicitUnplannedCount += 1
                unplannedUnitsList.add(unitCode)
            }
        }

        var plannedCount = 0
        var plannedRealizedCount = 0
        var unplannedRealizedCount = explicitUnplannedCount
        val pendingPlannedUnits = mutableListOf<String>()

        val allUnitsSeen = linkedSetOf<String>().apply {
            addAll(plannedCountByUnit.keys)
            addAll(eligiblePlannedByUnit.keys)
        }

        allUnitsSeen.forEach { u ->
            val pSlots = plannedCountByUnit[u] ?: 0
            val aSlots = eligiblePlannedByUnit[u] ?: 0
            plannedCount += pSlots
            val matched = minOf(pSlots, aSlots)
            val extra = maxOf(0, aSlots - pSlots)
            plannedRealizedCount += matched
            unplannedRealizedCount += extra
            if (extra > 0) unplannedUnitsList.add(u)
            if (aSlots < pSlots) pendingPlannedUnits.add(u)
        }

        val totalRealizedCount = plannedRealizedCount + unplannedRealizedCount
        val achievementPct = when {
            plannedCount > 0 -> (totalRealizedCount.toDouble() / plannedCount) * 100.0
            totalRealizedCount > 0 -> 100.0
            else -> 0.0
        }
        val planCompliancePct =
            if (plannedCount > 0) (plannedRealizedCount.toDouble() / plannedCount) * 100.0 else 0.0

        return ModuleAchievementResult(
            module = module,
            plannedCount = plannedCount,
            plannedRealizedCount = plannedRealizedCount,
            unplannedRealizedCount = unplannedRealizedCount,
            totalRealizedCount = totalRealizedCount,
            achievementPct = achievementPct,
            planCompliancePct = planCompliancePct,
            pendingPlannedUnits = pendingPlannedUnits,
            unplannedUnitCodes = unplannedUnitsList.toList(),
            totalValidFormsCount = validHmInspections.size,
            excludedZeroHmCount = excludedZeroHmCount,
            hasExplicitPlan = hasExplicitPlanAny
        )
    }

    fun combineAchievementResults(items: List<ModuleAchievementResult>): CombinedAchievementResult {
        val plannedCount = items.sumOf { it.plannedCount }
        val plannedRealizedCount = items.sumOf { it.plannedRealizedCount }
        val unplannedRealizedCount = items.sumOf { it.unplannedRealizedCount }
        val totalRealizedCount = plannedRealizedCount + unplannedRealizedCount
        val totalValidFormsCount = items.sumOf { it.totalValidFormsCount }
        val excludedZeroHmCount = items.sumOf { it.excludedZeroHmCount }
        val hasExplicitPlan = items.any { it.hasExplicitPlan }

        val achievementPct = when {
            plannedCount > 0 -> (totalRealizedCount.toDouble() / plannedCount) * 100.0
            totalRealizedCount > 0 -> 100.0
            else -> 0.0
        }
        val planCompliancePct =
            if (plannedCount > 0) (plannedRealizedCount.toDouble() / plannedCount) * 100.0 else 0.0

        return CombinedAchievementResult(
            plannedCount = plannedCount,
            plannedRealizedCount = plannedRealizedCount,
            unplannedRealizedCount = unplannedRealizedCount,
            totalRealizedCount = totalRealizedCount,
            achievementPct = achievementPct,
            planCompliancePct = planCompliancePct,
            totalValidFormsCount = totalValidFormsCount,
            excludedZeroHmCount = excludedZeroHmCount,
            hasExplicitPlan = hasExplicitPlan
        )
    }
}
