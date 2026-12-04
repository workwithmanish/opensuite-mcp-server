package opensuite.mcp

import opensuite.core.SuiteContext
import io.modelcontextprotocol.kotlin.sdk.server.*
import io.modelcontextprotocol.kotlin.sdk.types.*
import kotlinx.serialization.json.*
import kotlinx.coroutines.*
import java.awt.Component
import java.awt.Container
import javax.swing.*
import kotlin.coroutines.resume

private fun proxyResult(
    text: String,
    error: Boolean = false
) = CallToolResult(
    content = listOf(TextContent(text)),
    isError = error
)

private suspend fun <T> proxyEdt(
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

private fun descendants(root: Component): Sequence<Component> =
    sequence {
        yield(root)

        if (root is Container) {
            for (child in root.components) {
                yieldAll(descendants(child))
            }
        }
    }

private fun nativeInterceptButton(
    context: SuiteContext
): AbstractButton {

    val panels = descendants(context.frame())
        .filter {
            it.javaClass.name ==
                "opensuite.proxy.ProxyTool\$InterceptPanel"
        }
        .toList()

    require(panels.size == 1) {
        "Native Proxy Intercept panel unavailable or ambiguous."
    }

    val buttons = descendants(panels.single())
        .filterIsInstance<AbstractButton>()
        .filter {
            val label = it.text?.trim()?.lowercase()

            label == "intercept is on" ||
                label == "intercept is off" ||
                label == "intercept on" ||
                label == "intercept off"
        }
        .toList()

    require(buttons.size == 1) {
        "Native intercept control unavailable or ambiguous."
    }

    return buttons.single()
}

private fun interceptState(
    button: AbstractButton
): Boolean {
    return when (button.text.trim().lowercase()) {
        "intercept is on", "intercept on" -> true
        "intercept is off", "intercept off" -> false
        else -> error("Unknown intercept control state.")
    }
}

fun Server.registerProxyTools(context: SuiteContext) {

    addTool(
        name = "set_proxy_intercept_state",
        description = "Enable or disable native Proxy interception after explicit user approval.",
        inputSchema = ToolSchema(
            properties = buildJsonObject {
                putJsonObject("intercepting") {
                    put("type", "boolean")
                }
            },
            required = listOf("intercepting")
        ),
        handler = { request ->
            try {
                val desired = request.params.arguments
                    ?.get("intercepting")
                    ?.jsonPrimitive?.boolean
                    ?: error("Missing intercepting argument")

                val button = proxyEdt {
                    nativeInterceptButton(context)
                }

                val previous = proxyEdt {
                    interceptState(button)
                }

                if (previous == desired) {
                    proxyResult(
                        buildJsonObject {
                            put("intercepting", previous)
                            put("changed", false)
                        }.toString()
                    )
                } else if (!approve(
                    context,
                    "Change native Proxy interception\n" +
                    "Current state: $previous\n" +
                    "Requested state: $desired\n\n" +
                    "Disabling interception may release pending traffic."
                )) {
                    proxyResult("Access denied by user.", true)
                } else {
                    currentCoroutineContext().ensureActive()

                    val actual = proxyEdt {
                        require(nativeInterceptButton(context) === button) {
                            "Native intercept control changed."
                        }

                        require(button.isEnabled) {
                            "Native intercept control is disabled."
                        }

                        require(interceptState(button) == previous) {
                            "Intercept state changed during approval."
                        }

                        button.doClick(0)

                        interceptState(button)
                    }

                    require(actual == desired) {
                        "Requested state could not be verified."
                    }

                    proxyResult(
                        buildJsonObject {
                            put("intercepting", actual)
                            put("changed", true)
                        }.toString()
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                proxyResult(
                    e.message ?: "Proxy operation failed",
                    true
                )
            }
        }
    )
}
