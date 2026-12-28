package com.austinlinux.pulsemetronome.ble

import android.content.Context
import com.austinlinux.pulsemetronome.ble.protocol.ProtocolId

private const val PREFS_NAME = "ble_device_address_store"
private const val KEY_KNOWN_DEVICES = "known_devices"
private const val KEY_REMEMBERED_ADDRESS = "remembered_address"
private const val KEY_REMEMBERED_PROTOCOL = "remembered_protocol"

/** SharedPreferences-backed DeviceAddressStore, per Task 11's design (concrete
 *  implementation deferred to whichever task first needs to construct a real BleModule). */
class SharedPreferencesDeviceAddressStore(context: Context) : DeviceAddressStore {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override fun knownDevices(): List<KnownDevice> =
        if (prefs.contains(KEY_KNOWN_DEVICES)) {
            decodeKnownDevices(prefs.getString(KEY_KNOWN_DEVICES, null))
        } else {
            // Installs from before the list only have the single legacy pair; the legacy keys are never deleted.
            legacyKnownDevices(
                prefs.getString(KEY_REMEMBERED_ADDRESS, null),
                prefs.getString(KEY_REMEMBERED_PROTOCOL, null)
            )
        }

    override fun remember(address: String, protocol: ProtocolId) {
        prefs.edit()
            .putString(KEY_KNOWN_DEVICES, encodeKnownDevices(withMostRecent(knownDevices(), KnownDevice(address, protocol))))
            .apply()
    }
}
