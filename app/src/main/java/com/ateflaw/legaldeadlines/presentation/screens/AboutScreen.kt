package com.ateflaw.legaldeadlines.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ateflaw.legaldeadlines.BuildConfig
import com.ateflaw.legaldeadlines.R
import com.ateflaw.legaldeadlines.presentation.components.openReleasePage
import com.ateflaw.legaldeadlines.presentation.ui.theme.EgyptianLegalDeadlinesTheme
import com.ateflaw.legaldeadlines.presentation.viewmodel.ManualUpdateResult
import com.ateflaw.legaldeadlines.presentation.viewmodel.UpdateUiState
import androidx.compose.ui.platform.LocalContext

@Composable
fun AboutScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    updateState: UpdateUiState = UpdateUiState(),
    onCheckForUpdate: () -> Unit = {},
    onOpenRelease: () -> Unit = {}
) {
    val context = LocalContext.current
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.secondaryContainer,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.size(32.dp)
                )
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Text(
                        text = stringResource(R.string.about_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
        }

        AboutSection(
            title = stringResource(R.string.about_idea_title),
            paragraphs = listOf(stringResource(R.string.about_idea))
        )
        AboutSection(
            title = stringResource(R.string.about_how_title),
            paragraphs = listOf(
                stringResource(R.string.about_how_step_one),
                stringResource(R.string.about_how_step_two),
                stringResource(R.string.about_how_step_three),
                stringResource(R.string.about_how_step_four)
            )
        )
        AboutSection(
            title = stringResource(R.string.about_developer_title),
            paragraphs = listOf(
                stringResource(R.string.about_developer),
                stringResource(R.string.about_version, BuildConfig.VERSION_NAME)
            )
        )

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = stringResource(R.string.about_version, BuildConfig.VERSION_NAME),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                when (updateState.manualResult) {
                    ManualUpdateResult.UP_TO_DATE -> Text(
                        text = stringResource(R.string.update_up_to_date),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    ManualUpdateResult.FAILED -> Text(
                        text = stringResource(R.string.update_check_failed),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                    ManualUpdateResult.NEWER -> Text(
                        text = stringResource(
                            R.string.update_newer_found,
                            updateState.available?.versionName.orEmpty()
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    ManualUpdateResult.NONE -> Unit
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onCheckForUpdate,
                        enabled = !updateState.isChecking
                    ) {
                        Text(
                            text = if (updateState.isChecking) {
                                stringResource(R.string.update_checking)
                            } else {
                                stringResource(R.string.update_check_action)
                            }
                        )
                    }
                    if (updateState.manualResult == ManualUpdateResult.NEWER) {
                        TextButton(
                            onClick = {
                                updateState.available?.let { release ->
                                    openReleasePage(context, release.pageUrl)
                                    onOpenRelease()
                                }
                            }
                        ) {
                            Text(stringResource(R.string.update_open_release))
                        }
                    }
                }
            }
        }
        Text(
            text = stringResource(R.string.about_legal_note),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        TextButton(onClick = onBack) {
            Text(stringResource(R.string.btn_back))
        }
    }
}

@Composable
private fun AboutSection(title: String, paragraphs: List<String>) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            paragraphs.forEach { paragraph ->
                Text(text = paragraph, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AboutScreenPreview() {
    EgyptianLegalDeadlinesTheme {
        AboutScreen(onBack = {})
    }
}
