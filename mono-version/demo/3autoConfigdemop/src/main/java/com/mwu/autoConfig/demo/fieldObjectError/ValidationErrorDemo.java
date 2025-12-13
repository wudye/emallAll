package com.mwu.autoConfig.demo.fieldObjectError;

// java
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;

import java.util.List;

public class ValidationErrorDemo {

    public static void main(String[] args) {
        // 模拟一个待校验对象（例如来自请求的 DTO）
        UserDTODEMO user = new UserDTODEMO("", null, "123", "456");

        // 使用 BeanPropertyBindingResult 来模拟框架绑定/校验过程
        BindingResult bindingResult = new BeanPropertyBindingResult(user, "userDTO");

        // 添加字段级错误（会生成 FieldError）
        bindingResult.rejectValue("age", "typeMismatch", new Object[]{}, "年龄必须为数字");
        bindingResult.rejectValue("name", "notBlank", null, "姓名不能为空");

        // 添加对象级别错误（会生成 ObjectError），例如跨字段校验失败
        bindingResult.reject("passwordMismatch", "密码与确认密码不一致");

        // 读取第一个字段级错误（等同于 ex.getBindingResult().getFieldError()）
        FieldError firstFieldError = bindingResult.getFieldError();
        if (firstFieldError != null) {
            System.out.println("FieldError 示例:");
            System.out.println("  objectName: " + firstFieldError.getObjectName());
            System.out.println("  field: " + firstFieldError.getField());
            System.out.println("  rejectedValue: " + firstFieldError.getRejectedValue());
            System.out.println("  defaultMessage: " + firstFieldError.getDefaultMessage());
        }

        // 读取所有错误（包含 FieldError 与 ObjectError）
        List<ObjectError> all = bindingResult.getAllErrors();
        System.out.println("\nAll errors:");
        for (ObjectError oe : all) {
            System.out.println("  class: " + oe.getClass().getSimpleName()
                    + ", objectName: " + oe.getObjectName()
                    + ", message: " + oe.getDefaultMessage());
            // 如果是 FieldError，可以强转使用更多字段信息
            if (oe instanceof FieldError) {
                FieldError fe = (FieldError) oe;
                System.out.println("    -> field: " + fe.getField() + ", rejected: " + fe.getRejectedValue());
            }
        }

        // 直接构造 FieldError / ObjectError 的示例（无需 BindingResult）
        FieldError directFieldError = new FieldError(
                "userDTO", "name", user.getName(),
                false, null, null, "直接构造的字段错误：名字不合法");
        ObjectError directObjectError = new ObjectError("userDTO", "直接构造的对象错误：跨字段校验失败");

        System.out.println("\nDirectly constructed errors:");
        System.out.println("  FieldError.defaultMessage = " + directFieldError.getDefaultMessage());
        System.out.println("  ObjectError.defaultMessage = " + directObjectError.getDefaultMessage());
    }
}
