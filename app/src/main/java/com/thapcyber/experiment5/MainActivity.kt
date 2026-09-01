package com.thapcyber.experiment5

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.thapcyber.experiment5.ui.theme.Experiment5Theme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            Experiment5Theme {
                PersistenceApp()
            }
        }
    }
}

@androidx.compose.runtime.Composable
fun PersistenceApp() {

    val context = androidx.compose.ui.platform.LocalContext.current

    val preferences = remember {
        context.getSharedPreferences(
            "Experiment5Prefs",
            Context.MODE_PRIVATE
        )
    }

    var name by remember {
        mutableStateOf(
            preferences.getString("name", "") ?: ""
        )
    }

    var message by remember {
        mutableStateOf(
            if (name.isNotEmpty()) {
                "Saved data loaded successfully"
            } else {
                "No saved data"
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {

        Text(
            text = "Data Persistence",
            modifier = Modifier.padding(bottom = 24.dp)
        )

        OutlinedTextField(
            value = name,
            onValueChange = {
                name = it
            },
            label = {
                Text("Enter your name")
            },
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 20.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {

            Button(
                onClick = {

                    preferences.edit()
                        .putString("name", name)
                        .apply()

                    message = "Data saved successfully"
                }
            ) {
                Text("Save")
            }

            Button(
                onClick = {

                    preferences.edit()
                        .remove("name")
                        .apply()

                    name = ""
                    message = "Saved data cleared"
                }
            ) {
                Text("Clear")
            }
        }

        Text(
            text = message,
            modifier = Modifier.padding(top = 24.dp)
        )

        Text(
            text = "Stored Name: $name",
            modifier = Modifier.padding(top = 12.dp)
        )
    }
}