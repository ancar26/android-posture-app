package com.postureapp.postureguard.detection

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlin.math.sqrt

class MotionManager(context: Context) : SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val rotationSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
    private val accelSensor = sensorManager.getDefaultSensor(Sensor.TYPE_LINEAR_ACCELERATION)

    private val _phonePitchDegrees = MutableStateFlow(0.0)
    val phonePitchDegrees: StateFlow<Double> = _phonePitchDegrees

    // True when phone has recent hand movement — false when lying still on a surface
    private val _isActivelyHeld = MutableStateFlow(false)
    val isActivelyHeld: StateFlow<Boolean> = _isActivelyHeld

    private val accelHistory = ArrayDeque<Double>(WINDOW_SIZE)
    private val rotationMatrix = FloatArray(9)
    private val orientationAngles = FloatArray(3)

    fun start() {
        rotationSensor?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL)
        }
        accelSensor?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL)
        }
    }

    fun stop() {
        sensorManager.unregisterListener(this)
        accelHistory.clear()
        _isActivelyHeld.value = false
    }

    override fun onSensorChanged(event: SensorEvent) {
        when (event.sensor.type) {
            Sensor.TYPE_ROTATION_VECTOR -> handleRotation(event)
            Sensor.TYPE_LINEAR_ACCELERATION -> handleAcceleration(event)
        }
    }

    private fun handleRotation(event: SensorEvent) {
        SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
        SensorManager.getOrientation(rotationMatrix, orientationAngles)
        // orientationAngles[1] = pitch in radians; negative = tilted back (held low)
        val pitchDegrees = Math.toDegrees(orientationAngles[1].toDouble())
        _phonePitchDegrees.value = pitchDegrees
    }

    private fun handleAcceleration(event: SensorEvent) {
        val x = event.values[0].toDouble()
        val y = event.values[1].toDouble()
        val z = event.values[2].toDouble()
        val magnitude = sqrt(x * x + y * y + z * z)

        if (accelHistory.size >= WINDOW_SIZE) accelHistory.removeFirst()
        accelHistory.addLast(magnitude)

        if (accelHistory.size == WINDOW_SIZE) {
            val mean = accelHistory.average()
            val variance = accelHistory.sumOf { (it - mean) * (it - mean) } / WINDOW_SIZE
            _isActivelyHeld.value = variance > HELD_VARIANCE_THRESHOLD
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    companion object {
        private const val WINDOW_SIZE = 8
        private const val HELD_VARIANCE_THRESHOLD = 0.00008
    }
}
