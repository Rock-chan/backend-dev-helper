package com.github.rockchan.backenddevhelper.utils

import com.github.mustachejava.DefaultMustacheFactory
import java.io.StringWriter

/**
 * @Description:
 * @author Rock Chen
 * @date 2025/11/19 11:36
 */

class Utils {
    companion object {
        /**
         * usage:
         * Utils.renderTemplate("assets/template/page.tmpl", mapOf("url" to url,"fileName" to fileName, "struct" to struct))
         */
        fun renderTemplate(resourcePath: String, data: Map<String, String?>): String {
            val stream = javaClass.classLoader.getResourceAsStream(resourcePath)
                    ?: throw IllegalArgumentException("Template not found: $resourcePath")

            val reader = stream.bufferedReader()
            val mf = NoEscapeMustacheFactory()
            val mustache = mf.compile(reader, resourcePath)

            val writer = StringWriter()
            mustache.execute(writer, data).flush()
            return writer.toString()
        }
    }

}