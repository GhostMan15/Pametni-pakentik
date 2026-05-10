

package scan
import android.content.Intent
import android.net.Uri
import androidx.compose.ui.tooling.preview.Preview as ComposePreview
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.activity.ComponentActivity
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.common.InputImage
import okhttp3.*
import java.io.*
import java.util.concurrent.Executors
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview as CameraPreview
import  androidx.camera.core.ExperimentalGetImage
import androidx.compose.foundation.clickable



@ComposePreview
@Composable
fun QRMainScreen(
    hasPermission: Boolean
) {
    val context = LocalContext.current
    var scanning by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf("No QR scanned yet") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Text("QR Scanner", style = MaterialTheme.typography.headlineMedium)

        Spacer(Modifier.height(16.dp))

        Button(
            onClick = { scanning = true },
            enabled = hasPermission
        ) {
            Text("Open Camera")
        }

        Spacer(Modifier.height(16.dp))

        Text(text = "Result: $result",
            color = Color.Blue,
            modifier = Modifier.clickable {

                if (result.startsWith("http")) {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(result))
                    context.startActivity(intent)
                }
            })

        Spacer(Modifier.height(16.dp))

        if (scanning) {
            CameraPreview(
                onQRCodeDetected = { qr ->
                    result = qr
                    scanning = false
                }
            )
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


            analysis.setAnalyzer(executor){ imageProxy ->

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