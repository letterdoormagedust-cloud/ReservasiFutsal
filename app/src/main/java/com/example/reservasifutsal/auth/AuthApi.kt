package com.example.reservasifutsal.auth

import org.json.JSONObject
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

data class LoginResponse(
    val success: Boolean,
    val message: String,
    val user: UserSession?
)

object AuthApi {
    // Hardcoded Base URL agar tidak perlu input form lagi
    const val DEFAULT_BASE_URL = "http://192.168.0.17/freddyfazbear/"

    fun login(email: String, password: String): LoginResponse {
        return try {
            val payload = JSONObject().apply {
                put("email", email)
                put("password", password)
            }

            val endpoint = URL(DEFAULT_BASE_URL.trimEnd('/') + "/Login.php")
            val connection = (endpoint.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                setRequestProperty("Content-Type", "application/json")
                setRequestProperty("Accept", "application/json")
                doOutput = true
                connectTimeout = 10_000
                readTimeout = 10_000
            }

            OutputStreamWriter(connection.outputStream).use { it.write(payload.toString()) }

            val statusCode = connection.responseCode
            val responseText = (
                if (statusCode in 200..299) connection.inputStream else connection.errorStream
            )?.bufferedReader()?.use { it.readText() }.orEmpty()

            val json = JSONObject(responseText.ifBlank { "{\"success\":false,\"message\":\"Server tidak merespon\"}" })
            val success = json.optBoolean("success", false)
            val message = json.optString("message", "Login gagal")

            if (!success || statusCode != 200) {
                return LoginResponse(success = false, message = message, user = null)
            }

            // Parsing sesuai struktur baru: data -> user
            val dataObj = json.optJSONObject("data")
            val userObj = dataObj?.optJSONObject("user")

            if (userObj == null) {
                return LoginResponse(success = false, message = "Data user tidak ditemukan", user = null)
            }

            val user = UserSession(
                userId = userObj.optInt("user_id"),
                name = userObj.optString("name"),
                email = userObj.optString("email"),
                role = userObj.optString("role", "customer")
            )

            LoginResponse(success = true, message = message, user = user)
        } catch (e: Exception) {
            LoginResponse(success = false, message = "Koneksi Error: ${e.message}", user = null)
        }
    }
}