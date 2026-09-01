package com.thapcyber.experiment9

import android.Manifest
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothSocket
import android.content.Intent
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.thapcyber.experiment9.ui.theme.Experiment9Theme
import java.io.IOException
import java.util.UUID
import kotlin.concurrent.thread

class MainActivity : ComponentActivity() {

    private lateinit var bluetoothAdapter: BluetoothAdapter

    private var socket: BluetoothSocket? = null
    private var serverSocket: android.bluetooth.BluetoothServerSocket? = null

    private var status by mutableStateOf("Ready")
    private var messageText by mutableStateOf("")
    private var messages by mutableStateOf(listOf<String>())
    private var pairedDevices by mutableStateOf(listOf<BluetoothDevice>())

    companion object {
        private const val APP_NAME = "Experiment9Chat"

        private val APP_UUID: UUID =
            UUID.fromString("8ce255c0-200a-11e0-ac64-0800200c9a66")
    }

    private val permissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { permissions ->

            val granted = requiredPermissions().all { permission ->
                permissions[permission] == true
            }

            if (granted) {
                status = "Bluetooth permissions granted"
                loadPairedDevices()
            } else {
                status = "Bluetooth permissions required"
            }
        }

    private val enableBluetoothLauncher =
        registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) {
            status = if (bluetoothAdapter.isEnabled) {
                "Bluetooth is enabled"
            } else {
                "Bluetooth is disabled"
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val bluetoothManager =
            getSystemService(BLUETOOTH_SERVICE) as BluetoothManager

        bluetoothAdapter = bluetoothManager.adapter

        setContent {
            Experiment9Theme {
                BluetoothChatApp()
            }
        }

        if (!permissionsGranted()) {
            permissionLauncher.launch(requiredPermissions())
        } else {
            loadPairedDevices()
        }
    }

    private fun requiredPermissions(): Array<String> {

        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            arrayOf(
                Manifest.permission.BLUETOOTH_CONNECT,
                Manifest.permission.BLUETOOTH_SCAN
            )
        } else {
            emptyArray()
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

    private fun loadPairedDevices() {

        if (!permissionsGranted()) {
            return
        }

        try {
            pairedDevices =
                bluetoothAdapter.bondedDevices.toList()

            status = if (pairedDevices.isEmpty()) {
                "No paired devices found"
            } else {
                "${pairedDevices.size} paired device(s) found"
            }

        } catch (e: SecurityException) {
            status = "Bluetooth permission denied"
        }
    }

    private fun enableBluetooth() {

        if (!bluetoothAdapter.isEnabled) {

            val intent =
                Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE)

            enableBluetoothLauncher.launch(intent)

        } else {
            status = "Bluetooth is enabled"
        }
    }

    private fun startServer() {

        if (!permissionsGranted()) {
            permissionLauncher.launch(requiredPermissions())
            return
        }

        if (!bluetoothAdapter.isEnabled) {
            status = "Enable Bluetooth first"
            return
        }

        thread {

            try {

                serverSocket =
                    bluetoothAdapter.listenUsingRfcommWithServiceRecord(
                        APP_NAME,
                        APP_UUID
                    )

                runOnUiThread {
                    status = "Waiting for connection..."
                }

                socket = serverSocket?.accept()

                serverSocket?.close()
                serverSocket = null

                runOnUiThread {
                    status = "Connected"
                    addMessage("Connected to device")
                }

                listenForMessages()

            } catch (e: IOException) {

                runOnUiThread {
                    status = "Server error: ${e.message}"
                }
            } catch (e: SecurityException) {

                runOnUiThread {
                    status = "Bluetooth permission denied"
                }
            }
        }
    }

    private fun connectToDevice(device: BluetoothDevice) {

        if (!permissionsGranted()) {
            permissionLauncher.launch(requiredPermissions())
            return
        }

        thread {

            try {

                runOnUiThread {
                    status = "Connecting to ${getDeviceName(device)}..."
                }

                bluetoothAdapter.cancelDiscovery()

                val newSocket =
                    device.createRfcommSocketToServiceRecord(APP_UUID)

                newSocket.connect()

                socket = newSocket

                runOnUiThread {
                    status = "Connected"
                    addMessage("Connected to ${getDeviceName(device)}")
                }

                listenForMessages()

            } catch (e: IOException) {

                runOnUiThread {
                    status = "Connection failed: ${e.message}"
                }

            } catch (e: SecurityException) {

                runOnUiThread {
                    status = "Bluetooth permission denied"
                }
            }
        }
    }

    private fun listenForMessages() {

        val currentSocket = socket ?: return

        thread {

            try {

                val reader =
                    currentSocket.inputStream.bufferedReader()

                while (true) {

                    val message = reader.readLine()
                        ?: break

                    runOnUiThread {
                        addMessage("Other: $message")
                    }
                }

            } catch (e: IOException) {

                runOnUiThread {
                    status = "Disconnected"
                }
            }
        }
    }

    private fun sendMessage() {

        val text = messageText.trim()

        if (text.isEmpty()) {
            return
        }

        val currentSocket = socket

        if (currentSocket == null || !currentSocket.isConnected) {

            addMessage("Not connected")

            return
        }

        thread {

            try {

                currentSocket.outputStream
                    .bufferedWriter()
                    .apply {
                        write(text)
                        newLine()
                        flush()
                    }

                runOnUiThread {
                    addMessage("You: $text")
                    messageText = ""
                }

            } catch (e: IOException) {

                runOnUiThread {
                    status = "Send failed: ${e.message}"
                }
            }
        }
    }

    private fun addMessage(message: String) {

        messages = messages + message
    }

    private fun getDeviceName(device: BluetoothDevice): String {

        return try {

            if (
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.BLUETOOTH_CONNECT
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                "Bluetooth device"
            } else {
                device.name ?: "Unknown device"
            }

        } catch (e: SecurityException) {
            "Bluetooth device"
        }
    }

    private fun disconnect() {

        try {
            socket?.close()
            serverSocket?.close()
        } catch (_: IOException) {
        }

        socket = null
        serverSocket = null
        status = "Disconnected"
    }

    override fun onDestroy() {

        disconnect()

        super.onDestroy()
    }

    @androidx.compose.runtime.Composable
    fun BluetoothChatApp() {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Top
        ) {

            Text(
                text = "Bluetooth Text Chat",
                modifier = Modifier.padding(bottom = 16.dp)
            )

            Text(
                text = "Status: $status",
                modifier = Modifier.padding(bottom = 16.dp)
            )

            Button(
                onClick = {
                    enableBluetooth()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Enable Bluetooth")
            }

            Button(
                onClick = {
                    startServer()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
            ) {
                Text("Start Server")
            }

            Button(
                onClick = {
                    loadPairedDevices()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
            ) {
                Text("Refresh Paired Devices")
            }

            if (pairedDevices.isNotEmpty()) {

                Text(
                    text = "Paired Devices",
                    modifier = Modifier.padding(
                        top = 16.dp,
                        bottom = 8.dp
                    )
                )

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {

                    items(pairedDevices) { device ->

                        Button(
                            onClick = {
                                connectToDevice(device)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp)
                        ) {
                            Text(
                                "Connect: ${getDeviceName(device)}"
                            )
                        }
                    }
                }

            } else {

                Text(
                    text = "No paired devices",
                    modifier = Modifier.padding(top = 16.dp)
                )
            }

            OutlinedTextField(
                value = messageText,
                onValueChange = {
                    messageText = it
                },
                label = {
                    Text("Message")
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp)
            )

            Button(
                onClick = {
                    sendMessage()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
            ) {
                Text("Send")
            }

            Button(
                onClick = {
                    disconnect()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
            ) {
                Text("Disconnect")
            }

            Text(
                text = "Messages",
                modifier = Modifier.padding(
                    top = 16.dp,
                    bottom = 8.dp
                )
            )

            LazyColumn(
                modifier = Modifier.fillMaxWidth()
            ) {
                items(messages) { message ->
                    Text(
                        text = message,
                        modifier = Modifier.padding(
                            vertical = 4.dp
                        )
                    )
                }
            }
        }
    }
}