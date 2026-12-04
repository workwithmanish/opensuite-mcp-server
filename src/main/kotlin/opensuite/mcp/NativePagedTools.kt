package opensuite.mcp

import opensuite.core.SuiteContext
import opensuite.core.HttpMessage
import io.modelcontextprotocol.kotlin.sdk.server.*
import io.modelcontextprotocol.kotlin.sdk.types.*
import kotlinx.serialization.json.*
import kotlinx.coroutines.*
import java.util.Base64

private fun pageResult(
    text: String,
    error: Boolean = false
) = CallToolResult(
    content = listOf(TextContent(text)),
    isError = error
)

private fun pageMessage(message: HttpMessage?): JsonElement {
    if (message == null) return JsonNull

    val raw = message.raw()
    val limited = raw.copyOf(minOf(raw.size, 32768))

    return buildJsonObject {
        put("size", raw.size)
        put("truncated", raw.size > limited.size)
        put("text", limited.toString(Charsets.UTF_8))
        put("base64", Base64.getEncoder().encodeToString(limited))
    }
}

fun Server.registerPagedTools(context: SuiteContext) {

    val categories = listOf(
        Triple(
            "get_proxy_http_history",
            "HTTP history",
            "alwaysHttpHistory"
        ),
        Triple(
            "get_proxy_websocket_history",
            "WebSocket history",
            "alwaysWebSocketHistory"
        ),
        Triple(
            "get_organizer_items",
            "Organizer",
            "alwaysOrganizer"
        ),
        Triple(
            "get_scanner_issues",
            "Scanner issues",
            "alwaysScannerIssues"
        )
    )

    for ((tool, category, permission) in categories) {

        addTool(
            name = tool,
            description = "Returns paginated $category after approval. Newest first. Optional message bodies.",
            inputSchema = ToolSchema(
                properties = buildJsonObject {
                    putJsonObject("count") {
                        put("type", "integer")
                        put("minimum", 1)
                        put("maximum", 100)
                        put("default", nativePageSize(context))
                    }
                    putJsonObject("offset") {
                        put("type", "integer")
                        put("minimum", 0)
                        put("default", 0)
                    }
                    putJsonObject("includeMessages") {
                        put("type", "boolean")
                        put("default", false)
                    }
                }
            ),
            handler = { request ->
                try {
                    val args = request.params.arguments
                        ?: buildJsonObject {}

                    val count = args["count"]
                        ?.jsonPrimitive?.int ?: nativePageSize(context)

                    val offset = args["offset"]
                        ?.jsonPrimitive?.int ?: 0

                    val include = args["includeMessages"]
                        ?.jsonPrimitive?.boolean ?: false

                    require(count in 1..100)
                    require(offset >= 0)

                    require(!include || count <= 10) {
                        "Maximum 10 entries when including message bodies."
                    }

                    val operation =
                        "Read $category\n" +
                        "Count: $count\n" +
                        "Offset: $offset\n" +
                        "Include messages: $include"

                    if (!approveData(
                        context,
                        operation,
                        permission
                    )) {
                        pageResult(
                            "Access denied by user.",
                            true
                        )
                    } else {

                        val result = withContext(Dispatchers.IO) {

                            var total = 0

                            val rows = when (category) {

                                "HTTP history" -> {
                                    val entries = context.store()
                                        .all()
                                        .filter {
                                            it.tool().equals(
                                                "Proxy", true
                                            )
                                        }
                                        .asReversed()

                                    total = entries.size

                                    entries.drop(offset)
                                        .take(count)
                                        .map {
                                            buildJsonObject {
                                                put("url", it.url())
                                                put("tool", it.tool())
                                                put("status", it.status().toString())

                                                if (include) {
                                                    put("request", pageMessage(it.request()))
                                                    put("response", pageMessage(it.response()))
                                                }
                                            }
                                        }
                                }

                                "WebSocket history" -> {
                                    val entries = context.wsStore()
                                        .all().asReversed()

                                    total = entries.size

                                    entries.drop(offset)
                                        .take(count)
                                        .map {
                                            buildJsonObject {
                                                put("connectionId", it.connectionId)
                                                put("host", it.host)
                                                put("direction", it.direction.toString())
                                                put("opcode", it.op.toString())
                                                put("length", it.length())
                                                put("timestamp", it.time)

                                                if (include) {
                                                    val raw = it.payload()
                                                    val limited = raw.copyOf(
                                                        minOf(raw.size, 32768)
                                                    )
                                                    put("text", limited.toString(Charsets.UTF_8))
                                                    put("base64", Base64.getEncoder().encodeToString(limited))
                                                    put("truncated", raw.size > limited.size)
                                                }
                                            }
                                        }
                                }

                                "Organizer" -> {
                                    val entries = context.organizer()
                                        .all().asReversed()

                                    total = entries.size

                                    entries.drop(offset)
                                        .take(count)
                                        .map {
                                            buildJsonObject {
                                                put("caption", it.caption)
                                                put("collection", it.collection)
                                                put("host", it.host())
                                                put("path", it.path())
                                                put("status", it.statusLabel())
                                                put("notes", it.notes)
                                                put("sourceTool", it.sourceTool)

                                                if (include) {
                                                    put("request", pageMessage(it.request))
                                                    put("response", pageMessage(it.response))
                                                }
                                            }
                                        }
                                }

                                else -> {
                                    val entries = context.issues()
                                        .asReversed()

                                    total = entries.size

                                    entries.drop(offset)
                                        .take(count)
                                        .map {
                                            buildJsonObject {
                                                put("name", it.title())
                                                put("severity", it.severity().toString())
                                                put("confidence", it.confidence().toString())
                                                put("path", it.path())
                                                put("detail", it.detail())
                                                put("remediation", it.remediation())

                                                if (include) {
                                                    put("request", pageMessage(it.request()))
                                                    put("response", pageMessage(it.response()))
                                                }
                                            }
                                        }
                                }
                            }

                            buildJsonObject {
                                put("total", total)
                                put("offset", offset)
                                put("returned", rows.size)
                                put("hasMore", offset.toLong() + rows.size < total)
                                put("items", JsonArray(rows))
                            }
                        }

                        pageResult(result.toString())
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    pageResult(
                        e.message ?: "History operation failed",
                        true
                    )
                }
            }
        )
    }
}
