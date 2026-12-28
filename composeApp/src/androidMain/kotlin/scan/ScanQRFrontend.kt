package scan

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview as CameraXPreview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.example.project.Direct4MeService
import org.example.project.OpeningLogRepository
import org.example.project.SessionManager
import org.example.project.SuccessfulOpeningPopUp
import org.example.project.TokenHandler
import org.example.project.posljiZahtevoZaOdklep
import java.io.File

@Composable
fun QRMainScreen(
    hasPermission: Boolean,
    userId: String,
    onNavigateToHistory: () -> Unit = {},
    onNavigateToPlanner: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val service = remember { Direct4MeService() }
    val logRepo = remember { OpeningLogRepository(context) }

    // pridobivanje trenutnega uporabnika
    val trenutniUserId = remember(userId) {
        userId.ifBlank {
            SessionManager.getUserId(context) ?: "neznan_uporabnik"
        }
    }

    // stanje zaslona
    var scanning by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf("") }
    var statusMessage by remember { mutableStateOf("") }
    var napaka by remember { mutableStateOf(false) }
    var cakamNaOdziv by remember { mutableStateOf(false) }
    var potrditev by remember {
        mutableStateOf<Pair<Int, File>?>(null)
    }

    // barve zaslona
    val turkizna = Color(0xFF06B6D4)
    val temna = Color(0xFF0F172A)
    val kartica = Color(0xFF1E293B)

    // prikaz obvestila
    fun obvestilo(
        besedilo: String,
        jeNapaka: Boolean = false
    ) {
        statusMessage = besedilo
        napaka = jeNapaka
    }

    // shranjevanje zgodovine odpiranj
    fun shraniZapis(id: Int, status: String) {
        scope.launch(Dispatchers.IO) {
            logRepo.saveLog(
                id,
                trenutniUserId,
                status
            )
        }
    }

    // predvajanje zvocnega kljuca
    fun predvajaj(id: Int, file: File) {
        TokenHandler.playWav(file) {
            scope.launch {
                obvestilo("")
                potrditev = id to file
            }
        }
    }

    // obdelava prebrane kode
    fun obPrebraniKodi(qr: String) {
        scanning = false
        result = qr

        val boxId = extractBoxIdFromUrl(qr)

        if (boxId == null) {
            obvestilo("Neveljavna koda QR.", true)
            return
        }

        cakamNaOdziv = true

        obvestilo("Odpiranje paketnika #$boxId")

        // posiljanje zahteve za odpiranje
        service.openBox(boxId) { response ->

            val file = response?.let {
                TokenHandler.handleTokenResponse(it, context)
            }

            scope.launch {
                cakamNaOdziv = false

                if (file == null) {
                    obvestilo("Odpiranje ni uspelo.", true)

                    shraniZapis(
                        boxId,
                        "neuspesno"
                    )
                } else {
                    predvajaj(boxId, file)
                }
            }
        }
    }

    // sistemski gumb za nazaj
    BackHandler(enabled = scanning) {
        scanning = false
    }

    // ozadje zaslona
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        temna,
                        kartica
                    )
                )
            )
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        // glavna kartica
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = kartica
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

                // naslov
                Text(
                    text = "Odpri paketnik",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Spacer(Modifier.height(24.dp))

                // gumb za skeniranje
                Button(
                    enabled = !cakamNaOdziv,
                    onClick = {
                        val dovoljeno =
                            ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.CAMERA
                            ) == PackageManager.PERMISSION_GRANTED

                        if (!scanning && (!hasPermission || !dovoljeno)) {
                            obvestilo(
                                "V nastavitvah omogoči dostop do kamere.",
                                true
                            )
                        } else {
                            obvestilo("")
                            scanning = !scanning
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 55.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = turkizna,
                        contentColor = temna
                    )
                ) {
                    Text(
                        text = if (scanning)
                            "Prekliči"
                        else
                            "Skeniraj kodo QR",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                // prikaz kamere
                if (scanning) {

                    Spacer(Modifier.height(16.dp))

                    CameraPreview(
                        onError = {
                            scanning = false

                            obvestilo(
                                "Kamere ni bilo mogoče zagnati.",
                                true
                            )
                        },
                        onQRCodeDetected = {
                            obPrebraniKodi(it)
                        }
                    )

                } else {

                    Spacer(Modifier.height(12.dp))

                    // gumb za zgodovino odpiranj
                    NavigacijskiGumb(
                        napis = "Zgodovina odpiranj",
                        klik = onNavigateToHistory
                    )

                    Spacer(Modifier.height(12.dp))

                    // gumb za nacrtovanje poti
                    NavigacijskiGumb(
                        napis = "Načrtuj pot",
                        klik = onNavigateToPlanner
                    )

                    Spacer(Modifier.height(24.dp))

                    // kartica z zadnjo prebrano kodo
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
                                text = "Zadnja prebrana koda",
                                color = Color.LightGray,
                                fontSize = 14.sp
                            )

                            Spacer(Modifier.height(8.dp))

                            val povezava =
                                result.startsWith("https://") ||
                                        result.startsWith("http://")

                            // prikaz rezultata skeniranja
                            Text(
                                text = result.ifBlank {
                                    "Koda še ni prebrana."
                                },
                                color = Color(0xFF67E8F9),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.clickable(
                                    enabled = povezava
                                ) {
                                    val intent = Intent(
                                        Intent.ACTION_VIEW,
                                        Uri.parse(result)
                                    )

                                    runCatching {
                                        context.startActivity(intent)
                                    }.onFailure {
                                        obvestilo(
                                            "Povezave ni bilo mogoče odpreti.",
                                            true
                                        )
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }

        // prikaz obvestila ali napake
        if (statusMessage.isNotEmpty()) {

            Spacer(Modifier.height(12.dp))

            val barva = if (napaka)
                Color(0xFFFDA4AF)
            else
                Color(0xFF67E8F9)

            Text(
                text = statusMessage,
                color = barva,
                fontSize = 14.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        barva.copy(alpha = 0.1f),
                        RoundedCornerShape(16.dp)
                    )
                    .padding(16.dp)
            )
        }
    }

    // potrditev odpiranja paketnika
    potrditev?.let { (boxId, file) ->

        SuccessfulOpeningPopUp(
            response = "Ali se je paketnik odprl?",

            onConfirmation = {
                potrditev = null

                // shranjevanje uspesnega odpiranja
                shraniZapis(
                    boxId,
                    "uspesno"
                )

                posljiZahtevoZaOdklep(
                    context = context,
                    mailboxId = boxId.toString(),
                    deviceId = boxId.toString(),
                    trenutniUserId = trenutniUserId
                )
            },

            onDismissRequest = {
                potrditev = null

                // shranjevanje neuspesnega odpiranja
                shraniZapis(
                    boxId,
                    "neuspesno"
                )

                // ponovno predvajanje zvocnega kljuca
                predvajaj(boxId, file)
            }
        )
    }
}

// skupen izgled navigacijskih gumbov
@Composable
private fun NavigacijskiGumb(
    napis: String,
    klik: () -> Unit
) {
    OutlinedButton(
        onClick = klik,
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = Color(0xFF06B6D4)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
    ) {
        Text(
            text = napis,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

// prikaz kamere in prepoznavanje kode
@androidx.annotation.OptIn(ExperimentalGetImage::class)
@Composable
fun CameraPreview(
    onError: () -> Unit = {},
    onQRCodeDetected: (String) -> Unit
) {
    val context = LocalContext.current
    val owner = LocalLifecycleOwner.current

    val view = remember {
        PreviewView(context)
    }

    val prebrano by rememberUpdatedState(onQRCodeDetected)
    val napaka by rememberUpdatedState(onError)

    AndroidView(
        factory = { view },
        modifier = Modifier
            .fillMaxWidth()
            .height(260.dp)
    )

    DisposableEffect(owner, view) {

        val executor = ContextCompat.getMainExecutor(context)

        val future = ProcessCameraProvider.getInstance(context)

        val preview = CameraXPreview.Builder().build()

        val analysis = ImageAnalysis.Builder()
            .setBackpressureStrategy(
                ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST
            )
            .build()

        // nastavitev prepoznavanja kod qr
        val options = BarcodeScannerOptions.Builder()
            .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
            .build()

        val scanner = BarcodeScanning.getClient(options)

        var provider: ProcessCameraProvider? = null
        var aktivno = true

        // obdelava slike iz kamere
        analysis.setAnalyzer(executor) { proxy ->

            val image = proxy.image

            if (image == null || !aktivno) {
                proxy.close()
                return@setAnalyzer
            }

            val input = InputImage.fromMediaImage(
                image,
                proxy.imageInfo.rotationDegrees
            )

            scanner.process(input)
                .addOnSuccessListener { codes ->

                    val qr = codes.firstNotNullOfOrNull {
                        it.rawValue
                    }

                    // obdelaj samo prvo prebrano kodo
                    if (aktivno && qr != null) {
                        aktivno = false
                        prebrano(qr)
                    }
                }
                .addOnCompleteListener {
                    proxy.close()
                }
        }

        // povezava kamere z zaslonom
        future.addListener({
            if (aktivno) {
                try {
                    val camera = future.get()

                    provider = camera

                    preview.setSurfaceProvider(
                        view.surfaceProvider
                    )

                    camera.bindToLifecycle(
                        owner,
                        CameraSelector.DEFAULT_BACK_CAMERA,
                        preview,
                        analysis
                    )

                } catch (_: Exception) {
                    aktivno = false
                    napaka()
                }
            }
        }, executor)

        // sprostitev kamere ob zaprtju
        onDispose {
            aktivno = false

            analysis.clearAnalyzer()

            provider?.unbind(
                preview,
                analysis
            )

            scanner.close()
        }
    }
}

// pridobivanje identifikatorja paketnika iz povezave
fun extractBoxIdFromUrl(url: String): Int? {
    return url.split("/")
        .getOrNull(4)
        ?.toIntOrNull()
}

// predogled zaslona
@Preview(
    showBackground = true,
    showSystemUi = true
)
@Composable
fun QRMainScreenPreview() {
    QRMainScreen(
        hasPermission = true,
        userId = "testni_uporabnik"
    )
}