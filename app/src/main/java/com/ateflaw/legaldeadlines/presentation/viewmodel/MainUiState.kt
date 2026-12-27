package com.ateflaw.legaldeadlines.presentation.viewmodel

import com.ateflaw.legaldeadlines.domain.model.DeadlineResult
import com.ateflaw.legaldeadlines.domain.model.DistanceType
import com.ateflaw.legaldeadlines.domain.model.LegalRule
import java.time.LocalDate

data class MainUiState(
    val rules: List<LegalRule> = emptyList(),
    val selectedRule: LegalRule? = null,
    val announcementDate: LocalDate = LocalDate.now(),
    val distanceType: DistanceType = DistanceType.NONE,
    val additionalDistanceDaysInput: String = "0",
    val localDistanceKmInput: String = "",
    val judicialOrderInput: String = "",
    val caseNumber: String = "",
    val clientName: String = "",

    val todayDate: LocalDate = LocalDate.now(),
    val isTodayHoliday: Boolean = false,
    val todayHolidayName: String? = null,
    val totalHolidaysCount: Int = 0,

    // Bumped whenever an input affecting the legal result changes.
    // Used to discard asynchronous calculations based on obsolete inputs.
    val inputRevision: Long = 0,
    val isCalculating: Boolean = false,
    val result: DeadlineResult? = null,
    val proactiveReminderDays: Int? = DEFAULT_PROACTIVE_REMINDER_DAYS,
    // Bumped by "احتساب جديد" so the form drops its own UI state (search text,
    // open dropdown, expanded sections, inline errors) with the case data.
    val calculationSession: Int = 0,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val isSavedSuccessfully: Boolean = false
) {
    /**
     * A brand-new calculation: no procedure, today's date, the default reminder
     * and no distance or case data left over from the previous one.
     */
    fun startNewCalculation(today: LocalDate = LocalDate.now()): MainUiState = copy(
        selectedRule = null,
        announcementDate = today,
        distanceType = DistanceType.NONE,
        additionalDistanceDaysInput = "0",
        localDistanceKmInput = "",
        judicialOrderInput = "",
        caseNumber = "",
        clientName = "",
        proactiveReminderDays = DEFAULT_PROACTIVE_REMINDER_DAYS,
        inputRevision = inputRevision + 1,
        calculationSession = calculationSession + 1,
        isCalculating = false,
        result = null,
        isSavedSuccessfully = false,
        errorMessage = null,
        successMessage = null
    )

    fun invalidateCalculation(): MainUiState = copy(
        inputRevision = inputRevision + 1,
        isCalculating = false,
        result = null,
        isSavedSuccessfully = false,
        errorMessage = null,
        successMessage = null
    )

    companion object {
        const val DEFAULT_PROACTIVE_REMINDER_DAYS: Int = 3
    }
}
