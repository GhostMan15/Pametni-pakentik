// ScanQRFrontend.kt – CELOTNA POSODOBLJENA VERZIJA
package scan

import android.content.Intent
import android.net.Uri
import android.util.Log

import androidx.activity.ComponentActivity

import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.camera.core.Preview as CameraPreview

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*

import androidx.compose.foundation.shape.RoundedCornerShape

import androidx.compose.material3.*

import androidx.compose.runtime.*

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

import androidx.compose.ui.platform.LocalContext

import androidx.compose.ui.text.font.FontWeight

import androidx.compose.ui.tooling.preview.Preview as ComposePreview

import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import androidx.compose.ui.viewinterop.AndroidView

import androidx.core.content.ContextCompat

import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.common.InputImage

import kotlinx.coroutines.CoroutineScope        // ── NOVO
import kotlinx.coroutines.Dispatchers            // ── NOVO
import kotlinx.coroutines.launch                 // ── NOVO

import org.example.project.Direct4MeService
import org.example.project.OpeningLogRepository  // ── NOVO
import org.example.project.SessionManager
import org.example.project.SuccessfulOpeningPopUp
import org.example.project.TokenHandler
import org.example.project.posljiZahtevoZaOdklep
import androidx.compose.ui.tooling.preview.Preview

import java.io.*
import java.util.concurrent.Executors



@Composable
fun QRMainScreen(
    hasPermission: Boolean,
    userId: String,
    onNavigateToHistory: () -> Unit = {},
    onNavigateToPlanner: () -> Unit = {} //funkcija za prikaz nacrtovanja poti
) {

    val direct4MeService = remember { Direct4MeService() }
    var statusMessage by remember { mutableStateOf("") }

    val context = LocalContext.current
    var scanning by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf("No QR scanned yet") }

    var showPopup by remember { mutableStateOf(false) }
    var popupResponse by remember { mutableStateOf("") }
    var wavFile by remember { mutableStateOf<File?>(null) }
    val activity = context as? ComponentActivity
    var scannedBoxId by remember { mutableStateOf<Int?>(null) }


    val trenutniUserId = remember(userId) {
        if (userId.isNotBlank()) userId else (SessionManager.getUserId(context) ?: "neznan_uporabnik")
    }

    val logRepo = remember { OpeningLogRepository(context) }   // ── NOVO


    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF0F172A),
                        Color(0xFF1E293B)
                    )
                )
            )
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF1E293B)
                ),
                elevation = CardDefaults.cardElevation(12.dp)
            ) {

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    Spacer(Modifier.height(16.dp))

                    Text(
                        text = "QR Scanner",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    Spacer(Modifier.height(24.dp))

                    Button(
                        onClick = { scanning = true },
                        enabled = hasPermission,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF06B6D4),
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(55.dp)
                    ) {
                        Text(
                            "Open Camera",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Spacer(Modifier.height(12.dp))

                    // ── NOVO: gumb za zgodovino ──────────────────────────────
                    OutlinedButton(
                        onClick = onNavigateToHistory,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = Color(0xFF06B6D4)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text(
                            "Zgodovina odpiranj",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    // nov gumb za planner
                    Spacer(Modifier.height(12.dp))

                    OutlinedButton(
                        onClick = onNavigateToPlanner,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = Color(0xFF06B6D4)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text(
                            "Načrtuj pot",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Spacer(Modifier.height(24.dp))

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFF334155)
                        )
                    ) {

                        Column(
                            modifier = Modifier.padding(18.dp)
                        ) {

                            Text(
                                text = "Scanned Result",
                                color = Color.LightGray,
                                fontSize = 14.sp
                            )

                            Spacer(Modifier.height(8.dp))

                            Text(
                                text = result,
                                color = Color.Cyan,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.clickable {
                                    if (result.startsWith("http")) {
                                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(result))
                                        context.startActivity(intent)
                                    }
                                }
                            )
                        }
                    }
                    extractBoxIdFromUrl(result)
                    Spacer(Modifier.height(20.dp))

                    if (scanning) {
                        CameraPreview(
                            onQRCodeDetected = { qr ->
                                result = qr
                                scanning = false
                                val boxId = extractBoxIdFromUrl(result)
                                if (boxId == null) {
                                    statusMessage = "Neveljaven QR"
                                    return@CameraPreview
                                }
                                scannedBoxId = boxId
                                statusMessage = "Odpiranje paketnika: $boxId"

                                direct4MeService.openBox(boxId) { response ->
                                    if (response == null) {
                                        statusMessage = "Error"
                                        // ── NOVO: shrani neuspešen log ───────
                                        CoroutineScope(Dispatchers.IO).launch {
                                            logRepo.saveLog(
                                                boxId = boxId,
                                                userId = trenutniUserId,
                                                status = "neuspesno"
                                            )
                                        }
                                        // ── /NOVO ────────────────────────────
                                        return@openBox
                                    }
                                    val file = TokenHandler.handleTokenResponse(response, context)
                                    wavFile = file
                                    if (file != null) {
                                        TokenHandler.playWav(file) {
                                            activity?.runOnUiThread {
                                                showPopup = true
                                                popupResponse = "Ali se je paketnik odprl?"
                                            }
                                        }
                                    }
                                }

                            }
                        )
                    }
                }

            }
            if (statusMessage.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E3A2F))
                ) {
                    Text(
                        text = statusMessage,
                        color = Color(0xFF4ADE80),
                        fontSize = 14.sp,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
            if (showPopup) {
                Log.d("Response", "DIALOG SHOULD BE DISPLAYED")
                SuccessfulOpeningPopUp(
                    onConfirmation = {
                        showPopup = false
                        // ── NOVO: shrani USPEŠEN log ─────────────────────────
                        CoroutineScope(Dispatchers.IO).launch {
                            logRepo.saveLog(
                                boxId = scannedBoxId ?: -1,
                                userId = trenutniUserId,
                                status = "uspesno"
                            )
                        }
                        // ── /NOVO ─────────────────────────────────────────────
                        Log.d("TEST_ODKLEP", "Gumb Da pritisnjen! scannedBoxId je: $scannedBoxId")
                        scannedBoxId?.let { boxId ->
                            posljiZahtevoZaOdklep(
                                context = context,
                                mailboxId = boxId.toString(),
                                deviceId = boxId.toString(),
                                trenutniUserId = trenutniUserId
                            )
                        }
                    },
                    response = popupResponse,
                    onDismissRequest = {
                        showPopup = false
                        // ── NOVO: shrani NEUSPEŠEN log ───────────────────────
                        CoroutineScope(Dispatchers.IO).launch {
                            logRepo.saveLog(
                                boxId = scannedBoxId ?: -1,
                                userId = trenutniUserId,
                                status = "neuspesno"
                            )
                        }
                        // ── /NOVO ─────────────────────────────────────────────
                        wavFile?.let { file ->
                            TokenHandler.playWav(file) {
                                activity?.runOnUiThread {
                                    showPopup = true
                                }
                            }
                        }
                    }
                )
            }
        }
    }
}

