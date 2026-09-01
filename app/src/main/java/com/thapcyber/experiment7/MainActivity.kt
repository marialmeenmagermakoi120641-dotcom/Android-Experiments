package com.thapcyber.experiment7

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Toast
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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.thapcyber.experiment7.ui.theme.Experiment7Theme

class MainActivity : ComponentActivity() {

    private val permissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { permissions ->

            val receiveGranted =
                permissions[Manifest.permission.RECEIVE_SMS] == true

            val sendGranted =
                permissions[Manifest.permission.SEND_SMS] == true

            if (receiveGranted && sendGranted) {
                Toast.makeText(
                    this,
                    "SMS permissions granted",
                    Toast.LENGTH_LONG
                ).show()
            } else {
                Toast.makeText(
                    this,
                    "SMS permissions are required",
                    Toast.LENGTH_LONG
                ).show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            Experiment7Theme {
                SMSReplyApp()
            }
        }
    }

    private fun requestSMSPermissions() {

        val permissions = arrayOf(
            Manifest.permission.RECEIVE_SMS,
            Manifest.permission.SEND_SMS
        )

        permissionLauncher.launch(permissions)
    }

    private fun permissionsGranted(): Boolean {

        val receiveGranted =
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.RECEIVE_SMS
            ) == PackageManager.PERMISSION_GRANTED

        val sendGranted =
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.SEND_SMS
            ) == PackageManager.PERMISSION_GRANTED

        return receiveGranted && sendGranted
    }

    @Composable
    fun SMSReplyApp() {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center
        ) {

            Text(
                text = "SMS Auto Reply",
                modifier = Modifier.padding(bottom = 24.dp)
            )

            Text(
                text = if (permissionsGranted()) {
                    "Auto-reply is ready"
                } else {
                    "SMS permissions are required"
                },
                modifier = Modifier.padding(bottom = 24.dp)
            )

            Button(
                onClick = {
                    requestSMSPermissions()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Enable SMS Auto Reply")
            }

            Text(
                text = "Reply message: Thanks for your message. I will get back to you soon.",
                modifier = Modifier.padding(top = 24.dp)
            )
        }
    }
}