package org.example.project

import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.IOException

class Direct4MeService {
    private val client = OkHttpClient()
    private val JSON = "application/json; charset=utf-8".toMediaType()
    private val apiKey = "9ea96945-3a37-4638-a5d4-22e89fbc998f"
    private val apiUrl = "https://api-d4me-stage.direct4.me/sandbox/v1/Access/openbox"

    fun openBox(boxId: Int, onResult: (String?) -> Unit) {
        val jsonPayload = JSONObject().apply {
            put("boxId", boxId)
            put("tokenFormat", 5)
        }.toString()
        val body = jsonPayload.toRequestBody(JSON)

        val request = Request.Builder()
            .url(apiUrl)
            .addHeader("Authorization", "Bearer $apiKey")
            .post(body)
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException){
                e.printStackTrace()
                onResult(null)
            }
            override fun onResponse(call: Call, response: Response){
                val responseData = response.body?.string()
                if (response.isSuccessful && responseData != null) {
                    val jsonResponse = JSONObject(responseData)
                    val base64Data = jsonResponse.optString("data")
                    onResult(base64Data)
                }
                else{
                    onResult(null)
                }
            }
        })
    }

}