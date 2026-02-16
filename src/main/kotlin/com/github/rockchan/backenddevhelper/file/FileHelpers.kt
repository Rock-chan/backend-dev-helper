package com.github.rockchan.backenddevhelper.file

import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.CommonDataKeys
import com.intellij.openapi.command.WriteCommandAction
import com.intellij.openapi.project.Project
import com.intellij.openapi.vfs.LocalFileSystem
import com.intellij.openapi.vfs.VfsUtil
import com.intellij.openapi.vfs.VirtualFile
import com.intellij.psi.PsiDirectory
import com.intellij.psi.PsiFileFactory
import com.intellij.psi.PsiManager
import java.io.File

/**
 * @Description:
 * @author Rock Chen
 * @date 2025/10/29 15:21
 */

object FileHelpers {
    /**
     * 在项目中创建文件（支持自动创建父目录）
     * @param project 当前 IntelliJ 项目
     * @param relativePath 相对于项目根目录的路径（例如 "src/main/resources/config.json"）
     * @param content 要写入的文件内容
     * @return 创建的 VirtualFile（如果成功），否则 null
     */
    fun createProjectFile(project: Project, relativePath: String, content: String): VirtualFile? {
        val basePath = project.basePath ?: return null
        val targetFile = File(basePath, relativePath)
        val parentDir = targetFile.parentFile ?: return null

        if (!parentDir.exists()) parentDir.mkdirs()

        // 使用 WriteCommandAction 执行文件写入操作
        return WriteCommandAction.runWriteCommandAction(project, com.intellij.openapi.util.Computable<VirtualFile> {
            try {
                // 先在本地文件系统创建文件
                if (!targetFile.exists()) targetFile.createNewFile()
                targetFile.writeText(content)

                // 刷新虚拟文件系统
                LocalFileSystem.getInstance().refreshAndFindFileByIoFile(targetFile)?.also {
                    VfsUtil.markDirtyAndRefresh(true, false, false, it)
                }
            } catch (e: Exception) {
                e.printStackTrace()
                null
            }
        })
    }

    /// 获取右键选中菜单
    fun getRightClickDirectory(e: AnActionEvent): PsiDirectory? {
        val project = e.project ?: return null

        // 获取右键选中的文件或目录
        val virtualFile = e.getData(CommonDataKeys.VIRTUAL_FILE) ?: return null

        val psiManager = PsiManager.getInstance(project)

        return if (virtualFile.isDirectory) {
            // 如果选中的是目录，直接返回
            psiManager.findDirectory(virtualFile)
        } else {
            // 如果选中的是文件，返回它的父目录
            psiManager.findFile(virtualFile)?.parent
        }
    }

    /**
     * 读取intellij项目本地文件的内容
     */
    fun readLocalFile(relativePath: String): String? {
        return FileHelpers::class.java
                .classLoader
                .getResource(relativePath)
                ?.readText(Charsets.UTF_8)
    }

    fun generate(e: AnActionEvent) {
        val directory: PsiDirectory = getRightClickDirectory(e) ?: return

        val psiFileFactory = PsiFileFactory.getInstance(directory.project)

//        val file = psiFileFactory.createFileFromText(
//                "MyComponent.vue",
//                VueFileType.INSTANCE,
//                "<template><div>Hello Vue</div></template>"
//        )

// 使用 PsiDirectory 添加文件
//        directory.add(file) // ✅ 文件生成在项目结构中，而不是直接硬盘路径
    }
}