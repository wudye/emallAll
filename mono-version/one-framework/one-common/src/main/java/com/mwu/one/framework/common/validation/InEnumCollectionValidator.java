package com.mwu.one.framework.common.validation;

import com.mwu.one.framework.common.core.ArrayValuable;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

public class InEnumCollectionValidator implements ConstraintValidator<InEnum, Collection<?>> {

    private List<?> values;

    @Override
    public void initialize(InEnum annotation) {
        ArrayValuable<?>[] values = annotation.value().getEnumConstants();
        if (values.length == 0) {
            this.values = Collections.emptyList();
        } else {
            //alues[0].array() 调用了枚举常量的 array() 方法，该方法返回一个数组形式的值集合
            //，Arrays.asList() 方法将该数组转换为一个不可变的 List
            this.values = Arrays.asList(values[0].array());
        }
    }

    @Override
    public boolean isValid(Collection<?> list, ConstraintValidatorContext context) {
        if (list == null) {
            return true;
        }
        // 检查集合 list 是否完全包含在集合 values 中。
        if (CollectionUtils.containsAll(values, list)) {
            return true;
        }
        // 校验不通过，自定义提示语句
        //通过调用 context.disableDefaultConstraintViolation() 方法，
        // 禁用了默认的约束违规消息。这一步确保了不会显示框架提供的默认错误提示，而是完全使用自定义的提示信息。
        context.disableDefaultConstraintViolation();
        // 代码通过 context.buildConstraintViolationWithTemplate() 方法构建新的错误消息模板。
        // 模板内容基于默认的提示信息 context.getDefaultConstraintMessageTemplate()，并使用 StringUtils.join(list, ",") 将校验失败的集合内容拼接成逗号分隔的字符串，替换模板中的占位符 {value}。例如，如果集合内容为 [A, B, C]，最终的错误提示可能会包含 A,B,C，以便用户清楚了解校验失败的具体值。
        //最后，通过 addConstraintViolation() 方法将自定义的错误消息添加到校验上下文中，
        // 使其能够在校验失败时正确显示。整体逻辑旨在提高错误提示的可读性和用户体验。
        context.buildConstraintViolationWithTemplate(
                context.getDefaultConstraintMessageTemplate()
                        .replaceAll("\\{value}", StringUtils.join(list, ","))
        ).addConstraintViolation();
        return false;
    }


}

