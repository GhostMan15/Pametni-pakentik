package org.example.project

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

fun posljiZahtevoZaOdklep(deviceId: String, trenutniUserId: String) {
    val zahteva = UnlockRequest(
        deviceId = deviceId,
        userId = trenutniUserId,
        unlockMethod = "Aplikacija"
    )

    CoroutineScope(Dispatchers.Default).launch {
        try {

            val response = httpClient.post("http://10.0.2.2:3000/api/mailbox/unlock") {
                contentType(ContentType.Application.Json)
                setBody<UnlockRequest>(zahteva)
            }

            if (response.status == HttpStatusCode.OK) {
                println("Log uspešno zabeležen na strežniku!")
            }
        } catch (e: Exception) {
            println("Napaka pri komunikaciji: ${e.message}")
        }
    }
}