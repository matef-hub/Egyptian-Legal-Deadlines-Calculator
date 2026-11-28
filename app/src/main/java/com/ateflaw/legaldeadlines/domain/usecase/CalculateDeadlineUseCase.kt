package com.ateflaw.legaldeadlines.domain.usecase

import com.ateflaw.legaldeadlines.domain.calculator.CourtDayClassifier
import com.ateflaw.legaldeadlines.domain.calculator.CourtDayType
import com.ateflaw.legaldeadlines.domain.calculator.LegalDeadlineCalculator
import com.ateflaw.legaldeadlines.domain.calculator.LegalRuleSafety
import com.ateflaw.legaldeadlines.domain.model.DeadlineResult
import com.ateflaw.legaldeadlines.domain.model.DistanceType
import com.ateflaw.legaldeadlines.domain.model.LegalRule
import com.ateflaw.legaldeadlines.domain.model.Holiday
import com.ateflaw.legaldeadlines.domain.repository.HolidayRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDate

/**
 * UseCase to execute procedural deadline calculations leveraging the repository holiday data.
 * Highly optimized with in-memory lookup for instantaneous zero-latency calculations.
 */
class CalculateDeadlineUseCase(
    private val calculator: LegalDeadlineCalculator = LegalDeadlineCalculator(),
    private val holidayRepository: HolidayRepository
) {
    suspend operator fun invoke(
        announcementDate: LocalDate,
        rule: LegalRule,
        distanceType: DistanceType = DistanceType.NONE,
        additionalDistanceDays: Int = 0,
        judicialOrderDetails: String? = null
    ): DeadlineResult = withContext(Dispatchers.Default) {
        val reviewWarnings = LegalRuleSafety.previewWarnings(rule, announcementDate)
        val holidaysList = withContext(Dispatchers.IO) {
            holidayRepository.getAllHolidaysList()
        }
        // Only sourced, verified decisions participate in court-day extensions.
        val officialHolidays = holidaysList.filter(Holiday::isVerifiedOfficial)
        val holidayMap: Map<LocalDate, String> = officialHolidays.associate { it.holidayDate to it.name }

        val result = calculator.calculate(
            announcementDate = announcementDate,
            rule = rule,
            distanceType = distanceType,
            additionalDistanceDays = additionalDistanceDays,
            judicialOrderDetails = judicialOrderDetails,
            isHolidayProvider = { date ->
                val name = holidayMap[date]
                Pair(name != null, name)
            }
        )

        // Published holiday dates do not establish the full calendar for each court.
        val holidayWarnings = if (rule.extensionPolicy == "ARTICLE_18_COURTS") {
            val recordedYears = officialHolidays.map { it.holidayDate.year }.toSet()
            val missingYears = (announcementDate.year..result.finalDeadline.year)
                .filterNot(recordedYears::contains)
            buildList {
                if (missingYears.isNotEmpty()) {
                    add("لا توجد قرارات عطلات مسجلة لسنوات ${missingYears.joinToString("، ")}.")
                }
                add("تحقّق من اكتمال قرارات العطلات والإغلاقات الخاصة بالجهة المختصة قبل الاعتماد على التاريخ.")
            }
        } else {
            listOf("يُعرض انتهاء المدة دون ترحيل تلقائي. راجع قواعد الجهة المختصة.")
        }

        // Estimated dates never extend the deadline on their own; if confirming them would
        // move the final day, say so loudly instead of failing silently in either direction.
        val estimatedWarnings = if (rule.extensionPolicy == "ARTICLE_18_COURTS") {
            val estimatedByDate = holidaysList
                .filter { it.verificationStatus == "ESTIMATED" }
                .associate { it.holidayDate to it.name }
            if (estimatedByDate.isEmpty()) {
                emptyList()
            } else {
                var cursor = result.finalDeadline
                val affected = mutableListOf<Pair<LocalDate, String>>()
                var guard = 0
                while (guard < 370) {
                    guard++
                    val estimatedName = estimatedByDate[cursor]
                    when {
                        estimatedName != null -> {
                            affected += cursor to estimatedName
                            cursor = cursor.plusDays(1)
                        }
                        holidayMap.containsKey(cursor) -> cursor = cursor.plusDays(1)
                        CourtDayClassifier.classify(cursor, false) == CourtDayType.WEEKLY_REST ->
                            cursor = cursor.plusDays(1)
                        else -> break
                    }
                }
                if (affected.isEmpty()) {
                    emptyList()
                } else {
                    val names = affected.joinToString("، ") { (day, name) -> "$name ($day)" }
                    listOf(
                        "النتيجة تعتمد على عطلات تقديرية لم يصدر بها قرار رسمي: $names. " +
                            "إن صدر القرار مؤكداً لها يمتد الميعاد إلى $cursor. " +
                            "راجع التاريخ الرسمي قبل الميعاد بأسبوع."
                    )
                }
            }
        } else {
            emptyList()
        }

        result.copy(
            explanation = "تاريخ حسابي للمراجعة.\n" + result.explanation,
            warnings = (reviewWarnings + result.warnings + holidayWarnings + estimatedWarnings).distinct(),
            isProvisional = true
        )
    }

    suspend operator fun invoke(
        announcementDate: LocalDate,
        rule: LegalRule,
        additionalDistanceDays: Int
    ): DeadlineResult {
        val distanceType = when {
            additionalDistanceDays <= 0 -> DistanceType.NONE
            additionalDistanceDays <= 4 -> DistanceType.LOCAL
            additionalDistanceDays == 15 -> DistanceType.BORDER_AREA
            additionalDistanceDays == 60 -> DistanceType.ABROAD
            else -> DistanceType.LOCAL
        }
        return invoke(
            announcementDate = announcementDate,
            rule = rule,
            distanceType = distanceType,
            additionalDistanceDays = additionalDistanceDays
        )
    }
}
