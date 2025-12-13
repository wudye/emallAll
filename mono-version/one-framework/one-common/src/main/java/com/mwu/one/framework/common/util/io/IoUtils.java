// java
// File: `one-framework/one-common/src/main/java/com/mwu/one/framework/common/util/io/IoUtils.java`
package com.mwu.one.framework.common.util.io;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;

/**
 * IO 工具类，替换对 Hutool 的依赖，使用 JDK 实现。
 */
public class IoUtils {

    /**
     * 从流中读取 UTF-8 编码的内容
     *
     * @param in      输入流（可为 null）
     * @param isClose 是否关闭流
     * @return 解码后的字符串，输入流为 null 时返回 null
     */
    public static String readUtf8(InputStream in, boolean isClose) {
        if (in == null) {
            return null;
        }
        try {
            byte[] bytes = in.readAllBytes(); // Java 9+，读取所有字节
            return new String(bytes, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        } finally {
            if (isClose) {
                try {
                    in.close();
                } catch (IOException ignored) {
                    // 忽略关闭时的异常
                }
            }
        }
    }

}
