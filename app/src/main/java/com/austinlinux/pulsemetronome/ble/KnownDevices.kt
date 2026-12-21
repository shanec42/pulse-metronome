package com.austinlinux.pulsemetronome.ble

import com.austinlinux.pulsemetronome.ble.protocol.ProtocolId

const val MAX_KNOWN_DEVICES = 5

/** A remembered BLE device; [protocol] is null when it was stored under a name we no longer know. */
data class KnownDevice(val address: String, val protocol: ProtocolId?)

/** Returns [list] with [device] at the top, any older entry for the same address removed, capped at [max]. */
fun withMostRecent(list: List<KnownDevice>, device: KnownDevice, max: Int = MAX_KNOWN_DEVICES): List<KnownDevice> =
    (listOf(device) + list.filter { it.address != device.address }).take(max)

/** Encodes the list as `ADDRESS|PROTOCOL` entries joined by `;`, with an empty protocol for null. */
fun encodeKnownDevices(list: List<KnownDevice>): String =
    list.joinToString(";") { "${it.address}|${it.protocol?.name.orEmpty()}" }

/** Decodes [encodeKnownDevices] output, skipping malformed entries and mapping unknown protocols to null. */
fun decodeKnownDevices(stored: String?): List<KnownDevice> {
    if (stored.isNullOrEmpty()) return emptyList()
    return stored.split(";").mapNotNull { entry ->
        val parts = entry.split("|")
        if (parts.size != 2 || parts[0].isBlank()) null
        else KnownDevice(parts[0], runCatching { ProtocolId.valueOf(parts[1]) }.getOrNull())
    }
}

/** Builds the list for installs that only have the old single remembered address and protocol. */
fun legacyKnownDevices(address: String?, protocolName: String?): List<KnownDevice> {
    if (address.isNullOrBlank()) return emptyList()
    return listOf(KnownDevice(address, protocolName?.let { runCatching { ProtocolId.valueOf(it) }.getOrNull() }))
}
