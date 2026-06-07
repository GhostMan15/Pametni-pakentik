// MainActivity.kt – CELOTNA POSODOBLJENA VERZIJA
package org.example.project

import android.Manifest
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.tooling.preview.Preview
import scan.QRMainScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val permissionLauncher =
            registerForActivityResult(
                ActivityResultContracts.RequestPermission()
            ) {}

        permissionLauncher.launch(Manifest.permission.CAMERA)

        setContent {
            AppNavigation(true)
        }
    }
}

@Composable
fun AppNavigation(hasPermission: Boolean) {
    val isLoggedIn = remember { mutableStateOf(false) }
    val loggedInUser = remember { mutableStateOf("") }
    val showHistory = remember { mutableStateOf(false) }   // ── NOVO

    when {
        showHistory.value -> {
            // ── NOVO: ekran z zgodovino ──────────────────────────────────────
            HistoryScreen(
                onBack = { showHistory.value = false }
            )
        }
        isLoggedIn.value -> {
            QRMainScreen(
                hasPermission = hasPermission,
                userId = loggedInUser.value,
                onNavigateToHistory = { showHistory.value = true }   // ── NOVO
            )
        }
        else -> {
            LoginScreen(
                onLoginSuccess = { email ->
                    loggedInUser.value = email
                    isLoggedIn.value = true
                },
                onNavigateToQR = {
                    isLoggedIn.value = true
                }
            )
        }
    }
}

@Preview
@Composable
fun AppAndroidPreview() {
    AppNavigation(true)
}