package com.github.rockchan.backenddevhelper.templateFile.Interface

import com.intellij.openapi.actionSystem.AnActionEvent

/**
 * @Description:
 * @author Rock Chen
 * @date 2025/10/29 15:17
 */

interface TemplateStrategy {
    fun createFile(e: AnActionEvent)

    fun getTemplateContent(): String?
}