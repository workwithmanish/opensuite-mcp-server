package opensuite.mcp

import opensuite.core.SuiteContext
import opensuite.core.HttpClient
import opensuite.core.HttpMessage
import opensuite.core.HttpService
import opensuite.core.HttpMode
import io.modelcontextprotocol.kotlin.sdk.server.*
import io.modelcontextprotocol.kotlin.sdk.types.*
import kotlinx.coroutines.*
import kotlinx.serialization.json.*
import java.nio.charset.StandardCharsets
import java.util.Base64
import javax.swing.SwingUtilities
import kotlin.coroutines.resume

private fun httpResult(text: String, error: Boolean = false) =
    CallToolResult(
        content = listOf(TextContent(text)),
        isError = error
    )

private fun requestSchema(repeater: Boolean = false) =
    ToolSchema(
        properties = buildJsonObject {
            putJsonObject("targetHostname") {
                put("type", "string")
            }
            putJsonObject("targetPort") {
                put("type", "integer")
            }
            putJsonObject("usesHttps") {
                put("type", "boolean")
            }
            putJsonObject("content") {
                put("type", "string")
            }
            if (repeater) {
                putJsonObject("tabName") {
                    put("type", "string")
                }
            }
        },
        required = listOf(
            "targetHostname",
            "targetPort",
            "usesHttps",
            "content"
        )
    )

private data class NativeRequest(
    val host: String,
    val port: Int,
    val https: Boolean,
    val content: String,
    val tabName: String
) {
    fun service() = HttpService.of(host, port, https)

    fun message() = HttpMessage(
        content.toByteArray(StandardCharsets.UTF_8)
    )
}

private fun parseRequest(args: JsonObject): NativeRequest {
    val host = args.getValue("targetHostname")
        .jsonPrimitive.content.trim()

    val port = args.getValue("targetPort")
        .jsonPrimitive.int

    val https = args.getValue("usesHttps")
        .jsonPrimitive.boolean

    val raw = args.getValue("content")
        .jsonPrimitive.content

    require(host.length in 1..253)
    require(host.matches(Regex("[A-Za-z0-9.-]+"))) {
        "Invalid hostname"
    }
    require(port in 1..65535)
    require(raw.length in 1..262144) {
        "Request exceeds size limit"
    }

    val markers = listOf(
        "\r\n\r\n",
        "\n\n",
        "\\r\\n\\r\\n",
        "\\n\\n"
    )

    val marker = markers.mapNotNull {
        val i = raw.indexOf(it)
        if (i >= 0) Pair(i, it) else null
    }.minByOrNull { it.first }
        ?: error("HTTP header/body separator missing")

    val headers = raw.substring(0, marker.first)
        .replace("\\r\\n", "\n")
        .replace("\\n", "\n")
        .replace("\r\n", "\n")
        .replace("\n", "\r\n")

    val body = raw.substring(
        marker.first + marker.second.length
    )

    val content = headers + "\r\n\r\n" + body

    require(
        headers.substringBefore("\r\n")
            .matches(Regex("[A-Z]+ \\S+ HTTP/1\\.[01]"))
    ) {
        "Invalid HTTP/1.x request line"
    }

    return NativeRequest(
        host,
        port,
        https,
        content,
        args["tabName"]?.jsonPrimitive?.contentOrNull
            ?.take(100) ?: "MCP"
    )
}

private fun messageJson(message: HttpMessage?): JsonElement {
    if (message == null) return JsonNull

    val raw = message.raw()
    val limited = raw.copyOf(minOf(raw.size, 65536))

    return buildJsonObject {
        put("size", raw.size)
        put("truncated", raw.size > limited.size)
        put(
            "text",
            String(limited, StandardCharsets.UTF_8)
        )
        put(
            "base64",
            Base64.getEncoder().encodeToString(limited)
        )
    }
}

private suspend fun onSwing(action: () -> Unit) {
    suspendCancellableCoroutine<Unit> { continuation ->
        SwingUtilities.invokeLater {
            if (continuation.isActive) {
                try {
                    action()
                    continuation.resume(Unit)
                } catch (e: Exception) {
                    continuation.resumeWith(Result.failure(e))
                }
            }
        }
    }
}

