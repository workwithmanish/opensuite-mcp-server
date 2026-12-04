package opensuite.mcp

import opensuite.core.SuiteContext
import io.modelcontextprotocol.kotlin.sdk.server.*
import io.modelcontextprotocol.kotlin.sdk.types.*
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.*
import javax.swing.*
import kotlin.coroutines.resume

private val approvalMutex = Mutex()

internal suspend fun approve(
    context: SuiteContext,
    operation: String
): Boolean = approvalMutex.withLock {
    suspendCancellableCoroutine { continuation ->
        SwingUtilities.invokeLater {
            if (!continuation.isActive) return@invokeLater

            val pane = JOptionPane(
                JScrollPane(
                    JTextArea(
                        "An MCP client requests access to:\n$operation",
                        18,
                        75
                    ).apply {
                        isEditable = false
                        lineWrap = true
                        wrapStyleWord = false
                        caretPosition = 0
                    }
                ),
                JOptionPane.WARNING_MESSAGE,
                JOptionPane.YES_NO_OPTION,
                null,
                arrayOf("Allow Once", "Deny"),
                "Deny"
            )

            val dialog = pane.createDialog(
                context.frame(),
                "Open Suite MCP - Access Approval"
            )

            continuation.invokeOnCancellation {
                SwingUtilities.invokeLater {
                    dialog.dispose()
                }
            }

            if (!continuation.isActive) {
                dialog.dispose()
                return@invokeLater
            }

            dialog.isVisible = true

            val allowed = pane.value == "Allow Once"
            dialog.dispose()

            if (continuation.isActive) {
                continuation.resume(allowed)
            }
        }
    }
}

private fun result(text: String): CallToolResult =
    CallToolResult(
        content = listOf(TextContent(text))
    )

private fun denied(): CallToolResult =
    CallToolResult(
        content = listOf(TextContent("Access denied by user.")),
        isError = true
    )

fun Server.registerNativeTools(context: SuiteContext) {

    addTool(
        name = "get_open_suite_status",
        description = "Returns native Open Suite capabilities.",
        inputSchema = ToolSchema()
    ) {
        result(
            buildJsonObject {
                put("server", "Open Suite MCP")
                put("version", "1.0.0")
                put("nativeContext", true)
                put("proxyPort", context.proxyPort())
                put("scannerAvailable", context.canScan())
            }.toString()
        )
    }

    addTool(
        name = "get_proxy_http_history_recent",
        description = "Returns up to 20 recent HTTP history entries after user approval.",
        inputSchema = ToolSchema()
    ) {
        if (!approveData(context, "HTTP history", "alwaysHttpHistory")) {
            denied()
        } else {
            result(
                buildJsonArray {
                    context.store().all()
                        .filter {
                            it.tool().equals("Proxy", ignoreCase = true)
                        }
                        .takeLast(20)
                        .forEach { entry ->
                            add(buildJsonObject {
                                put("url", entry.url().toString())
                                put("tool", entry.tool().toString())
                                put("status", entry.status().toString())
                            })
                        }
                }.toString()
            )
        }
    }

    addTool(
        name = "get_proxy_websocket_history_recent",
        description = "Returns recent WebSocket metadata after user approval.",
        inputSchema = ToolSchema()
    ) {
        if (!approveData(context, "WebSocket history", "alwaysWebSocketHistory")) {
            denied()
        } else {
            result(
                buildJsonArray {
                    context.wsStore().all()
                        .takeLast(20)
                        .forEach { message ->
                            add(buildJsonObject {
                                put("connectionId", message.connectionId)
                                put("host", message.host)
                                put("direction", message.direction.toString())
                                put("opcode", message.op.toString())
                                put("length", message.length())
                                put("timestamp", message.time)
                            })
                        }
                }.toString()
            )
        }
    }

    addTool(
        name = "get_organizer_items_recent",
        description = "Returns recent Organizer item metadata after user approval.",
        inputSchema = ToolSchema()
    ) {
        if (!approveData(context, "Organizer items", "alwaysOrganizer")) {
            denied()
        } else {
            result(
                buildJsonArray {
                    context.organizer().all()
                        .takeLast(20)
                        .forEach { item ->
                            add(buildJsonObject {
                                put("caption", item.caption ?: "")
                                put("collection", item.collection ?: "")
                                put("host", item.host() ?: "")
                                put("path", item.path() ?: "")
                                put("status", item.status ?: "")
                            })
                        }
                }.toString()
            )
        }
    }

    addTool(
        name = "get_scanner_issues_recent",
        description = "Returns recent scanner issue metadata after user approval.",
        inputSchema = ToolSchema()
    ) {
        if (!approveData(context, "Scanner issues", "alwaysScannerIssues")) {
            denied()
        } else {
            result(
                buildJsonArray {
                    context.issues()
                        .takeLast(20)
                        .forEach { issue ->
                            add(buildJsonObject {
                                put("name", issue.title())
                                put("severity", issue.severity().toString())
                                put("confidence", issue.confidence().toString())
                                put("path", issue.path() ?: "")
                            })
                        }
                }.toString()
            )
        }
    }
}
