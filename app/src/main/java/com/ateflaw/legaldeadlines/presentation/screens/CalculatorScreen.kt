package com.ateflaw.legaldeadlines.presentation.screens

import com.ateflaw.legaldeadlines.domain.calculator.LegalRuleSafety
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.RemoveCircle
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import java.util.Locale
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ateflaw.legaldeadlines.domain.model.DeadlineResult
import com.ateflaw.legaldeadlines.domain.model.DistanceType
import com.ateflaw.legaldeadlines.domain.model.DurationUnit
import com.ateflaw.legaldeadlines.domain.model.LegalRule
import com.ateflaw.legaldeadlines.domain.model.StartRule
import com.ateflaw.legaldeadlines.presentation.components.CalculationResultCard
import com.ateflaw.legaldeadlines.presentation.components.HolidayStatusBar
import com.ateflaw.legaldeadlines.presentation.components.NoticeKind
import com.ateflaw.legaldeadlines.presentation.components.SweetAlertNotice
import com.ateflaw.legaldeadlines.presentation.ui.theme.EgyptianLegalDeadlinesTheme
import com.ateflaw.legaldeadlines.presentation.viewmodel.CalculatorViewModel
import com.ateflaw.legaldeadlines.presentation.viewmodel.MainUiState
import com.ateflaw.legaldeadlines.utils.DateFormatterUtils
import com.ateflaw.legaldeadlines.utils.DateFormatterUtils.toArabicDigits
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

@Composable
fun CalculatorScreen(
    viewModel: CalculatorViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    CalculatorScreenContent(
        uiState = uiState,
        onRuleSelected = viewModel::onRuleSelected,
        onAnnouncementDateChanged = viewModel::onAnnouncementDateChanged,
        onDistanceTypeChanged = viewModel::onDistanceTypeChanged,
        onAdditionalDistanceDaysChanged = viewModel::onAdditionalDistanceDaysChanged,
        onJudicialOrderInputChanged = viewModel::onJudicialOrderInputChanged,
        onCaseNumberChanged = viewModel::onCaseNumberChanged,
        onClientNameChanged = viewModel::onClientNameChanged,
        onCalculateDeadline = viewModel::calculateDeadline,
        onResetCalculation = viewModel::resetCalculation,
        onSaveCurrentDeadline = { days -> viewModel.saveCurrentDeadline(days) },
        onReminderDaysChanged = viewModel::onProactiveReminderDaysChanged,
        onDismissMessages = viewModel::dismissMessages,
        modifier = modifier
    )
}

