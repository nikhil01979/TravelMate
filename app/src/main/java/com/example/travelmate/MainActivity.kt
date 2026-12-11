package com.example.travelmate

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.core.content.ContextCompat
import com.example.travelmate.viewmodel.AuthViewModel
import com.google.android.libraries.places.api.Places

// Main activity
class MainActivity : ComponentActivity() {

    // Permission launcher
    private val notificationPermissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { isGranted ->
            if (isGranted) {
                // Permission granted
            } else {
                // Permission denied
            }
        }

    // Request permission
    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {

            val permission = Manifest.permission.POST_NOTIFICATIONS

            if (ContextCompat.checkSelfPermission(
                    this,
                    permission
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                notificationPermissionLauncher.launch(permission)
            }
        }
    }

    // Activity setup
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Check API key
        check(BuildConfig.MAPS_API_KEY.isNotBlank()) {
            "Missing Google Maps API key in local.properties"
        }

        // Initialize Places
        Places.initializeWithNewPlacesApiEnabled(
            applicationContext,
            BuildConfig.MAPS_API_KEY
        )

        // Request permission
        requestNotificationPermission()

        // Set app content
        setContent {
            MaterialTheme {
                Surface {

                    // Create ViewModel
                    val authViewModel: AuthViewModel = viewModel()

                    AppNavGraph(
                        authViewModel = authViewModel
                    )
                }
            }
        }
    }
}