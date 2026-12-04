package opensuite.mcp

import opensuite.core.SuiteContext
import io.modelcontextprotocol.kotlin.sdk.server.*
import io.modelcontextprotocol.kotlin.sdk.types.*
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.*
import java.net.URLEncoder
import java.net.URLDecoder
import java.nio.charset.StandardCharsets
import java.security.SecureRandom
import java.util.Base64

private fun extraResult(
    text: String,
    error: Boolean = false
) = CallToolResult(
    content = listOf(TextContent(text)),
    isError = error
)

private fun schema(
    vararg fields: Pair<String, String>
) = ToolSchema(
    properties = buildJsonObject {
        fields.forEach { (name, type) ->
            putJsonObject(name) {
                put("type", type)
            }
        }
    },
    required = fields.map { it.first }
)

private fun Server.textUtility(
    name: String,
    description: String,
    transform: (String) -> String
) {
    addTool(
        name = name,
        description = description,
        inputSchema = schema("content" to "string"),
        handler = { request ->
            try {
                val content = request.params.arguments
                    ?.get("content")
                    ?.jsonPrimitive?.content
                    ?: error("Missing content")

                require(content.length <= 262144) {
                    "Input exceeds size limit"
                }

                extraResult(transform(content))
            } catch (e: Exception) {
                extraResult(
                    e.message ?: "Transformation failed",
                    true
                )
            }
        }
    )
}

fun Server.registerExtraTools(context: SuiteContext) {

    textUtility(
        "url_encode",
        "URL encodes supplied content."
    ) {
        URLEncoder.encode(it, StandardCharsets.UTF_8)
    }

    textUtility(
        "url_decode",
        "URL decodes supplied content."
    ) {
        URLDecoder.decode(it, StandardCharsets.UTF_8)
    }

    textUtility(
        "base64_encode",
        "Base64 encodes supplied content."
    ) {
        Base64.getEncoder().encodeToString(
            it.toByteArray(StandardCharsets.UTF_8)
        )
    }

    textUtility(
        "base64_decode",
        "Base64 decodes supplied content as UTF-8."
    ) {
        String(
            Base64.getDecoder().decode(it),
            StandardCharsets.UTF_8
        )
    }

    addTool(
        name = "generate_random_string",
        description = "Generates a random string using SecureRandom.",
        inputSchema = schema(
            "length" to "integer",
            "characterSet" to "string"
        ),
        handler = { request ->
            try {
                val args = request.params.arguments
                    ?: error("Missing arguments")

                val length = args.getValue("length")
                    .jsonPrimitive.int

                val chars = args.getValue("characterSet")
                    .jsonPrimitive.content

                require(length in 1..65536)
                require(chars.length in 1..4096)

                val random = SecureRandom()

                extraResult(
                    buildString {
                        repeat(length) {
                            append(
                                chars[random.nextInt(chars.length)]
                            )
                        }
                    }
                )
            } catch (e: Exception) {
                extraResult(
                    e.message ?: "Invalid arguments",
                    true
                )
            }
        }
    )

    addTool(
        name = "set_task_execution_engine_state",
        description = "Pauses or resumes native tasks after approval.",
        inputSchema = schema("running" to "boolean"),
        handler = { request ->
            try {
                val running = request.params.arguments
                    ?.get("running")
                    ?.jsonPrimitive?.boolean
                    ?: error("Missing running")

                val action = if (running) "Resume" else "Pause"

                if (!approve(
                        context,
                        "$action all Open Suite tasks"
                    )
                ) {
                    extraResult("Access denied by user.", true)
                } else {
                    val changed = if (running)
                        context.resumeAllTasks()
                    else
                        context.pauseAllTasks()

                    extraResult(
                        buildJsonObject {
                            put("requestedRunning", running)
                            put("nativeResult", changed)
                        }.toString()
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                extraResult(
                    e.message ?: "Task operation failed",
                    true
                )
            }
        }
    )

    addTool(
        name = "output_mcp_options",
        description = "Exports approved MCP security settings only. Does not expose unrelated native credentials.",
        inputSchema = ToolSchema()
    ) {
        if (!approve(context, "Export MCP security settings")) {
            extraResult("Access denied by user.", true)
        } else {
            val security = NativeSecurity(context)

            extraResult(
                buildJsonObject {
                    put("scope", "MCP extension settings only")
                    put(
                        "requireHttpApproval",
                        security.get("requireHttpApproval", true)
                    )
                    put(
                        "requireDataApproval",
                        security.get("requireDataApproval", true)
                    )
                    put(
                        "alwaysHttpHistory",
                        security.get("alwaysHttpHistory", false)
                    )
                    put(
                        "alwaysWebSocketHistory",
                        security.get("alwaysWebSocketHistory", false)
                    )
                    put(
                        "alwaysOrganizer",
                        security.get("alwaysOrganizer", false)
                    )
                    put(
                        "autoApprovedTargets",
                        JsonArray(
                            security.targets().map {
                                JsonPrimitive(it)
                            }
                        )
                    )
                }.toString()
            )
        }
    }
}
