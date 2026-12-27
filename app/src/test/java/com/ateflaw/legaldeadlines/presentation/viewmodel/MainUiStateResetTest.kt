package com.ateflaw.legaldeadlines.presentation.viewmodel

import com.ateflaw.legaldeadlines.domain.model.DistanceType
import com.ateflaw.legaldeadlines.domain.model.DurationUnit
import com.ateflaw.legaldeadlines.domain.model.LegalRule
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

class MainUiStateResetTest {

    private val rule = LegalRule(id = 10, actionName = "الاستئناف", duration = 40, unit = DurationUnit.DAYS)

    @Test
    fun newCalculationDropsThePreviousCase() {
        val previous = MainUiState(
            selectedRule = rule,
            announcementDate = LocalDate.of(2026, 11, 3),
            distanceType = DistanceType.ABROAD,
            additionalDistanceDaysInput = "60",
            localDistanceKmInput = "120",
            judicialOrderInput = "أمر ١٢",
            caseNumber = "١٢٣٤ لسنة ٢٠٢٦",
            clientName = "محمود",
            proactiveReminderDays = 7,
            isSavedSuccessfully = true,
            successMessage = "تم حفظ الميعاد"
        )

        val fresh = previous.startNewCalculation(LocalDate.of(2026, 12, 27))

        assertNull(fresh.selectedRule)
        assertEquals(LocalDate.of(2026, 12, 27), fresh.announcementDate)
        assertEquals(DistanceType.NONE, fresh.distanceType)
        assertEquals("0", fresh.additionalDistanceDaysInput)
        assertEquals("", fresh.localDistanceKmInput)
        assertEquals("", fresh.judicialOrderInput)
        assertEquals("", fresh.caseNumber)
        assertEquals("", fresh.clientName)
        assertEquals(3, fresh.proactiveReminderDays ?: -1)
        assertNull(fresh.result)
        assertNull(fresh.successMessage)
        assertNull(fresh.errorMessage)
        assertFalse(fresh.isSavedSuccessfully)
        assertFalse(fresh.isCalculating)
        assertEquals(previous.inputRevision + 1, fresh.inputRevision)
        assertEquals(previous.calculationSession + 1, fresh.calculationSession)
    }

    @Test
    fun newCalculationStartsFromTodayWhenNoDateIsGiven() {
        val fresh = MainUiState(announcementDate = LocalDate.of(2020, 1, 1)).startNewCalculation()
        assertEquals(LocalDate.now(), fresh.announcementDate)
    }

    @Test
    fun editingAnInputStillOnlyInvalidatesTheCalculation() {
        val edited = MainUiState(selectedRule = rule, announcementDate = LocalDate.of(2026, 11, 3))
            .invalidateCalculation()
        assertEquals(rule, edited.selectedRule)
        assertEquals(LocalDate.of(2026, 11, 3), edited.announcementDate)
        assertEquals(0, edited.calculationSession)
    }
}
