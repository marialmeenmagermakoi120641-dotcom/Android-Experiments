package com.thapcyber.experiment2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.Text
import com.thapcyber.experiment2.ui.theme.Experiment2Theme

class WelcomeActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val username = intent.getStringExtra("username") ?: "User"

        setContent {
            Experiment2Theme {
                Text(
                    text = "Welcome, $username!"
                )
            }
        }
    }
}