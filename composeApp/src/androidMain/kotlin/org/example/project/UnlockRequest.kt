package org.example.project

import android.util.Log
import androidx.compose.ui.platform.LocalContext
import io.ktor.client.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import android.content.Context
@Serializable
data class UnlockRequest(
    val deviceId: String,
    val userId: String,
    val unlockMethod: String = "Aplikacija"
)



val httpClient = HttpClient {
    install(ContentNegotiation) {
        json()
    }
}


fun posljiZahtevoZaOdklep(context: Context, mailboxId: String, deviceId: String, trenutniUserId: String) {

    val token = SessionManager.getToken(context)

    val zahteva = UnlockRequest(
        deviceId = deviceId,
        userId = trenutniUserId,
        unlockMethod = "Mobilna aplikacija"
    )



    CoroutineScope(Dispatchers.IO).launch {
        try {
            Log.d("TEST_ODKLEP", "Ktor pošilja POST na: http://192.168.1.15:5000/api/mailboxes/$mailboxId/unlock")

            val response = httpClient.post("http://192.168.1.15:5000/api/mailboxes/$mailboxId/unlock") {
                contentType(ContentType.Application.Json)
                if (!token.isNullTreeOrEmpty()) {
                    header(HttpHeaders.Authorization, "Bearer $token")
                }

                setBody(zahteva)
            }
            Log.d("TEST_ODKLEP", "Klic zaključen! Status strežnika: ${response.status}")
            if (response.status == HttpStatusCode.OK) {
                println("Log uspešno zabeležen na strežniku!")
            } else {
                println("Strežnik vrnil napako: ${response.status}")
            }
        } catch (e: Exception) {
            Log.e("TEST_ODKLEP", "KTOR SE JE SREČAL Z NAPAKO: ${e.message}", e)
        }
    }
}

private fun String?.isNullTreeOrEmpty(): Boolean = this == null || this.trim().isEmpty()