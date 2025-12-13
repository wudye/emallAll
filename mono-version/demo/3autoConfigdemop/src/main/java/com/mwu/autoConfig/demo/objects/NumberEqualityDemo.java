package com.mwu.autoConfig.demo.objects;

/*
例说明：展示当使用 Objects.equals 时，不同 Number 子类即便数值相等也会返回 false；并给出一个基于 BigDecimal.compareTo 的 numericEquals 替代实现，按数值语义认为不同子类也相等。
 */

public class NumberEqualityDemo {

    public static void main(String[] args) {
        Integer i = 1;
        Long l = 1L;
        System.out.println("Objects.equals(Integer, Long): " + java.util.Objects.equals(i, l)); // false
        System.out.println("numericEquals(Integer, Long): " + numericEquals(i, l)); // true

        java.math.BigDecimal bd = new java.math.BigDecimal("1.0");
        Double d = 1.0;
        System.out.println("Objects.equals(BigDecimal(1.0), Double(1.0)): " + java.util.Objects.equals(bd, d)); // false
        System.out.println("numericEquals(BigDecimal(1.0), Double(1.0)): " + numericEquals(bd, d)); // true

        java.math.BigDecimal bd1 = new java.math.BigDecimal("1.0");
        java.math.BigDecimal bd2 = new java.math.BigDecimal("1.00");
        System.out.println("bd1.equals(bd2): " + bd1.equals(bd2)); // false (scale differs)
        System.out.println("bd1.compareTo(bd2) == 0: " + (bd1.compareTo(bd2) == 0)); // true (数值相等)
    }

    private static boolean numericEquals(Object o1, Object o2) {
        if (!(o1 instanceof Number) || !(o2 instanceof Number)) {
            return java.util.Objects.equals(o1, o2);
        }
        java.math.BigDecimal b1 = toBigDecimal((Number) o1);
        java.math.BigDecimal b2 = toBigDecimal((Number) o2);
        return b1.compareTo(b2) == 0;
    }

    private static java.math.BigDecimal toBigDecimal(Number n) {
        if (n instanceof java.math.BigDecimal) return (java.math.BigDecimal) n;
        if (n instanceof java.math.BigInteger) return new java.math.BigDecimal((java.math.BigInteger) n);
        if (n instanceof Byte || n instanceof Short || n instanceof Integer || n instanceof Long) {
            return java.math.BigDecimal.valueOf(n.longValue());
        }
        // float / double fallback (注意精度)
        return java.math.BigDecimal.valueOf(n.doubleValue());
    }
}
