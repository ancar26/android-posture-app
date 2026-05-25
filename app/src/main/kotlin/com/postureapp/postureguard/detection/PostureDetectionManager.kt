package com.postureapp.postureguard.detection

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.postureapp.postureguard.models.*
import com.postureapp.postureguard.notification.NotificationHelper
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

class PostureDetectionManager(application: Application) : AndroidViewModel(application) {

    val motionManager = MotionManager(application)
    val cameraManager = CameraManager(application)
    private val notificationHelper = NotificationHelper(application)

    private val _status = MutableStateFlow(PostureStatus.UNCALIBRATED)
    val status: StateFlow<PostureStatus> = _status

    private val _badPostureDuration = MutableStateFlow(0.0)
    val badPostureDuration: StateFlow<Double> = _badPostureDuration

    private val _baseline = MutableStateFlow<PostureBaseline?>(null)
    val baseline: StateFlow<PostureBaseline?> = _baseline

    val alertThreshold = 12.0

    private var badPostureStartTime: Long? = null
    private var wasActivelyHeld = false
    private var pickUpTime: Long? = null
    private val pickUpGracePeriod = 3000L  // ms

    private var evaluationJob: Job? = null

    init {
        viewModelScope.launch {
            val saved = application.loadBaseline()
            if (saved != null) {
                _baseline.value = saved
                _status.value = PostureStatus.GOOD
            }
        }
    }

    fun startDetection() {
        motionManager.start()
        evaluationJob = viewModelScope.launch {
            while (isActive) {
                evaluate()
                delay(500)
            }
        }
    }

    fun stopDetection() {
        evaluationJob?.cancel()
        motionManager.stop()
    }

    fun calibrate() {
        val b = PostureBaseline(
            phonePitch = motionManager.phonePitchDegrees.value,
            facePitch = cameraManager.facePitch.value?.toDouble()
        )
        _baseline.value = b
        _status.value = PostureStatus.GOOD
        badPostureStartTime = null
        _badPostureDuration.value = 0.0
        viewModelScope.launch {
            getApplication<Application>().saveBaseline(b)
        }
    }

    fun resetCalibration() {
        _baseline.value = null
        _status.value = PostureStatus.UNCALIBRATED
        badPostureStartTime = null
        _badPostureDuration.value = 0.0
        wasActivelyHeld = false
        pickUpTime = null
        viewModelScope.launch {
            getApplication<Application>().clearBaseline()
        }
    }

    fun acknowledgeAlert() {
        badPostureStartTime = System.currentTimeMillis()
        _status.value = PostureStatus.GOOD
        _badPostureDuration.value = 0.0
    }

    private fun evaluate() {
        val baseline = _baseline.value ?: run {
            _status.value = PostureStatus.UNCALIBRATED
            return
        }

        val reading = PostureReading(
            phonePitchDegrees = motionManager.phonePitchDegrees.value,
            facePitch = cameraManager.facePitch.value,
            faceYaw = cameraManager.faceYaw.value,
            isActivelyHeld = motionManager.isActivelyHeld.value
        )

        val activelyHeld = reading.isActivelyHeld && reading.phoneIsBeingHeld

        if (activelyHeld && !wasActivelyHeld) {
            pickUpTime = System.currentTimeMillis()
        }
        wasActivelyHeld = activelyHeld

        if (!activelyHeld) {
            badPostureStartTime = null
            _badPostureDuration.value = 0.0
            if (_status.value != PostureStatus.GOOD && _status.value != PostureStatus.UNCALIBRATED) {
                _status.value = PostureStatus.GOOD
            }
            return
        }

        // Grace period after picking up
        val pickUp = pickUpTime
        if (pickUp != null && System.currentTimeMillis() - pickUp < pickUpGracePeriod) {
            _status.value = PostureStatus.JUST_PICKED_UP
            return
        }

        if (reading.isBadPosture(baseline)) {
            val start = badPostureStartTime ?: System.currentTimeMillis().also { badPostureStartTime = it }
            val duration = (System.currentTimeMillis() - start) / 1000.0
            _badPostureDuration.value = duration

            if (duration >= alertThreshold) {
                _status.value = PostureStatus.BAD
                notificationHelper.sendPostureAlert()
            } else {
                _status.value = PostureStatus.WARNING
            }
        } else {
            badPostureStartTime = null
            _badPostureDuration.value = 0.0
            if (_status.value != PostureStatus.BAD) {
                _status.value = PostureStatus.GOOD
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        stopDetection()
        cameraManager.stop()
    }
}