fun Server.registerHttpTools(context: SuiteContext) {

    addTool(
        name = "send_http1_request",
        description = "Sends a native HTTP/1.x request subject to HTTP approval settings. Redirects are disabled.",
        inputSchema = requestSchema(),
        handler = { request ->
            try {
                val args = request.params.arguments
                    ?: error("Missing arguments")

                val req = parseRequest(args)

                val scheme =
                    if (req.https) "https" else "http"

                val preview =
                    "Send HTTP request to " +
                    "$scheme://${req.host}:${req.port}\n\n" +
                    req.content

                if (!approveHttp(context, req.host, req.port, preview)) {
                    httpResult("Access denied by user.", true)
                } else {
                    currentCoroutineContext().ensureActive()

                    val response = withContext(Dispatchers.IO) {
                        val options = HttpClient.Options()

                        options.mode = HttpMode.HTTP_1
                        options.followRedirects = false
                        options.connectTimeoutMs = 10000
                        options.readTimeoutMs = 20000
                        options.keepAlive = false

                        HttpClient().send(
                            req.service(),
                            req.message(),
                            options
                        )
                    }

                    if (!response.ok()) {
                        httpResult(
                            "HTTP request failed: ${response.error}",
                            true
                        )
                    } else {
                        httpResult(
                            buildJsonObject {
                                put("millis", response.millis)
                                put(
                                    "response",
                                    messageJson(response.response)
                                )
                            }.toString()
                        )
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                httpResult(
                    "HTTP error: ${e.message}",
                    true
                )
            }
        }
    )

    addTool(
        name = "create_repeater_tab",
        description = "Creates a native Repeater item after user approval. Does not explicitly send the request.",
        inputSchema = requestSchema(true),
        handler = { request ->
            try {
                val req = parseRequest(
                    request.params.arguments
                        ?: error("Missing arguments")
                )

                val sink = context.sinkNames()
                    .firstOrNull {
                        it.equals("Repeater", true)
                    }

                if (sink == null) {
                    httpResult(
                        "Repeater sink unavailable.",
                        true
                    )
                } else if (!approve(
                        context,
                        "Create Repeater item for " +
                        "${req.host}:${req.port}\n\n" +
                        req.content
                    )
                ) {
                    httpResult("Access denied by user.", true)
                } else {
                    onSwing {
                        context.sendTo(
                            sink,
                            req.service(),
                            req.message(),
                            null,
                            req.tabName
                        )
                    }

                    httpResult(
                        "Request dispatched to native Repeater."
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                httpResult(
                    "Repeater error: ${e.message}",
                    true
                )
            }
        }
    )

    addTool(
        name = "send_to_intruder",
        description = "Creates a native Intruder item after user approval. Does not explicitly send the request.",
        inputSchema = requestSchema(true),
        handler = { request ->
            try {
                val req = parseRequest(
                    request.params.arguments
                        ?: error("Missing arguments")
                )

                val sink = context.sinkNames()
                    .firstOrNull {
                        it.equals("Intruder", true)
                    }

                if (sink == null) {
                    httpResult(
                        "Intruder sink unavailable.",
                        true
                    )
                } else if (!approve(
                        context,
                        "Create Intruder item for " +
                        "${req.host}:${req.port}\n\n" +
                        req.content
                    )
                ) {
                    httpResult("Access denied by user.", true)
                } else {
                    onSwing {
                        context.sendTo(
                            sink,
                            req.service(),
                            req.message(),
                            null,
                            req.tabName
                        )
                    }

                    httpResult(
                        "Request dispatched to native Intruder."
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                httpResult(
                    "Intruder error: ${e.message}",
                    true
                )
            }
        }
    )

    addTool(
        name = "get_proxy_http_history_raw",
        description = "Returns paginated raw proxy requests and responses after approval. Count must be 1-10 and offset must be non-negative.",
        inputSchema = ToolSchema(
            properties = buildJsonObject {
                putJsonObject("count") {
                    put("type", "integer")
                }
                putJsonObject("offset") {
                    put("type", "integer")
                }
            },
            required = listOf("count", "offset")
        ),
        handler = { request ->
            try {
                val args = request.params.arguments
                    ?: error("Missing arguments")

                val count = args.getValue("count")
                    .jsonPrimitive.int

                val offset = args.getValue("offset")
                    .jsonPrimitive.int

                require(count in 1..10) { "Count must be between 1 and 10" }
                require(offset >= 0) { "Offset must be non-negative" }

                if (!approveData(
                        context,
                        "Read raw HTTP history\n" +
                        "Count: $count\nOffset: $offset",
                        "alwaysHttpHistory"
                    )
                ) {
                    httpResult("Access denied by user.", true)
                } else {
                    val data = withContext(Dispatchers.IO) {
                        context.store().all()
                            .filter {
                                it.tool().equals("Proxy", true)
                            }
                            .asReversed()
                            .drop(offset)
                            .take(count)
                            .map { entry ->
                                buildJsonObject {
                                    put(
                                        "url",
                                        entry.url().toString()
                                    )
                                    put(
                                        "request",
                                        messageJson(entry.request())
                                    )
                                    put(
                                        "response",
                                        messageJson(entry.response())
                                    )
                                }
                            }
                    }

                    httpResult(JsonArray(data).toString())
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                httpResult(
                    "History error: ${e.message}",
                    true
                )
            }
        }
    )

    addTool(
        name = "get_native_tool_sinks",
        description = "Lists available native tool destinations.",
        inputSchema = ToolSchema()
    ) {
        httpResult(
            JsonArray(
                context.sinkNames().map {
                    JsonPrimitive(it)
                }
            ).toString()
        )
    }
}
