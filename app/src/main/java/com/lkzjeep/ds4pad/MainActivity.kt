package com.lkzjeep.ds4pad

import android.Manifest
import android.bluetooth.BluetoothAdapter
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity(), HidGamepad.Listener {

    private lateinit var gamepad: HidGamepad
    private lateinit var padView: TouchControllerView
    private lateinit var status: TextView

    private var hidReady = false
    private var ps4Connected = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        val root = FrameLayout(this)
        padView = TouchControllerView(this) { gamepad.updateState(it) }
        root.addView(
            padView,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        )

        val bar = LinearLayout(this)
        bar.orientation = LinearLayout.HORIZONTAL
        bar.setPadding(24, 16, 24, 16)
        status = TextView(this).apply {
            text = getString(R.string.status_init)
            setTextColor(0xFFFFFFFF.toInt())
            setPadding(0, 8, 16, 8)
        }
        val pair = Button(this).apply {
            text = getString(R.string.make_visible)
            setOnClickListener { requestDiscoverable() }
        }
        val connect = Button(this).apply {
            text = getString(R.string.connect_ps4)
            setOnClickListener { gamepad.connectHost() }
        }
        bar.addView(
            status,
            LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        )
        bar.addView(pair)
        bar.addView(connect)
        root.addView(
            bar,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT
            )
        )
        setContentView(root)

        if (Build.VERSION.SDK_INT >= 31 &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT)
            != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.BLUETOOTH_CONNECT),
                REQUEST_PERMISSION
            )
        }
        gamepad = HidGamepad(this, this)
    }

    override fun onResume() {
        super.onResume()
        if (Build.VERSION.SDK_INT < 31 ||
            ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT)
            == PackageManager.PERMISSION_GRANTED
        ) {
            gamepad.register()
        }
        updateStatus()
    }

    override fun onDestroy() {
        gamepad.close()
        super.onDestroy()
    }

    private fun requestDiscoverable() {
        try {
            startActivityForResult(
                Intent(BluetoothAdapter.ACTION_REQUEST_DISCOVERABLE)
                    .putExtra(BluetoothAdapter.EXTRA_DISCOVERABLE_DURATION, 300),
                REQUEST_DISCOVERABLE
            )
        } catch (e: Exception) {
            Toast.makeText(this, e.message ?: "Erreur Bluetooth", Toast.LENGTH_LONG).show()
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_PERMISSION &&
            grantResults.isNotEmpty() &&
            grantResults[0] == PackageManager.PERMISSION_GRANTED
        ) {
            gamepad.register()
        }
    }

    override fun onHidRegistered(ready: Boolean) {
        hidReady = ready
        runOnUiThread { updateStatus() }
    }

    override fun onHostConnected(connected: Boolean) {
        ps4Connected = connected
        runOnUiThread { updateStatus() }
    }

    override fun onRegistrationError(message: String) {
        runOnUiThread {
            Toast.makeText(this, message, Toast.LENGTH_LONG).show()
            updateStatus()
        }
    }

    private fun updateStatus() {
        status.text = getString(
            R.string.status_line,
            getString(if (hidReady) R.string.state_ready else R.string.state_not_ready),
            getString(if (ps4Connected) R.string.state_connected else R.string.state_disconnected)
        )
    }

    companion object {
        private const val REQUEST_PERMISSION = 1
        private const val REQUEST_DISCOVERABLE = 2
    }
}
