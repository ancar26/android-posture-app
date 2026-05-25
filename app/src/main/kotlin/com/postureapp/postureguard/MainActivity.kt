package com.postureapp.postureguard

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import com.postureapp.postureguard.detection.PostureDetectionManager
import com.postureapp.postureguard.models.PostureStatus
import com.postureapp.postureguard.ui.monitoring.MonitoringScreen
import com.postureapp.postureguard.ui.onboarding.*
import com.postureapp.postureguard.ui.theme.Background
import com.postureapp.postureguard.ui.theme.PostureGuardTheme

class MainActivity : ComponentActivity() {

    private val detector: PostureDetectionManager by viewModels()

    private val cameraPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) detector.startDetection()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            PostureGuardTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = Background) {
                    AppContent(detector = detector, onRecalibrate = {
                        detector.resetCalibration()
                    })
                }
            }
        }

        requestCameraIfNeeded()
    }

    private fun requestCameraIfNeeded() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
            == PackageManager.PERMISSION_GRANTED) {
            detector.startDetection()
        } else {
            cameraPermission.launch(Manifest.permission.CAMERA)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        detector.stopDetection()
    }
}

@Composable
fun AppContent(detector: PostureDetectionManager, onRecalibrate: () -> Unit) {
    val status by detector.status.collectAsState()
    var onboardingDone by remember { mutableStateOf(false) }
    var onboardingStep by remember { mutableStateOf(0) }

    val showOnboarding = !onboardingDone || status == PostureStatus.UNCALIBRATED

    AnimatedContent(targetState = showOnboarding, label = "main") { inOnboarding ->
        if (inOnboarding) {
            AnimatedContent(targetState = onboardingStep, label = "onboarding") { step ->
                when (step) {
                    0 -> WelcomeScreen(onContinue = { onboardingStep = 1 })
                    1 -> InstructionsScreen(onContinue = { onboardingStep = 2 })
                    2 -> CalibrationScreen(
                        motionManager = detector.motionManager,
                        cameraManager = detector.cameraManager,
                        onCalibrate = {
                            detector.calibrate()
                            onboardingStep = 3
                        }
                    )
                    3 -> CalibrationDoneScreen(onDone = {
                        onboardingDone = true
                        onboardingStep = 0
                    })
                }
            }
        } else {
            MonitoringScreen(detector = detector, onRecalibrate = {
                onboardingDone = false
                onboardingStep = 0
                onRecalibrate()
            })
        }
    }
}
