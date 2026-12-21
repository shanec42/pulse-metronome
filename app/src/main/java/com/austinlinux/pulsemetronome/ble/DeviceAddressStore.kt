package com.austinlinux.pulsemetronome.ble

import com.austinlinux.pulsemetronome.ble.protocol.ProtocolId

interface DeviceAddressStore {
    fun getRemembered(): String?
    fun getRememberedProtocol(): ProtocolId?
    fun remember(address: String, protocol: ProtocolId)
}
