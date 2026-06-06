package org.example.project

import android.util.Log
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.asRequestBody
import org.json.JSONObject
import java.io.File
import java.io.IOException

class AuthService {
    private val client = OkHttpClient()
    private val baseUrl = "http://192.168.1.223:5000"

    fun login(email: String, password: String, imageFile: File, onResult: (Boolean, String, String) -> Unit) {
        val requestBody = MultipartBody.Builder()
            .setType(MultipartBody.FORM)
            .addFormDataPart("email", email)
            .addFormDataPart("password", password)
            .addFormDataPart(
                "faceImage",
                imageFile.name,
                imageFile.asRequestBody("image/jpeg".toMediaType())
            )
            .build()

        val request = Request.Builder()
            .url("$baseUrl/api/auth/face-login")
            .post(requestBody)
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                onResult(false, "Napaka pri povezavi: ${e.message}", "")
            }

            override fun onResponse(call: Call, response: Response) {
                val body = response.body?.string()
                if (response.isSuccessful && body != null) {
                    try {
                        val jsonResponse = JSONObject(body)
                        val token = jsonResponse.optString("token", "")

                        val userObject = jsonResponse.optJSONObject("user")

                        val userId = userObject?.optString("_id", "") ?: ""
                        Log.d("AUTH_DEBUG", "Celoten odgovor backenda: $body")

                        Log.d("AUTH_DEBUG", "Prebrani userId je: $userId")
                        if (token.isNotEmpty()) {
                            onResult(true, token, userId)
                        } else {
                            onResult(false, "Napaka pri prijavi", "")
                        }
                    } catch (e: Exception) {
                        onResult(false, "Napaka pri branju odgovora: ${e.message}", "")
                    }
                } else {
                    val errorMessage = body?.let {
                        try {
                            JSONObject(it).optString("message", "Napaka pri prijavi")
                        } catch (e: Exception) {
                            "Napaka pri prijavi"
                        }
                    } ?: "Napaka pri prijavi"
                    onResult(false, errorMessage, "")
                }
            }
        })
    }

    fun register(name: String, email: String, password: String, imageFile: File, onResult: (Boolean, String) -> Unit) {
        val requestBody = MultipartBody.Builder()
            .setType(MultipartBody.FORM)
            .addFormDataPart("name", name)
            .addFormDataPart("email", email)
            .addFormDataPart("password", password)
            .addFormDataPart("role", "family")
            .addFormDataPart(
                "faceImage",
                imageFile.name,
                imageFile.asRequestBody("image/jpeg".toMediaType())
            )
            .build()


        val request = Request.Builder()
            .url("$baseUrl/api/auth/register")
            .post(requestBody)
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                onResult(false, "Napaka pri povezavi: ${e.message}")
            }

            override fun onResponse(call: Call, response: Response) {
                val body = response.body?.string()
                if (response.isSuccessful && body != null) {
                    try {
                        val jsonResponse = JSONObject(body)
                        onResult(true, "Registracija uspešna")
                    } catch (e: Exception) {
                        onResult(true, "Registracija uspešna")
                    }
                } else {
                    val errorMessage = body?.let {
                        try {
                            JSONObject(it).optString("error", "Napaka pri registraciji")
                        } catch (e: Exception) {
                            "Napaka pri registraciji"
                        }
                    } ?: "Napaka pri registraciji"
                    onResult(false, errorMessage)
                }
            }
        })
    }
}
