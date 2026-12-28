package dev.felima.motum.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material3.*
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.felima.motum.R
import dev.felima.motum.UpdateStatus
import dev.felima.motum.data.remote.dto.VersionDto
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)
@Composable
fun UpdateModal(
    status: UpdateStatus,
    progress: Float,
    currentStage: String,
    versionInfo: VersionDto?,
    onStatusChange: (UpdateStatus) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded)
    )

    LaunchedEffect(progress, status) {
        if (progress >= 1.0f && status == UpdateStatus.DOWNLOADING) {
            delay(500)
            onStatusChange(UpdateStatus.READY_TO_INSTALL)
        }
    }

    ModalBottomSheet(
        onDismissRequest = {
            if (status != UpdateStatus.DOWNLOADING) {
                if (status != UpdateStatus.AVAILABLE && status != UpdateStatus.INCOMPATIBLE) {
                    onStatusChange(UpdateStatus.IDLE)
                }
                onDismiss()
            }
        },
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        AnimatedContent(
            targetState = status,
            transitionSpec = {
                fadeIn(tween(300)) togetherWith fadeOut(tween(300))
            },
            label = "UpdateModalTransitions"
        ) { currentStatus ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
                    .padding(bottom = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                when (currentStatus) {
                    UpdateStatus.AVAILABLE -> UpdateAvailableContent(
                        versionInfo = versionInfo,
                        isIncompatible = false,
                        onDismiss = onDismiss,
                        onUpdateClick = { onStatusChange(UpdateStatus.DOWNLOADING) }
                    )

                    UpdateStatus.INCOMPATIBLE -> UpdateAvailableContent(
                        versionInfo = versionInfo,
                        isIncompatible = true,
                        onDismiss = onDismiss,
                        onUpdateClick = {}
                    )

                    UpdateStatus.DOWNLOADING -> UpdateDownloadingContent(progress, currentStage)

                    UpdateStatus.READY_TO_INSTALL -> UpdateReadyContent(
                        onDismiss = {
                            onStatusChange(UpdateStatus.IDLE)
                            onDismiss()
                        }
                    )

                    UpdateStatus.FAILED -> UpdateFailedContent(
                        onDismiss = {
                            onStatusChange(UpdateStatus.IDLE)
                            onDismiss()
                        },
                        onRetry = {
                            onStatusChange(UpdateStatus.DOWNLOADING)
                        }
                    )

                    UpdateStatus.IDLE -> {}
                }
            }
        }
    }
}

