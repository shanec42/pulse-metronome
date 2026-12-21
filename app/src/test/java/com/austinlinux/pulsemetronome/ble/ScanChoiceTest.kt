package com.austinlinux.pulsemetronome.ble

import com.austinlinux.pulsemetronome.ble.protocol.ProtocolId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ScanChoiceTest {
    private val found = listOf("12:34:56:00:00:01", "12:34:56:00:00:02")

    @Test fun `a scan the user started always asks, even when the known meter is among them`() {
        assertNull(resolveMultipleFound(userChoosing = true, knownAddress = "12:34:56:00:00:02", foundAddresses = found))
    }

    @Test fun `an automatic scan reconnects to the known meter when it is found`() {
        assertEquals("12:34:56:00:00:02", resolveMultipleFound(userChoosing = false, knownAddress = "12:34:56:00:00:02", foundAddresses = found))
    }

    @Test fun `an automatic scan asks when the known meter is not among them`() {
        assertNull(resolveMultipleFound(userChoosing = false, knownAddress = "AA:BB:CC:DD:EE:FF", foundAddresses = found))
        assertNull(resolveMultipleFound(userChoosing = false, knownAddress = null, foundAddresses = found))
    }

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
    @Test fun `an advert match wins over the remembered protocol`() =
        assertEquals(ProtocolId.KS60FW, scanMatch(ProtocolId.KS60FW, "AA", "AA", ProtocolId.HRS))
    @Test fun `the remembered device is matched by address when its advert matches nothing`() =
        assertEquals(ProtocolId.HRS, scanMatch(null, "AA", "AA", ProtocolId.HRS))
    @Test fun `another device with an unmatched advert is ignored`() =
        assertNull(scanMatch(null, "BB", "AA", ProtocolId.HRS))
    @Test fun `a remembered address without a stored protocol matches nothing`() =
        assertNull(scanMatch(null, "AA", "AA", null))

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
}

