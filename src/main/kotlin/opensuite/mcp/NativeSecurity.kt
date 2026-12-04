package opensuite.mcp

import opensuite.core.SuiteContext
import javax.swing.*

internal class NativeSecurity(
    private val context: SuiteContext
) {
    private val prefix = "mcp.native."

    fun get(key: String, default: Boolean): Boolean =
        context.settings().getBool(prefix + key, default)

    fun set(key: String, value: Boolean) {
        context.settings().setBool(prefix + key, value)
    }

    fun targets(): List<String> =
        context.settings()
            .get(prefix + "targets", "")
            .lineSequence()
            .map { it.trim().lowercase() }
            .filter { it.isNotEmpty() }
            .distinct()
            .toList()

    fun saveTargets(values: List<String>) {
        context.settings().set(
            prefix + "targets",
            values.distinct().joinToString("\n")
        )
    }

    fun validTarget(value: String): Boolean {
        val parts = value.split(":")
        if (parts.size !in 1..2) return false

        val host = parts[0]

        if (host.length !in 1..253) return false

        if (!host.matches(
                Regex("[a-zA-Z0-9.-]+")
            )) return false

        if (host.split(".").any {
                it.isEmpty() ||
                it.length > 63 ||
                it.startsWith("-") ||
                it.endsWith("-")
            }) return false

        return parts.size == 1 ||
            parts[1].toIntOrNull()?.let {
                it in 1..65535
            } == true
    }

    fun targetAllowed(host: String, port: Int): Boolean {
        val h = host.lowercase()

        return targets().any {
            it == h || it == "$h:$port"
        }
    }

    fun checkbox(
        label: String,
        key: String,
        default: Boolean
    ): JCheckBox =
        JCheckBox(label, get(key, default)).apply {
            alignmentX = java.awt.Component.LEFT_ALIGNMENT
            addActionListener {
                set(key, isSelected)
            }
        }

    fun targetPanel(): JPanel {
        val panel = JPanel()
        panel.layout = BoxLayout(panel, BoxLayout.Y_AXIS)

        val model = DefaultListModel<String>()

        fun refresh() {
            model.clear()
            targets().forEach {
                model.addElement(it)
            }
        }

        refresh()

        val list = JList(model)

        panel.add(JScrollPane(list).apply {
            preferredSize = java.awt.Dimension(450, 120)
        })

        val buttons = JPanel(
            java.awt.FlowLayout(java.awt.FlowLayout.LEFT)
        )

        buttons.add(JButton("Add").apply {
            addActionListener {
                val value = JOptionPane.showInputDialog(
                    context.frame(),
                    "Exact hostname or hostname:port"
                )?.trim()?.lowercase()

                if (value != null) {
                    if (!validTarget(value)) {
                        JOptionPane.showMessageDialog(
                            context.frame(),
                            "Invalid hostname or port."
                        )
                    } else {
                        saveTargets(targets() + value)
                        refresh()
                    }
                }
            }
        })

        buttons.add(JButton("Remove").apply {
            addActionListener {
                val selected = list.selectedValuesList
                saveTargets(targets() - selected.toSet())
                refresh()
            }
        })

        buttons.add(JButton("Clear All").apply {
            addActionListener {
                saveTargets(emptyList())
                refresh()
            }
        })

        panel.add(buttons)
        return panel
    }
}

internal suspend fun approveData(
    context: SuiteContext,
    operation: String,
    category: String
): Boolean {
    val security = NativeSecurity(context)

    if (!security.get("requireDataApproval", true))
        return true

    if (security.get(category, false))
        return true

    return approve(context, operation)
}

internal suspend fun approveHttp(
    context: SuiteContext,
    host: String,
    port: Int,
    preview: String
): Boolean {
    val security = NativeSecurity(context)

    if (!security.get("requireHttpApproval", true))
        return true

    if (security.targetAllowed(host, port))
        return true

    return approve(context, preview)
}
