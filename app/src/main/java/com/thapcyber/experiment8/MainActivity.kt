package com.thapcyber.experiment8

import android.Manifest
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.thapcyber.experiment8.ui.theme.Experiment8Theme

class MainActivity : ComponentActivity() {

    private lateinit var bluetoothAdapter: BluetoothAdapter

    private var devices by mutableStateOf(listOf<String>())
    private var status by mutableStateOf("Ready to scan")

    private val permissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { permissions ->

            val scanGranted =
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    permissions[Manifest.permission.BLUETOOTH_SCAN] == true
                } else {
                    permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true
                }

            val connectGranted =
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    permissions[Manifest.permission.BLUETOOTH_CONNECT] == true
                } else {
                    true
                }

            if (scanGranted && connectGranted) {
                status = "Permissions granted"
                enableBluetooth()
            } else {
                status = "Bluetooth permissions are required"
            }
        }
    private val bluetoothEnableLauncher =
        registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) {
            status = if (bluetoothAdapter.isEnabled) {
                "Bluetooth is enabled"
            } else {
                "Bluetooth is disabled"
            }
        }

    private val bluetoothReceiver = object : BroadcastReceiver() {

        override fun onReceive(context: Context, intent: Intent) {

            when (intent.action) {

                BluetoothDevice.ACTION_FOUND -> {

                    val device: BluetoothDevice? =
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            intent.getParcelableExtra(
                                BluetoothDevice.EXTRA_DEVICE,
                                BluetoothDevice::class.java
                            )
                        } else {
                            @Suppress("DEPRECATION")
                            intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)
                        }

                    if (device != null) {

                        val deviceName =
                            try {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                                    ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.BLUETOOTH_CONNECT
                                    ) != PackageManager.PERMISSION_GRANTED
                                ) {
                                    "Unknown device"
                                } else {
                                    device.name ?: "Unknown device"
                                }
                            } catch (e: SecurityException) {
                                "Unknown device"
                            }

                        val deviceAddress = device.address

                        val item = "$deviceName\n$deviceAddress"

                        if (!devices.contains(item)) {
                            devices = devices + item
                        }
                    }
                }

                BluetoothAdapter.ACTION_DISCOVERY_STARTED -> {
                    status = "Scanning for Bluetooth devices..."
                }

                BluetoothAdapter.ACTION_DISCOVERY_FINISHED -> {
                    status = "Scan finished"
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val bluetoothManager =
            getSystemService(BLUETOOTH_SERVICE) as BluetoothManager

        bluetoothAdapter = bluetoothManager.adapter

        val filter = IntentFilter().apply {
            addAction(BluetoothDevice.ACTION_FOUND)
            addAction(BluetoothAdapter.ACTION_DISCOVERY_STARTED)
            addAction(BluetoothAdapter.ACTION_DISCOVERY_FINISHED)
        }

        registerReceiver(bluetoothReceiver, filter)

        setContent {
            Experiment8Theme {
                BluetoothApp()
            }
        }
    }

    private fun requiredPermissions(): Array<String> {

        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {

            arrayOf(
                Manifest.permission.BLUETOOTH_SCAN,
                Manifest.permission.BLUETOOTH_CONNECT
            )

        } else {

            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION
            )
        }
    }

    private fun permissionsGranted(): Boolean {

        return requiredPermissions().all { permission ->
            ContextCompat.checkSelfPermission(
                this,
                permission
            ) == PackageManager.PERMISSION_GRANTED
        }
    }

    private fun requestBluetoothPermissions() {

        permissionLauncher.launch(requiredPermissions())
    }

    private fun enableBluetooth() {

        if (!bluetoothAdapter.isEnabled) {

            val intent =
                Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE)

            bluetoothEnableLauncher.launch(intent)

        } else {
            status = "Bluetooth is enabled"
        }
    }

    private fun scanDevices() {

        if (!permissionsGranted()) {
            requestBluetoothPermissions()
            return
        }

        if (!bluetoothAdapter.isEnabled) {
            enableBluetooth()
            return
        }

        devices = emptyList()

        try {
            bluetoothAdapter.startDiscovery()
            status = "Starting Bluetooth scan..."
        } catch (e: SecurityException) {
            status = "Bluetooth permission denied"
        }
    }

    @androidx.compose.runtime.Composable
    fun BluetoothApp() {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Top
        ) {

            Text(
                text = "Bluetooth Device Scanner",
                modifier = Modifier.padding(bottom = 20.dp)
            )

            Text(
                text = status,
                modifier = Modifier.padding(bottom = 20.dp)
            )

            Button(
                onClick = {
                    if (permissionsGranted()) {
                        enableBluetooth()
                    } else {
                        requestBluetoothPermissions()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Enable Bluetooth")
            }

            Button(
                onClick = {
                    scanDevices()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp)
            ) {
                Text("Scan Nearby Devices")
            }

            Text(
                text = "Devices Found: ${devices.size}",
                modifier = Modifier.padding(top = 24.dp, bottom = 12.dp)
            )

            LazyColumn {

                items(devices) { device ->

                    Text(
                        text = device,
                        modifier = Modifier.padding(
                            vertical = 10.dp
                        )
                    )
                }
            }
        }
    }

    override fun onDestroy() {

        super.onDestroy()

        try {
            unregisterReceiver(bluetoothReceiver)
        } catch (e: Exception) {
            // Receiver was already unregistered.
        }
    }
}