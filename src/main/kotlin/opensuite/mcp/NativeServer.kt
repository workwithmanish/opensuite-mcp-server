package opensuite.mcp

import opensuite.core.ToolModule
import opensuite.core.SuiteContext

import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.http.*

import io.modelcontextprotocol.kotlin.sdk.server.*
import io.modelcontextprotocol.kotlin.sdk.types.*

import opensuite.mcp.config.Design
import opensuite.mcp.config.Anchor
import java.awt.Dimension
import java.awt.BorderLayout
import java.awt.FlowLayout
import java.awt.GridLayout
import javax.swing.*

class NativeMcpExtension : ToolModule {

    private lateinit var context: SuiteContext
    private lateinit var panel: JPanel
    private lateinit var enabled: JCheckBox
    private lateinit var status: JLabel
    private lateinit var portField: JTextField
    private lateinit var output: JTextArea

    private var stopServer: (() -> Unit)? = null

    override fun name(): String = "MCP"

    override fun init(ctx: SuiteContext) {
        context = ctx

        if (SwingUtilities.isEventDispatchThread()) {
            createUi()
        } else {
            SwingUtilities.invokeAndWait { createUi() }
        }
    }

    override fun tabs(): Array<ToolModule.Tab> =
        arrayOf(ToolModule.Tab("MCP", panel))

    private fun createUi() {
        val security = NativeSecurity(context)
        panel = JPanel(BorderLayout(12, 12))
        panel.border = BorderFactory.createEmptyBorder(12, 12, 12, 12)

        val header = JPanel()
        header.layout = BoxLayout(header, BoxLayout.Y_AXIS)

        header.add(JLabel("Open Suite MCP Server").apply {
            font = Design.Typography.headlineMedium
        })

        header.add(Box.createVerticalStrut(12))
        header.add(JLabel("Exposes Open Suite tooling to AI clients."))
        header.add(Box.createVerticalStrut(12))

        header.add(Anchor(
            "Learn more about the Model Context Protocol",
            "https://modelcontextprotocol.io/introduction"
        ))

        val content = JPanel()
        content.layout = BoxLayout(content, BoxLayout.Y_AXIS)

        fun section(title: String): JPanel {
            return JPanel().apply {
                layout = BoxLayout(this, BoxLayout.Y_AXIS)
                alignmentX = java.awt.Component.LEFT_ALIGNMENT
                border = BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(Design.Colors.outlineVariant),
                    BorderFactory.createEmptyBorder(10, 12, 10, 12)
                )
                add(Design.createSectionLabel(title).apply {
                    alignmentX = java.awt.Component.LEFT_ALIGNMENT
                })
                add(Box.createVerticalStrut(12))
            }
        }

        val configuration = section("Server Configuration")

        enabled = JCheckBox("Enabled", false)
        status = JLabel("Server stopped")

        configuration.add(enabled)
        configuration.add(status)
        configuration.add(Box.createVerticalStrut(12))

        fun pendingControl(label: String, selected: Boolean) {
            configuration.add(JCheckBox(label, selected).apply {
                isEnabled = false
                toolTipText = "Not configurable in this build"
            })
            configuration.add(Box.createVerticalStrut(6))
        }

        configuration.add(security.checkbox(
            "Enable tools that can edit your config",
            "allowConfigEditing",
            false
        ))
        configuration.add(JLabel(
            "Only supported settings can be edited after approval."
        ))
        configuration.add(security.checkbox("Require approval for HTTP requests", "requireHttpApproval", true))
        configuration.add(security.checkbox("Require approval for project data access", "requireDataApproval", true))
        configuration.add(security.checkbox("Always allow HTTP history access", "alwaysHttpHistory", false))
        configuration.add(security.checkbox("Always allow WebSocket history access", "alwaysWebSocketHistory", false))
        configuration.add(security.checkbox("Always allow Organizer access", "alwaysOrganizer", false))
        pendingControl("Filter config credentials", true)

        configuration.add(JLabel("Security preferences are saved automatically."))

        content.add(configuration)
        content.add(Box.createVerticalStrut(10))

        val targets = section("Auto-Approved HTTP Targets")
        targets.add(JLabel("Specify hosts that can be accessed without approval."))

        targets.add(security.targetPanel())
        content.add(targets)
        content.add(Box.createVerticalStrut(10))

        val advanced = section("Advanced Options")
        val fields = JPanel(GridLayout(2, 2, 8, 8))

        fields.add(JLabel("Server host:"))
        fields.add(JTextField("127.0.0.1").apply {
            isEditable = false
        })

        fields.add(JLabel("Server port:"))
        portField = JTextField("9876", 7)
        fields.add(portField)

        advanced.add(fields)
        content.add(advanced)
        content.add(Box.createVerticalStrut(10))

        val installation = section("Installation")
        installation.add(NativeClientInstaller.panel { portField.text.toIntOrNull() })
        installation.add(JLabel("Streamable HTTP endpoint:"))

        val endpoint = JTextField("http://127.0.0.1:9876/mcp")
        endpoint.isEditable = false

        installation.add(endpoint)

