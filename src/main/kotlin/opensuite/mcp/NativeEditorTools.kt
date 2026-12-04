package opensuite.mcp

import opensuite.core.SuiteContext
import opensuite.ui.MessageEditor
import io.modelcontextprotocol.kotlin.sdk.server.*
import io.modelcontextprotocol.kotlin.sdk.types.*
import kotlinx.serialization.json.*
import kotlinx.coroutines.*
import java.awt.KeyboardFocusManager
import javax.swing.*
import javax.swing.text.JTextComponent
import kotlin.coroutines.resume

private fun editorResult(
    text: String,
    error: Boolean = false
) = CallToolResult(
    content = listOf(TextContent(text)),
    isError = error
)

private suspend fun <T> editorEdt(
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

private fun activeTextEditor(
    context: SuiteContext
): JTextComponent {

    val focus = (
        KeyboardFocusManager.getCurrentKeyboardFocusManager().focusOwner
        ?: KeyboardFocusManager.getCurrentKeyboardFocusManager().permanentFocusOwner
        ?: context.frame().mostRecentFocusOwner
    ) as? JTextComponent
        ?: error("Focus a native HTTP message editor first.")

    require(focus.isShowing) {
        "Editor is not visible."
    }

    require(
        SwingUtilities.getWindowAncestor(focus) ==
            context.frame()
    ) {
        "Editor does not belong to the main Open Suite window."
    }

    require(
        SwingUtilities.getAncestorOfClass(
            MessageEditor::class.java,
            focus
        ) != null
    ) {
        "Focused component is not a native message editor."
    }

    return focus
}

fun Server.registerEditorTools(context: SuiteContext) {

    addTool(
        name = "get_active_editor_contents",
        description = "Read the focused native message editor after approval.",
        inputSchema = ToolSchema(),
        handler = {
            try {
                val editor = editorEdt {
                    activeTextEditor(context)
                }

                if (!approve(
                    context,
                    "Read the currently focused native message editor"
                )) {
                    editorResult("Access denied by user.", true)
                } else {
                    val text = editorEdt {
                        require(editor.isShowing)
                        editor.text
                    }

                    editorResult(
                        buildJsonObject {
                            put("text", text.take(65536))
                            put("length", text.length)
                            put("truncated", text.length > 65536)
                        }.toString()
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                editorResult(
                    e.message ?: "Editor read failed",
                    true
                )
            }
        }
    )

    addTool(
        name = "set_active_editor_contents",
        description = "Replace the focused editable native message text after explicit approval. Does not send the request.",
        inputSchema = ToolSchema(
            properties = buildJsonObject {
                putJsonObject("text") {
                    put("type", "string")
                }
            },
            required = listOf("text")
        ),
        handler = { request ->
            try {
                val text = request.params.arguments
                    ?.get("text")
                    ?.jsonPrimitive?.content
                    ?: error("Missing text")

                require(text.length <= 262144) {
                    "Editor content exceeds limit."
                }

                val editor = editorEdt {
                    activeTextEditor(context).also {
                        require(it.isEditable && it.isEnabled) {
                            "Focused editor is read-only."
                        }
                    }
                }

                val original = editorEdt { editor.text }
                val document = editorEdt { editor.document }

                if (!approve(
                    context,
                    "Replace native message editor contents.\n\n" +
                    "Current characters: ${original.length}\n" +
                    "New characters: ${text.length}\n\n" +
                    "New content:\n$text"
                )) {
                    editorResult("Access denied by user.", true)
                } else {
                    currentCoroutineContext().ensureActive()

                    editorEdt {
                        require(editor.isShowing)
                        require(editor.isEditable && editor.isEnabled)
                        require(editor.document === document) {
                            "Editor document changed during approval."
                        }
                        require(editor.text == original) {
                            "Editor contents changed during approval."
                        }

                        editor.text = text

                        require(editor.text == text) {
                            "Editor did not retain exact replacement text."
                        }
                    }

                    editorResult(
                        "Editor updated. No HTTP request was sent by this tool."
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                editorResult(
                    e.message ?: "Editor update failed",
                    true
                )
            }
        }
    )
}
