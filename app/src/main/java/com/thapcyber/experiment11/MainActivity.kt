package com.thapcyber.experiment11

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.net.Uri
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.thapcyber.experiment11.ui.theme.Experiment11Theme

class MainActivity : ComponentActivity() {

    private var latitude by mutableStateOf("--")
    private var longitude by mutableStateOf("--")
    private var status by mutableStateOf("Getting location...")

    private val fusedLocationClient by lazy {
        LocationServices.getFusedLocationProviderClient(this)
    }

    private val locationPermissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { permissions ->

            val fineGranted =
                permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true

            val coarseGranted =
                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true

            if (fineGranted || coarseGranted) {
                getCurrentLocation()
            } else {
                status = "Location permission denied"
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            Experiment11Theme {
                LocationApp()
            }
        }

        checkLocationPermission()
    }

    private fun checkLocationPermission() {

        val fineGranted =
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED

        val coarseGranted =
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED

        if (fineGranted || coarseGranted) {
            getCurrentLocation()
        } else {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    private fun getCurrentLocation() {

        if (
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED &&
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            status = "Location permission required"
            return
        }

        status = "Getting current GPS location..."

        fusedLocationClient.lastLocation
            .addOnSuccessListener { location: Location? ->

                if (location != null) {

                    latitude =
                        "%.6f".format(location.latitude)

                    longitude =
                        "%.6f".format(location.longitude)

                    status = "GPS location found"

                } else {

                    status = "Location unavailable"
                }
            }
            .addOnFailureListener {

                status = "Unable to get location"
            }
    }

    private fun openGoogleMaps() {

        if (latitude == "--" || longitude == "--") {
            status = "Get your location first"
            return
        }

        val uri =
            Uri.parse(
                "geo:$latitude,$longitude?q=$latitude,$longitude(Current Location)"
            )

        val intent = Intent(
            Intent.ACTION_VIEW,
            uri
        )

        intent.setPackage("com.google.android.apps.maps")

        try {
            startActivity(intent)
        } catch (e: Exception) {

            val webUri =
                Uri.parse(
                    "https://www.google.com/maps/search/?api=1&query=$latitude,$longitude"
                )

            startActivity(
                Intent(
                    Intent.ACTION_VIEW,
                    webUri
                )
            )
        }
    }

    @Composable
    private fun LocationApp() {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                text = "GPS Location",
                modifier = Modifier.padding(bottom = 24.dp)
            )

            Text(
                text = "Status: $status",
                modifier = Modifier.padding(bottom = 20.dp)
            )

            Text(
                text = "Latitude: $latitude",
                modifier = Modifier.padding(bottom = 12.dp)
            )

            Text(
                text = "Longitude: $longitude",
                modifier = Modifier.padding(bottom = 24.dp)
            )

            Button(
                onClick = {
                    getCurrentLocation()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Get Current Location")
            }

            Button(
                onClick = {
                    openGoogleMaps()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp)
            ) {
                Text("Open in Google Maps")
            }
        }
    }
}