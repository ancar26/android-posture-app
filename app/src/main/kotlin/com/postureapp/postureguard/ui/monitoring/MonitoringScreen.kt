package com.postureapp.postureguard.ui.monitoring

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.postureapp.postureguard.detection.PostureDetectionManager
import com.postureapp.postureguard.models.PostureStatus
import com.postureapp.postureguard.ui.theme.*

@Composable
fun MonitoringScreen(
    detector: PostureDetectionManager,
    onRecalibrate: () -> Unit
) {
    val status by detector.status.collectAsState()
    val badDuration by detector.badPostureDuration.collectAsState()

    Box(Modifier.fillMaxSize()) {
        // Main screen
        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("PostureGuard", style = MaterialTheme.typography.titleMedium,
                    color = Color.White.copy(alpha = 0.5f))
                Spacer(Modifier.weight(1f))
                IconButton(onClick = onRecalibrate) {
                    Icon(Icons.Default.Refresh, contentDescription = "Recalibrate",
                        tint = Color.White.copy(alpha = 0.5f))
                }
            }

            Spacer(Modifier.weight(1f))

            // Status circle
            val statusColor = statusColor(status)
            Box(contentAlignment = Alignment.Center) {
                Surface(
                    shape = CircleShape,
                    color = statusColor.copy(alpha = 0.12f),
                    modifier = Modifier.size(150.dp)
                ) {}
                Box(
                    modifier = Modifier
                        .size(150.dp)
                        .border(2.dp, statusColor.copy(alpha = 0.35f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = statusIcon(status),
                        contentDescription = null,
                        tint = statusColor,
                        modifier = Modifier.size(60.dp)
                    )
                }
            }

            Spacer(Modifier.height(24.dp))

            Text(statusTitle(status, badDuration),
                style = MaterialTheme.typography.titleLarge, color = Color.White)

            Spacer(Modifier.height(10.dp))

            Text(statusSubtitle(status),
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.5f),
                textAlign = TextAlign.Center)

            Spacer(Modifier.weight(1f))

            // Warning banner
            AnimatedVisibility(
                visible = status == PostureStatus.WARNING,
                enter = slideInVertically { it },
                exit = slideOutVertically { it }
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Yellow,
                    modifier = Modifier.padding(bottom = 16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Default.ArrowUpward, contentDescription = null,
                            tint = Color.Black, modifier = Modifier.size(18.dp))
                        Text(
                            "Raise your phone — alert in ${(detector.alertThreshold - badDuration).toInt().coerceAtLeast(0)}s",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.Black
                        )
                    }
                }
            }

            Text("Camera active for detection",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.2f),
                modifier = Modifier.padding(bottom = 16.dp))
        }

        // Bad posture full-screen alert
        if (status == PostureStatus.BAD) {
            PostureAlertOverlay(onDismiss = { detector.acknowledgeAlert() })
        }
    }
}

@Composable
private fun statusColor(status: PostureStatus): Color = when (status) {
    PostureStatus.GOOD -> Green
    PostureStatus.WARNING -> Yellow
    PostureStatus.BAD -> Red
    PostureStatus.JUST_PICKED_UP -> Blue
    PostureStatus.UNCALIBRATED -> Color.Gray
}

private fun statusIcon(status: PostureStatus): ImageVector = when (status) {
    PostureStatus.GOOD -> Icons.Default.Check
    PostureStatus.WARNING -> Icons.Default.Warning
    PostureStatus.BAD -> Icons.Default.Close
    PostureStatus.JUST_PICKED_UP -> Icons.Default.BackHand
    PostureStatus.UNCALIBRATED -> Icons.Default.QuestionMark
}

private fun statusTitle(status: PostureStatus, duration: Double): String = when (status) {
    PostureStatus.GOOD -> "Good posture"
    PostureStatus.WARNING -> "Watch out — %.0fs".format(duration)
    PostureStatus.BAD -> "Fix your posture!"
    PostureStatus.JUST_PICKED_UP -> "Detecting…"
    PostureStatus.UNCALIBRATED -> "Setting up…"
}

private fun statusSubtitle(status: PostureStatus): String = when (status) {
    PostureStatus.GOOD -> "Keep it up.\nYou can switch to another app."
    PostureStatus.WARNING -> "Raise your phone to eye level\nbefore the alert fires."
    PostureStatus.BAD -> "Lift the phone and relax your neck."
    PostureStatus.JUST_PICKED_UP -> "Detecting your position…"
    PostureStatus.UNCALIBRATED -> ""
}
