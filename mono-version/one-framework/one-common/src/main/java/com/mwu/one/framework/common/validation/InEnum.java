package com.mwu.one.framework.common.validation;

import com.mwu.one.framework.common.core.ArrayValuable;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

//@Target 注解指定了 @InEnum 可以应用的目标元素类型，包括方法、字段、构造函数参数等。例如，这意味着你可以将 @InEnum 应用于类的字段或方法参数。
@Target({
        ElementType.METHOD,
        ElementType.FIELD,
        ElementType.ANNOTATION_TYPE,
        ElementType.CONSTRUCTOR,
        ElementType.PARAMETER,
        ElementType.TYPE_USE
})
//，@Retention 注解定义了 @InEnum 的生命周期为 RUNTIME，这意味着注解信息会在运行时保留，并可通过反射访问。
@Retention(RetentionPolicy.RUNTIME)
// 当一个注解被标记为 @Documented 时，任何使用该注解的地方，其注解信息都会被包含在生成的 API 文档中
@Documented
// 1constraint.md file explain
@Constraint(
        validatedBy = {InEnumValidator.class, InEnumCollectionValidator.class}
)
// 3interface.md file explain
public @interface InEnum {


    /**
     *
     * @return applicable ArrayValuable class
     */
    // value() 不是规范强制的标准成员，而是此注解自定义的成员
    //因为成员名叫 value，使用时可以写成简写 @InEnum(MyValues.class) 而不用显式写 value =。且此成员无默认值，因此在使用注解时必须提供。
    // 2generic-type.md file explain
    Class<? extends ArrayValuable<?>> value();


    // message() 是 Jakarta Bean Validation 规范中的标准属性之一，所有约束注解都可以定义类似的方法，用于描述验证失败时的提示信息。这种设计使得验证逻辑更具可读性和可配置性
    String message() default "Value must be within the specified range {value}";

    // 3interface.md file explain
    // groups() 和 payload() 是标准的 Bean Validation 属性，用于分组验证和传递元信息。
    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

}
