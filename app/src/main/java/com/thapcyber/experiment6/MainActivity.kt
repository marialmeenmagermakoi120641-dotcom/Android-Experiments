package com.thapcyber.experiment6

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import com.thapcyber.experiment6.ui.theme.Experiment6Theme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            Experiment6Theme {
                QuoteApp()
            }
        }
    }

    private fun getQuote(
        onResult: (String) -> Unit
    ) {

        lifecycleScope.launch(Dispatchers.IO) {

            try {

                val url = URL("https://dummyjson.com/quotes/random")

                val connection = url.openConnection() as HttpURLConnection

                connection.requestMethod = "GET"
                connection.connectTimeout = 15000
                connection.readTimeout = 15000

                connection.connect()

                val responseCode = connection.responseCode

                if (responseCode == HttpURLConnection.HTTP_OK) {

                    val response = connection.inputStream
                        .bufferedReader()
                        .use { it.readText() }

                    val json = JSONObject(response)

                    val quote = json.getString("quote")
                    val author = json.getString("author")

                    withContext(Dispatchers.Main) {

                        onResult("\"$quote\"\n\n— $author")

                        Toast.makeText(
                            this@MainActivity,
                            "$quote — $author",
                            Toast.LENGTH_LONG
                        ).show()
                    }

                } else {

                    withContext(Dispatchers.Main) {

                        onResult(
                            "HTTP Error: $responseCode"
                        )

                        Toast.makeText(
                            this@MainActivity,
                            "HTTP Error: $responseCode",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }

                connection.disconnect()

            } catch (e: Exception) {

                withContext(Dispatchers.Main) {

                    onResult(
                        "Connection Error:\n${e.message}"
                    )

                    Toast.makeText(
                        this@MainActivity,
                        "Connection failed",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    @Composable
    fun QuoteApp() {

        var quoteText by remember {
            mutableStateOf("Press the button to get a quote")
        }

        var loading by remember {
            mutableStateOf(false)
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center
        ) {

            Text(
                text = "Quote App",
                modifier = Modifier.padding(bottom = 24.dp)
            )

            Text(
                text = quoteText,
                modifier = Modifier.padding(bottom = 24.dp)
            )

            Button(
                onClick = {

                    loading = true
                    quoteText = "Connecting to API..."

                    getQuote { result ->
                        quoteText = result
                        loading = false
                    }

                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !loading
            ) {

                Text(
                    if (loading) {
                        "Loading..."
                    } else {
                        "Get Random Quote"
                    }
                )
            }
        }
    }
}