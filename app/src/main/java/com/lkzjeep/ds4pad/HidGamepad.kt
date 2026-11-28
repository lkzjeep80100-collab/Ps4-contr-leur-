package com.lkzjeep.ds4pad

import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothHidDevice
import android.bluetooth.BluetoothHidDeviceAppSdpSettings
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothProfile
import android.content.Context
import android.os.Handler
import android.os.Looper
import java.util.concurrent.Executors

class HidGamepad(private val context: Context, private val listener: Listener) {

    interface Listener {
        fun onHidRegistered(ready: Boolean)
        fun onHostConnected(connected: Boolean)
        fun onRegistrationError(message: String)
    }

    companion object {
        private const val REPORT_ID = 0x11
        private const val REPORT_SIZE = 78
        private const val SEND_INTERVAL_MS = 8L
        private const val CRC_SEED = 0xA1

        val DESCRIPTOR: ByteArray = intArrayOf(
            0x05, 0x01, 0x09, 0x05, 0xA1, 0x01, 0x85, 0x01, 0x75, 0x08, 0x95, 0x0A,
            0x81, 0x02, 0x06, 0x04, 0xFF, 0x85, 0x02, 0x09, 0x24, 0x95, 0x24, 0xB1,
            0x02, 0x85, 0xA3, 0x09, 0x25, 0x95, 0x30, 0xB1, 0x02, 0x85, 0x05, 0x09,
            0x26, 0x95, 0x28, 0xB1, 0x02, 0x85, 0x06, 0x09, 0x27, 0x95, 0x34, 0xB1,
            0x02, 0x85, 0x07, 0x09, 0x28, 0x95, 0x30, 0xB1, 0x02, 0x85, 0x08, 0x09,
            0x29, 0x95, 0x2F, 0xB1, 0x02, 0x06, 0x03, 0xFF, 0x85, 0x03, 0x09, 0x21,
            0x95, 0x26, 0xB1, 0x02, 0x85, 0x04, 0x09, 0x22, 0x95, 0x2E, 0xB1, 0x02,
            0x85, 0xF0, 0x09, 0x47, 0x95, 0x3F, 0xB1, 0x02, 0x85, 0xF1, 0x09, 0x48,
            0x95, 0x3F, 0xB1, 0x02, 0x85, 0xF2, 0x09, 0x49, 0x95, 0x0F, 0xB1, 0x02,
            0x85, 0x11, 0x06, 0x00, 0xFF, 0x09, 0x20, 0x95, 0x02, 0x81, 0x02, 0x05,
            0x01, 0x09, 0x30, 0x09, 0x31, 0x09, 0x32, 0x09, 0x35, 0x15, 0x00, 0x26,
            0xFF, 0x00, 0x75, 0x08, 0x95, 0x04, 0x81, 0x02, 0x09, 0x39, 0x15, 0x00,
            0x25, 0x07, 0x75, 0x04, 0x95, 0x01, 0x81, 0x42, 0x05, 0x09, 0x19, 0x01,
            0x29, 0x0E, 0x15, 0x00, 0x25, 0x01, 0x75, 0x01, 0x95, 0x0E, 0x81, 0x02,
            0x75, 0x06, 0x95, 0x01, 0x81, 0x01, 0x05, 0x01, 0x09, 0x33, 0x09, 0x34,
            0x15, 0x00, 0x26, 0xFF, 0x00, 0x75, 0x08, 0x95, 0x02, 0x81, 0x02, 0x06,
            0x00, 0xFF, 0x09, 0x20, 0x95, 0x03, 0x81, 0x02, 0x05, 0x01, 0x19, 0x40,
            0x29, 0x42, 0x16, 0x00, 0x80, 0x26, 0x00, 0x7F, 0x75, 0x10, 0x95, 0x03,
            0x81, 0x02, 0x19, 0x43, 0x29, 0x45, 0x16, 0x00, 0xE0, 0x26, 0xFF, 0x1F,
            0x95, 0x03, 0x81, 0x02, 0x06, 0x00, 0xFF, 0x09, 0x20, 0x15, 0x00, 0x26,
            0xFF, 0x00, 0x75, 0x08, 0x95, 0x31, 0x81, 0x02, 0x09, 0x21, 0x75, 0x08,
            0x95, 0x4D, 0x91, 0x02, 0x85, 0x12, 0x09, 0x22, 0x95, 0x8D, 0x81, 0x02,
            0x09, 0x23, 0x91, 0x02, 0x85, 0x13, 0x09, 0x24, 0x95, 0xCD, 0x81, 0x02,
            0x09, 0x25, 0x91, 0x02, 0x85, 0x14, 0x09, 0x26, 0x96, 0x0D, 0x01, 0x81,
            0x02, 0x09, 0x27, 0x91, 0x02, 0x85, 0x15, 0x09, 0x28, 0x96, 0x4D, 0x01,
            0x81, 0x02, 0x09, 0x29, 0x91, 0x02, 0x85, 0x16, 0x09, 0x2A, 0x96, 0x8D,
            0x01, 0x81, 0x02, 0x09, 0x2B, 0x91, 0x02, 0x85, 0x17, 0x09, 0x2C, 0x96,
            0xCD, 0x01, 0x81, 0x02, 0x09, 0x2D, 0x91, 0x02, 0x85, 0x18, 0x09, 0x2E,
            0x96, 0x0D, 0x02, 0x81, 0x02, 0x09, 0x2F, 0x91, 0x02, 0x85, 0x19, 0x09,
            0x30, 0x96, 0x22, 0x02, 0x81, 0x02, 0x09, 0x31, 0x91, 0x02, 0x06, 0x80,
            0xFF, 0x85, 0x82, 0x09, 0x22, 0x95, 0x3F, 0xB1, 0x02, 0x85, 0x83, 0x09,
            0x23, 0xB1, 0x02, 0x85, 0x84, 0x09, 0x24, 0xB1, 0x02, 0x85, 0x90, 0x09,
            0x30, 0xB1, 0x02, 0x85, 0x91, 0x09, 0x31, 0xB1, 0x02, 0x85, 0x92, 0x09,
            0x32, 0xB1, 0x02, 0x85, 0x93, 0x09, 0x33, 0xB1, 0x02, 0x85, 0xA0, 0x09,
            0x40, 0xB1, 0x02, 0x85, 0xA4, 0x09, 0x44, 0xB1, 0x02, 0xC0
        ).map { it.toByte() }.toByteArray()
    }

