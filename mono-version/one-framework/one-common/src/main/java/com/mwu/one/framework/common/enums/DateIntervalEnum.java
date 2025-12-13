package com.mwu.one.framework.common.enums;


import com.mwu.one.framework.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 时间间隔的枚举
 *
 * @author dhb52
 */
@Getter
@AllArgsConstructor
public enum DateIntervalEnum implements ArrayValuable<Integer> {

    HOUR(0, "小时"), // 特殊：字典里，暂时不会有这个枚举！！！因为大多数情况下，用不到这个间隔
    DAY(1, "天"),
    WEEK(2, "周"),
    MONTH(3, "月"),
    QUARTER(4, "季度"),
    YEAR(5, "年")
    ;


    /*
    values() 是 Java 编译器为每个 enum 自动生成的公有静态方法，返回该枚举类型的所有常量构成的数组，顺序与声明顺序一致。
    可以在枚举内部或外部调用（如 Arrays.stream(values())）来遍历或转换这些常量。注意每次调用通常会得到一个新的数组副本，
    避免外部修改枚举常量集合
     */

    public static final Integer[] ARRAYS = Arrays.stream(values()).map(DateIntervalEnum::getInterval).toArray(Integer[]::new);

    /**
     * 类型
     */
    private final Integer interval;
    /**
     * 名称
     */
    private final String name;

    @Override
    public Integer[] array() {
        return ARRAYS;
    }

    public static DateIntervalEnum valueOf(Integer interval) {
        return Arrays.stream(values())
                .filter(e -> e.getInterval().equals(interval))
                .findFirst()
                .orElse(null);
    }


}