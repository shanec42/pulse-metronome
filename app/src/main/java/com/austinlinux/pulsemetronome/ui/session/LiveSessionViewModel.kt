package com.austinlinux.pulsemetronome.ui.session

import androidx.lifecycle.ViewModel
import com.austinlinux.pulsemetronome.ble.BleModule
import com.austinlinux.pulsemetronome.ble.DeviceCandidate
import com.austinlinux.pulsemetronome.engine.SessionState
import com.austinlinux.pulsemetronome.service.SessionStateBus
import com.austinlinux.pulsemetronome.source.PulseSource
import com.austinlinux.pulsemetronome.source.PulseSourceKind
import kotlinx.coroutines.flow.StateFlow

/**
 * Thin pass-through of SessionStateBus.state for the Compose screen - the UI layer has no
 * direct reference to the service-owned SessionEngine instance, per Task 16's design (the
 * bus is the only bridge between the foreground service and this screen). Also exposes the
 * session source's connectionState (bell-curve pacing redesign) so the AWAITING_START
 * waiting state can distinguish "Connecting…" from "Verifying pulse (n/3)". [source] is the
 * provider the session runs on ([bleModule] for an oximeter, the watch source otherwise).
 */
class LiveSessionViewModel(
    private val bleModule: BleModule,
    val sourceKind: PulseSourceKind = PulseSourceKind.OXIMETER,
    private val source: PulseSource = bleModule
) : ViewModel() {
    val scanInProgressSince: StateFlow<Long?> = bleModule.scanInProgressSince
    val connectingSince: StateFlow<Long?> = bleModule.connectingSince
    fun onScanNow() = bleModule.manualRescan()

    val pendingChoice: StateFlow<List<DeviceCandidate>?> = bleModule.pendingChoice
    fun onDevicePicked(c: DeviceCandidate) = bleModule.connectTo(c.address, waitForAdvertising = c.needsRestart)
    fun onDismissChoice() = bleModule.dismissPendingChoice()

    val state: StateFlow<SessionState?> = SessionStateBus.state
    val endedSessionId: StateFlow<Long?> = SessionStateBus.endedSessionId
    fun consumeEndedSessionId() = SessionStateBus.clearEndedSessionId()
    val connectionState: StateFlow<Boolean> = source.connectionState
    val batteryPercent: StateFlow<Int?> = source.batteryPercent
    val deviceName: StateFlow<String?> = source.connectedDeviceName
}