    private val handler = Handler(Looper.getMainLooper())
    private val executor = Executors.newSingleThreadExecutor()
    private val adapter: BluetoothAdapter? =
        (context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager)?.adapter

    private var hid: BluetoothHidDevice? = null
    private var host: BluetoothDevice? = null
    private var registering = false

    private val pending = ControllerState()
    private val lock = Any()
    private val crc = java.util.zip.CRC32()
    @Volatile
    private var sending = false

    private val serviceListener = object : BluetoothProfile.ServiceListener {
        override fun onServiceConnected(profile: Int, proxy: BluetoothProfile) {
            val h = proxy as BluetoothHidDevice
            hid = h
            h.registerCallback(callback)
            try {
                val sdp = BluetoothHidDeviceAppSdpSettings(
                    "Wireless Controller",
                    "Sony Interactive Entertainment",
                    "Wireless Controller",
                    BluetoothHidDevice.SUBCLASS1_GAMEPAD,
                    DESCRIPTOR
                )
                val ok = h.registerApp(sdp)
                handler.post {
                    registering = false
                    if (ok) listener.onHidRegistered(true)
                    else listener.onRegistrationError("Enregistrement HID refuse par le systeme")
                }
            } catch (e: Exception) {
                handler.post {
                    registering = false
                    listener.onRegistrationError(e.message ?: "Erreur HID")
                }
            }
        }

        override fun onServiceDisconnected(profile: Int) {
            hid = null
            host = null
            sending = false
            handler.post {
                registering = false
                listener.onHidRegistered(false)
            }
        }
    }

    private val callback = object : BluetoothHidDevice.Callback() {
        override fun onConnectionStateChanged(device: BluetoothDevice, state: Int) {
            handler.post {
                when (state) {
                    BluetoothProfile.STATE_CONNECTED -> {
                        host = device
                        listener.onHostConnected(true)
                        startSending()
                    }
                    BluetoothProfile.STATE_DISCONNECTED -> {
                        if (host == device) {
                            host = null
                            listener.onHostConnected(false)
                        }
                    }
                }
            }
        }

        override fun onAppUnregistered() {
            handler.post {
                sending = false
                hid = null
                host = null
                listener.onHidRegistered(false)
            }
        }
    }

