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
import com.ateflaw.legaldeadlines.domain.model.Holiday
import com.ateflaw.legaldeadlines.data.review.ReviewedWorkbook
import com.ateflaw.legaldeadlines.data.seed.LegalRuleSeedData
import com.ateflaw.legaldeadlines.data.seed.ReleaseRuleCatalog
import com.ateflaw.legaldeadlines.domain.model.SavedDeadline
import com.ateflaw.legaldeadlines.presentation.screens.HolidaysScreenContent
import com.ateflaw.legaldeadlines.presentation.screens.SavedDeadlinesScreenContent
import com.ateflaw.legaldeadlines.presentation.viewmodel.DeadlineListUiState
import com.ateflaw.legaldeadlines.presentation.viewmodel.HolidaysUiState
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

    /**
     * The rule catalog exactly as the app builds it on a fresh install: the
     * bundled seed, the dated editions on top of it, and the review decisions
     * from the bundled review workbook. The landing screen therefore reports
     * the app's own counts instead of a hand-written sample.
     */
    private fun realCatalog(): List<LegalRule> {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val seed = LegalRuleSeedData.getSeedRules()
        // One row per rule id, exactly as the database stores the catalog:
        // a dated edition replaces the seed entry that shares its id.
        val catalog = (seed + ReleaseRuleCatalog.editions(seed))
            .associateBy { it.id }
            .values
            .toList()
        val reviewed = ReviewedWorkbook.load(context).associateBy { it.id }
        return catalog.map { rule ->
            val record = reviewed[rule.id] ?: return@map rule
            if (rule.id in 147L..167L) {
                // The superseded labour code stays unverified until it is re-reviewed.
                rule.copy(reviewStatus = "NEEDS_REVIEW", officialSourceUrl = "")
            } else {
                rule.copy(
                    reviewStatus = record.decision,
                    officialSourceUrl = record.sourceUrl.ifBlank { rule.officialSourceUrl }
                )
            }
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
                    rules = realCatalog(),
                    totalHolidaysCount = sampleHolidays().size,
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
                        clientName = "محمود عبد الرحمن",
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
                        clientName = "محمود عبد الرحمن",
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

    private fun sampleHolidays() = listOf(
        Holiday(1, LocalDate.of(2026, 1, 7), "عيد الميلاد المجيد", "VERIFIED_OFFICIAL", "https://www.cabinet.gov.eg/", "قرار رئيس مجلس الوزراء"),
        Holiday(2, LocalDate.of(2026, 1, 25), "ثورة ٢٥ يناير", "VERIFIED_OFFICIAL", "https://www.cabinet.gov.eg/", "قرار رئيس مجلس الوزراء"),
        Holiday(3, LocalDate.of(2026, 4, 25), "عيد تحرير سيناء", "VERIFIED_OFFICIAL", "https://www.cabinet.gov.eg/", "قرار رئيس مجلس الوزراء"),
        Holiday(4, LocalDate.of(2026, 5, 1), "عيد العمال", "VERIFIED_OFFICIAL", "https://www.cabinet.gov.eg/", "قرار رئيس مجلس الوزراء"),
        Holiday(5, LocalDate.of(2026, 6, 30), "ثورة ٣٠ يونيو", "VERIFIED_OFFICIAL", "https://www.cabinet.gov.eg/", "قرار رئيس مجلس الوزراء"),
        Holiday(6, LocalDate.of(2026, 7, 23), "ثورة ٢٣ يوليو", "VERIFIED_OFFICIAL", "https://www.cabinet.gov.eg/", "قرار رئيس مجلس الوزراء"),
        Holiday(7, LocalDate.of(2026, 10, 6), "نصر أكتوبر", "VERIFIED_OFFICIAL", "https://www.cabinet.gov.eg/", "قرار رئيس مجلس الوزراء"),
        Holiday(8, LocalDate.of(2026, 12, 25), "عيد الميلاد المجيد", "VERIFIED_OFFICIAL", "https://www.cabinet.gov.eg/", "قرار رئيس مجلس الوزراء")
    )

    private fun savedDeadline(
        id: Long,
        caseNumber: String,
        clientName: String,
        actionName: String,
        announcementDate: LocalDate,
        finalDeadline: LocalDate,
        lawArticle: String
    ) = SavedDeadline(
        id = id,
        caseNumber = caseNumber,
        clientName = clientName,
        actionName = actionName,
        announcementDate = announcementDate,
        duration = 60,
        unit = DurationUnit.DAYS,
        distanceDays = 0,
        finalDeadline = finalDeadline,
        lawArticle = lawArticle,
        calculationExplanation = "يبدأ العد من اليوم التالي لتاريخ الواقعة المسجل."
    )

    @Test
    fun holidaysScreen() {
        rule.setContent {
            EgyptianLegalDeadlinesTheme {
                HolidaysScreenContent(
                    uiState = HolidaysUiState(holidays = sampleHolidays(), isLoading = false),
                    onRefreshClick = {},
                    onDismissSnackbar = {}
                )
            }
        }
        capture("holidays")
    }

    @Test
    fun savedScreen() {
        rule.setContent {
            EgyptianLegalDeadlinesTheme {
                SavedDeadlinesScreenContent(
                    uiState = DeadlineListUiState(
                        deadlines = listOf(
                            savedDeadline(
                                1, "١٢٣٤ لسنة ٢٠٢٦", "محمود عبد الرحمن", "تجديد الدعوى من الشطب",
                                LocalDate.of(2026, 11, 3), LocalDate.of(2027, 2, 27),
                                "المادة ٨٢ من قانون المرافعات المدنية والتجارية"
                            ),
                            savedDeadline(
                                2, "٨٧٦ لسنة ٢٠٢٥", "سامي فتحي", "استئناف حكم",
                                LocalDate.of(2026, 11, 18), LocalDate.of(2027, 1, 17),
                                "المادة ٢٣٢ من قانون المرافعات المدنية والتجارية"
                            ),
                            savedDeadline(
                                3, "٢٢١٠ لسنة ٢٠٢٦", "هدى الشربيني", "معارضة على حكم",
                                LocalDate.of(2026, 11, 29), LocalDate.of(2027, 1, 28),
                                "المادة ٤٠٠ من قانون المرافعات المدنية والتجارية"
                            )
                        ),
                        isLoading = false
                    ),
                    onDeleteClick = {},
                    onConfirmDelete = {},
                    onDismissDeleteConfirmation = {}
                )
            }
        }
        capture("saved")
    }
}
