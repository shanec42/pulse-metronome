package com.austinlinux.pulsemetronome.ble

import android.content.Context
import com.austinlinux.pulsemetronome.ble.protocol.ProtocolId

private const val PREFS_NAME = "ble_device_address_store"
private const val KEY_REMEMBERED_ADDRESS = "remembered_address"
private const val KEY_REMEMBERED_PROTOCOL = "remembered_protocol"

/** SharedPreferences-backed DeviceAddressStore, per Task 11's design (concrete
 *  implementation deferred to whichever task first needs to construct a real BleModule). */
class SharedPreferencesDeviceAddressStore(context: Context) : DeviceAddressStore {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override fun getRemembered(): String? = prefs.getString(KEY_REMEMBERED_ADDRESS, null)

    override fun getRememberedProtocol(): ProtocolId? =
        prefs.getString(KEY_REMEMBERED_PROTOCOL, null)?.let { runCatching { ProtocolId.valueOf(it) }.getOrNull() }

    override fun remember(address: String, protocol: ProtocolId) {
        prefs.edit()
            .putString(KEY_REMEMBERED_ADDRESS, address)
            .putString(KEY_REMEMBERED_PROTOCOL, protocol.name)
            .apply()
    }
}
