package com.austinlinux.pulsemetronome.ble

import java.util.UUID

/** What a screen-off scan filters on: Android pauses unfiltered BLE scans while the screen is off. */
data class ScanFilterSpec(val addresses: List<String>, val serviceUuids: List<UUID>)

/** Every known device's address (once each, order kept) plus every supported protocol's advertised service. */
fun screenOffScanFilters(knownAddresses: List<String>, serviceUuids: Set<UUID>): ScanFilterSpec =
    ScanFilterSpec(knownAddresses.distinct(), serviceUuids.toList())
