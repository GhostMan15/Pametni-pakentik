package org.example.project

import android.util.Log
import io.ktor.client.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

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


fun posljiZahtevoZaOdklep(mailboxId: String, deviceId: String, trenutniUserId: String) {
    val zahteva = UnlockRequest(
        deviceId = deviceId,
        userId = trenutniUserId,
        unlockMethod = "Aplikacija"
    )

    CoroutineScope(Dispatchers.IO).launch { // Priporočljivo uporabiti IO za mrežne klice
        try {
            Log.d("TEST_ODKLEP", "Ktor pošilja POST na: http://10.10.2.157:5000/api/mailboxes/$mailboxId/unlock")
            // POPRAVEK: Port spremenjen na 5000 in dodan dinamični mailboxId v URL
            val response = httpClient.post("http://10.10.2.157:5000/api/mailboxes/$mailboxId/unlock") {
                contentType(ContentType.Application.Json)
                setBody<UnlockRequest>(zahteva)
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