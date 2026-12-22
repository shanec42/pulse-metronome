package com.austinlinux.pulsemetronome.ble

import com.austinlinux.pulsemetronome.ble.protocol.ProtocolId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ScanChoiceTest {
    private val found = listOf("12:34:56:00:00:01", "12:34:56:00:00:02")

    @Test fun `a remembered device connected to the phone counts as found`() {
        val edge = KnownDevice("C1:2E:4A:22:12:3D", ProtocolId.HRS)
        val ks = KnownDevice("00:02:54:0B:F7:6F", ProtocolId.KS60FW)
        assertEquals(listOf(edge), connectedKnownDevices(listOf("C1:2E:4A:22:12:3D", "AA:AA:AA:AA:AA:AA"), listOf(ks, edge), emptySet()))
    }

    @Test fun `a connected device that is not remembered is ignored`() =
        assertEquals(emptyList<KnownDevice>(), connectedKnownDevices(listOf("AA:AA:AA:AA:AA:AA"), listOf(KnownDevice("BB:BB:BB:BB:BB:BB", ProtocolId.HRS)), emptySet()))

    @Test fun `a connected known device without a stored protocol, or already heard, is not added`() {
        val noProto = KnownDevice("C1:2E:4A:22:12:3D", null)
        assertEquals(emptyList<KnownDevice>(), connectedKnownDevices(listOf(noProto.address), listOf(noProto), emptySet()))
        val edge = KnownDevice("C1:2E:4A:22:12:3D", ProtocolId.HRS)
        assertEquals(emptyList<KnownDevice>(), connectedKnownDevices(listOf(edge.address), listOf(edge), setOf(edge.address)))
    }

    @Test fun `a scan the user started always asks, even when the known meter is among them`() {
        assertNull(resolveMultipleFound(userChoosing = true, targetAddress = null, knownAddresses = listOf("12:34:56:00:00:02"), foundAddresses = found))
    }

    @Test fun `an automatic scan reconnects to the known meter when it is found`() {
        assertEquals("12:34:56:00:00:02", resolveMultipleFound(userChoosing = false, targetAddress = null, knownAddresses = listOf("12:34:56:00:00:02"), foundAddresses = found))
    }

    @Test fun `an automatic scan asks when the known meter is not among them`() {
        assertNull(resolveMultipleFound(userChoosing = false, targetAddress = null, knownAddresses = listOf("AA:BB:CC:DD:EE:FF"), foundAddresses = found))
        assertNull(resolveMultipleFound(userChoosing = false, targetAddress = null, knownAddresses = emptyList(), foundAddresses = found))
    }

    @Test fun `an automatic scan connects the one known device it found`() =
        assertEquals("B", resolveMultipleFound(false, null, listOf("Z", "B"), listOf("A", "B")))
    @Test fun `an automatic scan that finds two known devices shows the picker`() =
        assertNull(resolveMultipleFound(false, null, listOf("A", "B"), listOf("A", "B", "C")))
    @Test fun `the device connected this run wins over other known devices`() =
        assertEquals("A", resolveMultipleFound(false, "A", listOf("B", "A"), listOf("A", "B")))
    @Test fun `a device connected this run that was not found falls back to the one known device found`() =
        assertEquals("B", resolveMultipleFound(false, "Z", listOf("B"), listOf("A", "B")))
    @Test fun `a known device listed twice still counts as one`() =
        assertEquals("B", resolveMultipleFound(false, null, listOf("B", "B"), listOf("A", "B")))
    @Test fun `a user scan always shows the picker`() =
        assertNull(resolveMultipleFound(true, "A", listOf("A"), listOf("A", "B")))

    private val ks = DeviceCandidate("12:34:56:00:00:01", 0, "KS-60FW 0001")
    private val fs = DeviceCandidate("12:34:56:00:00:02", -70, "VTM 20F")

    @Test fun `the meter Rescan closed stays listed, marked for a restart, when the scan can't hear it`() {
        val list = withClosedMeter(found = listOf(fs), closed = ks)
        assertEquals(listOf(fs, ks.copy(needsRestart = true)), list)
    }

    @Test fun `a closed meter the scan does hear is listed once, normally`() {
        val heard = ks.copy(rssi = -60)
        assertEquals(listOf(heard, fs), withClosedMeter(found = listOf(heard, fs), closed = ks))
    }

    @Test fun `with nothing closed the list is just what was found`() {
        assertEquals(listOf(fs), withClosedMeter(found = listOf(fs), closed = null))
    }

    @Test fun `an unbonded heart-rate device reconnects by scanning`() {
        assertTrue(reconnectByScan(ProtocolId.HRS, bonded = false))
        assertFalse(reconnectByScan(ProtocolId.HRS, bonded = true))
        assertFalse(reconnectByScan(ProtocolId.KS60FW, bonded = false))
        assertFalse(reconnectByScan(null, bonded = false))
    }
    @Test fun `a known device's stored protocol matches when its advert does not`() =
        assertEquals(ProtocolId.HRS, scanMatch(null, ProtocolId.HRS))
    @Test fun `an advert match wins over a stored protocol`() =
        assertEquals(ProtocolId.KS60FW, scanMatch(ProtocolId.KS60FW, ProtocolId.HRS))
    @Test fun `an unknown device with an unmatched advert matches nothing`() =
        assertNull(scanMatch(null, null))

    @Test fun `an unbonded heart-rate device is not remembered`() {
        assertFalse(shouldRemember(ProtocolId.HRS, bonded = false))
        assertTrue(shouldRemember(ProtocolId.HRS, bonded = true))
        assertTrue(shouldRemember(ProtocolId.KS60FW, bonded = false))
    }
    @Test fun `reconnect scan takes only a lone heart-rate device`() {
        val hrs = DeviceCandidate("AA", -50, null, ProtocolId.HRS)
        val hrs2 = DeviceCandidate("BB", -60, null, ProtocolId.HRS)
        val oxi = DeviceCandidate("CC", -40, "KS-60FW 3C1A", ProtocolId.KS60FW)
        assertEquals("AA", reconnectCandidate(listOf(hrs, oxi)))
        assertNull(reconnectCandidate(listOf(hrs, hrs2)))
        assertNull(reconnectCandidate(listOf(oxi)))
        assertNull(reconnectCandidate(emptyList()))
    }
    @Test fun `a requested scan pre-empts an open reconnect window`() {
        assertEquals(ScanStartAction.PREEMPT, scanStartAction(openWindowIsReconnect = true, requestIsReconnect = false))
    }
    @Test fun `a reconnect scan skips while any window is open`() {
        assertEquals(ScanStartAction.SKIP, scanStartAction(openWindowIsReconnect = true, requestIsReconnect = true))
        assertEquals(ScanStartAction.SKIP, scanStartAction(openWindowIsReconnect = false, requestIsReconnect = true))
    }
    @Test fun `a requested scan skips while another requested window is open`() {
        assertEquals(ScanStartAction.SKIP, scanStartAction(openWindowIsReconnect = false, requestIsReconnect = false))
    }
    @Test fun `with no window open any scan opens`() {
        assertEquals(ScanStartAction.OPEN, scanStartAction(openWindowIsReconnect = null, requestIsReconnect = false))
        assertEquals(ScanStartAction.OPEN, scanStartAction(openWindowIsReconnect = null, requestIsReconnect = true))
    }
    @Test fun `a new choice alerts once, not again on each rescan`() {
        val two = listOf(DeviceCandidate("A", -50, protocol = ProtocolId.KS60FW), DeviceCandidate("B", -60, protocol = ProtocolId.HRS))
        assertTrue(shouldAlertChoice(null, two))
        assertFalse(shouldAlertChoice(two, two))
        assertFalse(shouldAlertChoice(two, null))
        assertFalse(shouldAlertChoice(null, null))   // the StateFlow's initial null on collect
    }
    @Test fun `an automatic window does not connect on its own while a choice is open`() {
        assertFalse(mayAutoConnect(askUser = false, choiceOpen = true))
        assertTrue(mayAutoConnect(askUser = false, choiceOpen = false))
        assertTrue(mayAutoConnect(askUser = true, choiceOpen = true))
        assertTrue(mayAutoConnect(askUser = true, choiceOpen = false))
    }
    @Test fun `after a dismiss automatic rescans stop offering the choice`() {
        assertTrue(offersChoice(dismissed = false))
        assertFalse(offersChoice(dismissed = true))
    }
}

