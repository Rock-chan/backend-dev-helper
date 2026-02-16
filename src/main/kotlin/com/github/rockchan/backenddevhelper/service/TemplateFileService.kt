package com.github.rockchan.backenddevhelper.service

import com.github.rockchan.backenddevhelper.templateFile.Interface.TemplateStrategy
import com.intellij.openapi.actionSystem.AnActionEvent

/**
 * @Description:
 * @author Rock Chen
 * @date 2025/11/19 16:51
 */

class TemplateFileService(private val strategy: TemplateStrategy) {
    fun createTemplateFile(e: AnActionEvent) {
        strategy.createFile(e)
    }
}