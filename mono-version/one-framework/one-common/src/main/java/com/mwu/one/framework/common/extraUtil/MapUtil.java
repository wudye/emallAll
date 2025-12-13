package com.mwu.one.framework.common.extraUtil;

import java.util.HashMap;
import java.util.Map;

public class MapUtil {

    public static boolean isEmpty(Map<?, ?> map) {
        return null == map || map.isEmpty();
    }

    public static boolean isNotEmpty(Map<?, ?> map) {
        return null != map && !map.isEmpty();
    }

    public static <K, V> MapBuilder<K, V> builder() {
        return builder(new HashMap());
    }
    public static <K, V> MapBuilder<K, V> builder(Map<K, V> map) {
        return new MapBuilder(map);
    }

    public static <K, V> MapBuilder<K, V> builder(K k, V v) {
        return builder(new HashMap()).put(k, v);
    }
}
