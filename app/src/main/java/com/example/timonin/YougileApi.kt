package com.example.timonin

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class YougileProject(val id: String, val title: String)

/**
 * Список проектов компании: GET /projects с заголовком Authorization: Bearer <ключ>.
 * Формат ответа ({"content": [{"id", "title"}]}) взят из описания API, сверьте с документацией.
 */
fun fetchYougileProjects(apiKey: String): List<YougileProject> {
    val conn = (URL("$YOUGILE_API_BASE/projects").openConnection() as HttpURLConnection).apply {
        requestMethod = "GET"
        connectTimeout = 15_000
        readTimeout = 15_000
        setRequestProperty("Authorization", "Bearer $apiKey")
        setRequestProperty("Accept", "application/json")
    }
    try {
        val code = conn.responseCode
        val text = (if (code in 200..299) conn.inputStream else conn.errorStream)
            ?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
            .orEmpty()
        if (code !in 200..299) error("Проекты: HTTP $code: ${text.take(200)}")

        val content = JSONObject(text).optJSONArray("content")
            ?: error("В ответе нет списка проектов")
        return (0 until content.length()).map { i ->
            val o = content.getJSONObject(i)
            YougileProject(o.optString("id"), o.optString("title", "(без названия)"))
        }
    } finally {
        conn.disconnect()
    }
}
