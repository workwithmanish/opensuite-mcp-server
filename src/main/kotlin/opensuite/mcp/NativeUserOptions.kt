package opensuite.mcp

import opensuite.core.SuiteContext
import io.modelcontextprotocol.kotlin.sdk.server.*
import io.modelcontextprotocol.kotlin.sdk.types.*
import kotlinx.serialization.json.*
import kotlinx.coroutines.*

private fun userOptionsResult(
    text: String,
    error: Boolean = false
) = CallToolResult(
    content = listOf(TextContent(text)),
    isError = error
)

internal fun nativePageSize(
    context: SuiteContext
): Int = context.settings()
    .getInt("mcp.native.defaultPageSize", 20)
    .coerceIn(1, 100)

fun Server.registerUserOptions(context: SuiteContext) {

    addTool(
        name = "set_user_options",
        description = "Updates supported MCP user preferences after configuration permission and explicit approval. Security permissions cannot be modified by this tool. Supported key: defaultPageSize (1-100).",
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
                    ?: error("Missing json argument")

                require(raw.length in 1..4096)

                val options = Json.parseToJsonElement(raw)
                    .jsonObject

                require(
                    options.keys == setOf("defaultPageSize")
                ) {
                    "Only defaultPageSize is supported. Security settings cannot be modified."
                }

                val value = options.getValue(
                    "defaultPageSize"
                ).jsonPrimitive.int

                require(value in 1..100) {
                    "defaultPageSize must be between 1 and 100."
                }

                val previous = nativePageSize(context)

                if (!approve(
                    context,
                    "Update MCP user preference\n" +
                    "Default page size: $previous -> $value"
                )) {
                    userOptionsResult(
                        "Access denied by user.",
                        true
                    )
                } else {
                    currentCoroutineContext().ensureActive()

                    require(
                        security.get("allowConfigEditing", false)
                    ) {
                        "Configuration editing was disabled."
                    }

                    require(
                        nativePageSize(context) == previous
                    ) {
                        "Preference changed during approval."
                    }

                    context.settings().set(
                        "mcp.native.defaultPageSize",
                        value.toString()
                    )

                    require(
                        nativePageSize(context) == value
                    ) {
                        "Preference update could not be verified."
                    }

                    userOptionsResult(
                        buildJsonObject {
                            put("updated", true)
                            put("defaultPageSize", value)
                            put("scope", "MCP user preferences")
                        }.toString()
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                userOptionsResult(
                    e.message ?: "User configuration failed",
                    true
                )
            }
        }
    )
}
