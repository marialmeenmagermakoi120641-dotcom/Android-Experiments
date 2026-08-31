package com.thapcyber.experiment3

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
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import com.thapcyber.experiment3.ui.theme.Experiment3Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            Experiment3Theme {
                Calculator()
            }
        }
    }
}

@Composable
fun Calculator() {

    var number1 by remember { mutableStateOf("") }
    var number2 by remember { mutableStateOf("") }
    var result by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {

        Text(
            text = "Calculator",
            modifier = Modifier.padding(bottom = 20.dp)
        )

        OutlinedTextField(
            value = number1,
            onValueChange = { number1 = it },
            label = { Text("First Number") },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            ),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = number2,
            onValueChange = { number2 = it },
            label = { Text("Second Number") },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 20.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {

            Button(onClick = {
                result = calculate(number1, number2, "+")
            }) {
                Text("+")
            }

            Button(onClick = {
                result = calculate(number1, number2, "-")
            }) {
                Text("-")
            }

            Button(onClick = {
                result = calculate(number1, number2, "*")
            }) {
                Text("×")
            }

            Button(onClick = {
                result = calculate(number1, number2, "/")
            }) {
                Text("÷")
            }
        }

        Text(
            text = "Result: $result",
            modifier = Modifier.padding(top = 24.dp)
        )
    }
}

fun calculate(
    number1: String,
    number2: String,
    operation: String
): String {

    val a = number1.toDoubleOrNull()
    val b = number2.toDoubleOrNull()

    if (a == null || b == null) {
        return "Enter valid numbers"
    }

    return when (operation) {
        "+" -> (a + b).toString()
        "-" -> (a - b).toString()
        "*" -> (a * b).toString()
        "/" -> {
            if (b == 0.0) {
                "Cannot divide by zero"
            } else {
                (a / b).toString()
            }
        }
        else -> ""
    }
}