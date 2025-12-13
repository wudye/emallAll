package com.mwu.one.framework.common.extraUtil;

import jakarta.validation.constraints.NotNull;
import org.springframework.util.FastByteArrayOutputStream;

import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ExceptionUtil {
    public static String getMessage(Throwable e) {
        return null == e ? "null" : StrUtil.format("{}: {}", new Object[]{e.getClass().getSimpleName(), e.getMessage()});
    }

    public static List<Throwable> getThrowableList(Throwable throwable) {
        List<Throwable> list;
        for(list = new ArrayList(); throwable != null && !list.contains(throwable); throwable = throwable.getCause()) {
            list.add(throwable);
        }

        return list;
    }

    public static Throwable getRootCause(Throwable throwable) {
        List<Throwable> list = getThrowableList(throwable);
        return list.size() < 1 ? null : (Throwable)list.get(list.size() - 1);
    }
    public static String getRootCauseMessage(Throwable th) {
        return getMessage(getRootCause(th));
    }

    public static String stacktraceToString(Throwable throwable) {
        return stacktraceToString(throwable, 3000);
    }

    public static String stacktraceToString(Throwable throwable, int limit) {
        return stacktraceToString(throwable, limit, (Map)null);
    }

    public static String stacktraceToString(Throwable throwable, int limit, Map<Character, String> replaceCharToStrMap) {
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();
        throwable.printStackTrace(new PrintStream(baos));
        String exceptionStr = baos.toString();
        int length = exceptionStr.length();
        if (limit < 0 || limit > length) {
            limit = length;
        }

        if (MapUtil.isNotEmpty(replaceCharToStrMap)) {
            StringBuilder sb = StrUtil.builder();

            for(int i = 0; i < limit; ++i) {
                char c = exceptionStr.charAt(i);
                String value = (String)replaceCharToStrMap.get(c);
                if (null != value) {
                    sb.append(value);
                } else {
                    sb.append(c);
                }
            }

            return sb.toString();
        } else {
            return limit == length ? exceptionStr : StrUtil.subPre(exceptionStr, limit);
        }
    }
}
