package com.example.timonin

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

data class YougileProject(val id: String, val title: String)
data class YougileTask(val id: String, val code: String, val title: String, val columnId: String)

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

/** Все задачи компании: GET /tasks (параметр projectId сервер не принимает). */
fun fetchYougileTasks(apiKey: String): List<YougileTask> {
    val content = JSONObject(getJson(apiKey, "/tasks?limit=1000")).optJSONArray("content")
        ?: error("В ответе нет списка задач")
    return (0 until content.length()).map { i ->
        val o = content.getJSONObject(i)
        YougileTask(
            id = o.optString("id"),
            code = o.optString("idTaskCommon"),
            title = o.optString("title"),
            columnId = o.optString("columnId")
        )
    }
}

/**
 * Ищет задачу по коду (idTaskCommon). Если код совпал у нескольких задач,
 * выбирает ту, что принадлежит проекту: колонка -> доска (boardId) -> проект (projectId).
 */
fun findTaskByCode(apiKey: String, code: String, projectId: String): YougileTask? {
    val matches = fetchYougileTasks(apiKey).filter { it.code.trim().equals(code, ignoreCase = true) }
    if (matches.size <= 1) return matches.firstOrNull()

    val columnBoard = JSONObject(getJson(apiKey, "/columns?limit=1000")).optJSONArray("content")
        ?.let { arr -> (0 until arr.length()).associate { arr.getJSONObject(it).optString("id") to arr.getJSONObject(it).optString("boardId") } }
        ?: error("В ответе нет списка колонок")
    val boardProject = JSONObject(getJson(apiKey, "/boards?limit=1000")).optJSONArray("content")
        ?.let { arr -> (0 until arr.length()).associate { arr.getJSONObject(it).optString("id") to arr.getJSONObject(it).optString("projectId") } }
        ?: error("В ответе нет списка досок")

    return matches.firstOrNull { boardProject[columnBoard[it.columnId]] == projectId }
}
