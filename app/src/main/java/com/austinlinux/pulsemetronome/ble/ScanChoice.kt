package com.austinlinux.pulsemetronome.ble

import com.austinlinux.pulsemetronome.ble.protocol.ProtocolId

/**
 * Which meter a scan window that found two or more resolves to, or null to show the picker.
 * A scan the user started (Setup's Scan / Rescan) always asks; an automatic one (a session's
 * reconnect, where nobody is there to choose) prefers the device connected this run, else the one
 * known device it found; two or more known devices found still ask.
 */
fun resolveMultipleFound(userChoosing: Boolean, targetAddress: String?, knownAddresses: List<String>, foundAddresses: Collection<String>): String? = when {
    userChoosing -> null
    targetAddress != null && targetAddress in foundAddresses -> targetAddress
    else -> knownAddresses.filter { it in foundAddresses }.distinct().singleOrNull()
}

/** Remembered devices the phone already holds a link to: a watch linked to its companion app stops advertising, so a scan can't hear it. */
fun connectedKnownDevices(connectedAddresses: Collection<String>, known: List<KnownDevice>, alreadyFound: Set<String>): List<KnownDevice> =
    known.filter { it.address in connectedAddresses && it.protocol != null && it.address !in alreadyFound }

/** The picker's list after Rescan: the meter it just closed stays listed (marked needsRestart) if the scan couldn't hear it. */
fun withClosedMeter(found: List<DeviceCandidate>, closed: DeviceCandidate?): List<DeviceCandidate> =
    if (closed == null || found.any { it.address == closed.address }) found
    else found + closed.copy(needsRestart = true)

/** An unbonded heart-rate device reconnects by scanning, because its private address rotates and autoConnect would wait on a dead one. */
fun reconnectByScan(protocol: ProtocolId?, bonded: Boolean): Boolean =
    protocol == ProtocolId.HRS && !bonded

/** An unbonded heart-rate device isn't remembered: a non-bonding Central must not save the device, and its address would be dead anyway. */
fun shouldRemember(protocol: ProtocolId, bonded: Boolean): Boolean =
    protocol != ProtocolId.HRS || bonded

/** The device a reconnect scan connects to: only a lone heart-rate device, since the "known" address is dead and can't pick between several. */
fun reconnectCandidate(found: Collection<DeviceCandidate>): String? =
    found.filter { it.protocol == ProtocolId.HRS }.singleOrNull()?.address

/** The protocol a scan result is treated as: a known device can stop advertising its protocol's service, as the Fitbit Edge does after its heart-rate window. */
fun scanMatch(advertMatch: ProtocolId?, knownProtocol: ProtocolId?): ProtocolId? = advertMatch ?: knownProtocol

/** Whether an automatic scan offers the in-session picker: not after the user dismissed it (the Live screen's Scan offers it again). */
fun offersChoice(dismissed: Boolean): Boolean = !dismissed

/** An automatic window must not decide for the user while the picker is open; a scan the user started still connects. */
fun mayAutoConnect(askUser: Boolean, choiceOpen: Boolean): Boolean = askUser || !choiceOpen

/** Alert only when a choice newly appears: each 12 s auto-rescan re-sets the same list while the sheet is open. */
fun shouldAlertChoice(previous: List<DeviceCandidate>?, current: List<DeviceCandidate>?): Boolean =
    previous == null && current != null

enum class ScanStartAction { OPEN, SKIP, PREEMPT }

/**
 * What a new scan does given the open window ([openWindowIsReconnect] null when none is open).
 * Only a requested scan pre-empts, and only a reconnect window: that loop keeps a window open most
 * of the time, so Setup's Scan would otherwise be skipped and show nothing.
 */
fun scanStartAction(openWindowIsReconnect: Boolean?, requestIsReconnect: Boolean): ScanStartAction = when {
    openWindowIsReconnect == null -> ScanStartAction.OPEN
    openWindowIsReconnect && !requestIsReconnect -> ScanStartAction.PREEMPT
    else -> ScanStartAction.SKIP
}
