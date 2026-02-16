package com.github.rockchan.backenddevhelper.action.templateClass

import com.github.rockchan.backenddevhelper.service.TemplateFileService
import com.github.rockchan.backenddevhelper.templateFile.concreteClass.NormalPage
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent

/**
 * @Description:
 * @author Rock Chen
 * @date 2025/11/19 12:28
 */

class TableTemplate:AnAction() {
    override fun actionPerformed(e: AnActionEvent) {
        TemplateFileService(NormalPage()).createTemplateFile(e)
    }
}