package com.github.rockchan.backenddevhelper.templateFile.concreteClass

import com.github.rockchan.backenddevhelper.file.FileHelpers
import com.github.rockchan.backenddevhelper.templateFile.Interface.TemplateStrategy
import com.github.rockchan.backenddevhelper.ui.UIComponent
import com.github.rockchan.backenddevhelper.utils.Utils
import com.intellij.openapi.actionSystem.AnActionEvent

/**
 * @Description:
 * @author Rock Chen
 * @date 2025/10/29 15:19
 */

class NormalPage : TemplateStrategy {
    override fun createFile(e: AnActionEvent) {
        val directory = FileHelpers.getRightClickDirectory(e)
        val realUrl = directory?.virtualFile?.path
        directory
        val dialog = UIComponent()
        if (dialog.showAndGet()) {
            val fileName = dialog.getFileName()
            val url = dialog.getUrl()
            val struct = dialog.getTemplate()
            /// 获取模版
            val output = Utils.renderTemplate("assets/template/page.tmpl", mapOf("url" to url, "fileName" to fileName, "struct" to struct))
            println(output)
            e.project?.let {
                FileHelpers.createProjectFile(it, "${realUrl}/${fileName}.vue", output)
            }
        }
    }

    override fun getTemplateContent(): String? {
        TODO("Not yet implemented")
    }
}