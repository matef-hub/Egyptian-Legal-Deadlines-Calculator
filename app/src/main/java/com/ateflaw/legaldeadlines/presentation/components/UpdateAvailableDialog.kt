package com.ateflaw.legaldeadlines.presentation.components

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ateflaw.legaldeadlines.R
import com.ateflaw.legaldeadlines.domain.model.AppRelease

/**
 * A small, dismissible notice that a newer release exists. It only opens the
 * release page in a browser; the app never downloads or installs anything.
 */
@Composable
fun UpdateAvailableDialog(
    release: AppRelease,
    onOpenRelease: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Default.SystemUpdate,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        },
        title = {
            Text(
                text = stringResource(R.string.update_available_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = stringResource(R.string.update_available_message, release.versionName),
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = stringResource(R.string.update_available_note),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    openReleasePage(context, release.pageUrl)
                    onOpenRelease()
                }
            ) {
                Text(stringResource(R.string.update_open_release))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.update_later))
            }
        }
    )
}

/** Opens the release page in the user's browser. Any failure is ignored. */
fun openReleasePage(context: android.content.Context, pageUrl: String) {
    if (!pageUrl.startsWith("https://github.com/")) return
    try {
        context.startActivity(
            Intent(Intent.ACTION_VIEW, Uri.parse(pageUrl))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    } catch (_: ActivityNotFoundException) {
        // No browser on the device: leave the prompt closed and say nothing.
    } catch (_: Exception) {
        // A blocked or malformed intent must never crash the app.
    }
}
