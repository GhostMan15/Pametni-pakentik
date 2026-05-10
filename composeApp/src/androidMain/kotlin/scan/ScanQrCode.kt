package scan

import android.Manifest
import android.media.MediaPlayer
import android.os.Bundle
import android.util.Base64
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.common.InputImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.*
import org.json.JSONObject
import java.io.*
import java.util.concurrent.Executors
import java.util.zip.ZipInputStream

class ScanQrCode: ComponentActivity() {
    private val apiKey = "9ea96945-3a37-4638-a5d4-22e89fbc998f"

    private val history = mutableStateListOf<String>()

    private var currentStatus by mutableStateOf("Ready")

    private var currentBoxId by mutableStateOf("")

    private var scanned = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        requestPermissionLauncher.launch(
            Manifest.permission.CAMERA
        )

        setContent {

            MaterialTheme {

                Surface(
                    modifier = Modifier.fillMaxSize()
                ) {

                    QRMainScreen(
                        status = currentStatus,
                        boxId = currentBoxId,
                        history = history,
                        onQRCodeDetected = { qr ->

                            if (!scanned) {

                                scanned = true

                                val boxId = qr.filter { it.isDigit() }

                                currentBoxId = boxId

                                openBox(boxId)
                            }
                        }
                    )
                }
            }
        }
    }
}