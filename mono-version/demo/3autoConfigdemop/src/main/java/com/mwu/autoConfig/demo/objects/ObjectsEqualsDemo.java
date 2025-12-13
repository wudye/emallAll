package com.mwu.autoConfig.demo.objects;
/*
Objects.equals(a, b) 是 Java 提供的空安全比较方法（位于 java.util.Objects），等价于：
如果 a 和 b 都为 null，返回 true
否则如果 a 不为 null，返回 a.equals(b)
否则返回 false（避免 NullPointerException
 */
// java
import java.util.Objects;

public class ObjectsEqualsDemo {
    public static void main(String[] args) {
        Integer a = null;
        Integer b = null;
        // 两个都为 null -> true
        System.out.println("Objects.equals(null, null) = " + Objects.equals(a, b));

        a = null;
        b = 1;
        // a 为 null，b 不为 null -> false（不会抛 NPE）
        System.out.println("Objects.equals(null, 1) = " + Objects.equals(a, b));

        a = 1;
        b = 1;
        // 值相等 -> true（使用 equals 比较）
        System.out.println("Objects.equals(1, 1) = " + Objects.equals(a, b));

        // 不安全的写法，可能抛出 NPE
        a = null;
        try {
            System.out.println("a.equals(b) -> " + a.equals(b));
        } catch (NullPointerException e) {
            System.out.println("a.equals(b) 抛出 NullPointerException");
        }
    }
}
