package org.example.project

import android.Manifest
import android.content.Context
import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException

@Composable
fun LoginScreen(
    onLoginSuccess: (String) -> Unit,
    onNavigateToQR: () -> Unit
) {
    ObrazecPrijave(false, onLoginSuccess)
}

@Composable
private fun ObrazecPrijave(
    registracija: Boolean,
    onLoginSuccess: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val authService = remember { AuthService() }

    // stanje obrazca
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var isRegistration by remember { mutableStateOf(registracija) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var capturedBitmap by remember { mutableStateOf<Bitmap?>(null) }

    // barve zaslona
    val temna = Color(0xFF0F172A)
    val kartica = Color(0xFF1E293B)
    val turkizna = Color(0xFF06B6D4)
    val svetla = Color(0xFF67E8F9)

    // prikaz napake
    fun napaka(sporocilo: String) {
        isLoading = false
        errorMessage = sporocilo
    }

    // prijava ali registracija s fotografijo
    fun poslji(bitmap: Bitmap) {
        isLoading = true

        val posta = email.trim()
        val ime = name.trim()
        val geslo = password
        val novRacun = isRegistration

        scope.launch {

            // pretvorba fotografije v datoteko
            val file = try {
                withContext(Dispatchers.IO) {
                    val mapa = if (novRacun)
                        ime
                    else
                        posta.substringBefore("@")

                    bitmapToFile(context, bitmap, mapa)
                }
            } catch (_: IOException) {
                napaka("Fotografije ni bilo mogoče shraniti.")
                return@launch
            }

            // registracija uporabnika
            if (novRacun) {
                authService.register(
                    ime,
                    posta,
                    geslo,
                    file
                ) { success, message ->

                    scope.launch {
                        isLoading = false

                        if (success) {
                            onLoginSuccess(posta)
                        } else {
                            napaka(message)
                        }
                    }
                }

            } else {

                // prijava uporabnika
                authService.login(
                    posta,
                    geslo,
                    file
                ) { success, token, userId ->

                    scope.launch {
                        isLoading = false

                        if (success) {
                            SessionManager.saveSession(
                                context,
                                token,
                                userId
                            )

                            onLoginSuccess(userId)
                        } else {
                            napaka(token)
                        }
                    }
                }
            }
        }
    }

    // zajem fotografije
    val cameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->

        when {
            bitmap == null -> {
                napaka("Fotografija ni bila zajeta.")
            }

            isRegistration -> {
                capturedBitmap = bitmap
                isLoading = false
            }

            else -> {
                poslji(bitmap)
            }
        }
    }

    // dovoljenje za uporabo kamere
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->

        if (granted) {
            try {
                cameraLauncher.launch(null)
            } catch (_: android.content.ActivityNotFoundException) {
                napaka("Aplikacija za kamero ni na voljo.")
            }
        } else {
            napaka("Za zajem obraza omogoči dostop do kamere.")
        }
    }

    // odpiranje kamere
    fun odpriKamero() {
        errorMessage = ""
        isLoading = true

        permissionLauncher.launch(
            Manifest.permission.CAMERA
        )
    }

    // preverjanje vnesenih podatkov
    fun potrdi() {
        errorMessage = ""

        val slika = capturedBitmap

        when {
            email.isBlank() || password.isEmpty() -> {
                napaka("Izpolni vsa polja.")
            }

            !isRegistration -> {
                odpriKamero()
            }

            name.isBlank() || confirmPassword.isEmpty() -> {
                napaka("Izpolni vsa polja.")
            }

            password != confirmPassword -> {
                napaka("Gesli se ne ujemata.")
            }

            slika == null -> {
                napaka("Za registracijo najprej posnemi obraz.")
            }

            else -> {
                poslji(slika)
            }
        }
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
            .imePadding()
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
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {

                // naslov
                Text(
                    text = if (isRegistration)
                        "Registracija"
                    else
                        "Prijava",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                // vnos imena pri registraciji
                if (isRegistration) {
                    PoljePrijave(
                        napis = "Ime",
                        vrednost = name,
                        omogoceno = !isLoading
                    ) {
                        name = it
                    }
                }

                // vnos elektronske poste
                PoljePrijave(
                    napis = "E-pošta",
                    vrednost = email,
                    omogoceno = !isLoading,
                    tip = KeyboardType.Email
                ) {
                    email = it
                }

                // vnos gesla
                PoljePrijave(
                    napis = "Geslo",
                    vrednost = password,
                    omogoceno = !isLoading,
                    tip = KeyboardType.Password
                ) {
                    password = it
                }

                // dodatna polja pri registraciji
                if (isRegistration) {

                    PoljePrijave(
                        napis = "Potrdi geslo",
                        vrednost = confirmPassword,
                        omogoceno = !isLoading,
                        tip = KeyboardType.Password
                    ) {
                        confirmPassword = it
                    }

                    // gumb za zajem obraza
                    OutlinedButton(
                        onClick = {
                            odpriKamero()
                        },
                        enabled = !isLoading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = svetla
                        )
                    ) {
                        Text(
                            text = if (capturedBitmap == null)
                                "Posnemi obraz"
                            else
                                "Posnemi znova"
                        )
                    }

                    // obvestilo o uspesnem zajemu
                    if (capturedBitmap != null) {
                        Text(
                            text = "Fotografija je zajeta.",
                            color = Color(0xFF86EFAC),
                            fontSize = 14.sp
                        )
                    }
                }

                // prikaz napake
                if (errorMessage.isNotBlank()) {
                    Text(
                        text = errorMessage,
                        color = Color(0xFFFDA4AF),
                        fontSize = 14.sp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Color(0x26FB7185),
                                RoundedCornerShape(12.dp)
                            )
                            .padding(12.dp)
                    )
                }

                // glavni gumb za prijavo ali registracijo
                Button(
                    onClick = {
                        potrdi()
                    },
                    enabled = !isLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 55.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = turkizna,
                        contentColor = temna
                    )
                ) {

                    // prikaz nalaganja
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = svetla,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(
                            text = if (isRegistration)
                                "Registriraj se"
                            else
                                "Prijavi se",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                // preklop med prijavo in registracijo
                TextButton(
                    enabled = !isLoading,
                    onClick = {
                        isRegistration = !isRegistration

                        name = ""
                        email = ""
                        password = ""
                        confirmPassword = ""
                        capturedBitmap = null
                        errorMessage = ""
                    }
                ) {
                    Text(
                        text = if (isRegistration)
                            "Že imaš račun? Prijavi se"
                        else
                            "Še nimaš računa? Registriraj se",
                        color = svetla,
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}

// skupen izgled vnosnih polj
@Composable
private fun PoljePrijave(
    napis: String,
    vrednost: String,
    omogoceno: Boolean,
    tip: KeyboardType = KeyboardType.Text,
    obSpremembi: (String) -> Unit
) {
    val jeGeslo = tip == KeyboardType.Password

    var vidno by remember {
        mutableStateOf(false)
    }

    val poudarek = Color(0xFF67E8F9)

    OutlinedTextField(
        value = vrednost,
        onValueChange = obSpremembi,
        enabled = omogoceno,

        label = {
            Text(napis)
        },

        modifier = Modifier.fillMaxWidth(),
        singleLine = true,

        keyboardOptions = KeyboardOptions(
            keyboardType = tip
        ),

        // prikaz ali skrivanje gesla
        visualTransformation = if (jeGeslo && !vidno)
            PasswordVisualTransformation()
        else
            VisualTransformation.None,

        // gumb za prikaz gesla
        trailingIcon = if (jeGeslo) {
            {
                TextButton(
                    onClick = {
                        vidno = !vidno
                    },
                    enabled = omogoceno
                ) {
                    Text(
                        text = if (vidno)
                            "Skrij"
                        else
                            "Pokaži",
                        color = poudarek,
                        fontSize = 12.sp
                    )
                }
            }
        } else null,

        shape = RoundedCornerShape(12.dp),

        // barve vnosnega polja
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            focusedBorderColor = poudarek,
            unfocusedBorderColor = Color(0xFF64748B),
            focusedLabelColor = poudarek,
            unfocusedLabelColor = Color(0xFFCBD5E1),
            cursorColor = poudarek
        )
    )
}

// shranjevanje fotografije
fun bitmapToFile(
    context: Context,
    bitmap: Bitmap,
    userName: String
): File {

    val safeName = userName
        .trim()
        .replace(Regex("[^A-Za-z0-9._-]"), "_")
        .trim('.')
        .ifEmpty { "unknown_user" }

    val dir = File(
        context.filesDir,
        "uploads/$safeName"
    )

    // ustvarjanje mape za fotografije
    if (!dir.isDirectory && !dir.mkdirs()) {
        throw IOException(
            "Mape ni bilo mogoče ustvariti."
        )
    }

    val file = File(
        dir,
        "face_${System.currentTimeMillis()}.jpg"
    )

    // pretvorba fotografije v format jpeg
    file.outputStream().use {
        if (!bitmap.compress(
                Bitmap.CompressFormat.JPEG,
                100,
                it
            )
        ) {
            throw IOException(
                "Shranjevanje slike ni uspelo."
            )
        }
    }

    return file
}

// predogled prijave
@Preview(
    name = "Prijava",
    showBackground = true,
    showSystemUi = true
)
@Composable
fun LoginScreenPreview() {
    LoginScreen(
        onLoginSuccess = {},
        onNavigateToQR = {}
    )
}

// predogled registracije
@Preview(
    name = "Registracija",
    showBackground = true,
    showSystemUi = true
)
@Composable
fun RegistracijaPreview() {
    ObrazecPrijave(
        registracija = true,
        onLoginSuccess = {}
    )
}