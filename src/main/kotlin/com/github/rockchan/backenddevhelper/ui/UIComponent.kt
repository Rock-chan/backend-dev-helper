package com.github.rockchan.backenddevhelper.ui

/**
 * @Description:
 * @author Rock Chen
 * @date 2025/10/27 17:16
 */

import com.github.rockchan.backenddevhelper.entity.GoField
import com.github.rockchan.backenddevhelper.utils.Utils
import com.intellij.openapi.ui.DialogWrapper
import com.intellij.ui.JBColor
import com.intellij.ui.components.*
import com.intellij.util.ui.JBUI
import com.jetbrains.rd.util.string.printToString
import java.awt.BorderLayout
import java.awt.Dimension
import javax.swing.BoxLayout
import javax.swing.JComponent
import javax.swing.JPanel
import javax.swing.JTextField

/**
 * @Description:
 * @author Rock Chen
 * @date 2025/10/27 17:16
 */

class UIComponent : DialogWrapper(true) {

    private val fileNameField = JBTextField("", 40)
    private val urlField = JBTextField("", 40)
    private val structArea = JBTextArea("type Demo struct {\n" +
            "  D1  string   json:\"D1\" desc:\"d1\" gorm:\"comment:字符串\"\n" +
            "  D2  int      json:\"D2\" desc:\"int\" gorm:\"comment:整形\"\n" +
            "  D1s []string json:\"D1s\" desc:\"[]string\" gorm:\"comment:字符串数组\"\n" +
            "  D2s []int    json:\"D2s\" desc:\"[]int\" gorm:\"comment:整形数组\"\n" +
            "  D3  bool     json:\"D3\" desc:\"bool\" gorm:\"comment:布尔\"\n" +
            "  D4  int   json:\"D1\" desc:\"switch\" gorm:\"comment:开关\"\n" +
            "}", 10, 40)

    init {
        title = "生成代码工具"
        init()
        setSize(767, 560)
    }

    override fun createCenterPanel(): JComponent {
        val panel = JBPanel<JBPanel<*>>()
        panel.layout = BoxLayout(panel, BoxLayout.Y_AXIS)

        // ===========================
        // 1️⃣ 文件名输入框
        // ===========================
        panel.add(buildInputRow("文件名：", fileNameField))

        // ===========================
        // 2️⃣ URL 输入框
        // ===========================
        panel.add(buildInputRow("请求 URL：", urlField))

        // ===========================
        // 3️⃣ Go 结构体输入（多行）
        // ===========================
        val labelStruct = JBLabel("Go 结构体：")
        val structPanel = JPanel(BorderLayout(8, 8))
        structPanel.add(labelStruct, BorderLayout.NORTH)

        structArea.lineWrap = true
        structArea.wrapStyleWord = true
        structArea.caretPosition = 0
        structArea.border = JBUI.Borders.customLine(JBColor.LIGHT_GRAY, 1)

        val scroll = JBScrollPane(structArea)
        structPanel.add(scroll, BorderLayout.CENTER)

        panel.add(structPanel)

        return panel
    }

    /** 构建单行输入框（左文字 + 右输入框） */
    private fun buildInputRow(labelText: String, field: JTextField): JPanel {
        val panel = JPanel(BorderLayout(8, 8))
        panel.maximumSize = Dimension(Int.MAX_VALUE, 55)

        val label = JBLabel(labelText)
        label.preferredSize = Dimension(100, 30)

        panel.add(label, BorderLayout.WEST)
        panel.add(field, BorderLayout.CENTER)
        return panel
    }

    // ========================
    // 读取输入内容
    // ========================

    fun getFileName(): String {
        return fileNameField.text.trim()
    }

    fun getUrl(): String {
        return urlField.text.trim()
    }

    private fun getStructList(): List<GoField> {
        val lines = structArea.text.lines()
        val fields = mutableListOf<GoField>()

        /// 捕获字段名和类型
        val fieldRegex = Regex("""(\w+)\s+([\w\[\]]+)\s*(.*)""")
        val tagRegex = Regex("""(\w+):"([^"]*)"""")

        for (line in lines) {
            val trimmed = line.trim()
            if (trimmed.isEmpty() || trimmed.startsWith("type") || trimmed.startsWith("}")) continue

            val match = fieldRegex.matchEntire(trimmed) ?: continue
            val (name, type, tagString) = match.destructured

            val tags = tagRegex.findAll(tagString).associate { it.groupValues[1] to it.groupValues[2] }

            tags["gorm"]?.substringAfter("comment:")?.let {
                GoField(
                        name = if (name == "primarykey") "ID" else name,
                        type = type,
                        json = tags["json"] ?: name ?: "",
                        desc = tags["desc"] ?: "",
                        comment = it
                )
            }?.let { fields.add(it) }
        }
        return fields
    }

    /// 根据类型获取模板
    fun getTemplate(): String {
        val fields = getStructList()
        var content = "";
        var fieldChineseName: String;

        fields.map {
            fieldChineseName = if (it.comment != "") {
                it.comment
            } else {
                it.desc
            }
            when (it.type) {
                "string" -> {
                    val output = Utils.renderTemplate("assets/template/table/el-input.tmpl", mapOf("comment" to fieldChineseName, "name" to it.json))
                    content += "\n\n" + output
                }

                "int", "int64" -> {
                    content += if (fieldChineseName.contains("开关")) {
                        val output = Utils.renderTemplate("assets/template/table/el-switch.tmpl", mapOf("comment" to fieldChineseName, "name" to it.json))
                        "\n\n" + output
                    } else {
                        val output = Utils.renderTemplate("assets/template/table/el-input-number.tmpl", mapOf("comment" to fieldChineseName, "name" to it.json))
                        "\n\n" + output
                    }
                }

                "[]int", "[]int64", "[]string" -> {
                    val output = Utils.renderTemplate("assets/template/table/el-input.tmpl", mapOf("comment" to fieldChineseName, "name" to it.json))
                    content += "\n\n" + output
                }
            }
        }
        return content
    }
}