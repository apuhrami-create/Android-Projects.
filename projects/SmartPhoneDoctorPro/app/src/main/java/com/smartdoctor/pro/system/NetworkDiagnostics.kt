package com.smartdoctor.pro.system

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.InetAddress
import java.net.URL
import javax.net.ssl.HttpsURLConnection

data class NetworkCheckResult(
    val dnsResolved: Boolean,
    val httpsReachable: Boolean,
    val latencyMs: Long?,
    val message: String
)

class NetworkDiagnostics {
    suspend fun check(): NetworkCheckResult = withContext(Dispatchers.IO) {
        val dns = try {
            InetAddress.getByName("www.google.com")
            true
        } catch (_: Exception) { false }

        var connection: HttpsURLConnection? = null
        val started = System.currentTimeMillis()
        val https = try {
            connection = (URL("https://www.google.com/generate_204").openConnection() as HttpsURLConnection).apply {
                connectTimeout = 5000
                readTimeout = 5000
                requestMethod = "GET"
                instanceFollowRedirects = false
            }
            val code = connection.responseCode
            code in 200..399
        } catch (_: Exception) { false }
        finally { connection?.disconnect() }

        val latency = if (https) System.currentTimeMillis() - started else null
        NetworkCheckResult(
            dnsResolved = dns,
            httpsReachable = https,
            latencyMs = latency,
            message = when {
                https -> "HTTPS-соединение работает"
                dns -> "DNS работает, но HTTPS-проверка не прошла"
                else -> "Не удалось разрешить DNS-имя и подключиться к HTTPS"
            }
        )
    }
}
