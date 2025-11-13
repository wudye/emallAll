try-with-resources 是 Java 7 引入的一种语法结构，用于自动管理资源（如文件流、数据库连接等），确保这些资源在使用后能够被正确关闭，避免资源泄漏。以下是它的核心特点和用法：

1. 核心特点
自动关闭资源：在 try 块结束后，系统会自动调用资源的 close() 方法，无需手动编写 finally 块。
简洁性：减少了冗余代码，提高了可读性。
安全性：即使 try 块中抛出异常，资源也会被正确关闭。
2. 语法结构
Java
插入
复制
新建文件
保存
应用代码
try (ResourceType resource = new ResourceType()) {
    // 使用资源的代码
} catch (Exception e) {
    // 异常处理
}
资源声明：在 try 后的括号中声明并初始化资源。
自动关闭：资源必须实现 AutoCloseable 或 Closeable 接口。
3. 示例
传统方式（手动关闭）
Java
插入
复制
新建文件
保存
应用代码
FileInputStream fis = null;
try {
    fis = new FileInputStream("file.txt");
    // 读取文件
} catch (IOException e) {
    e.printStackTrace();
} finally {
    if (fis != null) {
        try {
            fis.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
try-with-resources（自动关闭）
Java
插入
复制
新建文件
保存
应用代码
try (FileInputStream fis = new FileInputStream("file.txt")) {
    // 读取文件
} catch (IOException e) {
    e.printStackTrace();
}
4. 支持多资源
可以在 try 括号中声明多个资源，用分号分隔：

Java
插入
复制
新建文件
保存
应用代码
try (
    FileInputStream fis = new FileInputStream("input.txt");
    FileOutputStream fos = new FileOutputStream("output.txt")
) {
    // 读写操作
} catch (IOException e) {
    e.printStackTrace();
}
5. 底层原理
编译后的代码：编译器会自动生成 finally 块来调用 close() 方法。
异常处理：如果 try 块和 close() 都抛出异常，优先保留 try 块的异常， close() 的异常会被抑制（可通过 Throwable.getSuppressed() 获取）。
6. 适用场景
文件 I/O 操作（如 FileInputStream 、 BufferedReader ）。
数据库连接（如 Connection 、 Statement ）。
网络资源（如 Socket ）。
任何实现了 AutoCloseable 接口的类。
7. 注意事项
资源作用域：资源的作用域仅限于 try 块内部。
不可重复使用：资源在 try 块结束后会被关闭，无法再次使用。
接口要求：资源类必须实现 AutoCloseable 或 Closeable 接口。
通过使用 try-with-resources ，可以显著减少代码量并提高资源管理的可靠性。

