package com.mwu.one.framework.common.extraUtil;

import org.apache.commons.lang3.StringUtils;

import java.nio.ByteBuffer;
import java.nio.charset.Charset;
import java.util.Map;

public class StrUtil {
    
    public static boolean isNotEmpty(String str) {
        return !isEmpty(str);
    }
    
    public static boolean isEmpty(String str) {
        return StringUtils.isEmpty(str);
    }

    public static boolean startWith(String message, String requiredRequestBodyIsMissing) {
        if (isEmpty(message)) {
            return false;
        } else {
            return message.startsWith(requiredRequestBodyIsMissing);
        }

    }
    public static String format(String template, Object[] objects) {
        return StrFormatter.format(template, objects);
    }
    public static String format(CharSequence template, Map<?, ?> map) {
        return format(template, map, true);
    }

    public static String format(CharSequence template, Map<?, ?> map, boolean ignoreNull) {
        return StrFormatter.format(template, map, ignoreNull);
    }

    public static boolean isBlank(String strPattern) {
        return StringUtils.isBlank(strPattern);
    }

    public static String utf8Str(Object obj) {
        return str(obj, CharsetUtil.CHARSET_UTF_8);
    }

    public static String str(Object obj, Charset charset) {
        if (null == obj) {
            return null;
        } else if (obj instanceof String) {
            return (String)obj;
        } else if (obj instanceof byte[]) {
            return str((byte[])obj, charset);
        } else if (obj instanceof Byte[]) {
            return str((Byte[])obj, charset);
        } else if (obj instanceof ByteBuffer) {
            return str((ByteBuffer)obj, charset);
        } else {
            return ArrayUtil.isArray(obj) ? ArrayUtil.toString(obj) : obj.toString();
        }
    }

    public static String str(byte[] bytes, String charset) {
        return str(bytes, CharsetUtil.charset(charset));
    }

    public static String str(byte[] data, Charset charset) {
        if (data == null) {
            return null;
        } else {
            return null == charset ? new String(data) : new String(data, charset);
        }
    }

    public static String str(Byte[] bytes, String charset) {
        return str(bytes, CharsetUtil.charset(charset));
    }

    public static String str(Byte[] data, Charset charset) {
        if (data == null) {
            return null;
        } else {
            byte[] bytes = new byte[data.length];

            for(int i = 0; i < data.length; ++i) {
                Byte dataByte = data[i];
                bytes[i] = null == dataByte ? -1 : dataByte;
            }

            return str(bytes, charset);
        }
    }

    public static String str(ByteBuffer data, String charset) {
        return data == null ? null : str(data, CharsetUtil.charset(charset));
    }

    public static String str(ByteBuffer data, Charset charset) {
        if (null == charset) {
            charset = Charset.defaultCharset();
        }

        return charset.decode(data).toString();
    }


    public static String replace(String template2, String s, String value) {
        if (isEmpty(template2) || isEmpty(s) || value == null) {
            return template2;
        }
        return template2.replace(s, value);
    }

    public static StringBuilder builder() {
        return new StringBuilder();
    }

    public static String subPre(String exceptionStr, int limit) {
        return  CharSequenceUtil.subPre(exceptionStr, limit);
    }

    public static boolean containsAny(String message, String product, String promotion, String trade) {
        return  CharSequenceUtil.containsAny(message, product, promotion, trade);
    }
    public static boolean startWithAny(String message, String... prefixes) {
        if (isEmpty(message) || prefixes == null || prefixes.length == 0) {
            return false;
        }
        for (String prefix : prefixes) {
            if (message.startsWith(prefix)) {
                return true;
            }
        }
        return false;
    }

    public static boolean equalsAnyIgnoreCase(String str1, String... strs) {
        return  CharSequenceUtil.equalsAnyIgnoreCase( str1, strs);
    }
}
