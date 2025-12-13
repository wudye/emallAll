package com.mwu.autoConfig.demo;

// java
import java.util.function.Predicate;

public class PredicateExample {
    public static void main(String[] args) {
        // 判断是否有 @RestController 注解
        Predicate<Class<?>> isRestController = clazz -> clazz.isAnnotationPresent(org.springframework.web.bind.annotation.RestController.class);

        // 判断包名是否以 com.mwu 开头
        Predicate<Class<?>> inControllerPackage = clazz -> clazz.getPackageName().startsWith("com.mwu");

        // 组合：同时满足两个条件
        Predicate<Class<?>> combined = isRestController.and(inControllerPackage);

        // 使用 test 方法进行判断
        boolean matches = combined.test(MyController.class);
        System.out.println("matches = " + matches);

        // 其他组合示例
        Predicate<Class<?>> notRest = isRestController.negate();
        Predicate<Class<?>> either = isRestController.or(inControllerPackage);
    }

    @org.springframework.web.bind.annotation.RestController
    static class MyController {}
}
