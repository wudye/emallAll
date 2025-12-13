package com.mwu.autoConfig.demo.webMvcRegistrations;


import org.springframework.context.annotation.Configuration;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.List;

/*
Spring 会把没有注解的 String 参数当成可选的 @RequestParam，因此在没有请求参数时会注入 null。
解决办法是在被扫描的包里注册 WebMvcConfigurer 并把 TraceIdArgumentResolver 加进去，
解析器在解析时若头部不存在会自动生成一个 id，并把它放到 MDC 及响应头中。

WebMvcConfigurer（例如 WebMvcConfig implements WebMvcConfigurer）
用来“增量”定制 Spring MVC：添加参数解析器（addArgumentResolvers）、拦截器、消息转换器等。
由 Spring 在标准 MVC 配置流程中调用，能和 Spring Boot 的默认实现平滑合并（保留默认解析器/转换器并在其基础上添加自定义的）。#


 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    //如果目标是让一个自定义注解直接把某个值注入到控制器方法的参数上，使用 HandlerMethodArgumentResolver 并通过 MVC 配置注册它是最标准、最直接的做法。
    @Override
    public void addArgumentResolvers(List<HandlerMethodArgumentResolver> resolvers) {
        resolvers.add(new TraceIdArgumentResolver());
    }
}
