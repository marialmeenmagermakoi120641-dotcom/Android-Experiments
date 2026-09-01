package com.thapcyber.experiment10

import android.Manifest
import android.content.pm.PackageManager
import android.net.wifi.WifiManager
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
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.thapcyber.experiment10.ui.theme.Experiment10Theme

class MainActivity : ComponentActivity() {

    private var wifiName by mutableStateOf("Not connected")
    private var rssi by mutableStateOf("--")
    private var signalLevel by mutableStateOf("--")
    private var status by mutableStateOf("Ready")

    private val permissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { permissions ->

            val granted = requiredPermissions().all { permission ->
                permissions[permission] == true
            }

            if (granted) {
                readWifiSignal()
            } else {
                status = "Wi-Fi permission denied"
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            Experiment10Theme {
                WifiSignalApp()
            }
        }

        if (hasPermissions()) {
            readWifiSignal()
        } else {
            requestPermissions()
        }
    }

    private fun requiredPermissions(): Array<String> {

        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            arrayOf(
                Manifest.permission.NEARBY_WIFI_DEVICES,
                Manifest.permission.ACCESS_WIFI_STATE
            )
        } else {
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_WIFI_STATE
            )
        }
    }

    private fun hasPermissions(): Boolean {
        return requiredPermissions().all { permission ->
            ContextCompat.checkSelfPermission(
                this,
                permission
            ) == PackageManager.PERMISSION_GRANTED
        }
    }

    private fun requestPermissions() {
        permissionLauncher.launch(requiredPermissions())
    }

    @Suppress("DEPRECATION")
    private fun readWifiSignal() {

        try {

            val wifiManager =
                applicationContext.getSystemService(WIFI_SERVICE)
                        as WifiManager

            if (!wifiManager.isWifiEnabled) {
                status = "Wi-Fi is disabled"
                wifiName = "Not connected"
                rssi = "--"
                signalLevel = "--"
                return
            }

            val wifiInfo = wifiManager.connectionInfo

            val currentRssi = wifiInfo.rssi

            if (currentRssi == -127) {
                status = "Not connected to Wi-Fi"
                wifiName = "Not connected"
                rssi = "--"
                signalLevel = "--"
                return
            }

            wifiName = wifiInfo.ssid
                .removePrefix("\"")
                .removeSuffix("\"")

            rssi = "$currentRssi dBm"

            signalLevel = when {
                currentRssi >= -55 -> "Excellent"
                currentRssi >= -65 -> "Good"
                currentRssi >= -75 -> "Fair"
                else -> "Poor"
            }

            status = "Wi-Fi connected"

        } catch (e: SecurityException) {

            status = "Wi-Fi permission denied"

        } catch (e: Exception) {

            status = "Unable to read Wi-Fi information"
        }
    }

    @androidx.compose.runtime.Composable
    fun WifiSignalApp() {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center
        ) {

            Text(
                text = "Wi-Fi Signal Strength",
                modifier = Modifier.padding(bottom = 24.dp)
            )

            Text(
                text = "Status: $status",
                modifier = Modifier.padding(bottom = 16.dp)
            )

            Text(
                text = "Network: $wifiName",
                modifier = Modifier.padding(bottom = 16.dp)
            )

            Text(
                text = "Signal Strength: $rssi",
                modifier = Modifier.padding(bottom = 16.dp)
            )

            Text(
                text = "Signal Level: $signalLevel",
                modifier = Modifier.padding(bottom = 24.dp)
            )

            Button(
                onClick = {
                    if (hasPermissions()) {
                        readWifiSignal()
                    } else {
                        requestPermissions()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Refresh Signal")
            }
        }
    }
}