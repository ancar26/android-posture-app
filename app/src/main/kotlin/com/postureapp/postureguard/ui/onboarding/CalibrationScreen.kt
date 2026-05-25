package com.postureapp.postureguard.ui.onboarding

import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.postureapp.postureguard.detection.CameraManager
import com.postureapp.postureguard.detection.MotionManager
import com.postureapp.postureguard.ui.theme.Green
import kotlinx.coroutines.delay

data class CalibrationValidation(
    val phonePitch: Double,
    val facePitch: Float?,
    val faceYaw: Float?
) {
    val isPhoneTooLow get() = phonePitch < -60
    val isHeadTiltedDown get() = run {
        val pitch = facePitch ?: return@run false
        val yaw = faceYaw ?: 0f
        pitch < -14f && Math.abs(yaw) < 40f
    }
    val isReady get() = !isPhoneTooLow && !isHeadTiltedDown

    val statusTitle get() = when {
        isPhoneTooLow -> "Phone is too low"
        isHeadTiltedDown -> "Raise your chin"
        else -> "Great position!"
    }
    val statusHint get() = when {
        isPhoneTooLow -> "Raise the phone to chest or eye level."
        isHeadTiltedDown -> "Look straight ahead, chin parallel to the floor."
        else -> "Hold still — tap the button to save."
    }
    val statusColor @Composable get() = if (isReady) Green else MaterialTheme.colorScheme.error
}

@Composable
fun CalibrationScreen(
    motionManager: MotionManager,
    cameraManager: CameraManager,
    onCalibrate: () -> Unit
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val pitch by motionManager.phonePitchDegrees.collectAsState()
    val facePitch by cameraManager.facePitch.collectAsState()
    val faceYaw by cameraManager.faceYaw.collectAsState()
    var countdown by remember { mutableStateOf<Int?>(null) }

    val validation = CalibrationValidation(pitch, facePitch, faceYaw)

    // Cancel countdown if position becomes invalid
    LaunchedEffect(validation.isReady, countdown) {
        if (!validation.isReady && countdown != null) countdown = null
    }

    // Countdown logic
    LaunchedEffect(countdown) {
        val c = countdown ?: return@LaunchedEffect
        if (c <= 0) { onCalibrate(); return@LaunchedEffect }
        delay(1000)
        countdown = c - 1
    }

    Box(Modifier.fillMaxSize()) {
        // Live camera preview
        AndroidView(
            factory = { ctx ->
                PreviewView(ctx).also {
                    cameraManager.startCamera(lifecycleOwner, it)
                }
            },
            modifier = Modifier.fillMaxSize()
        )
        // Dark scrim
        Surface(modifier = Modifier.fillMaxSize(), color = Color.Black.copy(alpha = 0.5f)) {}

        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Bottom
        ) {
            // Validation card
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = if (validation.isReady) Icons.Default.CheckCircle else Icons.Default.ArrowUpward,
                        contentDescription = null,
                        tint = validation.statusColor,
                        modifier = Modifier.size(40.dp)
                    )
                    Text(validation.statusTitle, style = MaterialTheme.typography.titleMedium, color = Color.White)
                    Text(validation.statusHint, style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.7f), textAlign = TextAlign.Center)
                }
            }

            Spacer(Modifier.height(24.dp))

            AnimatedContent(targetState = countdown, label = "countdown") { c ->
                if (c != null) {
                    Box(Modifier.size(80.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = Green, modifier = Modifier.fillMaxSize())
                        Text("$c", style = MaterialTheme.typography.headlineMedium, color = Green)
                    }
                } else {
                    Button(
                        onClick = { if (validation.isReady) countdown = 3 },
                        enabled = validation.isReady,
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (validation.isReady) Green else Color.Gray.copy(alpha = 0.4f)
                        )
                    ) {
                        Icon(
                            imageVector = if (validation.isReady) Icons.Default.CheckCircle else Icons.Default.Lock,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(if (validation.isReady) "Save baseline" else "Fix position first",
                            style = MaterialTheme.typography.titleMedium)
                    }
                }
            }

            Spacer(Modifier.height(48.dp))
        }
    }
}
