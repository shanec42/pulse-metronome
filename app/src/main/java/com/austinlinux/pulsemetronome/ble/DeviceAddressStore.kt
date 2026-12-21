package com.austinlinux.pulsemetronome.ble

import com.austinlinux.pulsemetronome.ble.protocol.ProtocolId

interface DeviceAddressStore {
    /** Known devices, most recently remembered first. */
    fun knownDevices(): List<KnownDevice>
    fun remember(address: String, protocol: ProtocolId)

    fun getRemembered(): String? = knownDevices().firstOrNull()?.address
    fun getRememberedProtocol(): ProtocolId? = knownDevices().firstOrNull()?.protocol
}
