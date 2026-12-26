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
import androidx.activity.compose.BackHandler

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val permissionLauncher =
            registerForActivityResult(
                ActivityResultContracts.RequestPermission()
            ) {}

        permissionLauncher.launch(Manifest.permission.CAMERA)

        //ce bos rabu backend testirat odkomentiri ta prvi setConent pa zakomentiri ta spodnega al pa spremen screen

        /*setContent {
            AppNavigation(true)
        }*/
        setContent {
            // zacasni zagon zaslona za testiranje
            RoutePlannerScreen(
                onBack = { finish() }
            )
        }
    }
}

@Composable
fun AppNavigation(hasPermission: Boolean) {
    val isLoggedIn = remember { mutableStateOf(false) }
    val loggedInUser = remember { mutableStateOf("") }
    val showHistory = remember { mutableStateOf(false) }
    // Prikaz zaslona za načrtovanje poti
    val showPlanner = remember { mutableStateOf(false) }

    when {
        showHistory.value -> {
            HistoryScreen(
                onBack = { showHistory.value = false }
            )
        }
        //zaslon za načrtovanje poti
        showPlanner.value -> {

            //sistemski gumb za nazaj
            BackHandler {
                showPlanner.value = false
            }

            RoutePlannerScreen(
                onBack = { showPlanner.value = false }
            )
        }
        isLoggedIn.value -> {
            QRMainScreen(
                hasPermission = hasPermission,
                userId = loggedInUser.value,
                onNavigateToHistory = { showHistory.value = true },
                onNavigateToPlanner = { showPlanner.value = true }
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