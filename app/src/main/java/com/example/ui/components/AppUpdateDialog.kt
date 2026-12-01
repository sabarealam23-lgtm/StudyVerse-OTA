package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.InstallMobile
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.update.AppUpdateUiState
import com.example.ui.theme.StudyVerseTheme
import java.io.File
import java.util.Locale

@Composable
fun AppUpdateDialog(
    state: AppUpdateUiState,
    canRequestPackageInstalls: Boolean,
    onDismissLater: () -> Unit,
    onStartUpdate: () -> Unit,
    onInstallApk: (File) -> Unit,
    onOpenInstallSettings: () -> Unit
) {
    when (state) {
        AppUpdateUiState.Hidden -> Unit

        is AppUpdateUiState.Available -> {
            AlertDialog(
                onDismissRequest = onDismissLater,
                icon = {
                    Icon(
                        imageVector = Icons.Rounded.SystemUpdate,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                },
                title = {
                    Text(
                        text = "New Update Available (v${state.info.versionName})",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                    )
                },
                text = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 260.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                            border = BorderStroke(1.dp, StudyVerseTheme.extended.cardBorder)
                        ) {
                            Text(
                                text = state.info.releaseNotes,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                        Text(
                            text = "Your chats, notes, study progress, and login stay preserved during this update.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = onStartUpdate,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("ota_update_now_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Download,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Update Now")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = onDismissLater,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("ota_update_later_button")
                    ) {
                        Text("Later")
                    }
                }
            )
        }

        is AppUpdateUiState.Downloading -> {
            val hasKnownTotal = state.totalBytes > 0L
            AlertDialog(
                onDismissRequest = onDismissLater,
                icon = {
                    Icon(
                        imageVector = Icons.Rounded.Download,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                },
                title = {
                    Text(
                        text = "Downloading Update (v${state.info.versionName})",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                    )
                },
                text = {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (hasKnownTotal) {
                            LinearProgressIndicator(
                                progress = { (state.progressPercent / 100f).coerceIn(0f, 1f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(50))
                                    .testTag("ota_download_progress_bar")
                            )
                        } else {
                            LinearProgressIndicator(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(50))
                                    .testTag("ota_download_progress_bar")
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (hasKnownTotal) "${state.progressPercent}%" else "Downloading...",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                            val sizeLabel = if (hasKnownTotal) {
                                "${formatMb(state.downloadedBytes)} / ${formatMb(state.totalBytes)}"
                            } else {
                                formatMb(state.downloadedBytes)
                            }
                            Text(
                                text = sizeLabel,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = "Installer will open automatically once download reaches 100%.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                confirmButton = {},
                dismissButton = {
                    TextButton(
                        onClick = onDismissLater,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("ota_download_cancel_button")
                    ) {
                        Text("Later")
                    }
                }
            )
        }

        is AppUpdateUiState.ReadyToInstall -> {
            AlertDialog(
                onDismissRequest = onDismissLater,
                icon = {
                    Icon(
                        imageVector = Icons.Rounded.InstallMobile,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                },
                title = {
                    Text(
                        text = "Update Ready (v${state.info.versionName})",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                    )
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        LinearProgressIndicator(
                            progress = { 1f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(50))
                        )
                        Text(
                            text = if (!canRequestPackageInstalls) {
                                "Download complete (100%). Allow StudyVerse to install updates in Settings, then tap Install."
                            } else if (state.launchError != null) {
                                "Download complete (100%). Tap Install below to open Android's package installer."
                            } else {
                                "Download complete (100%). Tap Install in the Android installer prompt to finish updating."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (!canRequestPackageInstalls) {
                            OutlinedButton(
                                onClick = onOpenInstallSettings,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .testTag("ota_allow_install_settings_button")
                            ) {
                                Text("Allow Install Permission")
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = { onInstallApk(state.apkFile) },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("ota_install_apk_button")
                    ) {
                        Text("Install")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = onDismissLater,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("ota_ready_later_button")
                    ) {
                        Text("Later")
                    }
                }
            )
        }

        is AppUpdateUiState.Error -> {
            AlertDialog(
                onDismissRequest = onDismissLater,
                icon = {
                    Icon(
                        imageVector = Icons.Rounded.WarningAmber,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error
                    )
                },
                title = {
                    Text(
                        text = "Update Download Failed",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                    )
                },
                text = {
                    Text(
                        text = state.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                confirmButton = {
                    Button(
                        onClick = onStartUpdate,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("ota_retry_button")
                    ) {
                        Text("Retry")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = onDismissLater,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("ota_error_later_button")
                    ) {
                        Text("Later")
                    }
                }
            )
        }
    }
}

private fun formatMb(bytes: Long): String {
    val mb = bytes.coerceAtLeast(0L) / (1024.0 * 1024.0)
    return String.format(Locale.US, "%.1f MB", mb)
}