@Composable
fun CalculatorScreenContent(
    modifier: Modifier = Modifier,
    uiState: MainUiState,
    onRuleSelected: (LegalRule?) -> Unit,
    onAnnouncementDateChanged: (LocalDate) -> Unit,
    onDistanceTypeChanged: (DistanceType) -> Unit = {},
    onJudicialOrderInputChanged: (String) -> Unit = {},
    onAdditionalDistanceDaysChanged: (String) -> Unit,
    onCaseNumberChanged: (String) -> Unit,
    onClientNameChanged: (String) -> Unit,
    onCalculateDeadline: () -> Unit,
    onResetCalculation: () -> Unit,
    onSaveCurrentDeadline: (Int?) -> Unit,
    onReminderDaysChanged: (Int?) -> Unit = {},
    onDismissMessages: () -> Unit
) {
    val scrollState = rememberScrollState()
    val resultScrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()
    var transientAlert by remember { mutableStateOf<String?>(null) }

    // Form focus requesters for automatic validation navigation
    val distanceFocusRequester = remember { FocusRequester() }
    val distanceAllowed = uiState.selectedRule?.allowsDistance != false

    var isRuleError by remember { mutableStateOf(false) }
    var ruleErrorText by remember { mutableStateOf<String?>(null) }
    var isDistanceError by remember { mutableStateOf(false) }
    var distanceErrorText by remember { mutableStateOf<String?>(null) }

    // Searchable dropdown state
    var searchQuery by remember { mutableStateOf("") }
    var isDropdownExpanded by remember { mutableStateOf(false) }
    var showDatePickerDialog by remember { mutableStateOf(false) }

    // Staggered Entrance Animation State
    var isScreenVisible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        isScreenVisible = true
    }

    val formAlpha by animateFloatAsState(
        targetValue = if (isScreenVisible) 1f else 0f,
        animationSpec = tween(durationMillis = 500, easing = FastOutSlowInEasing),
        label = "FormAlpha"
    )
    val formTranslationY by animateFloatAsState(
        targetValue = if (isScreenVisible) 0f else 80f,
        animationSpec = tween(durationMillis = 500, easing = FastOutSlowInEasing),
        label = "FormTranslationY"
    )

    // Collapsible sections state
    var isAdditionalDistanceExpanded by remember { mutableStateOf(false) }
    var isCaseDetailsExpanded by remember { mutableStateOf(false) }

    // Expand distance section automatically if distance days input is > 0
    LaunchedEffect(uiState.additionalDistanceDaysInput) {
        val days = uiState.additionalDistanceDaysInput.toIntOrNull() ?: 0
        if (days > 0) {
            isAdditionalDistanceExpanded = true
        }
    }

    // Expand case details automatically if fields are filled
    LaunchedEffect(uiState.caseNumber, uiState.clientName) {
        if (uiState.caseNumber.isNotBlank() || uiState.clientName.isNotBlank()) {
            isCaseDetailsExpanded = true
        }
    }

    // "احتساب جديد" also drops the form's own UI state: a leftover search query,
    // an open procedure dropdown, expanded sections or inline errors must not
    // carry over into the fresh calculation.
    LaunchedEffect(uiState.calculationSession) {
        if (uiState.calculationSession > 0) {
            searchQuery = ""
            isDropdownExpanded = false
            isAdditionalDistanceExpanded = false
            isCaseDetailsExpanded = false
            isRuleError = false
            ruleErrorText = null
            isDistanceError = false
            distanceErrorText = null
        }
    }

    val filteredRules by remember(uiState.rules, searchQuery) {
        derivedStateOf {
            filterLegalRules(uiState.rules, searchQuery, uiState.selectedRule)
        }
    }

    // Enter each screen at its top, also after "احتساب جديد".
    LaunchedEffect(uiState.result) {
        if (uiState.result != null) {
            resultScrollState.scrollTo(0)
        } else {
            scrollState.scrollTo(0)
        }
    }

    // The result is shown in its own scrollable page starting at the top.

    Box(modifier = modifier.fillMaxSize().clipToBounds()) {
        if (uiState.result != null) {
            // Dedicated result view prevents the form from appearing cut off above
            // the result and always starts at the top of the final deadline.
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(resultScrollState)
                    .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 16.dp)
            ) {
                CalculationResultCard(
                    modifier = Modifier,
                    result = uiState.result,
                    isSaved = uiState.isSavedSuccessfully,
                    initialReminderDays = uiState.proactiveReminderDays,
                    onReminderDaysChanged = onReminderDaysChanged,
                    onSaveClick = { days -> onSaveCurrentDeadline(days) },
                    onBackClick = { onResetCalculation() },
                    dateFocusModifier = Modifier
                )
            }
        } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 16.dp)
                .graphicsLayer {
                    alpha = formAlpha
                    translationY = formTranslationY
                },
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // 1. Top Holiday & Calendar Status Bar
            HolidayStatusBar(
                todayDate = uiState.todayDate,
                isTodayHoliday = uiState.isTodayHoliday,
                holidayName = uiState.todayHolidayName,
                loadedHolidaysCount = uiState.totalHolidaysCount
            )

            // 2. Calculation Input Form Card ("بيانات احتساب الميعاد")
            val cardElevation by animateDpAsState(
                targetValue = if (uiState.selectedRule != null) 4.dp else 2.dp,
                animationSpec = tween(durationMillis = 200),
                label = "FormCardElevation"
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = cardElevation)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Header
                    Text(
                        text = "بيانات احتساب الميعاد",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )

                    // -------------------------------------------------------------
                    // FIELD 1: Legal Action (الإجراء القانوني)
                    // -------------------------------------------------------------
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Gavel,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "الإجراء القانوني",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // The selected value is read-only. Search happens in a
                            // focusable Dialog window, not inside a popup menu.
                            Surface(
                                onClick = {
                                    searchQuery = ""
                                    isDropdownExpanded = true
                                },
                                modifier = Modifier.weight(1f).heightIn(min = 56.dp),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(
                                    1.dp,
                                    if (isRuleError) MaterialTheme.colorScheme.error
                                    else MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
                                ),
                                color = MaterialTheme.colorScheme.surface
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = uiState.selectedRule?.actionName?.toArabicDigits()
                                            ?: "اختر الإجراء القانوني",
                                        modifier = Modifier.weight(1f),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Icon(
                                        imageVector = Icons.Default.ArrowDropDown,
                                        contentDescription = null,
                                        modifier = Modifier.size(20.dp),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            if (uiState.selectedRule != null) {
                                IconButton(
                                    onClick = {
                                        onRuleSelected(null)
                                        searchQuery = ""
                                    },
                                    modifier = Modifier.size(44.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Clear,
                                        contentDescription = "مسح الإجراء"
                                    )
                                }
                            }
                        }

                        if (isRuleError) {
                            Text(
                                text = ruleErrorText ?: "يرجى اختيار الإجراء القانوني",
                                color = MaterialTheme.colorScheme.error,
                                fontWeight = FontWeight.SemiBold,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(start = 12.dp, top = 4.dp)
                            )
                        } else if (uiState.selectedRule != null) {
                            val rule = uiState.selectedRule
                            val durationLabel = if (rule.unit == DurationUnit.DAYS && rule.duration > 10L)
                                "يومًا" else rule.unit.arabicDisplayName
                            Text(
                                text = ("الميعاد المحدد: ${rule.duration} $durationLabel (${rule.lawArticle})").toArabicDigits(),
                                color = MaterialTheme.colorScheme.secondary,
                                fontWeight = FontWeight.Medium,
                                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 20.sp),
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }

                    // -------------------------------------------------------------
                    // FIELD 2: Trigger Event Date (تاريخ الواقعة المنشئة للميعاد)
                    // -------------------------------------------------------------
                    val triggerLabel = uiState.selectedRule?.eventLabel?.ifBlank { null }
                        ?: "تاريخ الواقعة المنشئة للميعاد"

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CalendarMonth,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = triggerLabel.toArabicDigits(),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        if (uiState.selectedRule != null && uiState.selectedRule.startRule == StartRule.NEXT_DAY) {
                            Text(
                                text = "يبدأ العد من اليوم التالي لتاريخ الواقعة المسجل.".toArabicDigits(),
                                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 20.sp),
                                color = MaterialTheme.colorScheme.primary,
                                fontSize = 12.sp
                            )
                        }

                        val dateFormattedDisplay = DateFormatterUtils.formatArabicFullDate(uiState.announcementDate)
                        OutlinedTextField(
                            value = dateFormattedDisplay,
                            onValueChange = {},
                            readOnly = true,
                            trailingIcon = {
                                IconButton(onClick = { showDatePickerDialog = true }) {
                                    Icon(
                                        imageVector = Icons.Default.CalendarMonth,
                                        contentDescription = "اختر التاريخ",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                            )
                        )
                    }

                    // -------------------------------------------------------------
                    // COLLAPSIBLE 1: Extra Distance (ميعاد مسافة الطريق - المواد 16 و17)
                    // -------------------------------------------------------------
                    val distanceArrowRotation by animateFloatAsState(
                        targetValue = if (isAdditionalDistanceExpanded) 180f else 0f,
                        animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
                        label = "DistanceArrowRotation"
                    )

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .border(
                                width = 1.dp,
                                color = if (isAdditionalDistanceExpanded) MaterialTheme.colorScheme.primary.copy(alpha = 0.3f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(12.dp)
                            ),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            // Header Toggle
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("distance_section_toggle")
                                    .clickable(enabled = distanceAllowed) {
                                        isAdditionalDistanceExpanded = !isAdditionalDistanceExpanded
                                    }
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isAdditionalDistanceExpanded) Icons.Default.RemoveCircle else Icons.Default.Straighten,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Column {
                                        Text(
                                            text = "ميعاد المسافة",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = if (uiState.selectedRule?.isShatbRenewal == true) {
                                                "لا تُضاف أيام مسافة تلقائيًا لتجديد الدعوى من الشطب"
                                            } else if (!distanceAllowed) {
                                                "لا يطبق ميعاد المسافة على هذا الإجراء"
                                            } else uiState.distanceType.arabicDisplayName.toArabicDigits(),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                Icon(
                                    imageVector = Icons.Default.KeyboardArrowDown,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.graphicsLayer { rotationZ = distanceArrowRotation }
                                )
                            }

                            // Expanded Content
                            AnimatedVisibility(
                                visible = isAdditionalDistanceExpanded && distanceAllowed,
                                enter = expandVertically(animationSpec = tween(200, easing = FastOutSlowInEasing)) + fadeIn(animationSpec = tween(200)),
                                exit = shrinkVertically(animationSpec = tween(180, easing = FastOutSlowInEasing)) + fadeOut(animationSpec = tween(180))
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 8.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = "اختر نوع ميعاد المسافة الواجب تطبيقه وفقاً لقانون المرافعات:",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = FontWeight.Medium
                                    )

                                    Column(
                                        modifier = Modifier.selectableGroup(),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        DistanceType.entries.forEach { type ->
                                            val selected = uiState.distanceType == type
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = if (selected) MaterialTheme.colorScheme.primaryContainer
                                                    else MaterialTheme.colorScheme.surface,
                                                border = BorderStroke(
                                                    1.dp,
                                                    if (selected) MaterialTheme.colorScheme.primary
                                                    else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                                                )
                                            ) {
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .heightIn(min = 48.dp)
                                                        .testTag("distance_type_${type.name}")
                                                        .selectable(
                                                            selected = selected,
                                                            role = Role.RadioButton,
                                                            onClick = {
                                                                onDistanceTypeChanged(type)
                                                                isDistanceError = false
                                                                distanceErrorText = null
                                                            }
                                                        )
                                                        .padding(horizontal = 8.dp, vertical = 4.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    RadioButton(selected = selected, onClick = null)
                                                    Text(
                                                        text = type.arabicDisplayName.toArabicDigits(),
                                                        modifier = Modifier.weight(1f),
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                                                            else MaterialTheme.colorScheme.onSurface
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    if (uiState.distanceType != DistanceType.NONE) {
                                        Text(
                                            text = uiState.distanceType.statutoryBasis.toArabicDigits(),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    val editableDistanceDays = uiState.distanceType == DistanceType.LOCAL ||
                                        uiState.distanceType == DistanceType.ABROAD_JUDICIAL_REDUCTION
                                    if (editableDistanceDays) {
                                        OutlinedTextField(
                                            value = uiState.additionalDistanceDaysInput,
                                            onValueChange = {
                                                onAdditionalDistanceDaysChanged(it)
                                                isDistanceError = false
                                                distanceErrorText = null
                                            },
                                            label = {
                                                Text(
                                                    if (uiState.distanceType == DistanceType.LOCAL) "أيام المسافة المحلية"
                                                    else "أيام المسافة المقررة بالأمر القضائي"
                                                )
                                            },
                                            suffix = { Text("يوم") },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            isError = isDistanceError,
                                            supportingText = {
                                                Text(
                                                    distanceErrorText ?: if (uiState.distanceType == DistanceType.LOCAL)
                                                        "من ٠ إلى ٤ أيام وفق المسافة الفعلية."
                                                    else "أدخل المدة الواردة بالأمر القضائي: من ١ إلى ٥٩ يومًا.",
                                                    color = if (isDistanceError) MaterialTheme.colorScheme.error
                                                        else MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("distance_days_input")
                                                .focusRequester(distanceFocusRequester),
                                            shape = RoundedCornerShape(10.dp),
                                            singleLine = true
                                        )
                                    } else {
                                        Text(
                                            text = "أيام المسافة المطبقة: ${uiState.distanceType.statutoryDays ?: 0} يوم".toArabicDigits(),
                                            modifier = Modifier.testTag("fixed_distance_days"),
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }

                                    if (uiState.distanceType == DistanceType.ABROAD_JUDICIAL_REDUCTION) {
                                        OutlinedTextField(
                                            value = uiState.judicialOrderInput,
                                            onValueChange = onJudicialOrderInputChanged,
                                            label = { Text("رقم الأمر القضائي وبياناته *") },
                                            supportingText = { Text("يلزم تسجيل بيانات الأمر الذي أنقص ميعاد المسافة.") },
                                            modifier = Modifier.fillMaxWidth().testTag("judicial_order_input"),
                                            shape = RoundedCornerShape(10.dp),
                                            minLines = 2,
                                            maxLines = 4
                                        )
                                    }

                                    // Reset / Remove Row
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                onDistanceTypeChanged(DistanceType.NONE)
                                                onAdditionalDistanceDaysChanged("0")
                                                isAdditionalDistanceExpanded = false
                                            }
                                            .padding(vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Start
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "إلغاء ميعاد المسافة",
                                            tint = MaterialTheme.colorScheme.error,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "إلغاء ميعاد المسافة (العودة للوضع الافتراضي)",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // -------------------------------------------------------------
                    // COLLAPSIBLE 2: Case Details (بيانات القضية - اختياري)
                    // -------------------------------------------------------------
                    val caseDetailsArrowRotation by animateFloatAsState(
                        targetValue = if (isCaseDetailsExpanded) 180f else 0f,
                        animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
                        label = "CaseDetailsArrowRotation"
                    )

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .border(
                                width = 1.dp,
                                color = if (isCaseDetailsExpanded) MaterialTheme.colorScheme.primary.copy(alpha = 0.3f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(12.dp)
                            ),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            // Header Toggle
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { isCaseDetailsExpanded = !isCaseDetailsExpanded }
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Folder,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = "بيانات القضية (اختياري)",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }

                                Icon(
                                    imageVector = Icons.Default.KeyboardArrowDown,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.graphicsLayer { rotationZ = caseDetailsArrowRotation }
                                )
                            }

                            // Expanded Content
                            AnimatedVisibility(
                                visible = isCaseDetailsExpanded,
                                enter = expandVertically(animationSpec = tween(200, easing = FastOutSlowInEasing)) + fadeIn(animationSpec = tween(200)),
                                exit = shrinkVertically(animationSpec = tween(180, easing = FastOutSlowInEasing)) + fadeOut(animationSpec = tween(180))
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 8.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    OutlinedTextField(
                                        value = uiState.caseNumber,
                                        onValueChange = { onCaseNumberChanged(it) },
                                        placeholder = { Text("رقم القضية / الدعوى") },
                                        leadingIcon = {
                                            Icon(imageVector = Icons.Default.Folder, contentDescription = null)
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(10.dp),
                                        singleLine = true,
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                                            unfocusedContainerColor = MaterialTheme.colorScheme.surface
                                        )
                                    )

                                    OutlinedTextField(
                                        value = uiState.clientName,
                                        onValueChange = { onClientNameChanged(it) },
                                        placeholder = { Text("اسم الموكل / الخصم") },
                                        leadingIcon = {
                                            Icon(imageVector = Icons.Default.Person, contentDescription = null)
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(10.dp),
                                        singleLine = true,
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                                            unfocusedContainerColor = MaterialTheme.colorScheme.surface
                                        )
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    // -------------------------------------------------------------
                    // MAIN ACTION BUTTON: Calculate (احسب الميعاد)
                    // -------------------------------------------------------------
                    val calculateButtonInteractionSource = remember { MutableInteractionSource() }
                    val isCalculatePressed by calculateButtonInteractionSource.collectIsPressedAsState()
                    val calculateButtonScale by animateFloatAsState(
                        targetValue = if (isCalculatePressed) 0.97f else 1.0f,
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                        label = "CalculateButtonScale"
                    )

                    Button(
                        onClick = {
                            if (uiState.selectedRule == null) {
                                isRuleError = true
                                ruleErrorText = "يرجى اختيار الإجراء القانوني أولاً من القائمة"
                                isDropdownExpanded = true
                                coroutineScope.launch {
                                    scrollState.animateScrollTo(0)
                                    transientAlert = "يجب اختيار الإجراء القانوني أولًا."
                                }
                            } else {
                                val distanceDays = uiState.additionalDistanceDaysInput.toIntOrNull()
                                if (uiState.additionalDistanceDaysInput.isNotBlank() && distanceDays == null) {
                                    isDistanceError = true
                                    distanceErrorText = "يرجى إدخال أرقام صحيحة لميعاد المسافة"
                                    coroutineScope.launch {
                                        scrollState.animateScrollTo(150)
                                        try {
                                            distanceFocusRequester.requestFocus()
                                        } catch (_: Exception) {}
                                        transientAlert = "يرجى تصحيح أيام المسافة أولًا."
                                    }
                                } else {
                                    isRuleError = false
                                    ruleErrorText = null
                                    isDistanceError = false
                                    distanceErrorText = null
                                    onCalculateDeadline()
                                }
                            }
                        },
                        interactionSource = calculateButtonInteractionSource,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .graphicsLayer {
                                scaleX = calculateButtonScale
                                scaleY = calculateButtonScale
                            },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        ),
                        enabled = !uiState.isCalculating
                    ) {
                        if (uiState.isCalculating) {
                            CircularProgressIndicator(
                                color = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(24.dp)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Calculate,
                                contentDescription = null,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = if (uiState.selectedRule?.reviewStatus == "VERIFIED_ACCURATE") "احسب الميعاد" else "احسب تاريخًا استرشاديًا",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }


        }
        } // End of editable input form

        // Dialog-style feedback, no persistent error banner or snackbar.
        SweetAlertNotice(
            message = uiState.errorMessage ?: transientAlert ?: uiState.successMessage,
            kind = if (uiState.errorMessage != null || transientAlert != null) {
                NoticeKind.ERROR
            } else NoticeKind.SUCCESS,
            onDismiss = {
                transientAlert = null
                onDismissMessages()
            }
        )
    }

    if (isDropdownExpanded) {
        // Dialog has its own focusable window: unlike a non-editable exposed
        // dropdown, its editable search field can acquire IME focus.
        Dialog(onDismissRequest = { isDropdownExpanded = false }) {
            val dialogKeyboardController = LocalSoftwareKeyboardController.current
            val dialogWindowInfo = LocalWindowInfo.current
            val searchFocusRequester = remember { FocusRequester() }
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "اختيار الإجراء القانوني",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        IconButton(onClick = {
                            isDropdownExpanded = false
                            dialogKeyboardController?.hide()
                        }) {
                            Icon(Icons.Default.Close, contentDescription = "إغلاق البحث")
                        }
                    }
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("legal_procedure_search_input")
                            .focusRequester(searchFocusRequester),
                        placeholder = { Text("ابحث باسم الإجراء أو رقم المادة") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyMedium,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Text,
                            imeAction = ImeAction.Search
                        ),
                        shape = RoundedCornerShape(10.dp)
                    )
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth().heightIn(max = 320.dp),
                        contentPadding = PaddingValues(bottom = 4.dp)
                    ) {
                        if (filteredRules.isEmpty()) {
                            item {
                                Text(
                                    text = "لا توجد إجراءات مطابقة للبحث",
                                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                                    style = MaterialTheme.typography.bodyMedium,
                                    textAlign = TextAlign.Center
                                )
                            }
                        } else {
                            items(filteredRules, key = { it.id }) { rule ->
                                val needsTime = LegalRuleSafety.kind(rule) == LegalRuleSafety.CalculationKind.EXACT_HOURS
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable(enabled = !needsTime) {
                                            onRuleSelected(rule)
                                            isRuleError = false
                                            ruleErrorText = null
                                            searchQuery = ""
                                            isDropdownExpanded = false
                                            dialogKeyboardController?.hide()
                                        }
                                        .padding(horizontal = 8.dp, vertical = 12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = rule.actionName.toArabicDigits(),
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = if (needsTime) "يتطلب ساعة الواقعة. راجع ${rule.lawArticle.toArabicDigits()}."
                                            else "المدة: ${rule.duration.toString().toArabicDigits()} ${rule.unit.arabicDisplayName} — ${rule.lawArticle.toArabicDigits()}",
                                        style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                HorizontalDivider(
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                                )
                            }
                        }
                    }
                }
            }
            LaunchedEffect(dialogWindowInfo) {
                // Input-method focus must be requested after the Dialog window
                // actually receives focus, not after an arbitrary delay.
                snapshotFlow { dialogWindowInfo.isWindowFocused }.first { it }
                searchFocusRequester.requestFocus()
                dialogKeyboardController?.show()
            }
        }
    }

    // Do not show a warning dialog when registering/calculating a deadline.
    // Important legal review comments remain visible with the relevant article
    // in the catalog; explicit errors and save success retain 5-second notices.

    // DatePickerDialog Component
    if (showDatePickerDialog) {
        val initialEpochMillis = uiState.announcementDate
            .atStartOfDay(ZoneOffset.UTC)
            .toInstant()
            .toEpochMilli()
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialEpochMillis)

        DatePickerDialog(
            onDismissRequest = { showDatePickerDialog = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val selectedLocalDate = Instant.ofEpochMilli(millis)
                                .atZone(ZoneOffset.UTC)
                                .toLocalDate()
                            onAnnouncementDateChanged(selectedLocalDate)
                        }
                        showDatePickerDialog = false
                    }
                ) {
                    Text("تأكيد")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePickerDialog = false }) {
                    Text("إلغاء")
                }
            }
        ) {
            val baseContext = LocalContext.current
            val arabicLocale = remember { Locale.forLanguageTag("ar-EG-u-nu-arab") }
            val currentConfiguration = LocalConfiguration.current
            val arabicConfiguration = remember(currentConfiguration) {
                Configuration(currentConfiguration).apply {
                    setLocale(arabicLocale)
                    setLayoutDirection(arabicLocale)
                }
            }
            val arabicContext = remember(baseContext, arabicConfiguration) {
                baseContext.createConfigurationContext(arabicConfiguration)
            }
            CompositionLocalProvider(
                LocalContext provides arabicContext,
                LocalConfiguration provides arabicConfiguration
            ) {
                DatePicker(state = datePickerState)
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 360, fontScale = 1.15f, name = "Long RTL legal procedure")
@Composable
fun CalculatorScreenPreview() {
    val sampleRule = LegalRule(
        id = 1,
        actionName = "استئناف الأحكام الصادرة في الدعاوى المدنية والتجارية",
        duration = 40,
        unit = DurationUnit.DAYS,
        lawArticle = "المادة 227 مرافعات",
        notes = "يحتسب من اليوم التالي لتاريخ صدور الحكم"
    )

    val sampleUiState = MainUiState(
        rules = listOf(sampleRule),
        selectedRule = sampleRule,
        announcementDate = LocalDate.now(),
        todayDate = LocalDate.now(),
        totalHolidaysCount = 12
    )

    EgyptianLegalDeadlinesTheme {
        CalculatorScreenContent(
            uiState = sampleUiState,
            onRuleSelected = {},
            onAnnouncementDateChanged = {},
            onAdditionalDistanceDaysChanged = {},
            onCaseNumberChanged = {},
            onClientNameChanged = {},
            onCalculateDeadline = {},
            onResetCalculation = {},
            onSaveCurrentDeadline = { _ -> },
            onDismissMessages = {}
        )
    }
}

@Preview(showBackground = true, name = "With Result")
@Composable
fun CalculatorScreenWithResultPreview() {
    val fixedDate = LocalDate.of(2026, 9, 12)
    val sampleRule = LegalRule(
        id = 1,
        actionName = "صحيفة دعوى",
        duration = 13,
        unit = DurationUnit.DAYS,
        lawArticle = "قانون المرافعات"
    )

    val sampleResult = DeadlineResult(
        startDate = fixedDate,
        provisionalDate = fixedDate.plusDays(13),
        duration = 13,
        unit = DurationUnit.DAYS,
        ruleDistanceDays = 15,
        additionalDistanceDays = 0,
        totalDistanceDays = 15,
        excludedDays = emptyList(),
        finalDeadline = fixedDate.plusDays(13),
        explanation = "تم احتساب الميعاد وفقًا للقاعدة القانونية المحددة مع مراعاة الإجازات والعطلات الرسمية.",
        lawArticle = sampleRule.lawArticle,
        notes = "",
        actionSummary = "صحيفة دعوى"
    )

    val sampleUiState = MainUiState(
        rules = listOf(sampleRule),
        selectedRule = sampleRule,
        result = sampleResult,
        announcementDate = fixedDate,
        todayDate = fixedDate
    )

    EgyptianLegalDeadlinesTheme {
        CalculatorScreenContent(
            uiState = sampleUiState,
            onRuleSelected = {},
            onAnnouncementDateChanged = {},
            onAdditionalDistanceDaysChanged = {},
            onCaseNumberChanged = {},
            onClientNameChanged = {},
            onCalculateDeadline = {},
            onResetCalculation = {},
            onSaveCurrentDeadline = { _ -> },
            onDismissMessages = {}
        )
    }
}
