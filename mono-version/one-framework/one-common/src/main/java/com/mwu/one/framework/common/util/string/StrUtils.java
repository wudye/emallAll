// java
package com.mwu.one.framework.common.util.string;

import org.aspectj.lang.JoinPoint;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * 字符串工具类（移除 Hutool 依赖，使用 JDK 实现替代）
 *
 * 作者: 芋道源码（调整）
 */
public class StrUtils {

    private static final String DEFAULT_SEPARATOR = ",";

    public static String maxLength(CharSequence str, int maxLength) {
        if (str == null) {
            return null;
        }
        String s = str.toString();
        if (maxLength <= 0) {
            return "";
        }
        if (s.length() <= maxLength) {
            return s;
        }
        // 保证最终长度不超过 maxLength，末尾使用 "..." 标识截断
        if (maxLength <= 3) {
            return s.substring(0, maxLength);
        }
        return s.substring(0, maxLength - 3) + "...";
    }

    /**
     * 给定字符串是否以任何一个字符串开始
     * 给定字符串和集合为空都返回 false
     */
    public static boolean startWithAny(String str, Collection<String> prefixes) {
        if (str == null || prefixes == null || prefixes.isEmpty()) {
            return false;
        }
        for (String prefix : prefixes) {
            if (prefix == null) {
                continue;
            }
            if (str.startsWith(prefix)) {
                return true;
            }
        }
        return false;
    }

    public static List<Long> splitToLong(String value, CharSequence separator) {
        if (value == null) {
            return List.of();
        }
        String sep = separator == null ? DEFAULT_SEPARATOR : separator.toString();
        String[] parts = Pattern.compile(Pattern.quote(sep)).split(value);
        return Arrays.stream(parts)
                .filter(s -> s != null && !s.isBlank())
                .map(Long::parseLong)
                .collect(Collectors.toList());
    }

    public static Set<Long> splitToLongSet(String value) {
        return splitToLongSet(value, DEFAULT_SEPARATOR);
    }

    public static Set<Long> splitToLongSet(String value, CharSequence separator) {
        return splitToLong(value, separator).stream().collect(Collectors.toSet());
    }

    public static List<Integer> splitToInteger(String value, CharSequence separator) {
        if (value == null) {
            return List.of();
        }
        String sep = separator == null ? DEFAULT_SEPARATOR : separator.toString();
        String[] parts = Pattern.compile(Pattern.quote(sep)).split(value);
        return Arrays.stream(parts)
                .filter(s -> s != null && !s.isBlank())
                .map(Integer::parseInt)
                .collect(Collectors.toList());
    }

    /**
     * 移除字符串中，包含指定字符串的行
     */
    public static String removeLineContains(String content, String sequence) {
        if (content == null || content.isBlank() || sequence == null || sequence.isBlank()) {
            return content;
        }
        return Arrays.stream(content.split("\n"))
                .filter(line -> !line.contains(sequence))
                .collect(Collectors.joining("\n"));
    }

    /**
     * 拼接方法的参数
     *
     * 特殊：排除一些无法序列化的参数，如 ServletRequest、ServletResponse、MultipartFile
     */
    public static String joinMethodArgs(JoinPoint joinPoint) {
        Object[] args = joinPoint.getArgs();
        if (args == null || args.length == 0) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        String sep = ",";
        for (int i = 0; i < args.length; i++) {
            Object item = args[i];
            String part;
            if (item == null) {
                part = "";
            } else {
                String clazzName = item.getClass().getName();
                if (clazzName.startsWith("javax.servlet")
                        || clazzName.startsWith("jakarta.servlet")
                        || clazzName.startsWith("org.springframework.web")) {
                    part = "";
                } else {
                    part = String.valueOf(item);
                }
            }
            if (i > 0) {
                sb.append(sep);
            }
            sb.append(part);
        }
        return sb.toString();
    }

}
