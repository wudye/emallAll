package com.mwu.autoConfig.demo.objects;
/*
CharSequence 是 Java 中的一个接口（java.lang.CharSequence），表示一段可读取的字符序列。常见要点：
核心方法：int length()、char charAt(int index)、CharSequence subSequence(int start, int end)、String toString()。
常见实现：String（不可变）、StringBuilder、StringBuffer（可变）、CharBuffer 等。
用途：API 接受 CharSequence 可以更灵活地处理各种“类字符串”类型（既能接受 String，也能接受可变的 StringBuilder），调用者可避免强制转换为 String。
注意：CharSequence 本身不保证不可变性，若需要不可变字符串应使用 String；若需对字符进行修改，使用 StringBuilder/StringBuffer。
实践：如果需要字符串内容用于比较或拼接，通常调用 toString() 得到 String。
CharSequence 是接口，String 是其不可变实现。要点简短说明:
CharSequence 提供通用只读 API: length(), charAt(), subSequence(), toString().
常见实现: String（不可变）、StringBuilder / StringBuffer（可变）、CharBuffer、自定义实现。
当 API 接受 CharSequence 时更灵活；但注意 equals 行为和可变性：只有 String.equals 与 String 比较语义一致，其他实现需先调用 toString() 做值比较；若需要不可变和线程安全优先用 String。
 */
// java
public class CharSequenceExample {

    public static void main(String[] args) {
        String s = "hello";
        StringBuilder sb = new StringBuilder("world");
        StringBuffer sBuf = new StringBuffer("buffer");
        java.nio.CharBuffer cb = java.nio.CharBuffer.wrap("charBuffer");
        MyCharSequence my = new MyCharSequence("customSeq");

        printInfo(s);
        printInfo(sb);
        printInfo(sBuf);
        printInfo(cb);
        printInfo(my);

        // 将 CharSequence 传给只接受 CharSequence 的方法
        System.out.println("\n拼接示例: " + joinWithDash(s, sb, my));
    }

    static void printInfo(CharSequence cs) {
        System.out.println("---- " + cs.getClass().getSimpleName() + " ----");
        int len = cs.length();
        System.out.println("length(): " + len);
        if (len > 0) {
            System.out.println("charAt(0): " + cs.charAt(0));
            int end = Math.min(3, len);
            System.out.println("subSequence(0," + end + "): " + cs.subSequence(0, end));
        } else {
            System.out.println("empty sequence");
        }
        System.out.println("toString(): " + cs.toString());

        // 逐字符遍历
        System.out.print("chars: ");
        for (int i = 0; i < len; i++) {
            System.out.print(cs.charAt(i));
            if (i < len - 1) System.out.print(',');
        }
        System.out.println("\n");
    }

    static String joinWithDash(CharSequence a, CharSequence b, CharSequence c) {
        // 演示 CharSequence 可以直接传给 StringBuilder.append(CharSequence)
        StringBuilder sb = new StringBuilder();
        sb.append(a).append('-').append(b).append('-').append(c);
        return sb.toString();
    }

    // 简单的自定义 CharSequence 实现
    static class MyCharSequence implements CharSequence {
        private final char[] data;

        MyCharSequence(String s) {
            this.data = s != null ? s.toCharArray() : new char[0];
        }

        @Override
        public int length() {
            return data.length;
        }

        @Override
        public char charAt(int index) {
            if (index < 0 || index >= data.length) throw new IndexOutOfBoundsException();
            return data[index];
        }

        @Override
        public CharSequence subSequence(int start, int end) {
            if (start < 0 || end < start || end > data.length) throw new IndexOutOfBoundsException();
            return new String(data, start, end - start);
        }

        @Override
        public String toString() {
            return new String(data);
        }
    }
}
