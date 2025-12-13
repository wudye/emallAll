package com.mwu.autoConfig.demo.webMvcRegistrations;


import org.springframework.boot.autoconfigure.web.servlet.WebMvcRegistrations;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.mvc.method.annotation.ExceptionHandlerExceptionResolver;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerAdapter;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import java.util.*;

/*
WebMvcRegistrations（例如你写的 CustomWebMvcRegistrations 返回一个 WebMvcRegistrations）
用来替换或提供 MVC 的核心实现类：RequestMappingHandlerMapping、RequestMappingHandlerAdapter、ExceptionHandlerExceptionResolver。
更具侵入性：你返回的实例会被
 */
@Configuration
public class CustomWebMvcRegistrations {

    @Bean
    public WebMvcRegistrations webMvcRegistrations() {
        return new WebMvcRegistrations() {

            @Override
            public RequestMappingHandlerMapping getRequestMappingHandlerMapping() {
                RequestMappingHandlerMapping mapping = new RequestMappingHandlerMapping();
                // 根据 Controller 包自动添加路径前缀
                Map<String, java.util.function.Predicate<Class<?>>> prefixes = new LinkedHashMap<>();
                prefixes.put("/api/admin", clazz -> clazz.getPackage().getName().startsWith("com.mwu.autoConfig.demo.webMvcRegistrations.admin"));
                prefixes.put("/api/app", clazz -> clazz.getPackage().getName().startsWith("com.mwu.autoConfig.demo.webMvcRegistrations.app"));
                mapping.setPathPrefixes(prefixes);
                return mapping;
            }
            /*

            @Override
            public RequestMappingHandlerAdapter getRequestMappingHandlerAdapter() {
                RequestMappingHandlerAdapter adapter = new RequestMappingHandlerAdapter();
                // 注册自定义的参数解析器（例如 TraceIdArgumentResolver）
                List<HandlerMethodArgumentResolver> resolvers = new ArrayList<>();
                resolvers.add(new TraceIdArgumentResolver());
                adapter.setCustomArgumentResolvers(resolvers);
                // 确保支持 JSON
                adapter.setMessageConverters(Collections.singletonList(new MappingJackson2HttpMessageConverter()));
                return adapter;
            }


             */

            @Override
            public ExceptionHandlerExceptionResolver getExceptionHandlerExceptionResolver() {
                ExceptionHandlerExceptionResolver resolver = new ExceptionHandlerExceptionResolver();
                resolver.setMessageConverters(Collections.singletonList(new MappingJackson2HttpMessageConverter()));
                resolver.afterPropertiesSet();
                return resolver;
            }
        };
    }
}