    fun register() {
        if (hid != null || registering) return
        val a = adapter ?: run {
            listener.onRegistrationError("Bluetooth indisponible")
            return
        }
        if (!a.isEnabled) {
            listener.onRegistrationError("Bluetooth desactive")
            return
        }
        registering = true
        try {
            a.getProfileProxy(context, serviceListener, BluetoothProfile.HID_DEVICE)
        } catch (e: Exception) {
            registering = false
            listener.onRegistrationError(e.message ?: "Erreur Bluetooth")
        }
    }

    fun connectHost() {
        val h = hid ?: return
        val a = adapter ?: return
        executor.execute {
            try {
                val bonded = a.bondedDevices ?: return@execute
                val candidates = bonded.filter { d ->
                    val n = d.name ?: return@filter false
                    n.contains("Wireless Controller", ignoreCase = true) ||
                        n.contains("PS4", ignoreCase = true) ||
                        n.contains("PlayStation", ignoreCase = true)
                }
                for (d in candidates.distinctBy { it.address }) {
                    try {
                        h.connect(d)
                    } catch (_: Exception) {
                    }
                }
            } catch (_: SecurityException) {
            }
        }
    }

    fun updateState(s: ControllerState) {
        synchronized(lock) {
            pending.copyFrom(s)
        }
    }

    private fun startSending() {
        if (sending) return
        sending = true
        executor.execute {
            while (sending) {
                val started = System.currentTimeMillis()
                tick()
                val elapsed = System.currentTimeMillis() - started
                if (elapsed < SEND_INTERVAL_MS) {
                    try {
                        Thread.sleep(SEND_INTERVAL_MS - elapsed)
                    } catch (_: InterruptedException) {
                        break
                    }
                }
            }
        }
    }

    private fun tick() {
        val h = hid ?: return
        val d = host ?: return
        val report = synchronized(lock) { buildReport(pending) }
        crc.reset()
        crc.update(CRC_SEED.toByte().toInt())
        crc.update(report, 0, REPORT_SIZE - 4)
        val v = crc.value
        report[REPORT_SIZE - 4] = (v and 0xFF).toByte()
        report[REPORT_SIZE - 3] = ((v shr 8) and 0xFF).toByte()
        report[REPORT_SIZE - 2] = ((v shr 16) and 0xFF).toByte()
        report[REPORT_SIZE - 1] = ((v shr 24) and 0xFF).toByte()
        try {
            h.sendInputReport(d, REPORT_ID, report)
        } catch (_: Exception) {
        }
    }

    private fun buildReport(s: ControllerState): ByteArray {
        val b = ByteArray(REPORT_SIZE)
        b[0] = REPORT_ID.toByte()
        b[3] = s.lx.toByte()
        b[4] = s.ly.toByte()
        b[5] = s.rx.toByte()
        b[6] = s.ry.toByte()
        var bits7 = (s.hat and 0x0F)
        if (s.square) bits7 = bits7 or 0x10
        if (s.cross) bits7 = bits7 or 0x20
        if (s.circle) bits7 = bits7 or 0x40
        if (s.triangle) bits7 = bits7 or 0x80
        b[7] = bits7.toByte()
        var bits8 = 0
        if (s.l1) bits8 = bits8 or 0x01
        if (s.r1) bits8 = bits8 or 0x02
        if (s.l2 > 0) bits8 = bits8 or 0x04
        if (s.r2 > 0) bits8 = bits8 or 0x08
        if (s.share) bits8 = bits8 or 0x10
        if (s.options) bits8 = bits8 or 0x20
        if (s.l3) bits8 = bits8 or 0x40
        if (s.r3) bits8 = bits8 or 0x80
        b[8] = bits8.toByte()
        var bits9 = 0
        if (s.ps) bits9 = bits9 or 0x01
        b[9] = bits9.toByte()
        b[10] = s.l2.toByte()
        b[11] = s.r2.toByte()
        return b
    }

    fun close() {
        sending = false
        try {
            hid?.unregisterApp()
            hid?.unregisterCallback(callback)
        } catch (_: Exception) {
        }
        adapter?.closeProfileProxy(BluetoothProfile.HID_DEVICE, serviceListener)
        hid = null
        host = null
    }
}
