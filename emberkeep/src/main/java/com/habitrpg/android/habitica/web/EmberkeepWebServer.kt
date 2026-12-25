package com.habitrpg.android.emberkeep.web

import android.content.Context
import android.util.Log
import com.google.gson.Gson
import com.google.gson.JsonParser
import com.habitrpg.shared.emberkeep.models.responses.TaskDirection
import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.net.InetSocketAddress
import java.net.ServerSocket
import java.net.Socket
import java.net.URLDecoder
import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import java.util.concurrent.ThreadFactory
import java.util.concurrent.atomic.AtomicInteger

/**
 * Small self-contained HTTP server for the local Emberkeep web UI.
 *
 * No third-party HTTP library is used so the offline build stays dependency-free. It listens on
 * all interfaces on [WebUiPreferences.PORT], which makes it reachable from the phone's USB
 * tethering address and (with `adb forward tcp:5100 tcp:5100`) from the laptop's localhost.
 */
class EmberkeepWebServer(
    private val context: Context,
) {
    private val gson = Gson()
    private val taskStore = WebTaskStore(context)
    private val activeSockets = ConcurrentHashMap.newKeySet<Socket>()
    private val threadCounter = AtomicInteger(1)
    private val clientExecutor =
        Executors.newCachedThreadPool(
            ThreadFactory { runnable ->
                Thread(runnable, "emberkeep-web-client-${threadCounter.getAndIncrement()}").apply {
                    isDaemon = true
                }
            },
        )

    @Volatile
    private var running = false

    @Volatile
    private var serverSocket: ServerSocket? = null

    @Volatile
    private var indexHtml: String = ""

    @Synchronized
    fun start() {
        if (running) return
        indexHtml = loadIndexHtml()
        val socket = ServerSocket()
        try {
            socket.reuseAddress = true
            socket.bind(InetSocketAddress(WebUiPreferences.PORT))
        } catch (exception: Exception) {
            runCatching { socket.close() }
            throw exception
        }
        serverSocket = socket
        running = true
        Thread({ acceptLoop(socket) }, "emberkeep-web-accept").apply {
            isDaemon = true
            start()
        }
        Log.i(TAG, "Emberkeep web UI listening on port ${WebUiPreferences.PORT}")
    }

    @Synchronized
    fun stop() {
        if (!running) return
        running = false
        runCatching { serverSocket?.close() }
        serverSocket = null
        activeSockets.toList().forEach { runCatching { it.close() } }
        activeSockets.clear()
        clientExecutor.shutdownNow()
        Log.i(TAG, "Emberkeep web UI stopped")
    }

    private fun loadIndexHtml(): String =
        context.assets.open("web/index.html").bufferedReader(StandardCharsets.UTF_8).use { it.readText() }

    private fun acceptLoop(socket: ServerSocket) {
        while (running && !socket.isClosed) {
            val client =
                try {
                    socket.accept()
                } catch (exception: Exception) {
                    if (running) {
                        Log.w(TAG, "Accept failed", exception)
                    }
                    break
                }
            activeSockets.add(client)
            try {
                clientExecutor.execute { handleClient(client) }
            } catch (_: Exception) {
                activeSockets.remove(client)
                runCatching { client.close() }
            }
        }
    }

    private fun handleClient(socket: Socket) {
        try {
            socket.soTimeout = 15_000
            val input = socket.getInputStream().buffered()
            val requestLine = readLine(input) ?: return
            val parts = requestLine.split(" ")
            if (parts.size < 2) {
                sendJson(socket, 400, """{"error":"Bad request"}""")
                return
            }
            val method = parts[0].uppercase()
            val rawTarget = parts[1]

            var contentLength = 0
            var token: String? = null
            while (true) {
                val line = readLine(input) ?: break
                if (line.isEmpty()) break
                val separator = line.indexOf(':')
                if (separator <= 0) continue
                val name = line.substring(0, separator).trim().lowercase()
                val value = line.substring(separator + 1).trim()
                when (name) {
                    "content-length" -> contentLength = value.toIntOrNull() ?: 0
                    "x-emberkeep-token" -> token = value
                    "authorization" -> {
                        if (value.startsWith("Bearer ", ignoreCase = true)) {
                            token = value.substring(7).trim()
                        }
                    }
                }
            }

            if (contentLength > MAX_BODY_BYTES) {
                sendJson(socket, 413, """{"error":"Request too large"}""")
                return
            }
            val body = if (contentLength > 0) readBody(input, contentLength) else ""

            val rawPath = rawTarget.substringBefore('?')
            val path =
                try {
                    URLDecoder.decode(rawPath, "UTF-8")
                } catch (_: Exception) {
                    rawPath
                }

            route(socket, method, path, token, body)
        } catch (exception: Exception) {
            Log.d(TAG, "Client request failed: ${exception.message}")
            runCatching { sendJson(socket, 500, """{"error":"Server error"}""") }
        } finally {
            activeSockets.remove(socket)
            runCatching { socket.close() }
        }
    }

    private fun route(
        socket: Socket,
        method: String,
        path: String,
        token: String?,
        body: String,
    ) {
        when {
            method == "GET" && (path == "/" || path == "/index.html") -> {
                sendResponse(socket, 200, "OK", "text/html; charset=utf-8", indexHtml)
            }

            method == "GET" && path == "/favicon.ico" -> {
                sendResponse(socket, 204, "No Content", "image/x-icon", "")
            }

            method == "GET" && path == "/api/state" -> {
                if (!isAuthorized(token)) {
                    sendUnauthorized(socket)
                    return
                }
                sendJson(socket, 200, gson.toJson(taskStore.state()))
            }

            method == "POST" && path == "/api/tasks" -> {
                if (!isAuthorized(token)) {
                    sendUnauthorized(socket)
                    return
                }
                val request =
                    try {
                        gson.fromJson(body, WebCreateTaskRequest::class.java)
                    } catch (_: Exception) {
                        null
                    }
                if (request == null) {
                    sendJson(socket, 400, """{"error":"Invalid JSON body"}""")
                    return
                }
                try {
                    val state = taskStore.createTask(request)
                    sendJson(socket, 200, gson.toJson(state))
                } catch (exception: WebApiException) {
                    sendJson(socket, exception.statusCode, gson.toJson(mapOf("error" to exception.message)))
                }
            }

            method == "POST" && CHECKLIST_ITEM_REGEX.matches(path) -> {
                if (!isAuthorized(token)) {
                    sendUnauthorized(socket)
                    return
                }
                val match = CHECKLIST_ITEM_REGEX.matchEntire(path)
                val taskId = match?.groupValues?.get(1) ?: ""
                val itemId = match?.groupValues?.get(2) ?: ""
                val completed =
                    try {
                        val element = JsonParser.parseString(body).asJsonObject.get("completed")
                        if (element != null && element.isJsonPrimitive && element.asJsonPrimitive.isBoolean) {
                            element.asBoolean
                        } else {
                            null
                        }
                    } catch (_: Exception) {
                        null
                    }
                if (completed == null) {
                    sendJson(socket, 400, """{"error":"Expected 'completed' true or false"}""")
                    return
                }
                try {
                    val state = taskStore.setChecklistItemCompleted(taskId, itemId, completed)
                    sendJson(socket, 200, gson.toJson(state))
                } catch (exception: WebApiException) {
                    sendJson(socket, exception.statusCode, gson.toJson(mapOf("error" to exception.message)))
                }
            }

            method == "POST" && TASK_SCORE_REGEX.matches(path) -> {
                if (!isAuthorized(token)) {
                    sendUnauthorized(socket)
                    return
                }
                val taskId = TASK_SCORE_REGEX.matchEntire(path)?.groupValues?.get(1) ?: ""
                val direction =
                    try {
                        JsonParser
                            .parseString(body)
                            .asJsonObject
                            .get("direction")
                            ?.asString
                            ?.lowercase()
                    } catch (_: Exception) {
                        null
                    }
                val taskDirection =
                    when (direction) {
                        TaskDirection.UP.text -> TaskDirection.UP
                        TaskDirection.DOWN.text -> TaskDirection.DOWN
                        else -> null
                    }
                if (taskDirection == null) {
                    sendJson(socket, 400, """{"error":"Expected direction 'up' or 'down'"}""")
                    return
                }
                try {
                    val state = taskStore.scoreTask(taskId, taskDirection)
                    sendJson(socket, 200, gson.toJson(state))
                } catch (exception: WebApiException) {
                    sendJson(socket, exception.statusCode, gson.toJson(mapOf("error" to exception.message)))
                }
            }

            else -> {
                sendJson(socket, 404, """{"error":"Not found"}""")
            }
        }
    }

    private fun isAuthorized(token: String?): Boolean {
        if (token.isNullOrBlank()) return false
        val expected = WebUiPreferences.getOrCreatePin(context)
        return MessageDigest.isEqual(
            expected.toByteArray(StandardCharsets.UTF_8),
            token.toByteArray(StandardCharsets.UTF_8),
        )
    }

    private fun sendUnauthorized(socket: Socket) {
        sendJson(socket, 401, """{"error":"Invalid PIN"}""")
    }

    private fun sendJson(
        socket: Socket,
        status: Int,
        json: String,
    ) {
        sendResponse(socket, status, reasonPhrase(status), "application/json; charset=utf-8", json)
    }

    private fun sendResponse(
        socket: Socket,
        status: Int,
        reason: String,
        contentType: String,
        body: String,
    ) {
        val bodyBytes = body.toByteArray(StandardCharsets.UTF_8)
        val headers =
            buildString {
                append("HTTP/1.1 ").append(status).append(' ').append(reason).append("\r\n")
                append("Content-Type: ").append(contentType).append("\r\n")
                append("Content-Length: ").append(bodyBytes.size).append("\r\n")
                append("Cache-Control: no-store\r\n")
                append("X-Content-Type-Options: nosniff\r\n")
                append("Referrer-Policy: no-referrer\r\n")
                append("Connection: close\r\n")
                append("\r\n")
            }
        val output = socket.getOutputStream()
        output.write(headers.toByteArray(StandardCharsets.ISO_8859_1))
        if (status != 204 && bodyBytes.isNotEmpty()) {
            output.write(bodyBytes)
        }
        output.flush()
    }

    private fun reasonPhrase(status: Int): String =
        when (status) {
            200 -> "OK"
            400 -> "Bad Request"
            401 -> "Unauthorized"
            404 -> "Not Found"
            413 -> "Payload Too Large"
            500 -> "Internal Server Error"
            else -> "OK"
        }

    private fun readLine(input: InputStream): String? {
        val buffer = ByteArrayOutputStream()
        while (true) {
            val value = input.read()
            if (value == -1) {
                return if (buffer.size() == 0) null else buffer.toString(StandardCharsets.ISO_8859_1.name())
            }
            if (value == '\n'.code) {
                val line = buffer.toString(StandardCharsets.ISO_8859_1.name())
                return line.removeSuffix("\r")
            }
            buffer.write(value)
            if (buffer.size() > MAX_LINE_BYTES) {
                throw IllegalStateException("Header line too long")
            }
        }
    }

    private fun readBody(
        input: InputStream,
        length: Int,
    ): String {
        val buffer = ByteArray(length)
        var offset = 0
        while (offset < length) {
            val read = input.read(buffer, offset, length - offset)
            if (read == -1) break
            offset += read
        }
        return String(buffer, 0, offset, StandardCharsets.UTF_8)
    }

    companion object {
        private const val TAG = "EmberkeepWeb"
        private const val MAX_LINE_BYTES = 16 * 1024
        private const val MAX_BODY_BYTES = 64 * 1024
        private val TASK_SCORE_REGEX = Regex("^/api/tasks/([^/]+)/score$")
        private val CHECKLIST_ITEM_REGEX = Regex("^/api/tasks/([^/]+)/checklist/([^/]+)$")
    }
}
