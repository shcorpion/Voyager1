package com.voyager.littlewanderer.telemetry

import java.time.Instant

private const val SPEED_OF_LIGHT_KM_PER_SECOND = 299_792.458
private const val VOYAGER_SPEED_KM_PER_SECOND = 17.0
private const val ASTRONOMICAL_UNIT_KM = 149_597_870.7

data class VoyagerSnapshot(
    val distanceKm: Double,
    val distanceAu: Double,
    val oneWaySignalSeconds: Double,
    val speedKmPerSecond: Double = VOYAGER_SPEED_KM_PER_SECOND,
)

object VoyagerTelemetry {
    private val referenceTime = Instant.parse("2026-11-18T10:16:00Z")
    private val referenceDistanceKm = SPEED_OF_LIGHT_KM_PER_SECOND * 86_400.0

    fun at(time: Instant = Instant.now()): VoyagerSnapshot {
        val elapsedSeconds = time.epochSecond - referenceTime.epochSecond
        val distance = referenceDistanceKm + elapsedSeconds * VOYAGER_SPEED_KM_PER_SECOND
        return VoyagerSnapshot(
            distanceKm = distance,
            distanceAu = distance / ASTRONOMICAL_UNIT_KM,
            oneWaySignalSeconds = distance / SPEED_OF_LIGHT_KM_PER_SECOND,
        )
    }
}
