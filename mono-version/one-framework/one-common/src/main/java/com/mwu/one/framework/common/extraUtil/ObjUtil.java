package com.mwu.one.framework.common.extraUtil;

import java.util.Objects;

public class ObjUtil {


    public static boolean notEqual(Object obj1, Object obj2) {
        return !equal(obj1, obj2);
    }

    private static boolean equal(Object obj1, Object obj2) {
        if (obj1 instanceof Number && obj2 instanceof Number) {
            // NumberUtil.equals 应当处理不同 Number 子类的数值比较细节（精度、NaN、BigDecimal scale 等）
            return NumberUtil.equals((Number) obj1, (Number) obj2);
        }
        return Objects.equals(obj1, obj2);
    }
    /*
    private static boolean equal(Object obj1, Object obj2) {

        if (obj1 instanceof Number && obj2 instanceof Number) {
            Number n1 = (Number) obj1;
            Number n2 = (Number) obj2;

            // 优先使用 BigDecimal 比较（能兼容 BigInteger）
            if (n1 instanceof java.math.BigDecimal || n2 instanceof java.math.BigDecimal) {
                java.math.BigDecimal bd1 = toBigDecimal(n1);
                java.math.BigDecimal bd2 = toBigDecimal(n2);
                return bd1.compareTo(bd2) == 0;
            }

            // 两个都是整数类型（含 BigInteger）：用 long / BigInteger 比较
            if (isIntegral(n1) && isIntegral(n2)) {
                if (n1 instanceof java.math.BigInteger || n2 instanceof java.math.BigInteger) {
                    java.math.BigInteger bi1 = toBigInteger(n1);
                    java.math.BigInteger bi2 = toBigInteger(n2);
                    return bi1.equals(bi2);
                }
                return Long.compare(n1.longValue(), n2.longValue()) == 0;
            }

            // 其他情况（浮点或混合），使用 Double.compare（注意精度和 NaN 行为）
            return Double.compare(n1.doubleValue(), n2.doubleValue()) == 0;
        }
        //（直接 Objects.equals）更简单，严格依赖各类型自身的 equals 实现；若要求语义上“不同数值子类也算相等”，会返回 false。
        return Objects.equals(obj1, obj2);
    }

    private static boolean isIntegral(Number n) {
        return n instanceof Byte || n instanceof Short || n instanceof Integer || n instanceof Long || n instanceof java.math.BigInteger;
    }

    private static java.math.BigDecimal toBigDecimal(Number n) {
        if (n instanceof java.math.BigDecimal) return (java.math.BigDecimal) n;
        if (n instanceof java.math.BigInteger) return new java.math.BigDecimal((java.math.BigInteger) n);
        if (isIntegral(n)) return java.math.BigDecimal.valueOf(n.longValue());
        return java.math.BigDecimal.valueOf(n.doubleValue());
    }

    private static java.math.BigInteger toBigInteger(Number n) {
        if (n instanceof java.math.BigInteger) return (java.math.BigInteger) n;
        if (n instanceof java.math.BigDecimal) return ((java.math.BigDecimal) n).toBigInteger();
        return java.math.BigInteger.valueOf(n.longValue());
    }

     */

}