@Composable
fun UpdateAvailableContent(
    versionInfo: VersionDto?,
    isIncompatible: Boolean,
    onDismiss: () -> Unit,
    onUpdateClick: () -> Unit
) {
    var expandedDetails by remember { mutableStateOf(false) }

    Icon(
        imageVector = if (isIncompatible) Icons.Default.WarningAmber else Icons.Outlined.CloudDownload,
        contentDescription = stringResource(
            id = if (isIncompatible) R.string.updater_title_incompatible else R.string.update_available
        ),
        tint = if (isIncompatible) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(48.dp)
    )
    Spacer(modifier = Modifier.height(16.dp))
    Text(
        text = stringResource(
            id = if (isIncompatible) R.string.updater_title_incompatible else R.string.updater_title_available
        ),
        style = MaterialTheme.typography.headlineSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.Center
    )
    Spacer(modifier = Modifier.height(16.dp))

    if (isIncompatible) {
        Surface(
            color = MaterialTheme.colorScheme.errorContainer,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = stringResource(R.string.updater_msg_incompatible),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.padding(16.dp)
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
    }

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerHighest,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize()
    ) {
        Column(modifier = Modifier.padding(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 8.dp)) {
            versionInfo?.updateSummary?.let { summary ->
                if (summary.newVehiclesCount > 0) {
                    Text(
                        text = "• " + pluralStringResource(
                            R.plurals.updater_changelog_vehicles,
                            summary.newVehiclesCount,
                            summary.newVehiclesCount
                        ),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                if (summary.newEnginesCount > 0) {
                    Text(
                        text = "• " + pluralStringResource(
                            R.plurals.updater_changelog_engines,
                            summary.newEnginesCount,
                            summary.newEnginesCount
                        ),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                if (summary.newPlatformsCount > 0) {
                    Text(
                        text = "• " + pluralStringResource(
                            R.plurals.updater_changelog_platforms,
                            summary.newPlatformsCount,
                            summary.newPlatformsCount
                        ),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                if (summary.bugFixes) {
                    Text(
                        text = "• " + stringResource(R.string.updater_changelog_bug_fixes),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                if (summary.highlights.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { expandedDetails = !expandedDetails }
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (expandedDetails) {
                                stringResource(R.string.updater_changelog_hide_details)
                            } else {
                                stringResource(R.string.updater_changelog_view_details)
                            },
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Icon(
                            imageVector = if (expandedDetails) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }

                    if (expandedDetails) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp)
                        ) {
                            summary.highlights.forEach { highlight ->
                                Text(
                                    text = "- $highlight",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(start = 8.dp, bottom = 4.dp)
                                )
                            }
                        }
                    }
                }
            } ?: Text(
                text = stringResource(R.string.updater_changelog_loading),
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }
    }
    Spacer(modifier = Modifier.height(32.dp))

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        val dismissInteractionSource = remember { MutableInteractionSource() }
        val isDismissPressed by dismissInteractionSource.collectIsPressedAsState()
        val isDismissHovered by dismissInteractionSource.collectIsHoveredAsState()
        val dismissCornerRadius by animateDpAsState(
            targetValue = if (isDismissPressed || isDismissHovered) 12.dp else 50.dp,
            animationSpec = tween(250),
            label = "DismissCornerRadiusAnimation"
        )
        OutlinedButton(
            onClick = onDismiss,
            interactionSource = dismissInteractionSource,
            shape = RoundedCornerShape(dismissCornerRadius),
        ) {
            Text(stringResource(R.string.updater_button_dismiss), color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        val updateInteractionSource = remember { MutableInteractionSource() }
        val isUpdatePressed by updateInteractionSource.collectIsPressedAsState()
        val isUpdateHovered by updateInteractionSource.collectIsHoveredAsState()

        val updateCornerRadius by animateDpAsState(
            targetValue = if (isUpdatePressed || isUpdateHovered) 12.dp else 50.dp,
            animationSpec = tween(250),
            label = "UpdateCornerRadiusAnimation"
        )
        Button(
            onClick = onUpdateClick,
            enabled = !isIncompatible,
            interactionSource = updateInteractionSource,
            shape = RoundedCornerShape(updateCornerRadius),
        ) {
            Text(stringResource(R.string.updater_button_update))
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun UpdateDownloadingContent(progress: Float, currentStage: String) {
    Icon(
        imageVector = Icons.Default.CloudSync,
        contentDescription = null,
        modifier = Modifier.size(48.dp),
        tint = MaterialTheme.colorScheme.secondary
    )
    Spacer(modifier = Modifier.height(16.dp))
    Text(
        text = stringResource(R.string.updater_status_downloading),
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Medium,
    )
    Spacer(modifier = Modifier.height(24.dp))

    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 1000),
        label = "ProgressAnimation"
    )
    LinearWavyProgressIndicator(
        progress = { animatedProgress },
        modifier = Modifier
            .fillMaxWidth()
            .height(12.dp),
        color = MaterialTheme.colorScheme.primary,
        trackColor = MaterialTheme.colorScheme.surfaceVariant
    )
    Spacer(modifier = Modifier.height(16.dp))
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = currentStage,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = "${(progress * 100).toInt()}%",
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
fun UpdateReadyContent(onDismiss: () -> Unit) {
    Icon(
        imageVector = Icons.Default.CloudDone,
        contentDescription = null,
        modifier = Modifier.size(64.dp),
        tint = MaterialTheme.colorScheme.primary
    )
    Spacer(modifier = Modifier.height(16.dp))
    Text(
        text = stringResource(R.string.updater_title_complete),
        style = MaterialTheme.typography.headlineSmall,
        fontWeight = FontWeight.Bold,
    )
    Spacer(modifier = Modifier.height(8.dp))
    Text(
        text = stringResource(R.string.updater_msg_complete),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Spacer(modifier = Modifier.height(32.dp))

    val finalInteractionSource = remember { MutableInteractionSource() }
    val isFinalPressed by finalInteractionSource.collectIsPressedAsState()
    val isFinalHovered by finalInteractionSource.collectIsHoveredAsState()
    val finalCornerRadius by animateDpAsState(
        targetValue = if (isFinalPressed || isFinalHovered) 12.dp else 50.dp,
        animationSpec = tween(250),
        label = "FinalCornerRadiusAnimation"
    )

    Button(
        onClick = onDismiss,
        interactionSource = finalInteractionSource,
        shape = RoundedCornerShape(finalCornerRadius),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(stringResource(R.string.updater_button_complete))
    }
}

@Composable
fun UpdateFailedContent(onDismiss: () -> Unit, onRetry: () -> Unit) {
    Icon(
        imageVector = Icons.Default.ErrorOutline,
        contentDescription = "Update Failed",
        modifier = Modifier.size(64.dp),
        tint = MaterialTheme.colorScheme.error
    )
    Spacer(modifier = Modifier.height(16.dp))
    Text(
        text = stringResource(R.string.updater_title_failed),
        style = MaterialTheme.typography.headlineSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.error
    )
    Spacer(modifier = Modifier.height(8.dp))
    Text(
        text = stringResource(R.string.updater_msg_failed_unknown),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center
    )
    Spacer(modifier = Modifier.height(32.dp))

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        val dismissInteractionSource = remember { MutableInteractionSource() }
        val isDismissPressed by dismissInteractionSource.collectIsPressedAsState()
        val isDismissHovered by dismissInteractionSource.collectIsHoveredAsState()
        val dismissCornerRadius by animateDpAsState(
            targetValue = if (isDismissPressed || isDismissHovered) 12.dp else 50.dp,
            animationSpec = tween(250),
            label = "DismissCornerRadiusAnimation"
        )
        OutlinedButton(
            onClick = onDismiss,
            interactionSource = dismissInteractionSource,
            shape = RoundedCornerShape(dismissCornerRadius),
        ) {
            Text(stringResource(R.string.updater_button_dismiss), color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        val retryInteractionSource = remember { MutableInteractionSource() }
        val isRetryPressed by retryInteractionSource.collectIsPressedAsState()
        val isRetryHovered by retryInteractionSource.collectIsHoveredAsState()
        val retryCornerRadius by animateDpAsState(
            targetValue = if (isRetryPressed || isRetryHovered) 12.dp else 50.dp,
            animationSpec = tween(250),
            label = "RetryCornerRadiusAnimation"
        )
        Button(
            onClick = onRetry,
            interactionSource = retryInteractionSource,
            shape = RoundedCornerShape(retryCornerRadius),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
        ) {
            Text(stringResource(R.string.updater_button_retry))
        }
    }
}