package com.mwu.one.framework.common.util.object;

import java.lang.reflect.Method;
import java.util.function.Function;

/**
 * 简单的 Lambda 工具，用于从方法引用中提取字段名（例如：User::getName -> "name"）
 *
 * 说明：依赖于 lambda 的 writeReplace/SerializedLambda 信息，适用于方法引用或简单 getter。
 */
public final class LambdaUtils {

    private LambdaUtils() {}

    @SuppressWarnings("unchecked")
    public static <T> String getFieldName(Function<T, ?> func) {
        if (func == null) {
            throw new IllegalArgumentException("func 不能为空");
        }
        try {
            Method writeReplace = func.getClass().getDeclaredMethod("writeReplace");
            writeReplace.setAccessible(true);
            Object serialized = writeReplace.invoke(func);
            Method getImplMethodName = serialized.getClass().getDeclaredMethod("getImplMethodName");
            String implMethodName = (String) getImplMethodName.invoke(serialized);

            if (implMethodName.startsWith("get") && implMethodName.length() > 3) {
                String prop = implMethodName.substring(3);
                return Character.toLowerCase(prop.charAt(0)) + prop.substring(1);
            }
            if (implMethodName.startsWith("is") && implMethodName.length() > 2) {
                String prop = implMethodName.substring(2);
                return Character.toLowerCase(prop.charAt(0)) + prop.substring(1);
            }
            // 回退为方法名（可能是 lambda$ 开头等）
            return implMethodName;
        } catch (Exception e) {
            throw new RuntimeException("无法解析 lambda 字段名", e);
        }
    }
}
