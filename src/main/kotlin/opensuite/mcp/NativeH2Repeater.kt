package opensuite.mcp

import opensuite.core.SuiteContext
import opensuite.core.HttpService
import opensuite.core.HttpMessage
import opensuite.core.HttpMode
import io.modelcontextprotocol.kotlin.sdk.server.*
import io.modelcontextprotocol.kotlin.sdk.types.*
import kotlinx.serialization.json.*
import kotlinx.coroutines.*
import java.awt.Component
import java.awt.Container
import javax.swing.*
import kotlin.coroutines.resume

private fun h2rResult(
    text: String,
    error: Boolean = false
) = CallToolResult(
    content = listOf(TextContent(text)),
    isError = error
)

private suspend fun <T> h2rEdt(
    action: () -> T
): T = suspendCancellableCoroutine { continuation ->
    SwingUtilities.invokeLater {
        if (continuation.isActive) {
            try {
                continuation.resume(action())
            } catch (e: Exception) {
                continuation.resumeWith(Result.failure(e))
            }
        }
    }
}

private fun h2rTree(root: Component): Sequence<Component> =
    sequence {
        yield(root)

        if (root is Container) {
            for (child in root.components) {
                yieldAll(h2rTree(child))
            }
        }
    }

private fun repeaterTabs(context: SuiteContext) =
    h2rTree(context.frame())
        .filter {
            it.javaClass.name ==
                "opensuite.repeater.RepeaterTool\$RepeaterTab"
        }
        .toList()