@androidx.annotation.OptIn(ExperimentalGetImage::class)
@OptIn(ExperimentalGetImage::class)
@Composable
fun CameraPreview(
    onQRCodeDetected: (String) -> Unit
) {

    val context = LocalContext.current
    val previewView = remember { PreviewView(context) }
    val executor = remember { Executors.newSingleThreadExecutor() }

    AndroidView(factory = { previewView }) {

        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)

        cameraProviderFuture.addListener({

            val cameraProvider = cameraProviderFuture.get()

            val preview = CameraPreview.Builder().build().apply { setSurfaceProvider(previewView.surfaceProvider) }

            val scanner = BarcodeScanning.getClient()

            val analysis = ImageAnalysis.Builder()
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .build()

            analysis.setAnalyzer(executor) { imageProxy ->

                val mediaImage = imageProxy.image

                if (mediaImage != null) {

                    val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)

                    scanner.process(image)
                        .addOnSuccessListener { barcodes ->
                            barcodes.forEach { it.rawValue?.let(onQRCodeDetected) }
                        }.addOnCompleteListener { imageProxy.close() }
                } else {
                    imageProxy.close()
                }
            }

            val selector = CameraSelector.DEFAULT_BACK_CAMERA

            cameraProvider.unbindAll()

            cameraProvider.bindToLifecycle(
                context as ComponentActivity,
                selector,
                preview,
                analysis
            )

        }, ContextCompat.getMainExecutor(context))
    }
}

fun extractBoxIdFromUrl(url: String): Int? {
    return try {
        val parts = url.split("/")
        val rawId = parts[4]
        rawId.toInt()
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

@Preview(
    showBackground = true,
    showSystemUi = true
)
@Composable
fun QRMainScreenPreview() {
    QRMainScreen(
        hasPermission = true,
        userId = "testni_uporabnik",
        onNavigateToHistory = {},
        onNavigateToPlanner = {}
    )
}