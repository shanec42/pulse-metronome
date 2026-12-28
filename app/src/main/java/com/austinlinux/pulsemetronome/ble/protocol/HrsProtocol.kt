package com.austinlinux.pulsemetronome.ble.protocol

import java.util.UUID

/**
 * Bluetooth SIG Heart Rate Service (0x180D), Heart Rate Measurement notifications (tested on a
 * Google Fitbit Edge). Used by Fitbit and Pixel Watch heart-rate sharing. Carries pulse only, no SpO2.
 */
object HrsProtocol : OximeterProtocol {
    override val id = ProtocolId.HRS
    override val tested = true
    val SERVICE: UUID = uuid16(0x180D)
    override val advertisedServiceUuids: Set<UUID> get() = setOf(SERVICE)
    override val notifyCharacteristic: UUID = uuid16(0x2A37)   // Heart Rate Measurement
    override val writeCharacteristic: UUID? = null
    override fun matchesAdvertisement(name: String?, serviceUuids: Set<UUID>) = SERVICE in serviceUuids
    override fun matchesGatt(characteristicUuids: Set<UUID>) = notifyCharacteristic in characteristicUuids
    override fun newDecoder(): FrameDecoder {
        val throttle = ReadingThrottle()
        return FrameDecoder { bytes, nowMs -> decodeMeasurement(bytes, nowMs, throttle) }
    }

    /** One notification = flags, heart rate (u8 or u16), then energy/RR fields that are ignored. */
    internal fun decodeMeasurement(b: ByteArray, nowMs: Long, throttle: ReadingThrottle): List<OximeterEvent> {
        if (b.isEmpty()) return emptyList()
        val flags = b[0].toInt() and 0xFF
        val wide = flags and 0x01 != 0
        if (b.size < (if (wide) 3 else 2)) return emptyList()
        val hr = if (wide) (b[1].toInt() and 0xFF) or ((b[2].toInt() and 0xFF) shl 8) else b[1].toInt() and 0xFF
        val contactSupported = flags and 0x04 != 0
        val contactDetected = flags and 0x02 != 0
        val events = mutableListOf<OximeterEvent>()
        if (contactSupported) events += OximeterEvent.SensorOff(!contactDetected)
        if (throttle.allow(nowMs)) {
            val noContact = contactSupported && !contactDetected
            events += OximeterEvent.Reading(if (hr == 0 || noContact) null else hr, null, null, nowMs)
        }
        return events
    }
}
