package com.mwu.one.framework.common.enums.demo;



import com.mwu.one.framework.common.enums.DateIntervalEnum;

import java.util.Arrays;
import java.util.Optional;
import java.util.stream.Collectors;

public class DateIntervalExample {

    public static void main(String[] args) {
        // 1) 打印可用的 interval 值（使用 ARRAYS）
        System.out.println("Available intervals: " + Arrays.toString(DateIntervalEnum.ARRAYS));

        // 2) 判断某个整数是否在 ARRAYS 中
        Integer check = 3;
        boolean contains = Arrays.stream(DateIntervalEnum.ARRAYS).anyMatch(i -> i.equals(check));
        System.out.println("Contains " + check + " ? " + contains);

        // 3) 根据整数获取枚举实例（使用 valueOf）
        DateIntervalEnum intervalEnum = DateIntervalEnum.valueOf(check);
        System.out.println("Enum for " + check + " -> " + (intervalEnum != null ? intervalEnum.getName() : "null"));

        // 4) 获取所有枚举的名称列表
        String names = Arrays.stream(DateIntervalEnum.values())
                .map(DateIntervalEnum::getName)
                .collect(Collectors.joining(", "));
        System.out.println("All names: " + names);

        // 5) 通过任一枚举实例调用 array()（接口方法），返回同样的 ARRAYS
        Integer[] fromMethod = DateIntervalEnum.DAY.array();
        System.out.println("ARRAYS from method: " + Arrays.toString(fromMethod));




        Integer valid = 3;
        DateIntervalEnum e1 = DateIntervalEnum.valueOf(valid);
        System.out.println("value " + valid + " -> " + (e1 != null ? e1.getName() : "null"));

        // 无效值 -> 返回 null
        Integer invalid = 99;
        DateIntervalEnum e2 = DateIntervalEnum.valueOf(invalid);
        System.out.println("value " + invalid + " -> " + (e2 != null ? e2.getName() : "null"));

        // null 输入 -> 返回 null（方法实现不会抛出 NPE）
        Integer nil = null;
        DateIntervalEnum e3 = DateIntervalEnum.valueOf(nil);
        System.out.println("value " + nil + " -> " + (e3 != null ? e3.getName() : "null"));

        // 使用 Optional 安全链式处理返回值
        String name = Optional.ofNullable(DateIntervalEnum.valueOf(3))
                .map(DateIntervalEnum::getName)
                .orElse("unknown");
        System.out.println("Optional example: " + name);


            // 1) 打印所有 interval 值
            System.out.println("Intervals: " + Arrays.toString(DateIntervalEnum.ARRAYS));

            // 2) 判断是否包含某个 interval
            Integer target = 3;
            boolean contains3 = Arrays.asList(DateIntervalEnum.ARRAYS).contains(target);
            System.out.println("contains " + target + ": " + contains3);

            // 3) 用 valueOf(Integer) 获取枚举实例（可能为 null），并读取 name
            DateIntervalEnum enumByTarget = DateIntervalEnum.valueOf(target);
            System.out.println("valueOf(" + target + "): " + (enumByTarget != null ? enumByTarget.getName() : "null"));

            // 4) 用 Optional 做安全链式处理（避免 null 检查）
            String nameOrUnknown = Optional.ofNullable(DateIntervalEnum.valueOf(99))
                    .map(DateIntervalEnum::getName)
                    .orElse("unknown");
            System.out.println("Optional example for 99: " + nameOrUnknown);

            // 5) 遍历 ARRAYS 并打印对应枚举的名字（安全，因为 ARRAYS 来自有效枚举）
            for (Integer i : DateIntervalEnum.ARRAYS) {
                DateIntervalEnum e = DateIntervalEnum.valueOf(i);
                System.out.println("interval " + i + " -> " + (e != null ? e.getName() : "null"));
            }
    }

}
