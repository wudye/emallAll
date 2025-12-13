// java
package com.mwu.one.framework.common.util.io;

import lombok.SneakyThrows;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.UUID;

/**
 * 文件工具类（移除 Hutool 依赖，改用 JDK）
 *
 * 作者: 芋道源码
 */
public class FileUtils {

    /**
     * 创建临时文件并写入文本内容（UTF-8）
     * 该文件会在 JVM 退出时，进行删除
     *
     * @param data 文件内容
     * @return 文件
     */
    @SneakyThrows
    public static File createTempFile(String data) {
        File file = createTempFile();
        Files.writeString(file.toPath(), data == null ? "" : data, StandardCharsets.UTF_8);
        return file;
    }

    /**
     * 创建临时文件并写入字节内容
     * 该文件会在 JVM 退出时，进行删除
     *
     * @param data 文件内容
     * @return 文件
     */
    @SneakyThrows
    public static File createTempFile(byte[] data) {
        File file = createTempFile();
        Files.write(file.toPath(), data == null ? new byte[0] : data);
        return file;
    }

    /**
     * 创建临时文件，无内容
     * 该文件会在 JVM 退出时，进行删除
     *
     * @return 文件
     */
    @SneakyThrows
    public static File createTempFile() {
        // 使用 UUID（去掉中划线）确保前缀唯一且长度 >= 3
        String prefix = UUID.randomUUID().toString().replace("-", "");
        File file = File.createTempFile(prefix, null);
        file.deleteOnExit();
        return file;
    }

}
