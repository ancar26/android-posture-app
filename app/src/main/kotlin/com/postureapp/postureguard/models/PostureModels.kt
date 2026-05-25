package com.postureapp.postureguard.models

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

enum class PostureStatus {
    UNCALIBRATED,
    GOOD,
    WARNING,
    BAD,
    JUST_PICKED_UP
}

data class PostureBaseline(
    val phonePitch: Double,
    val facePitch: Double?  // null if face wasn't detected at calibration time
)

data class PostureReading(
    val phonePitchDegrees: Double,
    val facePitch: Float?,     // ML Kit headEulerAngleX — negative = chin down
    val faceYaw: Float?,       // ML Kit headEulerAngleY — left/right turn
    val isActivelyHeld: Boolean
) {
    // Phone in a realistic held range: -60° to +15°
    val phoneIsBeingHeld: Boolean
        get() = phonePitchDegrees > -60 && phonePitchDegrees < 15

    fun isBadPosture(baseline: PostureBaseline): Boolean {
        if (!isActivelyHeld || !phoneIsBeingHeld) return false

        var score = 0

        // Phone tilted significantly more than baseline
        val phoneDev = baseline.phonePitch - phonePitchDegrees
        if (phoneDev > 25) score += 2
        else if (phoneDev > 12) score += 1

        // Head pitched down (chin tucked) — only when not looking far sideways
        val yaw = faceYaw ?: 0f
        if (facePitch != null && Math.abs(yaw) < 40f) {
            val baselinePitch = (baseline.facePitch ?: 0.0).toFloat()
            val pitchDrop = baselinePitch - facePitch
            if (pitchDrop > 14f) score += 2       // strong chin-down
            else if (pitchDrop > 7f) score += 1   // mild chin-down
        }

        return score >= 2
    }
}

// DataStore extension for baseline persistence
val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "posture_baseline")

object BaselineKeys {
    val PHONE_PITCH = doublePreferencesKey("phone_pitch")
    val FACE_PITCH = doublePreferencesKey("face_pitch")
    val HAS_BASELINE = androidx.datastore.preferences.core.booleanPreferencesKey("has_baseline")
}

suspend fun Context.saveBaseline(baseline: PostureBaseline) {
    dataStore.edit { prefs ->
        prefs[BaselineKeys.HAS_BASELINE] = true
        prefs[BaselineKeys.PHONE_PITCH] = baseline.phonePitch
        baseline.facePitch?.let { prefs[BaselineKeys.FACE_PITCH] = it }
    }
}

suspend fun Context.loadBaseline(): PostureBaseline? {
    val prefs = dataStore.data.first()
    if (prefs[BaselineKeys.HAS_BASELINE] != true) return null
    val phonePitch = prefs[BaselineKeys.PHONE_PITCH] ?: return null
    val facePitch = prefs[BaselineKeys.FACE_PITCH]
    return PostureBaseline(phonePitch = phonePitch, facePitch = facePitch)
}

suspend fun Context.clearBaseline() {
    dataStore.edit { it.clear() }
}
