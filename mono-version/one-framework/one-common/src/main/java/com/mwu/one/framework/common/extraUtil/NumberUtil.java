package com.mwu.one.framework.common.extraUtil;

import java.math.BigDecimal;
import java.util.Objects;

public class NumberUtil {

    public static boolean isNumber(String str) {
        if (str == null || str.isEmpty()) {
            return false;
        }
        for (char c : str.toCharArray()) {
            if (!Character.isDigit(c)) {
                return false;
            }
        }
        return true;
    }

    /*
    把 null、空串和只含空白字符都视为 blank，不会抛出 NPE。
String.isBlank 是 Java 11+ 的方法，且对 null 会抛出 NPE（需要先判空）。如果项目用 Java 8 或习惯使用工具库，就会用 CharSequenceUtil 或 StringUtils.isBlank。
     */

    public static Integer parseInt(String terminalValue, Integer terminal) {
        // if (numberStr == null || numberStr.trim().isEmpty()) {
        if (CharSequenceUtil.isBlank(terminalValue)) {
            return terminal;
        } else {
            try {
                return parseInt(terminalValue);
            } catch (NumberFormatException var3) {
                return terminal;
            }
        }
    }

    private static Integer parseInt(String terminalValue) {
        if (terminalValue == null || terminalValue.trim().isEmpty() || !isNumber(terminalValue)) {
            return 0;
        } else if (terminalValue.startsWith("0x") || terminalValue.startsWith("0X")) {
            return Integer.parseInt(terminalValue.substring(2), 16);
        } else if (terminalValue.startsWith("0b") || terminalValue.startsWith("0B")) {
            return Integer.parseInt(terminalValue.substring(2), 2);
        } else if (terminalValue.startsWith("0") && terminalValue.length() > 1) {
            return Integer.parseInt(terminalValue.substring(1), 8);
        } else {
            return Integer.parseInt(terminalValue);
        }
    }


    public static boolean equals(double num1, double num2) {
        return Double.doubleToLongBits(num1) == Double.doubleToLongBits(num2);
    }

    public static boolean equals(float num1, float num2) {
        return Float.floatToIntBits(num1) == Float.floatToIntBits(num2);
    }

    public static boolean equals(long num1, long num2) {
        return num1 == num2;
    }
    public static boolean equals(char c1, char c2, boolean ignoreCase) {
        return CharUtil.equals(c1, c2, ignoreCase);
    }


    public static boolean equals(Number number1, Number number2) {
        return number1 instanceof BigDecimal && number2 instanceof BigDecimal ? equals((BigDecimal)number1, (BigDecimal)number2) : Objects.equals(number1, number2);
    }

    public static boolean equals(BigDecimal bigNum1, BigDecimal bigNum2) {
        if (bigNum1 == bigNum2) {
            return true;
        } else if (bigNum1 != null && bigNum2 != null) {
            return 0 == bigNum1.compareTo(bigNum2);
        } else {
            return false;
        }

    }
}
