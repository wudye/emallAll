package com.mwu.one.framework.common.enums;


import com.mwu.one.framework.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Objects;

/**
 * 全局用户类型枚举
 */
@AllArgsConstructor
@Getter
public enum UserTypeEnum implements ArrayValuable<Integer> {

    MEMBER(1, "会员"), // 面向 c 端，普通用户
    ADMIN(2, "管理员"); // 面向 b 端，管理后台

    public static final Integer[] ARRAYS = Arrays.stream(values()).map(UserTypeEnum::getValue).toArray(Integer[]::new);

    /**
     * 类型
     */
    private final Integer value;
    /**
     * 类型名
     */
    private final String name;

    public static UserTypeEnum valueOf(Integer value) {
        /*
        两者功能上都试图从枚举中找第一个匹配项，但差别在于空值（null）处理：
userType.getValue().equals(value)：如果 userType.getValue() 为 null 会抛出 NullPointerException。当 value 为 null 且 getValue() 不为 null 时返回 false。
java.util.Objects.equals(userType.getValue(), value)：对两个参数均做空安全比较，null 与 null 视为相等，不会抛 NPE。
        return Arrays.stream(values()).filter(
                userType -> userType.getValue().equals(value)
        ).findFirst().orElse(null);
         */
        return Arrays.stream(values())
                .filter(userType -> Objects.equals(userType.getValue(), value))
                .findFirst()
                .orElse(null);
    }

    @Override
    public Integer[] array() {
        return ARRAYS;
    }
}
