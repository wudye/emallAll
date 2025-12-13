
        package com.mwu.one.framework.common.util.number;

import java.math.BigDecimal;
import java.util.List;

/**
 * 数字的工具类，补全 Hutool {@code NumberUtil} 的功能（移除 Hutool 依赖）
 *
 * 作者: 芋道源码
 */
public class NumberUtils {

    public static Long parseLong(String str) {
        return (str != null && !str.isBlank()) ? Long.valueOf(str) : null;
    }

    public static Integer parseInt(String str) {
        return (str != null && !str.isBlank()) ? Integer.valueOf(str) : null;
    }

    public static boolean isAllNumber(List<String> values) {
        if (values == null || values.isEmpty()) {
            return false;
        }
        for (String value : values) {
            if (!isNumber(value)) {
                return false;
            }
        }
        return true;
    }

    /**
     * 通过经纬度获取地球上两点之间的距离
     *
     * @param lat1 经度1
     * @param lng1 纬度1
     * @param lat2 经度2
     * @param lng2 纬度2
     * @return 距离，单位：千米
     */
    public static double getDistance(double lat1, double lng1, double lat2, double lng2) {
        double radLat1 = lat1 * Math.PI / 180.0;
        double radLat2 = lat2 * Math.PI / 180.0;
        double a = radLat1 - radLat2;
        double b = lng1 * Math.PI / 180.0 - lng2 * Math.PI / 180.0;
        double distance = 2 * Math.asin(Math.sqrt(Math.pow(Math.sin(a / 2), 2)
                + Math.cos(radLat1) * Math.cos(radLat2)
                * Math.pow(Math.sin(b / 2), 2)));
        distance = distance * 6378.137;
        distance = Math.round(distance * 10000d) / 10000d;
        return distance;
    }

    /**
     * 提供精确的乘法运算
     *
     * 和 hutool {@code NumberUtil#mul(BigDecimal...)} 的差别是，如果存在 null，则返回 null
     *
     * @param values 多个被乘值
     * @return 积，若输入为空数组则返回 {@link BigDecimal#ZERO}
     */
    public static BigDecimal mul(BigDecimal... values) {
        if (values == null || values.length == 0) {
            return BigDecimal.ZERO;
        }
        for (BigDecimal value : values) {
            if (value == null) {
                return null;
            }
        }
        BigDecimal result = BigDecimal.ONE;
        for (BigDecimal v : values) {
            result = result.multiply(v);
        }
        return result;
    }

    // --- 内部工具 ---

    private static boolean isNumber(String value) {
        if (value == null || value.isBlank()) {
            return false;
        }
        try {
            new BigDecimal(value.trim());
            return true;
        } catch (Exception e) {
            return false;
        }
    }

}
