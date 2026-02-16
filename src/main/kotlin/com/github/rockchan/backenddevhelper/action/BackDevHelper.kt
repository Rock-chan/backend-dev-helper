package com.github.rockchan.backenddevhelper.action

import com.github.rockchan.backenddevhelper.file.FileHelpers
import com.github.rockchan.backenddevhelper.ui.UIComponent
import com.github.rockchan.backenddevhelper.utils.Utils
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.ui.Messages

/**
 * @Description:
 * @author Rock Chen
 * @date 2025/10/28 10:27
 */

class BackDevHelper : AnAction() {
    override fun actionPerformed(e: AnActionEvent) {
        val dialog = UIComponent()
        if (dialog.showAndGet()) {
            val fileName = dialog.getFileName()
            val url = dialog.getUrl()
            val struct = dialog.getTemplate()
            /// 获取模版
            val output = Utils.renderTemplate("assets/template/page.tmpl", mapOf("url" to url, "fileName" to fileName, "struct" to struct))
            println(output)
            e.project?.let {
                FileHelpers.createProjectFile(it, "lib/${fileName}.vue", output)
            }
        }
    }


}