package com.example.timonin

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

data class YougileProject(val id: String, val title: String)
data class YougileTask(val id: String, val code: String, val title: String)

/** GET с Bearer-ключом, возвращает текст ответа или бросает ошибку с кодом. */
private fun getJson(apiKey: String, path: String): String {
    val conn = (URL("$YOUGILE_API_BASE$path").openConnection() as HttpURLConnection).apply {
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
        if (code !in 200..299) error("HTTP $code на $path: ${text.take(200)}")
        return text
    } finally {
        conn.disconnect()
    }
}

/** Список проектов компании: GET /projects. */
fun fetchYougileProjects(apiKey: String): List<YougileProject> {
    val content = JSONObject(getJson(apiKey, "/projects")).optJSONArray("content")
        ?: error("В ответе нет списка проектов")
    return (0 until content.length()).map { i ->
        val o = content.getJSONObject(i)
        YougileProject(o.optString("id"), o.optString("title"))
    }
}

/**
 * Задачи проекта: GET /tasks?projectId=... .
 * Поля idTaskCommon (короткий код задачи вида ABC-12) и title взяты из описания API, сверьте с документацией.
 */
fun fetchYougileTasks(apiKey: String, projectId: String): List<YougileTask> {
    val query = "projectId=" + URLEncoder.encode(projectId, "UTF-8") + "&limit=1000"
    val content = JSONObject(getJson(apiKey, "/tasks?$query")).optJSONArray("content")
        ?: error("В ответе нет списка задач")
    return (0 until content.length()).map { i ->
        val o = content.getJSONObject(i)
        YougileTask(o.optString("id"), o.optString("idTaskCommon"), o.optString("title"))
    }
}
