package opensuite.mcp

import opensuite.core.SuiteContext
import io.modelcontextprotocol.kotlin.sdk.server.*
import io.modelcontextprotocol.kotlin.sdk.types.*
import kotlinx.serialization.json.*
import kotlinx.coroutines.*
import com.google.re2j.Pattern

private fun historyResult(text: String, error: Boolean = false) =
    CallToolResult(
        content = listOf(TextContent(text)),
        isError = error
    )

fun Server.registerHistoryTools(context: SuiteContext) {

    val categories = listOf(
        Triple("get_proxy_http_history_regex", "HTTP history", "alwaysHttpHistory"),
        Triple("get_proxy_websocket_history_regex", "WebSocket history", "alwaysWebSocketHistory"),
        Triple("get_organizer_items_regex", "Organizer", "alwaysOrganizer")
    )

    for ((tool, category, permission) in categories) {

        addTool(
            name = tool,
            description = "Search $category metadata using regex. Count 1-10, offset 0 or greater. Regex matches metadata, not raw message bodies.",
            inputSchema = ToolSchema(
                properties = buildJsonObject {
                    putJsonObject("regex") {
                        put("type", "string")
                    }
                    putJsonObject("count") {
                        put("type", "integer")
                        put("minimum", 1)
                        put("maximum", 10)
                    }
                    putJsonObject("offset") {
                        put("type", "integer")
                        put("minimum", 0)
                    }
                },
                required = listOf("regex", "count", "offset")
            ),
            handler = { request ->
                try {
                    val args = request.params.arguments
                        ?: error("Missing arguments")

                    val expression = args["regex"]!!
                        .jsonPrimitive.content

                    val count = args["count"]!!
                        .jsonPrimitive.int

                    val offset = args["offset"]!!
                        .jsonPrimitive.int

                    require(count in 1..10) {
                        "Count must be between 1 and 10"
                    }

                    require(offset >= 0) {
                        "Offset must be non-negative"
                    }

                    require(expression.length in 1..128) {
                        "Regex length must be 1-128 characters"
                    }

                    val pattern = Pattern.compile(expression)

                    if (!approveData(
                            context,
                            "Search $category\nRegex: $expression",
                            permission
                        )
                    ) {
                        historyResult("Access denied by user.", true)
                    } else {
                        val rows = withContext(Dispatchers.IO) {
                            when (category) {
                                "HTTP history" ->
                                    context.store().all()
                                        .filter {
                                            it.tool().equals("Proxy", true)
                                        }
                                        .takeLast(1000)
                                        .asReversed()
                                        .map {
                                            buildJsonObject {
                                                put("url", it.url())
                                                put("status", it.status().toString())
                                                put("tool", it.tool())
                                            }
                                        }

                                "WebSocket history" ->
                                    context.wsStore().all()
                                        .takeLast(1000)
                                        .asReversed()
                                        .map {
                                            buildJsonObject {
                                                put("host", it.host)
                                                put("direction", it.direction.toString())
                                                put("length", it.length())
                                            }
                                        }

                                else ->
                                    context.organizer().all()
                                        .takeLast(1000)
                                        .asReversed()
                                        .map {
                                            buildJsonObject {
                                                put("caption", it.caption)
                                                put("host", it.host())
                                                put("path", it.path())
                                            }
                                        }
                            }
                        }

                        val matched = rows.asSequence()
                            .filter {
                                pattern.matcher(
                                    it.toString().take(2048)
                                ).find()
                            }
                            .drop(offset)
                            .take(count)
                            .toList()

                        historyResult(JsonArray(matched).toString())
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    historyResult(
                        e.message ?: "History search failed",
                        true
                    )
                }
            }
        )
    }
}
