package com.mwu.one.framework.web.config;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.servlet.config.annotation.PathMatchConfigurer;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

/*

在 Spring / Jakarta 验证生态中，@Valid 和 @Validated 的区别要点：
@Valid（jakarta.validation.Valid）
JSR‑303/JSR‑349 的标准注解。用于触发对方法参数、字段或嵌套对象的验证（级联验证）。
无法指定验证组（没有 groups 属性）。常用于控制器方法参数和 DTO 字段上的嵌套验证。
@Validated（org.springframework.validation.annotation.Validated）
Spring 提供的扩展，除了触发验证外还支持「验证组」功能：可以传入组类如 @Validated(Create.class)。
可用于类/接口层（例如 @ConfigurationProperties bean 上）以启用对该 bean 的属性验证，或用于 service 类以启用方法级参数/返回值验证（基于 Spring AOP）。
在需要按组区分校验规则或启用方法级校验时应使用 @Validated。
@ConfigurationProperties 并不仅限于自动配置（autoconfig）。它的作用是把外部配置（application.yml/properties/env）绑定到一个 POJO，上述用途可以在任意 Spring 应用组件中使用。常见要点：
目的：将一组相关配置按命名空间绑定到一个类，支持松散绑定、集合、嵌套属性和校验（配合 @Validated / jakarta constraints）。
注册方式（不限自动配置）：
在属性类上加 @ConfigurationProperties 并用 @Component 注册为 Spring Bean。
或者在任意 @Configuration 中使用 @EnableConfigurationProperties(YourProps.class) 注册。
或启用 @ConfigurationPropertiesScan 自动扫描带注解的类。
支持构造器绑定（@ConstructorBinding）用于不可变类。
与 @Value 的区别：@ConfigurationProperties 更适合绑定一组相关配置和复杂类型；@Value 适合单个简单值。
常见用途：既用于自动配置模块，也用于普通应用的配置组织，二者互不排斥
 */

/*
@ConfigurationProperties 本身不负责把类注册为 Spring Bean，仍然能生效通常有以下几种原因（二选一或组合）：
项目里通过显式注册：有配置类使用了 @EnableConfigurationProperties(WebProperties.class)（例如 WebPropertiesConfiguration 或某个 @Configuration / 自动配置类），这会把 WebProperties 作为 Bean 注册并绑定配置。
使用了自动扫描：项目启用了 @ConfigurationPropertiesScan，会自动扫描并注册标注 @ConfigurationProperties 的类。
来自自动配置的注册：如果这是一个库模块，可能存在一个自动配置类（如 OneWebAutoConfiguration）在自动配置阶段把该属性类注册了。
测试/上下文特殊情况：测试或其他配置通过 @Import / @Bean / @SpringBootTest 等把它注入到了上下文里
使用 @EnableConfigurationProperties(WebProperties.class) 会把带有 @ConfigurationProperties 的 WebProperties 注册为 Spring Bean 并进行属性绑定，不需要再加 @Component。
把 WebProperties 同时标注 @Component 只是冗余但无害。
其他注册方式还有 @ConfigurationPropertiesScan、自动配置类中手动注册等，任何一种把类放入容器即可生效。
注意点：如果使用构造器绑定需配合 @ConstructorBinding（并确保 Spring Boot 版本支持）；启用校验需在类上用 @Validated 且项目包含校验依赖（如 spring-boot-starter-validation）。
 */
// @ConfigurationProperties(prefix = "one.web") : 绑定以 one.web 为前缀的配置项
@ConfigurationProperties(prefix = "one.web")
@Validated
@Data
public class WebProperties {

    // 控制器包路径: **.controller.app.**
    @NotNull(message = "APP API 不能为空")
    private Api appApi = new Api("/app-api", "**.controller.app.**");
    @NotNull(message = "Admin API 不能为空")
    private Api adminApi = new Api("/admin-api", "**.controller.admin.**");

    @NotNull(message = "Admin UI 不能为空")
    private Ui adminUi;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Valid
    public static class Api {

        /**
         * API 前缀，实现所有 Controller 提供的 RESTFul API 的统一前缀
         *
         *
         * 意义：通过该前缀，避免 Swagger、Actuator 意外通过 Nginx 暴露出来给外部，带来安全性问题
         *      这样，Nginx 只需要配置转发到 /api/* 的所有接口即可。
         *
         * @see OneWebAutoConfiguration(PathMatchConfigurer)
         */
        @NotEmpty(message = "API 前缀不能为空")
        private String prefix;

        /**
         * Controller 所在包的 Ant 路径规则
         *
         * 主要目的是，给该 Controller 设置指定的 {@link #prefix}
         */
        @NotEmpty(message = "Controller 所在包不能为空")
        private String controller;

    }

    @Data
    @Valid
    public static class Ui {

        /**
         * 访问地址
         */
        private String url;

    }

}
