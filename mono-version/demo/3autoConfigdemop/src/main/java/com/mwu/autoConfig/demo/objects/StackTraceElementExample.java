package com.mwu.autoConfig.demo.objects;

/*
StackTraceElement 是 Java 的类（java.lang.StackTraceElement），表示异常堆栈跟踪中的一行，包含类名、方法名、源文件名、行
号和是否为本地方法等信息。下面示例演示：抛出并捕获异常后遍历堆栈元素，读取第一个元素的详细信息，并演示手动构造一个 StackTraceElement
 */
// java
public class StackTraceElementExample {
    public static void main(String[] args) {
        try {
            trigger();
        } catch (Exception e) {
            // 遍历并打印所有 StackTraceElement
            StackTraceElement[] elements = e.getStackTrace();
            System.out.println("Full stack trace elements:");
            for (StackTraceElement el : elements) {
                System.out.printf("class=%s, method=%s, file=%s, line=%d, native=%b%n",
                        el.getClassName(), el.getMethodName(), el.getFileName(), el.getLineNumber(), el.isNativeMethod());
            }

            // 打印第一个堆栈元素（通常是抛出异常的位置）
            if (elements.length > 0) {
                StackTraceElement top = elements[0];
                System.out.println("\nTop element summary: " + top.toString());
            }

            // 手动构造一个 StackTraceElement 示例
            StackTraceElement manual = new StackTraceElement("com.example.MyClass", "myMethod", "MyClass.java", 42);
            System.out.println("\nManual element: " + manual);
        }
    }

    static void trigger() {
        level1();
    }

    static void level1() {
        throw new RuntimeException("demo exception");
    }
}
