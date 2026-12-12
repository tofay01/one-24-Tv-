package com.example.ui.screens

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.media3.common.C
import androidx.media3.common.Player
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.Tracks
import com.example.R
import com.example.domain.model.EpgProgram
import com.example.ui.components.FormatUtils
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.components.TvConfirmButton
import com.example.ui.components.TvDialogDismissButton
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.TextSecondary

@Composable
fun ResumePlaybackDialog(
    positionMs: Long,
    onResume: () -> Unit,
    onRestart: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onResume,
        title = { Text(stringResource(R.string.player_resume_title)) },
        text = {
            Text(
                stringResource(
                    R.string.player_resume_message,
                    FormatUtils.formatDurationMs(positionMs)
                )
            )
        },
        confirmButton = {
            TvConfirmButton(
                onClick = onResume,
                modifier = Modifier.testTag("player_resume_yes_button")
            ) {
                Text(stringResource(R.string.player_resume_yes), fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TvDialogDismissButton(
                onClick = onRestart,
                modifier = Modifier.testTag("player_resume_restart_button")
            ) {
                Text(stringResource(R.string.player_restart), fontWeight = FontWeight.SemiBold)
            }
        }
    )
}

@Composable
fun EpgScheduleDialog(
    channelName: String,
    programs: List<EpgProgram>,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("${stringResource(R.string.player_epg)} - $channelName") },
        text = {
            if (programs.isEmpty()) {
                Text(
                    text = stringResource(R.string.player_no_epg),
                    color = TextSecondary
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(programs) { program ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(ObsidianSurfaceElevated)
                                .padding(10.dp)
                        ) {
                            Text(
                                text = "${program.startTimeFormatted} - ${program.stopTimeFormatted}",
                                style = MaterialTheme.typography.labelMedium,
                                color = AmberGold
                            )
                            Text(
                                text = program.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = Color.White
                            )
                            if (program.description.isNotBlank()) {
                                Text(
                                    text = program.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TvDialogDismissButton(onClick = onDismiss) {
                Text(stringResource(R.string.confirm), fontWeight = FontWeight.Bold)
            }
        }
    )
}

@Composable
fun TrackSelectorDialog(
    player: Player,
    onDismiss: () -> Unit
) {
    val tracks = player.currentTracks
    val audioTracks = remember(tracks) { extractTrackOptions(tracks, C.TRACK_TYPE_AUDIO) }
    val textTracks = remember(tracks) { extractTrackOptions(tracks, C.TRACK_TYPE_TEXT) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.player_tracks)) },
        text = {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    Text(
                        text = stringResource(R.string.audio_tracks),
                        style = MaterialTheme.typography.titleSmall,
                        color = AmberGold
                    )
                }
                if (audioTracks.isEmpty()) {
                    item {
                        Text("-", color = TextSecondary, style = MaterialTheme.typography.bodySmall)
                    }
                } else {
                    items(audioTracks) { opt ->
                        TrackOptionRow(
                            label = opt.label,
                            selected = opt.isSelected,
                            onClick = {
                                player.trackSelectionParameters = player.trackSelectionParameters
                                    .buildUpon()
                                    .setTrackTypeDisabled(C.TRACK_TYPE_AUDIO, false)
                                    .setOverrideForType(
                                        TrackSelectionOverride(opt.group.mediaTrackGroup, opt.trackIndex)
                                    )
                                    .build()
                                onDismiss()
                            }
                        )
                    }
                }

                item {
                    HorizontalDivider(color = ObsidianBorder, modifier = Modifier.padding(vertical = 4.dp))
                    Text(
                        text = stringResource(R.string.subtitle_tracks),
                        style = MaterialTheme.typography.titleSmall,
                        color = AmberGold
                    )
                }
                item {
                    val textDisabled = player.trackSelectionParameters.disabledTrackTypes.contains(C.TRACK_TYPE_TEXT) ||
                        textTracks.none { it.isSelected }
                    TrackOptionRow(
                        label = stringResource(R.string.track_off),
                        selected = textDisabled,
                        onClick = {
                            player.trackSelectionParameters = player.trackSelectionParameters
                                .buildUpon()
                                .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, true)
                                .build()
                            onDismiss()
                        }
                    )
                }
                items(textTracks) { opt ->
                    TrackOptionRow(
                        label = opt.label,
                        selected = opt.isSelected,
                        onClick = {
                            player.trackSelectionParameters = player.trackSelectionParameters
                                .buildUpon()
                                .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, false)
                                .setOverrideForType(
                                    TrackSelectionOverride(opt.group.mediaTrackGroup, opt.trackIndex)
                                )
                                .build()
                            onDismiss()
                        }
                    )
                }
            }
        },
        confirmButton = {
            TvDialogDismissButton(onClick = onDismiss) {
                Text(stringResource(R.string.confirm), fontWeight = FontWeight.Bold)
            }
        }
    )
}

private data class TrackOption(
    val group: Tracks.Group,
    val trackIndex: Int,
    val label: String,
    val isSelected: Boolean
)

private fun extractTrackOptions(tracks: Tracks, trackType: Int): List<TrackOption> {
    val result = mutableListOf<TrackOption>()
    var counter = 1
    for (group in tracks.groups) {
        if (group.type != trackType) continue
        for (i in 0 until group.length) {
            if (!group.isTrackSupported(i)) continue
            val fmt = group.getTrackFormat(i)
            val labelParts = listOfNotNull(
                fmt.label?.takeIf { it.isNotBlank() },
                fmt.language?.takeIf { it.isNotBlank() && it != "und" }?.uppercase()
            )
            val label = if (labelParts.isNotEmpty()) labelParts.joinToString(" - ") else "Track $counter"
            result.add(
                TrackOption(
                    group = group,
                    trackIndex = i,
                    label = label,
                    isSelected = group.isTrackSelected(i)
                )
            )
            counter++
        }
    }
    return result
}

@Composable
private fun TrackOptionRow(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val focused by interactionSource.collectIsFocusedAsState()
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = when {
            focused -> Color(0xFFFF6D00).copy(alpha = 0.28f)
            selected -> CrimsonPrimary.copy(alpha = 0.25f)
            else -> ObsidianSurfaceElevated
        },
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (focused) 2.dp else 1.dp,
                color = if (focused) Color(0xFFFFE57F) else Color.Transparent,
                shape = RoundedCornerShape(10.dp)
            )
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                onClick = onClick
            )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White
            )
            if (selected) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = null,
                    tint = CrimsonPrimary
                )
            }
        }
    }
}
