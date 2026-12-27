package com.ateflaw.legaldeadlines.presentation

import android.graphics.Bitmap
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performScrollTo
import androidx.test.platform.app.InstrumentationRegistry
import com.ateflaw.legaldeadlines.domain.model.DeadlineResult
import com.ateflaw.legaldeadlines.domain.model.DistanceType
import com.ateflaw.legaldeadlines.domain.model.DurationUnit
import com.ateflaw.legaldeadlines.domain.model.LegalRule
import com.ateflaw.legaldeadlines.domain.model.StartRule
import com.ateflaw.legaldeadlines.presentation.components.CalculationResultCard
import com.ateflaw.legaldeadlines.presentation.screens.CalculatorScreenContent
import com.ateflaw.legaldeadlines.presentation.screens.LandingScreenContent
import com.ateflaw.legaldeadlines.presentation.ui.theme.EgyptianLegalDeadlinesTheme
import com.ateflaw.legaldeadlines.presentation.viewmodel.MainUiState
import java.io.File
import java.io.FileOutputStream
import java.time.LocalDate
import org.junit.Rule
import org.junit.Test

/**
 * Captures the screens this change touches so the layout can be checked on a
 * real emulator at a known screen size. The images land in the app's external
 * files directory and are pulled by the verification workflow.
 */
class UiCaptureTest {

    @get:Rule
    val rule = createComposeRule()

    private val outputDirectory: File
        get() {
            val context = InstrumentationRegistry.getInstrumentation().targetContext
            return File(context.getExternalFilesDir(null), "shots").apply { mkdirs() }
        }

    private fun capture(name: String) {
        rule.waitForIdle()
        val bitmap = rule.onRoot().captureToImage().asAndroidBitmap()
        FileOutputStream(File(outputDirectory, "$name.png")).use { stream ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
        }
    }

    private fun sampleRule() = LegalRule(
        id = 10,
        actionName = "تجديد الدعوى من الشطب",
        duration = 60,
        unit = DurationUnit.DAYS,
        startRule = StartRule.NEXT_DAY,
        lawArticle = "المادة ٨٢ من قانون المرافعات المدنية والتجارية",
        reviewStatus = "VERIFIED_ACCURATE"
    )

    private fun sampleResult(): DeadlineResult {
        val announced = LocalDate.of(2026, 12, 27)
        return DeadlineResult(
            startDate = announced.plusDays(1),
            provisionalDate = announced.plusDays(61),
            duration = 60,
            unit = DurationUnit.DAYS,
            ruleDistanceDays = 0,
            additionalDistanceDays = 0,
            totalDistanceDays = 0,
            excludedDays = emptyList(),
            finalDeadline = LocalDate.of(2027, 2, 27),
            explanation = "يبدأ العد من اليوم التالي لتاريخ الواقعة المسجل.",
            lawArticle = "المادة ٨٢ من قانون المرافعات المدنية والتجارية",
            notes = "",
            actionSummary = "تجديد الدعوى من الشطب",
            isProvisional = true
        )
    }

    @Test
    fun landingScreen() {
        rule.setContent {
            EgyptianLegalDeadlinesTheme {
                LandingScreenContent(
                    rules = listOf(sampleRule()),
                    totalHolidaysCount = 21,
                    onNavigateToCalculator = {}
                )
            }
        }
        capture("landing")
    }

    @Test
    fun resultCardReminderChips() {
        rule.setContent {
            EgyptianLegalDeadlinesTheme {
                Box(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                    CalculationResultCard(
                        result = sampleResult(),
                        isSaved = false,
                        initialReminderDays = 3
                    )
                }
            }
        }
        rule.onNodeWithText("١ يوم").performScrollTo()
        capture("result_chips")
    }

    @Test
    fun formBeforeNewCalculation() {
        val legalRule = sampleRule()
        rule.setContent {
            EgyptianLegalDeadlinesTheme {
                CalculatorScreenContent(
                    uiState = MainUiState(
                        rules = listOf(legalRule),
                        selectedRule = legalRule,
                        announcementDate = LocalDate.of(2026, 11, 3),
                        distanceType = DistanceType.LOCAL,
                        additionalDistanceDaysInput = "2",
                        caseNumber = "١٢٣٤ لسنة ٢٠٢٦",
                        clientName = "محمود",
                        proactiveReminderDays = 7
                    ),
                    onRuleSelected = {},
                    onAnnouncementDateChanged = {},
                    onAdditionalDistanceDaysChanged = {},
                    onCaseNumberChanged = {},
                    onClientNameChanged = {},
                    onCalculateDeadline = {},
                    onResetCalculation = {},
                    onSaveCurrentDeadline = {},
                    onDismissMessages = {}
                )
            }
        }
        capture("form_before_reset")
    }

    @Test
    fun formAfterNewCalculation() {
        val legalRule = sampleRule()
        rule.setContent {
            EgyptianLegalDeadlinesTheme {
                CalculatorScreenContent(
                    uiState = MainUiState(
                        rules = listOf(legalRule),
                        selectedRule = legalRule,
                        announcementDate = LocalDate.of(2026, 11, 3),
                        distanceType = DistanceType.LOCAL,
                        additionalDistanceDaysInput = "2",
                        caseNumber = "١٢٣٤ لسنة ٢٠٢٦",
                        clientName = "محمود",
                        proactiveReminderDays = 7
                    ).startNewCalculation(LocalDate.of(2026, 12, 27)),
                    onRuleSelected = {},
                    onAnnouncementDateChanged = {},
                    onAdditionalDistanceDaysChanged = {},
                    onCaseNumberChanged = {},
                    onClientNameChanged = {},
                    onCalculateDeadline = {},
                    onResetCalculation = {},
                    onSaveCurrentDeadline = {},
                    onDismissMessages = {}
                )
            }
        }
        capture("form_after_reset")
    }
}
