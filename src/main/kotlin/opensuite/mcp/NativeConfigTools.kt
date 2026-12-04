package opensuite.mcp

import opensuite.core.SuiteContext
import opensuite.core.ProjectOptions
import io.modelcontextprotocol.kotlin.sdk.server.*
import io.modelcontextprotocol.kotlin.sdk.types.*
import kotlinx.serialization.json.*
import kotlinx.coroutines.CancellationException

private fun configResult(
    text: String,
    error: Boolean = false
) = CallToolResult(
    content = listOf(TextContent(text)),
    isError = error
)

private val safeProjectKeys = setOf(
    ProjectOptions.KEEP_AUDIT_BODIES,
    ProjectOptions.BODY_CAP_KB,
    ProjectOptions.AUDIT_MEMORY_MB,
    ProjectOptions.WS_MEMORY_MB
)

fun Server.registerConfigTools(context: SuiteContext) {

    addTool(
        name = "output_project_options",
        description = "Exports supported non-secret native project options after approval.",
        inputSchema = ToolSchema()
    ) {
        if (!approve(context, "Export native project options")) {
            configResult("Access denied by user.", true)
        } else {
            val snapshot = context.settings().snapshot()

            configResult(
                buildJsonObject {
                    safeProjectKeys.sorted().forEach { key ->
                        snapshot[key]?.let { put(key, it) }
                    }
                }.toString()
            )
        }
    }

    addTool(
        name = "output_user_options",
        description = "Exports non-secret MCP user preferences after approval.",
        inputSchema = ToolSchema()
    ) {
        if (!approve(context, "Export MCP user preferences")) {
            configResult("Access denied by user.", true)
        } else {
            val security = NativeSecurity(context)

            configResult(
                buildJsonObject {
                put("defaultPageSize", nativePageSize(context))
                    put("requireHttpApproval",
                        security.get("requireHttpApproval", true))
                    put("requireDataApproval",
                        security.get("requireDataApproval", true))
                    put("alwaysHttpHistory",
                        security.get("alwaysHttpHistory", false))
                    put("alwaysWebSocketHistory",
                        security.get("alwaysWebSocketHistory", false))
                    put("alwaysOrganizer",
                        security.get("alwaysOrganizer", false))
                    put("configEditingEnabled",
                        security.get("allowConfigEditing", false))
                    put("filterConfigCredentials", true)
                }.toString()
            )
        }
    }

    addTool(
        name = "set_project_options",
        description = "Updates allowlisted native project storage options. Requires configuration editing permission and explicit approval.",
        inputSchema = ToolSchema(
            properties = buildJsonObject {
                putJsonObject("json") {
                    put("type", "string")
                }
            },
            required = listOf("json")
        ),
        handler = { request ->
            try {
                val security = NativeSecurity(context)

                require(
                    security.get("allowConfigEditing", false)
                ) {
                    "Configuration editing is disabled."
                }

                val raw = request.params.arguments
                    ?.get("json")
                    ?.jsonPrimitive?.content
                    ?: error("Missing json")

                require(raw.length <= 8192)

                val values = Json.parseToJsonElement(raw)
                    .jsonObject

                require(values.isNotEmpty())

                val validated = values.mapValues { (key, value) ->
                    require(key in safeProjectKeys) {
                        "Unsupported or protected setting: $key"
                    }

                    val text = value.jsonPrimitive.content

                    when (key) {
                        ProjectOptions.KEEP_AUDIT_BODIES -> {
                            require(text in setOf("true", "false"))
                        }

                        ProjectOptions.BODY_CAP_KB -> {
                            require(text.toInt() in 1..16384)
                        }

                        ProjectOptions.AUDIT_MEMORY_MB,
                        ProjectOptions.WS_MEMORY_MB -> {
                            require(text.toInt() in 16..2048)
                        }
                    }

                    text
                }

                if (!approve(
                    context,
                    "Change native project options:\n" +
                    validated.entries.joinToString("\n") {
                        "${it.key} = ${it.value}"
                    }
                )) {
                    configResult("Access denied by user.", true)
                } else {
                    require(
                        security.get("allowConfigEditing", false)
                    ) {
                        "Configuration editing was disabled."
                    }

                    validated.forEach { (key, value) ->
                        context.settings().set(key, value)
                    }

                    configResult(
                        buildJsonObject {
                            put("updated", validated.size)
                            put("scope", "Allowlisted native settings")
                        }.toString()
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                configResult(
                    e.message ?: "Configuration update failed",
                    true
                )
            }
        }
    )
}
