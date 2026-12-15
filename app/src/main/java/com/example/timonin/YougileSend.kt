package com.example.timonin

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID

private const val YOUGILE_HOST = "https://ooo-bolshie-svyazi.yougile.com"

data class YougileTarget(val projectId: String, val projectTitle: String, val taskId: String, val taskCode: String)

/** Находит проект по названию и задачу по коду внутри него. */
fun resolveYougileTarget(apiKey: String, projectTitle: String, taskCode: String): YougileTarget {
    val projects = fetchYougileProjects(apiKey)
    val project = projects.firstOrNull { it.title.trim().equals(projectTitle.trim(), ignoreCase = true) }
        ?: error("проект «$projectTitle» не найден среди ${projects.size}")
    val task = findTaskByCode(apiKey, taskCode.trim(), project.id)
        ?: error("задача «$taskCode» не найдена. Поля первой задачи: ${describeTaskSample(apiKey)}")
    return YougileTarget(project.id, project.title, task.id, taskCode.trim())
}

/** Загружает файл (POST /upload-file, multipart) и возвращает ссылку на него. Не проверено по документации. */
fun uploadYougileFile(apiKey: String, fileName: String, bytes: ByteArray): String {
    val boundary = "WorkikBoundary" + UUID.randomUUID().toString()
    val conn = (URL("$YOUGILE_API_BASE/upload-file").openConnection() as HttpURLConnection).apply {
        requestMethod = "POST"
        connectTimeout = 30_000
        readTimeout = 60_000
        doOutput = true
        setRequestProperty("Authorization", "Bearer $apiKey")
        setRequestProperty("Content-Type", "multipart/form-data; boundary=$boundary")
    }
    try {
        conn.outputStream.use { out ->
            val head = "--$boundary\r\n" +
                "Content-Disposition: form-data; name=\"file\"; filename=\"$fileName\"\r\n" +
                "Content-Type: $DOCX_MIME\r\n\r\n"
            out.write(head.toByteArray(Charsets.UTF_8))
            out.write(bytes)
            out.write("\r\n--$boundary--\r\n".toByteArray(Charsets.UTF_8))
        }
        val trimmed = readResponse(conn, "загрузка файла").trim()
        val url = if (trimmed.startsWith("{")) JSONObject(trimmed).optString("url") else trimmed.trim('"')
        if (url.isBlank()) error("в ответе загрузки нет ссылки: ${trimmed.take(200)}")
        // Сервер отдаёт путь вида /user-data/...; без домена ссылка в чате не открывается.
        return if (url.startsWith("/")) YOUGILE_HOST + url else url
    } finally {
        conn.disconnect()
    }
}

/** Пишет сообщение в чат задачи (POST /chats/{taskId}/messages). Не проверено по документации. */
fun postYougileMessage(apiKey: String, taskId: String, text: String) {
    val conn = (URL("$YOUGILE_API_BASE/chats/$taskId/messages").openConnection() as HttpURLConnection).apply {
        requestMethod = "POST"
        connectTimeout = 15_000
        readTimeout = 15_000
        doOutput = true
        setRequestProperty("Authorization", "Bearer $apiKey")
        setRequestProperty("Content-Type", "application/json")
        setRequestProperty("Accept", "application/json")
    }
    try {
        conn.outputStream.use { it.write(JSONObject().put("text", text).toString().toByteArray(Charsets.UTF_8)) }
        readResponse(conn, "отправка сообщения")
    } finally {
        conn.disconnect()
    }
}

private fun readResponse(conn: HttpURLConnection, what: String): String {
    val code = conn.responseCode
    val text = (if (code in 200..299) conn.inputStream else conn.errorStream)
        ?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
        .orEmpty()
    if (code !in 200..299) error("$what: HTTP $code: ${text.take(200)}")
    return text
}