fun Server.registerH2Repeater(context: SuiteContext) {

    addTool(
        name = "create_repeater_tab_http2",
        description = "Create a native HTTP/2 Repeater tab after approval. Does not send the request.",
        inputSchema = ToolSchema(
            properties = buildJsonObject {
                for (key in listOf(
                    "targetHostname",
                    "requestBody",
                    "tabName"
                )) {
                    putJsonObject(key) {
                        put("type", "string")
                    }
                }

                putJsonObject("targetPort") {
                    put("type", "integer")
                }

                putJsonObject("usesHttps") {
                    put("type", "boolean")
                }

                for (key in listOf(
                    "pseudoHeaders",
                    "headers"
                )) {
                    putJsonObject(key) {
                        put("type", "object")
                        putJsonObject("additionalProperties") {
                            put("type", "string")
                        }
                    }
                }
            },
            required = listOf(
                "targetHostname",
                "targetPort",
                "usesHttps",
                "pseudoHeaders",
                "headers",
                "requestBody"
            )
        ),
        handler = { request ->
            try {
                val args = request.params.arguments
                    ?: error("Missing arguments")

                val host = args["targetHostname"]!!
                    .jsonPrimitive.content

                val port = args["targetPort"]!!
                    .jsonPrimitive.int

                val https = args["usesHttps"]!!
                    .jsonPrimitive.boolean

                val body = args["requestBody"]!!
                    .jsonPrimitive.content

                val name = args["tabName"]
                    ?.jsonPrimitive?.content
                    ?.take(100) ?: "MCP HTTP2"

                require(host.length in 1..253)
                require(host.matches(Regex("[A-Za-z0-9.-]+")))
                require(port in 1..65535)
                require(body.toByteArray().size <= 262144)

                val pseudo = args["pseudoHeaders"]!!
                    .jsonObject

                val headers = args["headers"]!!
                    .jsonObject

                require(headers.size <= 100)

                val normalized = pseudo.entries.associate {
                    it.key.removePrefix(":") to
                        it.value.jsonPrimitive.content
                }

                require(normalized.size == pseudo.size)

                require(normalized.keys.all {
                    it in setOf(
                        "method", "path",
                        "scheme", "authority"
                    )
                })

                val method = normalized["method"] ?: "GET"
                val path = normalized["path"] ?: "/"
                val scheme = if (https) "https" else "http"

                val authority = if (
                    (https && port == 443) ||
                    (!https && port == 80)
                ) host else "$host:$port"

                require(method.matches(Regex("[A-Z]{1,32}")))
                require(path.startsWith("/"))
                require(path.length <= 8192)
                require(path.none {
                    it.isWhitespace() || it.isISOControl()
                })

                require(
                    normalized["scheme"] == null ||
                    normalized["scheme"] == scheme
                )

                require(
                    normalized["authority"] == null ||
                    normalized["authority"].equals(
                        authority, true
                    ) ||
                    normalized["authority"].equals(
                        "$host:$port", true
                    )
                )

                val raw = buildString {
                    append("$method $path HTTP/1.1\r\n")
                    append("Host: $authority\r\n")

                    for ((key, value) in headers) {
                        val lower = key.lowercase()
                        val text = value.jsonPrimitive.content

                        require(
                            key.matches(
                                Regex("[A-Za-z0-9!#\$%&'*+.^_`|~-]+")
                            )
                        )

                        require(lower !in setOf(
                            "host",
                            "connection",
                            "upgrade",
                            "transfer-encoding",
                            "content-length",
                            "proxy-connection",
                            "keep-alive"
                        ))

                        require(text.none {
                            it == '\r' ||
                            it == '\n' ||
                            it == '\u0000'
                        })

                        append("$key: $text\r\n")
                    }

                    append(
                        "Content-Length: " +
                        body.toByteArray().size +
                        "\r\n\r\n"
                    )

                    append(body)
                }

                require(raw.toByteArray().size <= 524288)

                val sink = context.sinkNames()
                    .firstOrNull {
                        it.equals("Repeater", true)
                    } ?: error("Native Repeater unavailable")

                if (!approve(
                    context,
                    "Create HTTP/2 Repeater tab\n" +
                    "Target: $scheme://$authority\n\n$raw"
                )) {
                    h2rResult("Access denied by user.", true)
                } else {

                    currentCoroutineContext().ensureActive()

                    val before = h2rEdt {
                        val existing = repeaterTabs(context)

                        context.sendTo(
                            sink,
                            HttpService.of(host, port, https),
                            HttpMessage(raw.toByteArray()),
                            null,
                            name
                        )

                        existing
                    }

                    var created: Component? = null

                    repeat(20) {
                        if (created == null) {
                            delay(100)

                            created = h2rEdt {
                                val added = repeaterTabs(context)
                                    .filter { it !in before }

                                require(added.size <= 1) {
                                    "Multiple new Repeater tabs detected."
                                }

                                added.singleOrNull()
                            }
                        }
                    }

                    val tab = created ?: error(
                        "Request dispatched, but new tab could not be identified."
                    )

                    h2rEdt {
                        
                        require(
                            tab.javaClass.name ==
                                "opensuite.repeater.RepeaterTool\$RepeaterTab"
                        ) {
                            "Unsupported native Repeater class."
                        }

                        val field = tab.javaClass
                            .getDeclaredField("modeCombo")

                        require(
                            JComboBox::class.java
                                .isAssignableFrom(field.type)
                        ) {
                            "Unsupported protocol selector type."
                        }

                        require(field.trySetAccessible()) {
                            "Native protocol selector is inaccessible."
                        }

                        val selector = field.get(tab)
                            as? JComboBox<*>
                            ?: error("Protocol selector unavailable.")

                        require(
                            (0 until selector.itemCount).any {
                                selector.getItemAt(it) == HttpMode.HTTP_2
                            }
                        ) {
                            "Native selector does not support HTTP/2."
                        }

                        require(selector.isEnabled)

                        selector.selectedItem = HttpMode.HTTP_2

                        require(
                            selector.selectedItem ==
                                HttpMode.HTTP_2
                        ) {
                            "HTTP/2 selection could not be verified."
                        }
                    }

                    h2rResult(
                        buildJsonObject {
                            put("created", true)
                            put("tabName", name)
                            put("protocol", "HTTP/2")
                            put("sent", false)
                        }.toString()
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                h2rResult(
                    e.message ?: "HTTP/2 Repeater operation failed",
                    true
                )
            }
        }
    )
}
