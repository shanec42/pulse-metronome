package com.austinlinux.pulsemetronome.ble.protocol

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

// Synthetic records built from the Bluetooth SIG Heart Rate Service spec (not captured from a device).
class HrsProtocolTest {
    private fun dec(vararg b: Int) = HrsProtocol.newDecoder().decode(b.map { it.toByte() }.toByteArray(), 0L)

    @Test fun `8-bit heart rate gives a reading`() =
        assertEquals(listOf(OximeterEvent.Reading(72, null, null, 0L)), dec(0x00, 72))
    @Test fun `16-bit heart rate is little-endian`() =
        assertEquals(listOf(OximeterEvent.Reading(300, null, null, 0L)), dec(0x01, 0x2C, 0x01))
    @Test fun `contact supported and detected reports sensor on`() =
        assertEquals(listOf(OximeterEvent.SensorOff(false), OximeterEvent.Reading(65, null, null, 0L)), dec(0x06, 65))
    @Test fun `contact supported but not detected reports sensor off and no pulse`() =
        assertEquals(listOf(OximeterEvent.SensorOff(true), OximeterEvent.Reading(null, null, null, 0L)), dec(0x04, 65))
    @Test fun `contact not supported reports no sensor state`() =
        assertEquals(listOf(OximeterEvent.Reading(65, null, null, 0L)), dec(0x02, 65))   // bit 1 alone means nothing
    @Test fun `zero heart rate is no signal`() =
        assertEquals(listOf(OximeterEvent.Reading(null, null, null, 0L)), dec(0x00, 0))
    @Test fun `energy and rr fields are ignored`() =   // flags: energy + RR; HR 80, energy 0x0010, RR 0x0400
        assertEquals(listOf(OximeterEvent.Reading(80, null, null, 0L)), dec(0x18, 80, 0x10, 0x00, 0x00, 0x04))
    @Test fun `truncated records give nothing`() {
        assertEquals(emptyList<OximeterEvent>(), dec(0x00))
        assertEquals(emptyList<OximeterEvent>(), dec(0x01, 0x48))
    }
    @Test fun `readings are throttled but sensor state is not`() {
        val d = HrsProtocol.newDecoder()
        d.decode(byteArrayOf(0x06, 70), 0L)
        assertEquals(listOf(OximeterEvent.SensorOff(false)), d.decode(byteArrayOf(0x06, 71), 500L))
    }
    @Test fun `registry finds hrs by service and gatt, last in priority`() {
        assertEquals(ProtocolId.HRS, ProtocolRegistry.forAdvertisement(null, setOf(uuid16(0x180D)))?.id)
        assertEquals(ProtocolId.HRS, ProtocolRegistry.forGatt(setOf(uuid16(0x2A37)))?.id)
        assertEquals(ProtocolId.PLX, ProtocolRegistry.forAdvertisement(null, setOf(uuid16(0x1822), uuid16(0x180D)))?.id)
        assertEquals(ProtocolId.PLX, ProtocolRegistry.forGatt(setOf(uuid16(0x2A5F), uuid16(0x2A37)))?.id)
        assertEquals(ProtocolId.HRS, ProtocolRegistry.all.last().id)
        assertFalse(HrsProtocol.tested)
    }
}
