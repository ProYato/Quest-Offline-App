package com.offlinequest.app.system.sensors

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import com.offlinequest.app.core.datastore.UserPreferencesRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StepTrackerManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val prefsRepo: UserPreferencesRepository
) {
    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val stepSensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)

    val hasHardwareStepSensor: Boolean
        get() = stepSensor != null

    private fun hardwareStepsFlow(): Flow<Int> = callbackFlow {
        val sensor = stepSensor
        if (sensor == null) {
            trySend(0)
            awaitClose { }
            return@callbackFlow
        }

        var baseline = -1
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                val raw = event.values.firstOrNull()?.toInt() ?: return
                if (baseline < 0) baseline = raw
                trySend((raw - baseline).coerceAtLeast(0))
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
        sensorManager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_UI)
        awaitClose { sensorManager.unregisterListener(listener) }
    }

    /**
     * Combines hardware step counter with debug/PC-simulator offset so
     * Park Walk quests can be tested directly on the PC emulator.
     */
    val todayStepsFlow: Flow<Int> = combine(
        hardwareStepsFlow(),
        prefsRepo.preferencesFlow
    ) { hwSteps, prefs ->
        hwSteps + prefs.simulatedStepsOffset
    }
}
