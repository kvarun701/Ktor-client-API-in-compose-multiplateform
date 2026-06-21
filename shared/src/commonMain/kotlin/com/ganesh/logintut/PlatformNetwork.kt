package com.ganesh.logintut

import io.ktor.client.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

// Shared multiplatform Ktor HttpClient (automatically uses OkHttp, Darwin, or JS engines)
private val httpClient = HttpClient()

fun apiLogin(
    email: String,
    password: String,
    onResult: (success: Boolean, responseText: String) -> Unit
) {
    val platformName = getPlatform().name
    val host = when (platformName) {
        "Android Emulator" -> "10.0.2.2"
        "Android Device", "iOS Device" -> "192.168.1.41"
        else -> "127.0.0.1"
    }

    CoroutineScope(Dispatchers.Default).launch {
        try {
            val response: HttpResponse = httpClient.post("http://$host:8080/api/auth/login") {
                contentType(ContentType.Application.Json)
                setBody("""{"email":"$email","password":"$password"}""")
            }
            val isSuccess = response.status == HttpStatusCode.OK
            val bodyText = response.bodyAsText()
            onResult(isSuccess, bodyText)
        } catch (e: Exception) {
            e.printStackTrace()
            onResult(false, e.message ?: "Connection error occurred")
        }
    }
}
