package com.github.rockchan.backenddevhelper.utils

import com.github.mustachejava.DefaultMustacheFactory
import java.io.Writer

/**
 * @Description:
 * @author Rock Chen
 * @date 2025/11/19 11:49
 */

class NoEscapeMustacheFactory: DefaultMustacheFactory() {
    /// 忽略转义
    override fun encode(value: String?, writer: Writer?) {
        if (value != null) {
            writer?.write(value)
        }
    }
}