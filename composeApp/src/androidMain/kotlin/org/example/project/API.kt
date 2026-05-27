package org.example.project

import android.content.Context
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.IOException

class Direct4MeService {

    private val client = OkHttpClient()
    private val apiKey = "9ea96945-3a37-4638-a5d4-22e89fbc998f"
    private val url = "https://api-d4me-stage.direct4.me/sandbox/v1/Access/openbox"

    fun openBox(boxId: Int, onResult: (String?) -> Unit) {
        val json = JSONObject().apply {
            put("boxId", boxId)
            put("tokenFormat", 2)
        }

        val requestBody = json.toString()
            .toRequestBody("application/json".toMediaType())

        val request = Request.Builder()
            .url(url)
            .addHeader("Authorization", "Bearer $apiKey")
            .post(requestBody)
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                onResult(null)
            }

            override fun onResponse(call: Call, response: Response) {
                val body = response.body?.string()
                if (body == null) {
                    onResult(null)
                    return
                }
                onResult(body)
                // Pokliči TokenHandler
                //TokenHandler.handleTokenResponse(body, context, onResult)
            }
        })
    }
}