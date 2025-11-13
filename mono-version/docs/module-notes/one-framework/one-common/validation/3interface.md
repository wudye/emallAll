@interface

interface 用于声明注解类型，编译后在 JVM 层面它是特殊的接口，隐式继承自 java.lang.annotation.Annotation，但语义是“注解定义”而非普通接口契约。
注解内部的方法（如 Class<? extends ArrayValuable<?>> value()、String message() default ...）称为注解成员，调用注解时通过 @InEnum(...) 给这些成员传值，或者使用默认值。

// 把注解放在字段上，指定提供允许值的 ArrayValuable 实现
@InEnum(MyAllowedValues.class)
private String status;


groups() ：
用于指定验证的分组。通过分组，可以在不同的场景下选择性地执行验证逻辑。例如，某些字段在创建时需要验证，而在更新时不需要验证。默认值为空数组 {} ，表示没有分组限制。

payload() ：
用于传递额外的元信息（metadata），通常用于自定义验证逻辑。例如，可以通过 payload 传递错误级别或其他上下文信息。默认值也是一个空数组 {} 。

Class<?>[] groups() ：
这是一个方法声明，返回类型为 Class<?>[] ，表示可以接受任意类型的类数组。 groups 是 Bean Validation 的标准属性之一。

Class<? extends Payload>[] payload() ：
这也是一个方法声明，返回类型为 Class<? extends Payload>[] ，表示返回的数组中的每个元素必须是 Payload 接口的子类。 Payload 是 Bean Validation 中的一个接口，用于承载额外的验证信息。