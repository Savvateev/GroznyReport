package com.example.timonin

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

const val YOUGILE_API_BASE = "https://ooo-bolshie-svyazi.yougile.com/api-v2"

/**
 * Запрашивает API-ключ Yougile по логину и паролю.
 * Путь эндпоинта взят из описания API (AuthKeyController_create): POST /auth/keys.
 * Возвращает ключ или бросает исключение с понятным текстом.
 */
fun requestYougileApiKey(login: String, password: String, companyId: String): String {
    val conn = (URL("$YOUGILE_API_BASE/auth/keys").openConnection() as HttpURLConnection).apply {
        requestMethod = "POST"
        connectTimeout = 15_000
        readTimeout = 15_000
        doOutput = true
        setRequestProperty("Content-Type", "application/json")
        setRequestProperty("Accept", "application/json")
    }
    try {
        val body = JSONObject()
            .put("login", login)
            .put("password", password)
            .put("companyId", companyId)
            .toString()
        conn.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }

        val code = conn.responseCode
        val text = (if (code in 200..299) conn.inputStream else conn.errorStream)
            ?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
            .orEmpty()

        if (code !in 200..299) {
            error("Yougile вернул HTTP $code: ${text.take(200)}")
        }
        val key = JSONObject(text).optString("key")
        if (key.isBlank()) error("В ответе нет ключа")
        return key
    } finally {
        conn.disconnect()
    }
}
