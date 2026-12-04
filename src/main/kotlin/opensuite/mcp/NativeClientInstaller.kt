package opensuite.mcp

import kotlinx.serialization.json.*
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import java.io.File
import javax.swing.*

internal object NativeClientInstaller {

    private fun extract(destination: Path) {
        val resource = javaClass.getResourceAsStream(
            "/mcp-proxy-all.jar"
        ) ?: error("Bundled MCP proxy not found")

        resource.use {
            Files.copy(
                it,
                destination,
                StandardCopyOption.REPLACE_EXISTING
            )
        }
    }

    private fun javaExecutable(): String {
        val windows = System.getProperty("os.name")
            .lowercase().contains("win")

        return Path.of(
            System.getProperty("java.home"),
            "bin",
            if (windows) "java.exe" else "java"
        ).toString()
    }

    private fun claudeDirectory(): Path {
        val home = Path.of(System.getProperty("user.home"))
        val os = System.getProperty("os.name").lowercase()

        val candidates = mutableListOf<Path>()

        when {
            os.contains("win") -> {
                System.getenv("APPDATA")?.let {
                    candidates.add(Path.of(it, "Claude"))
                }

                candidates.add(
                    home.resolve("AppData/Roaming/Claude")
                )

                val packages = home.resolve(
                    "AppData/Local/Packages"
                )

                if (Files.isDirectory(packages)) {
                    Files.list(packages).use { paths ->
                        paths.filter {
                            it.fileName.toString()
                                .startsWith("Claude_")
                        }.forEach {
                            candidates.add(
                                it.resolve(
                                    "LocalCache/Roaming/Claude"
                                )
                            )
                        }
                    }
                }
            }

            os.contains("mac") -> {
                candidates.add(
                    home.resolve(
                        "Library/Application Support/Claude"
                    )
                )
            }

            else -> {
                candidates.add(home.resolve(".config/Claude"))
            }
        }

        return candidates.distinct().firstOrNull {
            Files.isDirectory(it)
        } ?: error("Claude Desktop configuration directory not found")
    }

    private fun installClaude(port: Int): String {
        require(port in 1024..65535)

        val directory = claudeDirectory()

        val config = directory.resolve(
            "claude_desktop_config.json"
        )

        val content = if (Files.exists(config)) {
            Json.parseToJsonElement(
                Files.readString(config)
            ).jsonObject.toMutableMap()
        } else {
            mutableMapOf<String, JsonElement>()
        }

        val servers = content["mcpServers"]
            ?.jsonObject?.toMutableMap()
            ?: mutableMapOf()

        val proxyDirectory = Path.of(
            System.getProperty("user.home"),
            ".opensuite",
            "mcp"
        )

        Files.createDirectories(proxyDirectory)

        val proxy = proxyDirectory.resolve(
            "mcp-proxy-all.jar"
        )

        extract(proxy)

        servers["opensuite"] = buildJsonObject {
            put("command", javaExecutable())

            put("args", buildJsonArray {
                add(JsonPrimitive("-jar"))
                add(JsonPrimitive(proxy.toString()))
                add(JsonPrimitive("--sse-url"))
                add(JsonPrimitive("http://127.0.0.1:$port"))
            })
        }

        content["mcpServers"] = JsonObject(servers)

        if (Files.exists(config)) {
            Files.copy(
                config,
                directory.resolve(
                    "claude_desktop_config.json." +
                    System.currentTimeMillis() + ".bak"
                )
            )
        }

        val json = Json {
            prettyPrint = true
        }

        val temporary = Files.createTempFile(
            directory,
            "opensuite-mcp-",
            ".json"
        )

        try {
            Files.writeString(
                temporary,
                json.encodeToString(
                    JsonObject.serializer(),
                    JsonObject(content)
                )
            )

            try {
                Files.move(
                    temporary,
                    config,
                    StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE
                )
            } catch (
                e: java.nio.file.AtomicMoveNotSupportedException
            ) {
                Files.move(
                    temporary,
                    config,
                    StandardCopyOption.REPLACE_EXISTING
                )
            }
        } finally {
            Files.deleteIfExists(temporary)
        }

        return "Installed Open Suite MCP to Claude Desktop.\n" +
            "Restart Claude Desktop to connect.\n" +
            "Configuration: $config"
    }

    fun panel(portProvider: () -> Int?): JPanel {
        return JPanel(
            java.awt.FlowLayout(java.awt.FlowLayout.LEFT)
        ).apply {

            add(JButton("Install to Claude Desktop").apply {
                addActionListener {
                    try {
                        val port = portProvider()
                            ?: error("Invalid server port")

                        val answer = JOptionPane.showConfirmDialog(
                            this,
                            "Install Open Suite MCP into Claude Desktop?\n" +
                            "Existing configuration will be backed up.",
                            "Claude Desktop Installation",
                            JOptionPane.YES_NO_OPTION
                        )

                        if (answer == JOptionPane.YES_OPTION) {
                            JOptionPane.showMessageDialog(
                                this,
                                installClaude(port)
                            )
                        }
                    } catch (e: Exception) {
                        JOptionPane.showMessageDialog(
                            this,
                            e.message,
                            "Installation failed",
                            JOptionPane.ERROR_MESSAGE
                        )
                    }
                }
            })

            add(JButton("Extract server proxy jar").apply {
                addActionListener {
                    try {
                        val chooser = JFileChooser().apply {
                            dialogTitle = "Save MCP proxy JAR"
                            selectedFile = File(
                                "opensuite-mcp-proxy.jar"
                            )
                        }

                        if (chooser.showSaveDialog(this) ==
                            JFileChooser.APPROVE_OPTION
                        ) {
                            val destination =
                                chooser.selectedFile.toPath()

                            if (Files.exists(destination)) {
                                val answer =
                                    JOptionPane.showConfirmDialog(
                                        this,
                                        "Replace existing file?",
                                        "Confirm overwrite",
                                        JOptionPane.YES_NO_OPTION
                                    )

                                if (answer !=
                                    JOptionPane.YES_OPTION
                                ) return@addActionListener
                            }

                            extract(destination)

                            JOptionPane.showMessageDialog(
                                this,
                                "Proxy extracted to:\n$destination"
                            )
                        }
                    } catch (e: Exception) {
                        JOptionPane.showMessageDialog(
                            this,
                            e.message,
                            "Extraction failed",
                            JOptionPane.ERROR_MESSAGE
                        )
                    }
                }
            })
        }
    }
}