        portField.document.addDocumentListener(
            object : javax.swing.event.DocumentListener {
                fun refresh() {
                    endpoint.text = "http://127.0.0.1:${portField.text}/mcp"
                }
                override fun insertUpdate(e: javax.swing.event.DocumentEvent?) = refresh()
                override fun removeUpdate(e: javax.swing.event.DocumentEvent?) = refresh()
                override fun changedUpdate(e: javax.swing.event.DocumentEvent?) = refresh()
            }
        )

        content.add(installation)
        content.add(Box.createVerticalStrut(10))

        output = JTextArea(6, 40)
        output.isEditable = false

        val logs = section("Server Log")
        logs.add(JScrollPane(output))
        content.add(logs)

        for (component in header.components) {
            if (component is JComponent) {
                component.alignmentX = java.awt.Component.LEFT_ALIGNMENT
            }
        }

        for (sectionPanel in content.components) {
            if (sectionPanel is JPanel) {
                for (component in sectionPanel.components) {
                    if (component is JComponent) {
                        component.alignmentX = java.awt.Component.LEFT_ALIGNMENT
                    }
                }
            }
        }

        panel.add(header, BorderLayout.NORTH)
        panel.add(JScrollPane(content).apply {
            border = null
            verticalScrollBar.unitIncrement = 16
        }, BorderLayout.CENTER)

        log("Open Suite MCP Server 1.0.0")
        log("Original UI components integrated.")
        log("Native HTTP, Repeater and project-data tools registered.")

        enabled.addActionListener {
            if (enabled.isSelected) start() else stop()
        }
    }

    private fun log(message: String) {
        SwingUtilities.invokeLater {
            output.append(message + "\n")
        }
    }

    private fun start() {

        val port = portField.text.toIntOrNull()

        if (port == null || port !in 1024..65535) {
            enabled.isSelected = false
            status.text = "Invalid port"
            return
        }

        enabled.isEnabled = false
        portField.isEditable = false
        status.text = "Starting server..."

        Thread({
            try {
                val engine = createServer(port, context)

                engine.start(wait = false)

                stopServer = {
                    engine.stop(500, 2000)
                }

                SwingUtilities.invokeLater {
                    status.text =
                        "Running: http://127.0.0.1:$port/mcp"

                    enabled.isEnabled = true
                }

                log("MCP server started on port $port")

            } catch (error: Throwable) {

                log(error.stackTraceToString())

                SwingUtilities.invokeLater {
                    enabled.isSelected = false
                    enabled.isEnabled = true
                    portField.isEditable = true
                    status.text = "Server startup failed"
                }
            }
        }, "opensuite-mcp-start").apply {
            isDaemon = true
            start()
        }
    }

    private fun stop() {

        enabled.isEnabled = false
        status.text = "Stopping server..."

        Thread({
            try {
                stopServer?.invoke()
                stopServer = null
                log("MCP server stopped.")
            } catch (error: Throwable) {
                log(error.stackTraceToString())
            } finally {
                SwingUtilities.invokeLater {
                    enabled.isSelected = false
                    enabled.isEnabled = true
                    portField.isEditable = true
                    status.text = "Server stopped"
                }
            }
        }, "opensuite-mcp-stop").apply {
            isDaemon = true
            start()
        }
    }

    override fun shutdown() {
        stopServer?.invoke()
        stopServer = null
    }
}

private fun createServer(
    port: Int,
    context: SuiteContext
) = embeddedServer(
    Netty,
    host = "127.0.0.1",
    port = port
) {

    val server = Server(
        Implementation(
            name = "Open Suite MCP Server",
            version = "1.0.0"
        ),
        ServerOptions(
            capabilities = ServerCapabilities(
                tools = ServerCapabilities.Tools(
                    listChanged = false
                )
            )
        )
    )

    server.addTool(
        name = "opensuite_status",
        description = "Returns native extension status.",
        inputSchema = ToolSchema()
    ) {
        CallToolResult(
            content = listOf(
                TextContent(
                    "Open Suite native MCP extension is operational"
                )
            )
        )
    }

    intercept(ApplicationCallPipeline.Plugins) {

        val host = call.request.headers["Host"]
        val origin = call.request.headers["Origin"]
        val referer = call.request.headers["Referer"]
        val userAgent = call.request.headers["User-Agent"]
            ?.lowercase(java.util.Locale.ROOT) ?: ""

        val browserRequest = listOf(
            "mozilla/", "chrome/", "safari/",
            "firefox/", "webkit/", "edg/"
        ).any { userAgent.contains(it) }


        if (
            host !in setOf(
                "127.0.0.1:$port",
                "localhost:$port"
            ) || origin != null || referer != null || browserRequest
        ) {
            call.respond(HttpStatusCode.Forbidden)
            finish()
        }
    }

    server.registerNativeTools(context)
    server.registerHttpTools(context)
    server.registerExtraTools(context)
    server.registerHistoryTools(context)
    server.registerProtocolTools(context)
    server.registerConfigTools(context)
    server.registerPagedTools(context)
    server.registerEditorTools(context)
    server.registerProxyTools(context)
    server.registerH2Repeater(context)
    server.registerUserOptions(context)
    mcp { server }
    mcpStreamableHttp(path = "/mcp") {
        server
    }
}

fun main() {
    error("Load this JAR through Open Suite Extensions.")
}
