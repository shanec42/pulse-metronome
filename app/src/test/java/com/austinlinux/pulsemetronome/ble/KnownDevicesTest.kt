package com.austinlinux.pulsemetronome.ble

import com.austinlinux.pulsemetronome.ble.protocol.ProtocolId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

private val ks = KnownDevice("00:02:54:0B:F7:6F", ProtocolId.KS60FW)
private val edge = KnownDevice("C1:2E:4A:22:12:3D", ProtocolId.HRS)

class KnownDevicesTest {
    @Test fun `remembering puts the device on top`() =
        assertEquals(listOf(edge, ks), withMostRecent(listOf(ks), edge))

    @Test fun `remembering a known device moves it to the top without a duplicate`() =
        assertEquals(listOf(ks, edge), withMostRecent(listOf(edge, ks), ks.copy()))

    @Test fun `remembering a known address updates its protocol`() =
        assertEquals(
            listOf(KnownDevice(ks.address, ProtocolId.FS20F)),
            withMostRecent(listOf(ks), KnownDevice(ks.address, ProtocolId.FS20F))
        )

    @Test fun `a sixth device drops the oldest`() {
        val five = (1..5).map { KnownDevice("00:00:00:00:00:0$it", ProtocolId.PLX) }
        val six = withMostRecent(five, edge)
        assertEquals(5, six.size)
        assertEquals(edge, six.first())
        assertFalse(five.last() in six)
    }

    @Test fun `encoding writes the stored format and decodes back, including a missing protocol`() {
        val list = listOf(edge, KnownDevice("AA:BB:CC:DD:EE:FF", null), ks)
        val stored = "C1:2E:4A:22:12:3D|HRS;AA:BB:CC:DD:EE:FF|;00:02:54:0B:F7:6F|KS60FW"
        assertEquals(stored, encodeKnownDevices(list))
        assertEquals(list, decodeKnownDevices(stored))
    }

    @Test fun `decoding skips malformed entries and maps unknown protocols to null`() {
        assertEquals(emptyList<KnownDevice>(), decodeKnownDevices(null))
        assertEquals(emptyList<KnownDevice>(), decodeKnownDevices(""))
        assertEquals(
            listOf(KnownDevice("AA:BB:CC:DD:EE:FF", null)),
            decodeKnownDevices("AA:BB:CC:DD:EE:FF|NOPE;;|HRS;garbage")
        )
    }

    @Test fun `the legacy single device carries over`() {
        assertEquals(listOf(edge), legacyKnownDevices(edge.address, "HRS"))
        assertEquals(listOf(KnownDevice(ks.address, null)), legacyKnownDevices(ks.address, null))
        assertEquals(emptyList<KnownDevice>(), legacyKnownDevices(null, "HRS"))
    }
}
