package org.example.project

import android.Manifest
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.launch
import java.io.File

@Composable
fun LoginScreen(
    onLoginSuccess: (String) -> Unit,
    onNavigateToQR: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val authService = remember { AuthService() }

    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isRegistration by remember { mutableStateOf(false) }
    var confirmPassword by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var successMessage by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var showConfirmPassword by remember { mutableStateOf(false) }
    var pendingLoginAfterCapture by remember { mutableStateOf(false) }
    //Za shranjevanje slik


    var capturedBitmap by remember { mutableStateOf<Bitmap?>(null) }

    val cameraLauncher =
        rememberLauncherForActivityResult(
            contract =
                ActivityResultContracts.TakePicturePreview()
        ) { bitmap ->

            if (bitmap != null) {
                capturedBitmap = bitmap
                if (pendingLoginAfterCapture) {
                    pendingLoginAfterCapture = false
                    val imageFile = bitmapToFile(
                        context,
                        bitmap,
                        email.substringBefore("@").ifBlank { "login" }
                    )
                    scope.launch {
                        authService.login(email, password, imageFile) { success, token, userId ->
                            isLoading = false
                            if (success) {
                                SessionManager.saveSession(context, token, userId)
                                onLoginSuccess(userId)
                            } else {
                                errorMessage = token
                            }
                        }
                    }
                }
            } else if (pendingLoginAfterCapture) {
                pendingLoginAfterCapture = false
                isLoading = false
                errorMessage = "Za prijavo moraš posneti obraz"
            }
        }

    val permissionLauncher =
        rememberLauncherForActivityResult(
            contract =
                ActivityResultContracts.RequestPermission()
        ) { granted ->

            if (granted) {
                cameraLauncher.launch(null)
            } else {
                errorMessage =
                    "Dovoljenje za kamero je potrebno"
                pendingLoginAfterCapture = false
                isLoading = false
            }
        }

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
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF1E293B)
                ),
                elevation = CardDefaults.cardElevation(12.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (isRegistration) "Registracija" else "Prijava",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    Spacer(Modifier.height(32.dp))

                    if (isRegistration) {
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text("Ime", color = Color.LightGray) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.LightGray,
                                focusedBorderColor = Color(0xFF06B6D4),
                                unfocusedBorderColor = Color.LightGray,
                                focusedLabelColor = Color(0xFF06B6D4),
                                cursorColor = Color(0xFF06B6D4)
                            ),
                            shape = RoundedCornerShape(12.dp)
                        )

                        Spacer(Modifier.height(16.dp))
                    }
                    // Email
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email", color = Color.LightGray) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.LightGray,
                            focusedBorderColor = Color(0xFF06B6D4),
                            unfocusedBorderColor = Color.LightGray,
                            focusedLabelColor = Color(0xFF06B6D4),
                            cursorColor = Color(0xFF06B6D4)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(Modifier.height(16.dp))
                    //Password
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Geslo", color = Color.LightGray) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        singleLine = true,
                        visualTransformation = if (showPassword) 
                            androidx.compose.ui.text.input.VisualTransformation.None 
                        else 
                            PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.LightGray,
                            focusedBorderColor = Color(0xFF06B6D4),
                            unfocusedBorderColor = Color.LightGray,
                            focusedLabelColor = Color(0xFF06B6D4),
                            cursorColor = Color(0xFF06B6D4)
                        ),
                        shape = RoundedCornerShape(12.dp),
                        trailingIcon = {
                            Button(
                                onClick = { showPassword = !showPassword },
                                modifier = Modifier.wrapContentWidth(),
                                colors = ButtonDefaults.textButtonColors()
                            ) {
                                Text(if (showPassword) "Skrij" else "Pokaži", fontSize = 12.sp)
                            }
                        }
                    )

                    if (isRegistration) {
                        Spacer(Modifier.height(16.dp))

                        OutlinedTextField(
                            value = confirmPassword,
                            onValueChange = { confirmPassword = it },
                            label = { Text("Potrdi geslo", color = Color.LightGray) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp),
                            singleLine = true,
                            visualTransformation = if (showConfirmPassword)
                                androidx.compose.ui.text.input.VisualTransformation.None
                            else
                                PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.LightGray,
                                focusedBorderColor = Color(0xFF06B6D4),
                                unfocusedBorderColor = Color.LightGray,
                                focusedLabelColor = Color(0xFF06B6D4),
                                cursorColor = Color(0xFF06B6D4)
                            ),
                            shape = RoundedCornerShape(12.dp),
                            trailingIcon = {
                                Button(
                                    onClick = { showConfirmPassword = !showConfirmPassword },
                                    modifier = Modifier.wrapContentWidth(),
                                    colors = ButtonDefaults.textButtonColors()
                                ) {
                                    Text(if (showConfirmPassword) "Skrij" else "Pokaži", fontSize = 12.sp)
                                }
                            }

                        )
                        // CAMERA BUTTON

                        Button(
                            onClick = {
                                permissionLauncher.launch(Manifest.permission.CAMERA)
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0EA5E9))
                        ) {

                            Text("Posnemi obraz")
                        }

                        Spacer(Modifier.height(10.dp))

                        if (capturedBitmap != null) {
                            Text(text = "Slika uspešno zajeta", color = Color.Green)
                        }
                    }


                    if (errorMessage.isNotEmpty()) {
                        Spacer(Modifier.height(16.dp))
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF7F1D1D))
                        ) {
                            Text(
                                text = errorMessage,
                                color = Color(0xFFFCA5A5),
                                fontSize = 14.sp,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    if (successMessage.isNotEmpty()) {
                        Spacer(Modifier.height(16.dp))
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E3A2F))
                        ) {
                            Text(
                                text = successMessage,
                                color = Color(0xFF4ADE80),
                                fontSize = 14.sp,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(32.dp))

                    Button(
                        onClick = {
                            errorMessage = ""
                            if (isRegistration) {
                                if (name.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
                                    errorMessage = "Vsa polja so obavezna"
                                    return@Button
                                }
                                if (password != confirmPassword) {
                                    errorMessage = "Gesli se ne ujemata"
                                    return@Button
                                }

                                if (capturedBitmap == null) {
                                    errorMessage = "Posneti moraš obraz"
                                    return@Button
                                }
                                val imageFile = bitmapToFile(context, capturedBitmap!!, name)
                                isLoading = true
                                scope.launch {
                                    authService.register(name, email, password, imageFile) { success, message ->
                                        isLoading = false
                                        if (success) {
                                            onLoginSuccess(email)
                                        } else {
                                            errorMessage = message
                                        }
                                    }
                                }
                            } else {
                                if (email.isEmpty() || password.isEmpty()) {
                                    errorMessage = "Vsa polja so obavezna"
                                    return@Button
                                }
                                capturedBitmap = null
                                pendingLoginAfterCapture = true
                                isLoading = true
                                permissionLauncher.launch(Manifest.permission.CAMERA)
                            }
                        },
                        enabled = !isLoading,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF06B6D4),
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(55.dp)
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                color = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        } else {
                            Text(
                                if (isRegistration) "Registriraj se" else "Prijavi se",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    TextButton(
                        onClick = {
                            isRegistration = !isRegistration
                            errorMessage = ""
                            name = ""
                            email = ""
                            password = ""
                            confirmPassword = ""
                            capturedBitmap = null
                        }
                    ) {
                        Text(
                            if (isRegistration) "Že imaš račun? Prijavi se" else "Nemaš računa? Registriraj se",
                            color = Color(0xFF06B6D4),
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }
    }
}
fun bitmapToFile(
    context: Context,
    bitmap: Bitmap,
    userName: String
): File {
    val safeUserName = userName
        .trim()
        .replace(Regex("[^A-Za-z0-9._-]"), "_")
        .ifEmpty { "unknown_user" }

    val userUploadsDir = File(context.filesDir, "uploads/$safeUserName")
    if (!userUploadsDir.exists()) {
        userUploadsDir.mkdirs()
    }

    val file =
        File(
            userUploadsDir,
            "face_${System.currentTimeMillis()}.jpg"
        )

    file.outputStream().use {

        bitmap.compress(
            Bitmap.CompressFormat.JPEG,
            100,
            it
        )
    }

    return file
}
