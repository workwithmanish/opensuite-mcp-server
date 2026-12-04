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

private fun protocolResult(
    text: String,
    error: Boolean = false
) = CallToolResult(
    content = listOf(TextContent(text)),
    isError = error
)

private fun h2Schema() = ToolSchema(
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
        putJsonObject("pseudoHeaders") {
            put("type", "object")
            putJsonObject("additionalProperties") {
                put("type", "string")
            }
        }
        putJsonObject("headers") {
            put("type", "object")
            putJsonObject("additionalProperties") {
                put("type", "string")
            }
        }
        putJsonObject("requestBody") {
            put("type", "string")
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
)

fun Server.registerProtocolTools(context: SuiteContext) {

    addTool(
        name = "send_http2_request",
        description = "Sends an HTTP/2 request using the native HTTP client. Native header normalization and protocol fallback may apply.",
        inputSchema = h2Schema(),
        handler = { request ->
            try {
                val args = request.params.arguments
                    ?: error("Missing arguments")

                val host = args.getValue("targetHostname")
                    .jsonPrimitive.content.trim()

                val port = args.getValue("targetPort")
                    .jsonPrimitive.int

                val https = args.getValue("usesHttps")
                    .jsonPrimitive.boolean

                require(host.length in 1..253)
                require(host.matches(
                    Regex("[A-Za-z0-9.-]+")
                ))
                require(port in 1..65535)

                val suppliedPseudo = args.getValue("pseudoHeaders").jsonObject

                val normalizedPseudo = suppliedPseudo.entries.associate {
                    val key = if (it.key.startsWith(":")) {
                        it.key
                    } else {
                        ":" + it.key
                    }
                    key to it.value
                }

                require(
                    normalizedPseudo.size == suppliedPseudo.size
                ) {
                    "Duplicate HTTP/2 pseudo headers."
                }

                val pseudo = JsonObject(normalizedPseudo)

                val headers = args.getValue("headers")
                    .jsonObject

                val body = args.getValue("requestBody")
                    .jsonPrimitive.content

                require(body.toByteArray().size <= 262144)
                require(headers.size <= 100)

                require(pseudo.keys.all {
                    it in setOf(
                        ":method",
                        ":path",
                        ":scheme",
                        ":authority"
                    )
                })

                val method = pseudo[":method"]
                    ?.jsonPrimitive?.content ?: "GET"

                val path = pseudo[":path"]
                    ?.jsonPrimitive?.content ?: "/"

                val scheme = if (https) "https" else "http"

                require(method.matches(
                    Regex("[A-Z]{1,32}")
                ))

                require(path.startsWith("/"))
                require(path.length <= 8192)
                require(path.none {
                    it.isWhitespace() || it.isISOControl()
                })

                val authority = if (
                    (https && port == 443) ||
                    (!https && port == 80)
                ) host else "$host:$port"

                require(
                    pseudo[":scheme"]
                        ?.jsonPrimitive?.content
                        ?.let { it == scheme } ?: true
                )

                require(
                    pseudo[":authority"]
                        ?.jsonPrimitive?.content
                        ?.let {
                            it.equals(authority, true)
                        } ?: true
                )

                val raw = buildString {
                    append("$method $path HTTP/1.1\r\n")
                    append("Host: $authority\r\n")

                    for ((name, value) in headers) {
                        require(name.matches(
                            Regex("[A-Za-z0-9!#$%&'*+.^_`|~-]+")
                        ))

                        val text = value.jsonPrimitive.content

                        require(text.none {
                            it == '\r' ||
                            it == '\n' ||
                            it == '\u0000'
                        })

                        require(name.lowercase() !in setOf(
                            "host",
                            "connection",
                            "upgrade",
                            "transfer-encoding",
                            "content-length",
                            "proxy-connection",
                            "keep-alive"
                        ))

                        append("$name: $text\r\n")
                    }

                    append(
                        "Content-Length: " +
                        body.toByteArray(
                            StandardCharsets.UTF_8
                        ).size +
                        "\r\n"
                    )

                    append("\r\n")
                    append(body)
                }

                require(raw.toByteArray().size <= 524288)

                if (!approveHttp(
                    context,
                    host,
                    port,
                    "Send HTTP/2 request to " +
                    "$scheme://$authority\n\n$raw"
                )) {
                    protocolResult(
                        "Access denied by user.",
                        true
                    )
                } else {
                    currentCoroutineContext().ensureActive()

                    val response = withContext(Dispatchers.IO) {
                        val options = HttpClient.Options()

                        options.mode = HttpMode.HTTP_2
                        options.followRedirects = false
                        options.connectTimeoutMs = 10000
                        options.readTimeoutMs = 20000
                        options.keepAlive = false

                        HttpClient().send(
                            HttpService.of(host, port, https),
                            HttpMessage(
                                raw.toByteArray(
                                    StandardCharsets.UTF_8
                                )
                            ),
                            options
                        )
                    }

                    if (!response.ok()) {
                        protocolResult(
                            "Request failed: ${response.error}",
                            true
                        )
                    } else {
                        val message = response.response
                            ?: error("No response")

                        val bytes = message.raw()
                        val limited = bytes.copyOf(
                            minOf(bytes.size, 65536)
                        )

                        protocolResult(
                            buildJsonObject {
                                put("requestedProtocol", "HTTP/2")
                                put("responseStartLine", message.startLine())
                                put("millis", response.millis)
                                put("size", bytes.size)
                                put("truncated", bytes.size > limited.size)
                                put(
                                    "text",
                                    String(
                                        limited,
                                        StandardCharsets.UTF_8
                                    )
                                )
                                put(
                                    "base64",
                                    Base64.getEncoder()
                                        .encodeToString(limited)
                                )
                            }.toString()
                        )
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                protocolResult(
                    e.message ?: "HTTP/2 operation failed",
                    true
                )
            }
        }
    )

    addTool(
        name = "generate_collaborator_payload",
        description = "Generates a payload using the running native Collaborator service. Requires explicit approval.",
        inputSchema = ToolSchema()
    ) {
        if (!approve(
            context,
            "Generate native Collaborator payload"
        )) {
            protocolResult("Access denied by user.", true)
        } else {
            try {
                val result = withContext(Dispatchers.IO) {
                    val collaborator = context.collaborator()

                    require(collaborator.isRunning()) {
                        "Start Collaborator manually in Open Suite first."
                    }

                    buildJsonObject {
                        put("payload", collaborator.payloadHost())
                        put("correlationId", collaborator.correlationId())
                    }
                }

                protocolResult(result.toString())
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                protocolResult(
                    e.message ?: "Collaborator operation failed",
                    true
                )
            }
        }
    }

    addTool(
        name = "get_collaborator_interactions",
        description = "Polls the running native Collaborator service and returns recent interactions after approval.",
        inputSchema = ToolSchema(
            properties = buildJsonObject {
                putJsonObject("payloadId") {
                    put("type", "string")
                }
            }
        ),
        handler = { request ->
            try {
                val id = request.params.arguments
                    ?.get("payloadId")
                    ?.jsonPrimitive?.contentOrNull

                require(id == null || id.length in 1..253)

                if (!approve(
                    context,
                    "Poll and read Collaborator interactions\n" +
                    "Payload: ${id ?: "All"}"
                )) {
                    protocolResult(
                        "Access denied by user.",
                        true
                    )
                } else {
                    val result = withContext(Dispatchers.IO) {
                        val collaborator = context.collaborator()

                        require(collaborator.isRunning()) {
                            "Collaborator is not running."
                        }

                        collaborator.pollNow()

                        val interactions = if (id == null)
                            collaborator.interactions()
                        else
                            collaborator.interactionsFor(id)

                        JsonArray(
                            interactions.takeLast(20).map {
                                buildJsonObject {
                                    put("protocol", it.protocol())
                                    put("fullId", it.fullId())
                                    put("timestamp", it.timestamp())
                                    put("remoteAddress", it.remoteAddress())
                                    put("queryType", it.queryType())
                                    put("rawRequest", it.rawRequest()?.take(8192))
                                    put("rawResponse", it.rawResponse()?.take(8192))
                                }
                            }
                        )
                    }

                    protocolResult(result.toString())
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                protocolResult(
                    e.message ?: "Collaborator polling failed",
                    true
                )
            }
        }
    )
}
